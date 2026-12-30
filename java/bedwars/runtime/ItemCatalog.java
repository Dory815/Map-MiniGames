package bedwars.runtime;

import com.google.gson.Gson;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Unmodified V15 component strings are parsed by the server once, after registry load. */
final class ItemCatalog {
    record Product(String action, int tier, int iron, int gold, int emerald, int diamond, int levels,
                   String message, String failure, String[] gifts, int[] costs, int[] eight) {}
    record Offer(Product product, ItemStack[] rewards, ItemStack icon) {}
    private record Layout(String[] items, String[] keys) {}
    private record Data(String[] colors, Map<String, String> gear, Map<String, Layout> shelves,
                        Map<String, Product> offers) {}

    final Map<CustomData, Offer> normal = new HashMap<>(), xp = new HashMap<>();
    final Map<String, ItemStack[]> shelves = new HashMap<>();
    final Map<String, Integer> teams = new HashMap<>();
    final Map<String, ItemStack> gear = new HashMap<>();
    final ItemStack[][] tools = new ItemStack[2][4];
    final ItemStack[] wooden = new ItemStack[5];
    final ItemStack[][][][] armor = new ItemStack[8][4][4][4];
    final String[] sharpness = new String[8], protection = new String[8];

    ItemCatalog(HolderLookup.Provider registries) {
        Data data;
        try (var input = ItemCatalog.class.getResourceAsStream("/bedwars/catalog.json");
             var reader = new InputStreamReader(Objects.requireNonNull(input), StandardCharsets.UTF_8)) {
            data = new Gson().fromJson(reader, Data.class);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not load BedWars item catalog", ex);
        }
        var parser = new ItemParser(registries);
        var cache = new HashMap<String, ItemStack>();
        java.util.function.Function<String, ItemStack> parse =
            spec -> cache.computeIfAbsent(spec, key -> parseStack(parser, key));
        data.gear.forEach((key, spec) -> gear.put(key, parse.apply(spec)));
        String[] materials = {"", "wooden", "iron", "diamond"};
        for (int tier = 1; tier <= 3; tier++) {
            tools[0][tier] = require(materials[tier] + "_pickaxe");
            tools[1][tier] = require(materials[tier] + "_axe");
        }
        for (int i = 0; i < wooden.length; i++) wooden[i] = require("wooden_sword." + i);
        for (int t = 0; t < data.colors.length; t++) {
            String color = data.colors[t];
            teams.put("bw." + color, t);
            sharpness[t] = "bw.sharpness." + color;
            protection[t] = "bw.armor." + color;
            for (int p = 0; p <= 3; p++) {
                for (int tier = 0; tier <= 3; tier++) {
                    String upper = p + "." + color;
                    String lower = tier == 0 ? upper : p + "." + tier;
                    armor[t][p][tier] = new ItemStack[]{require(upper + ".head"), require(upper + ".chest"),
                                                        require(lower + ".legs"), require(lower + ".feet")};
                }
            }
        }
        data.shelves.forEach((name, layout) -> {
            ItemStack[] slots = Arrays.stream(layout.items).map(parse).toArray(ItemStack[]::new);
            shelves.put(name, slots);
            for (int i = 0; i < slots.length; i++) {
                String key = layout.keys[i];
                if (key.isEmpty()) continue;
                ItemStack icon = slots[i];
                CustomData code = Objects.requireNonNull(icon.get(DataComponents.CUSTOM_DATA), key);
                Product product = Objects.requireNonNull(data.offers.get(key), key);
                var offer = new Offer(product, Arrays.stream(product.gifts).map(parse).toArray(ItemStack[]::new), icon);
                if (!name.startsWith("xp")) normal.put(code, offer);
                if (name.startsWith("xp") || name.startsWith("dmshop")) xp.put(code, offer);
            }
        });
    }

    private ItemStack require(String key) {
        return Objects.requireNonNull(gear.get(key), key);
    }

    private static ItemStack parseStack(ItemParser parser, String spec) {
        StringReader reader = new StringReader(spec);
        try {
            var item = parser.parse(reader);
            reader.skipWhitespace();
            int count = reader.canRead() ? reader.readInt() : 1;
            reader.skipWhitespace();
            if (reader.canRead() || count < 1) throw new IllegalArgumentException("Bad shop count " + spec);
            return item.createItemStack(count);
        } catch (CommandSyntaxException ex) {
            throw new IllegalArgumentException("Bad BedWars item " + spec, ex);
        }
    }
}
