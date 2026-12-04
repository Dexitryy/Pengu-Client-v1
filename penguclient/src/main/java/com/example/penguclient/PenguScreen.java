package com.example.penguclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PenguScreen extends Screen {
    private static final int PANEL_W = 260;
    private static final int LIST_TOP = 104;
    private static final int ROW_H = 24;

    private EditBox input;

    public PenguScreen() {
        super(Component.translatable("screen.penguclient.title"));
    }

    private int left() { return this.width / 2 - PANEL_W / 2; }
    private int top() { return 10; }
    private int bottom() { return this.height - 10; }

    @Override
    protected void init() {
        int cx = this.width / 2;

        String previous = input != null ? input.getValue() : "";
        input = new EditBox(this.font, cx - 110, 74, 160, 20, Component.literal("Weapon name"));
        input.setMaxLength(64);
        input.setHint(Component.literal("e.g. mace, netherite_sword"));
        input.setValue(previous);
        addRenderableWidget(input);

        addRenderableWidget(Button.builder(label("Add"), b -> addEntry())
                .bounds(cx + 55, 74, 55, 20).build());

        int y = LIST_TOP;
        for (String name : PenguConfig.names()) {
            final String target = name;
            addRenderableWidget(Button.builder(label("X"), b -> {
                PenguConfig.remove(target);
                rebuildWidgets();
            }).bounds(cx + 88, y + 1, 22, 20).build());
            y += ROW_H;
        }

        addRenderableWidget(Button.builder(label("Done"), b -> onClose())
                .bounds(cx - 50, this.height - 36, 100, 20).build());

        setInitialFocus(input);
    }

    private static Component label(String s) {
        return Component.literal(s).withColor(PenguTheme.ACCENT & 0xFFFFFF);
    }

    private void addEntry() {
        if (PenguConfig.add(input.getValue())) {
            input.setValue("");
            rebuildWidgets();
        }
    }

    /** Draws the themed panel, penguin and list rows underneath the widgets. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);

        int l = left(), t = top(), r = l + PANEL_W, b = bottom();
        g.fill(l, t, r, b, PenguTheme.PANEL);
        PenguTheme.outline(g, l, t, r, b, PenguTheme.ACCENT);
        PenguTheme.outline(g, l + 3, t + 3, r - 3, b - 3, PenguTheme.ACCENT_SOFT);

        // Pengu + title block
        PenguTheme.drawPengu(g, l + 14, t + 12, 3);
        g.fill(l + 14, t + 58, r - 14, t + 59, PenguTheme.ACCENT_SOFT);

        // List rows
        int cx = this.width / 2;
        int y = LIST_TOP;
        for (int i = 0; i < PenguConfig.names().size(); i++) {
            g.fill(cx - 110, y + 1, cx + 84, y + 21, PenguTheme.ACCENT_SOFT);
            y += ROW_H;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);

        int l = left(), t = top();
        int tx = l + 14 + PenguTheme.penguinWidth(3) + 14;
        g.drawString(this.font, this.title, tx, t + 18, PenguTheme.ACCENT, true);
        g.drawString(this.font, "Weapon swap list", tx, t + 32, PenguTheme.TEXT, false);
        g.drawString(this.font, "First match in inventory wins", tx, t + 44, PenguTheme.TEXT_DIM, false);

        int cx = this.width / 2;
        List<String> names = PenguConfig.names();
        int y = LIST_TOP;
        for (String name : names) {
            g.drawString(this.font, name, cx - 104, y + 7, PenguTheme.TEXT, false);
            y += ROW_H;
        }
        if (names.isEmpty()) {
            g.drawCenteredString(this.font, Component.literal("No weapons yet - add one above"),
                    cx, LIST_TOP + 8, PenguTheme.TEXT_DIM);
        }
        g.drawCenteredString(this.font,
                Component.literal(names.size() + "/" + PenguConfig.MAX_ENTRIES), cx, this.height - 62,
                PenguTheme.TEXT_DIM);
        g.drawCenteredString(this.font,
                Component.literal("Open key: ").append(PenguClientMod.openKeyName())
                        .append(" - change in Options > Controls > Key Binds"),
                cx, this.height - 50, PenguTheme.TEXT_DIM);
    }
}
