package bedwars.runtime;

import bedwars.runtime.mixin.GeneratorText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** V15 资源时钟、产点限制、共享与冒险模式物品组件。仅在服务端主线程调用。 */
final class Generators {
    private static final TagKey<Block> BREAK = TagKey.create(Registries.BLOCK, Identifier.parse("minecraft:bedblocks"));
    private static final TagKey<Block> PLACE = TagKey.create(Registries.BLOCK, Identifier.parse("minecraft:bwplace"));
    private static final TooltipDisplay TOOLTIP = TooltipDisplay.DEFAULT
            .withHidden(DataComponents.CAN_BREAK, true).withHidden(DataComponents.CAN_PLACE_ON, true);
    private static final String[] COLORS = {"red","blue","yellow","green","orange","black","white","pink"};
    private final Game g;
    private final Clock emerald = new Clock("em"), diamond = new Clock("dm");
    private final Forge[] forges = new Forge[COLORS.length];
    private final ArrayList<ItemEntity> drops = new ArrayList<>();
    private final ArrayList<ServerPlayer> nearby = new ArrayList<>();
    private final IdentityHashMap<TextDisplay, Component> labels = new IdentityHashMap<>();
    private final HashSet<BlockPos> centers = new HashSet<>();
    private final ArrayList<ProtectedSection> protectedSections = new ArrayList<>();
    private AdventureModePredicate canBreak, canPlace;
    private ItemStack iron, gold, gem, crystal;
    private int generatorCount;

    Generators(Game game) {
        g = game;
        for (int i=0; i<forges.length; i++) forges[i] = new Forge(COLORS[i]);
    }

    void reset() {
        generatorCount = 0;
        centers.clear();
        protectedSections.clear();
        labels.clear();
        drops.clear();
        nearby.clear();
        iron = null;
        emerald.text = diamond.text = null;
    }

    private AdventureModePredicate predicate(TagKey<Block> tag) {
        var blocks = g.level.registryAccess().lookupOrThrow(Registries.BLOCK);
        return new AdventureModePredicate(List.of(BlockPredicate.Builder.block().of(blocks, tag).build()));
    }

