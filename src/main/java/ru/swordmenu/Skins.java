package ru.swordmenu;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public final class Skins {
    public enum Category {
        SWORDS("Мечи"), KATANAS("Катаны"), OTHER("Другие"), APPLES("Геплы"), CUSTOM("Свои");
        public final String title;
        Category(String title) { this.title = title; }
    }

    public record Skin(String id, String name, Category category) {
        public boolean isApple() { return category == Category.APPLES || id.equals("custom_apple"); }
    }

    public static final List<Skin> ALL = List.of(
        new Skin("ruby", "Рубин PvP", Category.SWORDS),
        new Skin("neon", "Неон PvP", Category.SWORDS),
        new Skin("frost", "Лёд PvP", Category.SWORDS),
        new Skin("amethyst", "Аметист PvP", Category.SWORDS),
        new Skin("lime", "Лайм PvP", Category.SWORDS),
        new Skin("katana_sakura", "Сакура", Category.KATANAS),
        new Skin("katana_shadow", "Тень", Category.KATANAS),
        new Skin("katana_blood", "Кровавая луна", Category.KATANAS),
        new Skin("katana_thunder", "Молния", Category.KATANAS),
        new Skin("claymore", "Клеймор", Category.OTHER),
        new Skin("dagger", "Кинжал", Category.OTHER),
        new Skin("rapier", "Рапира", Category.OTHER),
        new Skin("gapple_ruby", "Рубиновый", Category.APPLES),
        new Skin("gapple_neon", "Неоновый", Category.APPLES),
        new Skin("gapple_space", "Космос", Category.APPLES),
        new Skin("custom_1", "Свой меч 1", Category.CUSTOM),
        new Skin("custom_2", "Свой меч 2", Category.CUSTOM),
        new Skin("custom_3", "Свой меч 3", Category.CUSTOM),
        new Skin("custom_apple", "Свой гепл", Category.CUSTOM));

    private static String sword = "";
    private static String apple = "";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("swordmenu", path);
    }

    public static boolean isSelected(Skin s) {
        return s.id().equals(s.isApple() ? apple : sword);
    }

    public static void select(Skin s) {
        if (s.isApple()) apple = s.id(); else sword = s.id();
        save();
    }

    public static void reset(boolean apples) {
        if (apples) apple = ""; else sword = "";
        save();
    }

    /** Меняет только внешний вид на вашем экране: настоящий предмет не трогается. */
    public static ItemStack apply(ItemStack stack) {
        String chosen;
        if (stack.is(ItemTags.SWORDS)) chosen = sword;
        else if (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) chosen = apple;
        else return stack;
        if (chosen.isEmpty()) return stack;
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL, id(chosen));
        return copy;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("swordmenu.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) {
            p.load(in);
            sword = p.getProperty("sword", "");
            apple = p.getProperty("apple", "");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("sword", sword);
        p.setProperty("apple", apple);
        try (var out = Files.newOutputStream(file())) {
            p.store(out, "swordmenu");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
