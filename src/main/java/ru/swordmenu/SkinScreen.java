package ru.swordmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class SkinScreen extends Screen {
    private record Icon(ItemStack stack, int x, int y) {}

    private static Skins.Category tab = Skins.Category.SWORDS;
    private final List<Icon> icons = new ArrayList<>();

    public SkinScreen() {
        super(Component.literal("Меню мечей"));
    }

    @Override
    protected void init() {
        icons.clear();
        int left = width / 2 - 154;
        int top = height / 2 - 64;

        for (Skins.Category c : Skins.Category.values()) {
            String label = c == tab ? "[" + c.title + "]" : c.title;
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                tab = c;
                rebuildWidgets();
            }).bounds(left + c.ordinal() * 62, top, 60, 20).build());
        }

        int n = 0;
        for (Skins.Skin s : Skins.ALL) {
            if (s.category() != tab) continue;
            int x = left + (n % 2) * 158;
            int y = top + 28 + (n / 2) * 24;
            String label = (Skins.isSelected(s) ? "✔ " : "") + s.name();
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                Skins.select(s);
                rebuildWidgets();
            }).bounds(x, y, 150, 20).build());

            // Палка с нашей моделью: превью не подменяется выбранным скином
            ItemStack preview = new ItemStack(Items.STICK);
            preview.set(DataComponents.ITEM_MODEL, Skins.id(s.id()));
            icons.add(new Icon(preview, x + 3, y + 2));
            n++;
        }

        int bottom = top + 108;
        addRenderableWidget(Button.builder(Component.literal("Обычный меч"), b -> {
            Skins.reset(false);
            rebuildWidgets();
        }).bounds(left, bottom, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Обычный гепл"), b -> {
            Skins.reset(true);
            rebuildWidgets();
        }).bounds(left + 104, bottom, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(left + 208, bottom, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 80, 0xFFFFFFFF);
        for (Icon i : icons) graphics.renderItem(i.stack(), i.x(), i.y());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (SwordMenuClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
