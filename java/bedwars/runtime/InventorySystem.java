package bedwars.runtime;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Main-thread inventory and shop maintenance. Never run a selector over other players' inventories. */
final class InventorySystem {
    private static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final CompoundTag PLACEHOLDER = flag("shop"), ICON = flag("bwshopitem"),
        CURRENCY = flag("xp"), TOOL = flag("bw");
    private static final CompoundTag BUCKET = new CompoundTag();
    static { BUCKET.putBoolean("good_bucket", true); }
    private final Game g;
    private final ItemCatalog catalog;
    private record Shelf(ItemStack[] expected, ItemStack[] previous) {}
    private final Map<Container, Shelf> stocked = new WeakHashMap<>();

    InventorySystem(Game game) {
        g = game;
        catalog = new ItemCatalog(game.level.registryAccess());
    }

    void reset() {
        stocked.clear();
    }

    private static CompoundTag flag(String key) {
        var tag = new CompoundTag();
        tag.putInt(key, 1);
        return tag;
    }

    private static boolean has(ItemStack item, CompoundTag pattern) {
        var tag = item.get(DataComponents.CUSTOM_DATA);
        return tag != null && tag.matchedBy(pattern);
    }

    // Never rewrite identical container slots. Remember the actual items placed,
    // and check counts as a right-click may split a stack without replacing it.
    void shop(Entity sign) {
        if (sign.distanceToSqr(-305, 302.5, 1785) <= 0.0001) sign.teleportTo(-305, 31.5, 1785);
        if (!(g.level.getBlockEntity(sign.blockPosition().below()) instanceof Container box)
                || box.getContainerSize() < 27) return;
        var tags = sign.entityTags();
        boolean second = tags.contains("shop2");
        String layout = tags.contains("dmshop") ? (g.score("bw.team.n", "board") == 8 ? "dmshop8" : "dmshop")
            : g.score("bw.mode", "state") == 3 ? (second ? "xpshop2" : "xpshop1")
            : (second ? "shop2" : "shop1");
        var expected = catalog.shelves.get(layout);
        var shelf = stocked.get(box);
        if (shelf == null || shelf.expected() != expected) {
            shelf = new Shelf(expected, new ItemStack[27]);
            stocked.put(box, shelf);
        }
        var previous = shelf.previous();
        for (int i = 0; i < 27; i++) {
            var current = box.getItem(i);
            if (current == previous[i] && current.getCount() == expected[i].getCount()) continue;
            if (!ItemStack.matches(current, expected[i])) {
                if (!current.isEmpty() && !has(current, ICON) && !has(current, PLACEHOLDER)) {
                    var drop = new ItemEntity(g.level, sign.getX(), sign.getY(), sign.getZ(), current.copy());
                    drop.addTag("bw.shopdrop");
                    drop.setPickUpDelay(10);
                    g.level.addFreshEntity(drop);
                }
                box.setItem(i, expected[i].copy());
            }
            previous[i] = box.getItem(i);
        }
    }