    private ItemStack decorate(ItemStack stack) {
        stack.set(DataComponents.CAN_BREAK, canBreak);
        stack.set(DataComponents.CAN_PLACE_ON, canPlace);
        stack.set(DataComponents.TOOLTIP_DISPLAY, TOOLTIP);
        if (stack.is(Items.IRON_INGOT) || stack.is(Items.GOLD_INGOT) || stack.is(Items.EMERALD))
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("xp", 1));
        return stack;
    }

    private void prepare() {
        canBreak = predicate(BREAK);
        canPlace = predicate(PLACE);
        iron = decorate(new ItemStack(Items.IRON_INGOT));
        gold = decorate(new ItemStack(Items.GOLD_INGOT));
        gem = decorate(new ItemStack(Items.EMERALD));
        crystal = decorate(new ItemStack(Items.DIAMOND));
        g.set("20", "board", 20);
    }

    // 公共产点先减后触发，锻造炉先触发后减。间隔只在归零时读取，保留半途升级的行为。
    private final class Clock {
        final String key, interval, seconds;
        int last;
        boolean due;
        Component text;

        Clock(String name) {
            key = "bw." + name;
            interval = "bw.set." + name;
            seconds = key + ".second";
        }

        void advance(boolean shared) {
            int prev = g.score(key, "board");
            int value = shared ? prev-1 : prev;
            if (shared) {
                int now = Math.floorDiv(value, 20);
                if (text == null || last != now) {
                    last = now;
                    g.set(seconds, "board", now);
                    text = Component.literal("§e将在§c" + now + "§e秒后产生");
                }
            }
            due = value <= 0;
            if (due) value = g.score(interval, "board");
            if (!shared) value--;
            if (prev != value) g.set(key, "board", value);
        }

        void display(TextDisplay display) {
            if (labels.put(display, text) != text) ((GeneratorText)display).bedwars$setText(text);
        }
    }

    private final class Forge {
        final String tag;
        final Clock ir, gd, ef;
        Forge(String color) {
            tag = "bw.gen." + color;
            ir = new Clock("ir." + color);
            gd = new Clock("gd." + color);
            ef = new Clock("ef." + color);
        }

        void advance() {
            ir.advance(false);
            gd.advance(false);
            ef.advance(false);
            if (ef.due && g.score(ef.interval, "board") < 1) ef.due = false;
        }
    }

    void tick(List<Entity> entities) {
        if (iron == null) prepare();
        emerald.advance(true);
        diamond.advance(true);
        for (Forge f : forges) f.advance();
        int teams = Math.min(g.score("bw.team.n", "board"), forges.length);

        drops.clear();
        for (Entity e : entities) {
            if (e instanceof ItemEntity item && !item.isRemoved()) {
                if (item.entityTags().contains("bw.gen.item")) drops.add(item);
                if (!item.entityTags().contains("flaged")) flag(item);
            } else if (e instanceof TextDisplay display && !e.isRemoved()) {
                if (e.entityTags().contains("emerald.subtitle")) emerald.display(display);
                if (e.entityTags().contains("diamond.subtitle")) diamond.display(display);
            }
        }

        int current = 0;
        boolean changed = false;
        for (Entity e : entities) {
            if (!(e instanceof Marker marker) || e.isRemoved()) continue;
            var tags = e.entityTags();
            if (tags.contains("emerald")) {
                if (emerald.due) spawn(marker, gem, 6, true);
            } else if (tags.contains("diamond")) {
                if (diamond.due) spawn(marker, crystal, 8, true);
            } else if (tags.contains("iron") || tags.contains("gold")) {
                for (int i=0; i<teams; i++) {
                    Forge forge = forges[i];
                    if (!tags.contains(forge.tag)) continue;
                    if (tags.contains("iron") && forge.ir.due) distribute(marker, iron, 64);
                    if (tags.contains("gold")) {
                        if (forge.gd.due) distribute(marker, gold, 16);
                        if (forge.ef.due) spawn(marker, gem, 6, true);
                    }
                    break;
                }
            } else continue;
            current++;
            if (!centers.contains(marker.blockPosition())) changed = true;
        }
        if (changed || current != generatorCount) {
            generatorCount = current;
            rebuildProtection(entities);
        }
        protect();
    }

    // 玩家抛出的钻石和绿宝石仍按普通掉落物处理，不附加自然资源标签。
    private void flag(ItemEntity item) {
        for (ServerPlayer p : g.level.players()) {
            if (p.distanceToSqr(item) <= 25 && p.entityTags().contains("bw.play")) {
                ItemStack stack = item.getItem();
                if (!stack.isEmpty()) {
                    ItemStack changed = decorate(stack.copy());
                    if (!ItemStack.matches(stack, changed)) item.setItem(changed);
                }
                item.addTag("flaged");
                return;
            }
        }
    }

    private void spawn(Marker marker, ItemStack sample, int cap, boolean natural) {
        Item type = sample.getItem();
        for (ItemEntity drop : drops) {
            if (drop.getItem().is(type) && marker.distanceToSqr(drop) <= 9) {
                cap -= drop.getItem().getCount();
                if (cap <= 0) return;
            }
        }
        double y = marker.getY() + (type == Items.GOLD_INGOT ? 0.5 : 0);
        var item = new ItemEntity(g.level, marker.getX(), y, marker.getZ(), sample.copy(), 0, 0, 0);
        item.addTag("bw.gen.item");
        if (natural) item.addTag("bwr.natural_resource");
        // 同一刻相邻产点可见本次生成的物品，共用堆叠上限。
        if (g.level.addFreshEntity(item)) {
            drops.add(item);
            for (ServerPlayer p : g.level.players()) {
                if (p.distanceToSqr(item) <= 25 && p.entityTags().contains("bw.play")) {
                    item.addTag("flaged");
                    break;
                }
            }
        }
    }

    private void distribute(Marker marker, ItemStack sample, int cap) {
        nearby.clear();
        for (ServerPlayer p : g.level.players()) {
            if (!p.isSpectator() && p.entityTags().contains("bw.play") && p.distanceToSqr(marker) <= 9)
                nearby.add(p);
        }
        if (nearby.size() < 2) {
            spawn(marker, sample, cap, false);
            return;
        }
        // V15 在 3 格内判定共享和播放提示音，仅向 2 格内的玩家直接发放。
        var packet = new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ITEM_PICKUP),
                SoundSource.PLAYERS, marker.getX(), marker.getY(), marker.getZ(), 1, 1, g.level.getRandom().nextLong());
        for (ServerPlayer p : nearby) {
            if (p.distanceToSqr(marker) <= 4) give(p, sample);
            p.connection.send(packet);
        }
    }

    private void give(ServerPlayer player, ItemStack sample) {
        ItemStack stack = sample.copy();
        if (player.getInventory().add(stack) && stack.isEmpty()) {
            // 保留原版 give 的短暂拾取动画，动画实体不能拾取或参与产点计数。
            ItemEntity animation = player.createItemStackToDrop(sample.copy(), false, false);
            if (animation != null) {
                animation.makeFakeItem();
                animation.addTag("flaged");
                g.level.addFreshEntity(animation);
            }
            var random = player.getRandom();
            float pitch = ((random.nextFloat()-random.nextFloat()) * 0.7f + 1) * 2;
            g.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, pitch);
            player.containerMenu.broadcastChanges();
        } else {
            ItemEntity item = player.createItemStackToDrop(stack, false, false);
            if (item != null) {
                item.setNoPickUpDelay();
                item.setTarget(player.getUUID());
                g.level.addFreshEntity(item);
            }
        }
    }

    // 多个铁/金产点的保护区大量重叠。合并成按区段分组的方块表，避免每刻重复解析坐标及加载区块。
    private record ProtectedSection(SectionPos section, BlockPos[] positions) {}

    private void rebuildProtection(List<Entity> entities) {
        centers.clear();
        protectedSections.clear();
        var groups = new HashMap<SectionPos, Set<BlockPos>>();
        for (Entity entity : entities) {
            if (!(entity instanceof Marker) || entity.isRemoved()) continue;
            var tags = entity.entityTags();
            if (!tags.contains("gold") && !tags.contains("iron") && !tags.contains("emerald") && !tags.contains("diamond"))
                continue;
            BlockPos center = entity.blockPosition();
            if (!centers.add(center)) continue;
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2,-1,-2), center.offset(2,2,2))) {
                groups.computeIfAbsent(SectionPos.of(pos), k -> new HashSet<>()).add(pos.immutable());
            }
        }
        groups.forEach((key, set) -> protectedSections.add(new ProtectedSection(key, set.toArray(BlockPos[]::new))));
    }

    private void protect() {
        var source = g.level.getChunkSource();
        for (ProtectedSection area : protectedSections) {
            var pos = area.section();
            var chunk = source.getChunkNow(pos.x(), pos.z());
            if (chunk == null) continue;
            int index = g.level.getSectionIndexFromSectionY(pos.y());
            if (index < 0 || index >= chunk.getSections().length) continue;
            var section = chunk.getSection(index);
            if (section.hasOnlyAir()) continue;
            for (BlockPos p : area.positions()) {
                if (section.getBlockState(p.getX() & 15, p.getY() & 15, p.getZ() & 15).is(BREAK)
                        && !g.arena.terrain.contains(p))
                    g.level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
