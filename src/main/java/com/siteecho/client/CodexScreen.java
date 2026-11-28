package com.siteecho.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.ArrayList;
import java.util.List;

/** A read-only journal: all entries and objectives come from the server's story snapshot. */
public final class CodexScreen extends Screen {
    private final String[] tabs = {"objectives", "lore", "bestiary", "spells"};
    private int tab, scroll;
    private int left, top, panelWidth, panelHeight;
    public CodexScreen() { super(Component.translatable("screen.siteecho.codex")); }

    @Override protected void init() {
        panelWidth = Math.min(420, width - 20); panelHeight = Math.min(290, height - 20);
        left = (width - panelWidth) / 2; top = (height - panelHeight) / 2;
        int buttonWidth = (panelWidth - 24) / 4;
        for (int i = 0; i < tabs.length; i++) {
            final int selected = i;
            addRenderableWidget(Button.builder(Component.translatable("screen.siteecho.tab." + tabs[i]), button -> {
                tab = selected; scroll = 0;
            }).bounds(left + 12 + i * buttonWidth, top + 32, buttonWidth - 2, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(left + panelWidth / 2 - 40, top + panelHeight - 28, 80, 20).build());
    }

    private List<FormattedCharSequence> lines() {
        var state = ClientStoryState.get();
        List<Component> paragraphs = new ArrayList<>();
        if (tab == 0) {
            paragraphs.add(Component.translatable(state.chapter().objectiveKey()));
            if (state.hasSite()) paragraphs.add(Component.translatable("screen.siteecho.site", state.x(), state.y(), state.z()));
        } else if (tab == 1) {
            for (String entry : state.codex()) if (!entry.equals("echo_breach")) paragraphs.add(Component.translatable("codex.siteecho." + entry));
        } else if (tab == 2) {
            if (state.codex().contains("echo_breach")) paragraphs.add(Component.translatable("codex.siteecho.echo_breach"));
        } else {
            for (String spell : state.learnedSpells()) paragraphs.add(Component.translatable("spell.siteecho." + spell));
        }
        if (paragraphs.isEmpty()) paragraphs.add(Component.translatable("screen.siteecho.undiscovered"));
        List<FormattedCharSequence> result = new ArrayList<>();
        for (Component paragraph : paragraphs) {
            result.addAll(font.split(paragraph, panelWidth - 40));
            result.add(FormattedCharSequence.EMPTY);
        }
        return result;
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF019242B);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF52C7CA);
        graphics.drawCenteredString(font, title, width / 2, top + 13, 0xDBECE5);
        List<FormattedCharSequence> lines = lines();
        int visible = Math.max(1, (panelHeight - 104) / 12);
        scroll = Math.min(scroll, Math.max(0, lines.size() - visible));
        for (int i = 0; i < visible && i + scroll < lines.size(); i++) {
            graphics.drawString(font, lines.get(i + scroll), left + 20, top + 66 + i * 12, 0xDBECE5, false);
        }
        if (lines.size() > visible) graphics.drawString(font, Component.translatable("screen.siteecho.scroll"),
                left + 12, top + panelHeight - 43, 0x7EAAAA, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    @Override public boolean mouseScrolled(double x, double y, double amount) {
        scroll = Math.max(0, scroll - (int) Math.signum(amount) * 3);
        return true;
    }
    @Override public boolean isPauseScreen() { return false; }
}