    void tick(ServerPlayer p, boolean invisible) {
        if (!p.entityTags().contains("bw.play") || p.isSpectator() || !p.isAlive() ||
                p.entityTags().contains("GLOBAL.SPEC") || p.getTeam() == null) return;
        Integer team = catalog.teams.get(p.getTeam().getName());
        if (team == null) return;
        Inventory inv = p.getInventory();
        boolean xp = g.score("bw.mode", "state") == 3;
        var choices = xp ? catalog.xp : catalog.normal;
        Set<ItemCatalog.Offer> requested = null;
        boolean denied = false;
        int payment = 0;
        for (int i = -1; i < inv.getContainerSize(); i++) {
            ItemStack stack = get(p, i);
            if (stack.isEmpty()) continue;
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null && (data.matchedBy(ICON) || data.matchedBy(PLACEHOLDER))) {
                var offer = choices.get(data);
                if (offer == null || !ItemStack.isSameItem(stack, offer.icon())) {
                    denied = true;
                } else {
                    if (requested == null) requested = new LinkedHashSet<>();
                    requested.add(offer);
                }
                put(p, i, ItemStack.EMPTY);
            } else if (xp && data != null && data.matchedBy(CURRENCY)) {
                int rate = stack.is(Items.IRON_INGOT) ? 1 : stack.is(Items.GOLD_INGOT) ? 20
                    : stack.is(Items.EMERALD) ? 300 : 0;
                if (rate > 0) {
                    payment += rate * stack.getCount();
                    put(p, i, ItemStack.EMPTY);
                }
            } else if ((stack.is(Items.BUCKET) || stack.is(Items.WATER_BUCKET)) && !has(stack, BUCKET)) {
                var template = catalog.gear.get(stack.is(Items.BUCKET) ? "bucket" : "water_bucket");
                put(p, i, template.copyWithCount(stack.getCount()));
            } else if ((i == Inventory.SLOT_OFFHAND || (i >= 0 && i < Inventory.SELECTION_SIZE))
                        && stack.is(Items.GLASS_BOTTLE)) {
                clear(p, Items.GLASS_BOTTLE, -1);
            }
        }
        if (denied) {
            sound(p, SoundEvents.PLAYER_BURP, 1);
            p.sendSystemMessage(Component.literal("§7这个物品无法购买"), true);
        }
        if (requested != null) for (var offer : requested) buy(p, team, offer);
        if (payment > 0) {
            p.giveExperienceLevels(payment);
            p.sendSystemMessage(Component.literal("§aExperience §b+" + payment), true);
            sound(p, SoundEvents.EXPERIENCE_ORB_PICKUP, 2);
        }
        maintain(p, team, invisible);
    }

    // Vanilla clear includes the cursor and crafting slots. Probe all currencies
    // before debiting any of them (especially the mixed-price mace and spear).
    private static int clear(ServerPlayer p, Item item, int amount) {
        return p.getInventory().clearOrCountMatchingItems(s -> s.is(item), amount == 0, amount,
            p.inventoryMenu.getCraftSlots());
    }

    private static boolean shortOf(ServerPlayer p, Item item, int amount) {
        return amount > 0 && clear(p, item, 0) < amount;
    }

    private void buy(ServerPlayer p, int team, ItemCatalog.Offer offer) {
        var product = offer.product();
        String action = product.action();
        boolean spear = offer.icon().is(Items.WOODEN_SPEAR);
        if (!spear) sound(p, SoundEvents.NOTE_BLOCK_PLING.value(), 2);
        if (action.startsWith("team.")) {
            upgrade(p, team, product);
            return;
        }
        int tier = product.tier();
        if (tier > 0) {
            int current = g.score(p, action);
            if (current >= tier) {
                fail(p, "§c你已经购买过这个东西了！");
                return;
            }
            if (!action.equals("bw.armor") && current != tier - 1) {
                fail(p, action.equals("bw.pickaxe") ? "§c你需要先购买上一级镐子！" : "§c你需要先购买上一级斧子！");
                return;
            }
        } else if (action.equals("bw.shears") && p.entityTags().contains("bw.shears")) {
            fail(p, "§c你已经购买过这个东西了！");
            return;
        }
        if (p.experienceLevel < product.levels()
                || shortOf(p, Items.IRON_INGOT, product.iron()) || shortOf(p, Items.GOLD_INGOT, product.gold())
                || shortOf(p, Items.DIAMOND, product.diamond()) || shortOf(p, Items.EMERALD, product.emerald())) {
            if (spear) p.sendSystemMessage(Component.literal(product.failure()));
            else fail(p, product.failure());
            return;
        }
        if (product.iron() > 0) clear(p, Items.IRON_INGOT, product.iron());
        if (product.gold() > 0) clear(p, Items.GOLD_INGOT, product.gold());
        if (product.emerald() > 0) clear(p, Items.EMERALD, product.emerald());
        if (product.diamond() > 0) clear(p, Items.DIAMOND, product.diamond());
        if (product.levels() > 0) p.giveExperienceLevels(-product.levels());
        switch (action) {
            case "bw.armor", "bw.pickaxe", "bw.axe" -> {
                if (!action.equals("bw.armor") && tier > 1)
                    replaceTool(p, catalog.tools[action.equals("bw.pickaxe") ? 0 : 1], tier);
                g.set(p, action, tier);
            }
            case "bw.shears" -> p.addTag("bw.shears");
            case "stone_sword", "iron_sword", "diamond_sword" -> {
                int sharp = Math.clamp(g.score(catalog.sharpness[team], "board"), 0, 2);
                clear(p, Items.WOODEN_SWORD, -1);
                give(p, catalog.gear.get(action + "." + sharp));
            }
            case "give", "tracker" -> {
                give(p, offer.rewards()[offer.rewards().length == 1 ? 0 : team]);
                if (action.equals("tracker")) {
                    var board = g.server.getScoreboard();
                    var objective = board.getObjective("bw.track.pick");
                    if (objective != null) board.getOrCreatePlayerScore(p, objective).unlock();
                }
            }
            default -> throw new IllegalStateException("Unknown shop action " + action);
        }
        if (!product.message().isEmpty()) p.sendSystemMessage(Component.literal(product.message()));
    }


    private static final String[] TRAPS = {"§7无", "挖掘疲劳陷阱", "缓慢失明陷阱", "反击陷阱", "警报陷阱"};

    private void showTraps(ServerPlayer p, String prefix) {
        p.sendSystemMessage(Component.literal("\n§b§l你的队伍当前的陷阱列表：\n"));
        for (int i = 1; i <= 3; i++) {
            int id = g.score(prefix + i, "board");
            p.sendSystemMessage(Component.literal("§b[§c" + TRAPS[id > 0 && id < TRAPS.length ? id : 0] + "§b]"));
        }
    }

    private void upgrade(ServerPlayer p, int team, ItemCatalog.Product product) {
        String name = product.action().substring(5);
        String color = p.getTeam().getName().substring(3);
        String key = "bw." + name + "." + color;
        String queue = "bw." + color + ".trap.";
        boolean buff = name.equals("speed") || name.equals("jump");
        boolean trap = name.startsWith("trap_");
        int tier;
        if (trap) {
            showTraps(p, queue);
            for (tier = 0; tier < 3 && g.score(queue + (tier + 1), "board") > 0; tier++) {}
        } else if (buff) {
            tier = p.entityTags().contains("bw." + name) ? 1 : 0;
        } else {
            tier = Math.max(0, g.score(key, "board"));
        }
        int[] levels = g.score("bw.team.n", "board") == 8 ? product.eight() : product.costs();
        if (tier >= levels.length) {
            fail(p, trap ? "§c你的队伍陷阱池已经满了！无法购买更多陷阱！"
                : buff ? "§c你已经购买过这个东西了！" : "§c你已经把它升到满级了！");
            return;
        }
        int price = levels[tier];
        if (shortOf(p, Items.DIAMOND, price)) {
            fail(p, "§c你的资源不够买这个东西！你共需要：" + price + "个钻石。");
            return;
        }
        clear(p, Items.DIAMOND, price);
        int next = tier + 1;
        if (trap) {
            g.set(queue + next, "board", Integer.parseInt(name.substring(5)));
        } else if (!buff) {
            g.set(key, "board", next);
            if (name.equals("forge")) {
                if (next >= 1) g.set("bw.set.ir." + color, "board", 30);
                if (next >= 2) g.set("bw.set.gd." + color, "board", 100);
                if (next >= 3) g.set("bw.set.ef." + color, "board", next == 3 ? 1200 : 600);
            }
        }
        var message = Component.empty().append(p.getDisplayName()).append("§a购买了§6" + product.message()
            + (buff || trap ? "" : " " + next) + (name.equals("sharpness") ? "§a（对之后发放的剑生效）" : ""));
        for (var mate : g.level.players()) {
            if (mate.getTeam() != p.getTeam()) continue;
            mate.sendSystemMessage(message);
            if (buff) mate.addTag("bw." + name);
            if (trap) showTraps(mate, queue);
            // V15 only clears an equipped wooden sword. Other swords keep their current enchantments.
            if (name.equals("sharpness") && mate.getMainHandItem().is(Items.WOODEN_SWORD))
                clear(mate, Items.WOODEN_SWORD, -1);
            if (name.equals("armor")) {
                mate.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20, 2, false, false));
                if (!mate.isSpectator()) equip(mate, team, mate.hasEffect(MobEffects.INVISIBILITY));
            }
        }
    }

    private static void replaceTool(ServerPlayer p, ItemStack[] tools, int tier) {
        for (int i = 0; i <= p.getInventory().getContainerSize(); i++) {
            int slot = i == p.getInventory().getContainerSize() ? -1 : i;
            var old = get(p, slot);
            if (ItemStack.isSameItem(old, tools[tier - 1]) && has(old, TOOL)) {
                put(p, slot, tools[tier].copy());
                return;
            }
        }
    }

    private void maintain(ServerPlayer p, int team, boolean invisible) {
        int pickaxe = Math.clamp(g.score(p, "bw.pickaxe"), 0, 3);
        int axe = Math.clamp(g.score(p, "bw.axe"), 0, 3);
        boolean shears = p.entityTags().contains("bw.shears");
        boolean hasPick = false, hasAxe = false, hasSword = false, hasShears = false;
        for (int i = -1; i < p.getInventory().getContainerSize(); i++) {
            var stack = get(p, i);
            if (stack.isEmpty()) continue;
            if (stack.is(ItemTags.SWORDS)) hasSword = true;
            else if (stack.is(Items.SHEARS)) {
                if (!shears) put(p, i, ItemStack.EMPTY);
                else hasShears = true;
            } else {
                int pickLevel = stack.is(Items.WOODEN_PICKAXE) ? 1 : stack.is(Items.IRON_PICKAXE) ? 2
                    : stack.is(Items.DIAMOND_PICKAXE) ? 3 : 0;
                int axeLevel = stack.is(Items.WOODEN_AXE) ? 1 : stack.is(Items.IRON_AXE) ? 2
                    : stack.is(Items.DIAMOND_AXE) ? 3 : 0;
                if (pickLevel > pickaxe || axeLevel > axe) put(p, i, ItemStack.EMPTY);
                else {
                    hasPick |= pickLevel == pickaxe;
                    hasAxe |= axeLevel == axe;
                }
            }
        }
        if (!hasSword) givePermanent(p, catalog.wooden[Math.clamp(g.score(catalog.sharpness[team], "board"), 0, 4)]);
        if (shears && !hasShears) givePermanent(p, catalog.gear.get("shears"));
        if (pickaxe > 0 && !hasPick) givePermanent(p, catalog.tools[0][pickaxe]);
        if (axe > 0 && !hasAxe) givePermanent(p, catalog.tools[1][axe]);
        equip(p, team, invisible);
    }

    private void equip(ServerPlayer p, int team, boolean invisible) {
        int tier = Math.clamp(g.score(p, "bw.armor"), 0, 3);
        int protection = Math.clamp(g.score(catalog.protection[team], "board"), 0, 3);
        for (int i = 0; i < ARMOR.length; i++) {
            ItemStack wanted = invisible ? ItemStack.EMPTY : catalog.armor[team][protection][tier][i];
            if (!ItemStack.matches(p.getItemBySlot(ARMOR[i]), wanted)) p.setItemSlot(ARMOR[i], wanted.copy());
        }
        if (invisible) p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20, 2, false, false));
    }

    private static void givePermanent(ServerPlayer p, ItemStack template) {
        // A full inventory must not spawn a fresh copy every tick.
        if (p.getInventory().getFreeSlot() != -1) p.getInventory().add(template.copy());
    }

    private static void give(ServerPlayer p, ItemStack template) {
        var stack = template.copy();
        p.getInventory().add(stack);
        if (!stack.isEmpty()) {
            ItemEntity drop = p.createItemStackToDrop(stack, false, false);
            if (drop != null) {
                drop.setNoPickUpDelay();
                drop.setTarget(p.getUUID());
                p.level().addFreshEntity(drop);
            }
        }
    }

    private static ItemStack get(ServerPlayer p, int slot) {
        return slot < 0 ? p.containerMenu.getCarried() : p.getInventory().getItem(slot);
    }

    private static void put(ServerPlayer p, int slot, ItemStack stack) {
        if (slot < 0) p.containerMenu.setCarried(stack);
        else p.getInventory().setItem(slot, stack);
    }

    private static void fail(ServerPlayer p, String message) {
        p.sendSystemMessage(Component.literal(message));
        sound(p, SoundEvents.ENDERMAN_TELEPORT, 0);
    }

    private static void sound(ServerPlayer p, SoundEvent sound, float pitch) {
        p.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.PLAYERS,
            p.getX(), p.getY(), p.getZ(), 1, pitch, p.getRandom().nextLong()));
    }
}
