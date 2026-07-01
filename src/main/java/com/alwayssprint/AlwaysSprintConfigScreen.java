package com.alwayssprint;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * A lightweight configuration screen with a single Enabled/Disabled toggle button
 * and a Done button. Uses only vanilla UI components — no external config library.
 */
public final class AlwaysSprintConfigScreen extends Screen {

    private final Screen parent;

    public AlwaysSprintConfigScreen(Screen parent) {
        super(Component.literal("Sprint Lock Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Toggle button
        this.addRenderableWidget(Button.builder(getToggleText(), button -> {
            AlwaysSprint.setEnabled(!AlwaysSprint.isEnabled());
            button.setMessage(getToggleText());
        }).bounds(this.width / 2 - 100, this.height / 2 - 12, 200, 20).build());

        // Done button
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.minecraft.setScreenAndShow(this.parent);
        }).bounds(this.width / 2 - 100, this.height / 2 + 24, 200, 20).build());
    }

    private Component getToggleText() {
        String state = AlwaysSprint.isEnabled() ? "Enabled" : "Disabled";
        return Component.literal("Sprint Lock: " + state);
    }

    @Override
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        // Draw translucent background overlay
        gfx.fill(0, 0, this.width, this.height, 0x88000000);
        // Draw screen title
        gfx.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(this.parent);
    }
}
