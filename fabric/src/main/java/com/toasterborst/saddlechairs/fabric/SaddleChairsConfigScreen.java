package com.toasterborst.saddlechairs.fabric;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class SaddleChairsConfigScreen extends Screen {

    private final Screen parent;

    public SaddleChairsConfigScreen(Screen parent) {
        super(Component.literal("SaddleChairs Configuration"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 100, height - 28, 200, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.centeredText(font, title, width / 2, 20, 0xFFFFFF);

        int y = 50;
        int lineHeight = 12;

        graphics.centeredText(font, Component.literal("Server-side configuration"),
                width / 2, y, 0xAAAAAA);
        y += lineHeight * 2;

        graphics.text(font, "Config location:", width / 2 - 140, y, 0xFFCC00);
        y += lineHeight;
        graphics.text(font, "  <server>/config/saddlechairs.json", width / 2 - 140, y, 0xCCCCCC);
        y += lineHeight * 2;

        graphics.text(font, "Options:", width / 2 - 140, y, 0xFFCC00);
        y += lineHeight;
        graphics.text(font, "  enableResourcePackServer  (default: true)", width / 2 - 140, y, 0xCCCCCC);
        y += lineHeight;
        graphics.text(font, "  resourcePackPort          (default: -1 = auto)", width / 2 - 140, y, 0xCCCCCC);
        y += lineHeight;
        graphics.text(font, "  chairItem                 (default: minecraft:saddle)", width / 2 - 140, y, 0xCCCCCC);
        y += lineHeight;
        graphics.text(font, "  fallbackDisplayItem       (default: minecraft:leather)", width / 2 - 140, y, 0xCCCCCC);
        y += lineHeight * 2;

        graphics.centeredText(font, Component.literal("Edit the JSON file and restart the server to apply changes."),
                width / 2, y, 0x88FF88);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
