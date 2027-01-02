package bedwars.runtime;

import java.util.Arrays;
import net.minecraft.SharedConstants;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

/** Standalone check against the 26.3 JAR, libraries and BedWars JAR. Run with -ea. */
public final class ItemCatalogTest {
    public static void main(String[] args) {
        if (!ItemCatalogTest.class.desiredAssertionStatus()) throw new IllegalStateException("Use -ea");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var registries = Commands.createValidationContext(VanillaRegistries.createWorldLookup());
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(pending -> pending.apply());
        var catalog = new ItemCatalog(registries);
        var enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
        assert catalog.shelves.size() == 6;
        assert catalog.normal.size() == 63 && catalog.xp.size() == 65;
        for (String mode : new String[]{"","xp"}) {
            var one=catalog.shelves.get(mode+"shop1");
            var two=catalog.shelves.get(mode+"shop2");
            assert one[16].is(Items.STAINED_GLASS_PANE.gray());
            assert two[mode.isEmpty()?18:14].is(Items.FISHING_ROD);
            if (mode.isEmpty()) assert two[14].is(Items.STAINED_GLASS_PANE.gray());
            else assert two[18].is(Items.IRON_INGOT) && two[19].is(Items.GOLD_INGOT) && two[20].is(Items.EMERALD);
        }
        for (var entry : catalog.shelves.entrySet()) {
            boolean xp = entry.getKey().startsWith("xp");
            var table = xp ? catalog.xp : catalog.normal;
            assert entry.getValue().length == 27;
            for (ItemStack item : entry.getValue()) {
                var code = item.get(DataComponents.CUSTOM_DATA);
                var data = code.copyTag();
                if (data.getIntOr("shop", 0) == 1) continue;
                assert data.getIntOr("bwshopitem", 0) == 1;
                var offer = table.get(code);
                assert offer != null && ItemStack.isSameItem(item, offer.icon()) : item;
                var product = offer.product();
                if (product.action().startsWith("team.")) {
                    assert product.costs().length == product.eight().length;
                    assert Arrays.stream(product.costs()).allMatch(n -> n > 0);
                    assert Arrays.stream(product.eight()).allMatch(n -> n > 0);
                    continue;
                }
                assert xp ? product.levels() > 0 : product.iron() + product.gold()
                    + product.diamond() + product.emerald() > 0;
                if (item.is(Items.WOODEN_SPEAR)) {
                    var gift = offer.rewards()[0];
                    assert gift.getDamageValue() == 59;
                    assert gift.getEnchantments().getLevel(enchantments.getOrThrow(Enchantments.LUNGE)) == 3;
                    assert gift.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().getFirst()
                        .modifier().amount() == -2147483648d;
                    assert xp ? product.levels() == 80 : product.gold() == 1 && product.iron() == 60;
                }
                switch (data.getIntOr("shop", 0)) {
                    case -35 -> {
                        assert item.is(Items.SHEEP_SPAWN_EGG);
                        assert offer.rewards()[0].is(Items.SHEEP_SPAWN_EGG);
                        assert "minecraft:sheep_spawn_egg".equals(item.get(DataComponents.ITEM_MODEL).toString());
                        assert item.get(DataComponents.ITEM_MODEL).equals(offer.rewards()[0].get(DataComponents.ITEM_MODEL));
                        assert offer.rewards()[0].has(DataComponents.ENTITY_DATA);
                        assert xp ? product.levels()==160 : product.gold()==8;
                    }
                    case -2 -> {
                        assert offer.rewards().length == 8;
                        assert BuiltInRegistries.ITEM.getKey(offer.rewards()[3].getItem()).getPath().equals("lime_wool") && offer.rewards()[3].getCount() == 16;
                    }
                    case -22 -> {
                        assert offer.rewards()[0].getEnchantments()
                            .getLevel(enchantments.getOrThrow(Enchantments.KNOCKBACK)) == 2;
                        assert xp ? product.levels() == 240 : product.gold() == 8;
                    }
                    case -41 -> {
                        assert product.diamond() == 4;
                        assert xp ? product.levels() == 1800 : product.emerald() == 6;
                    }
                    case -60 -> {
                        var rod = offer.rewards()[0];
                        assert item.is(Items.FISHING_ROD) && rod.is(Items.FISHING_ROD);
                        assert rod.getMaxDamage()-rod.getDamageValue()==1;
                        assert xp ? product.levels()==120 : product.gold()==6;
                    }
                    case -42, -49 -> throw new AssertionError("Removed offer still purchasable");
                    case -23 -> { assert xp ? product.levels()==240 : product.emerald()==1; }
                    case -44 -> { assert xp ? product.levels() == 80 : product.iron() == 40; }
                    case -53 -> { assert offer.rewards()[0].getCount() == (xp ? 1 : 2); }
                }
            }
        }
        for (int team = 0; team < 8; team++)
            for (int level = 0; level < 4; level++)
                for (int tier = 0; tier < 4; tier++)
                    for (var armor : catalog.armor[team][level][tier])
                        assert armor.getEnchantments().getLevel(enchantments.getOrThrow(Enchantments.PROTECTION)) == level;
        System.out.println("BedWars 26.3 catalog verified: 6 menus, 63 normal / 65 XP offers, 128 armor sets.");
    }
}
