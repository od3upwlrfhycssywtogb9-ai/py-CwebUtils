package com.yourname.cwebplacement;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private static final int BUTTON_WIDTH  = 220;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING       = 28;

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Cweb Placement"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width  / 2;
        int startY  = this.height / 2 - 58;

        addDrawableChild(ButtonWidget.builder(
                        featureText("Cobweb Placement", ModConfig.get().cobwebPlacementEnabled),
                        btn -> {
                            ModConfig.get().cobwebPlacementEnabled = !ModConfig.get().cobwebPlacementEnabled;
                            btn.setMessage(featureText("Cobweb Placement", ModConfig.get().cobwebPlacementEnabled));
                            ModConfig.save();
                        })
                .dimensions(centerX - BUTTON_WIDTH / 2, startY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addDrawableChild(ButtonWidget.builder(
                        featureText("No Switch Cooldown", ModConfig.get().noItemSwitchCooldownEnabled),
                        btn -> {
                            ModConfig.get().noItemSwitchCooldownEnabled = !ModConfig.get().noItemSwitchCooldownEnabled;
                            btn.setMessage(featureText("No Switch Cooldown", ModConfig.get().noItemSwitchCooldownEnabled));
                            ModConfig.save();
                        })
                .dimensions(centerX - BUTTON_WIDTH / 2, startY + SPACING, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addDrawableChild(ButtonWidget.builder(
                        featureText("No Air Mining Penalty", ModConfig.get().noAirMiningPenaltyEnabled),
                        btn -> {
                            ModConfig.get().noAirMiningPenaltyEnabled = !ModConfig.get().noAirMiningPenaltyEnabled;
                            btn.setMessage(featureText("No Air Mining Penalty", ModConfig.get().noAirMiningPenaltyEnabled));
                            ModConfig.save();
                        })
                .dimensions(centerX - BUTTON_WIDTH / 2, startY + SPACING * 2, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addDrawableChild(ButtonWidget.builder(
                        featureText("Sneak Water Placement", ModConfig.get().waterPlacementEnabled),
                        btn -> {
                            ModConfig.get().waterPlacementEnabled = !ModConfig.get().waterPlacementEnabled;
                            btn.setMessage(featureText("Sneak Water Placement", ModConfig.get().waterPlacementEnabled));
                            ModConfig.save();
                        })
                .dimensions(centerX - BUTTON_WIDTH / 2, startY + SPACING * 3, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addDrawableChild(ButtonWidget.builder(
                        featureText("No Cobweb Slow", ModConfig.get().noCobwebSlowEnabled),
                        btn -> {
                            ModConfig.get().noCobwebSlowEnabled = !ModConfig.get().noCobwebSlowEnabled;
                            btn.setMessage(featureText("No Cobweb Slow", ModConfig.get().noCobwebSlowEnabled));
                            ModConfig.save();
                        })
                .dimensions(centerX - BUTTON_WIDTH / 2, startY + SPACING * 4, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addDrawableChild(ButtonWidget.builder(
                        Text.literal("Close"),
                        btn -> close())
                .dimensions(centerX - 60, startY + SPACING * 6, 120, BUTTON_HEIGHT)
                .build());
    }

    private static Text featureText(String name, boolean enabled) {
        return Text.literal(name + ": ")
                .append(Text.literal(enabled ? "ON" : "OFF")
                        .withColor(enabled ? 0x55FF55 : 0xFF5555));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw a plain dim overlay instead of renderBackground(), which calls
        // a blur effect. Some clients (e.g. Lunar Client) also apply their own
        // blur in super.render(), and calling blur twice in one frame crashes
        // with "Can only blur once per frame".
        context.fill(0, 0, this.width, this.height, 0xC0101010);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                this.height / 2 - 90,
                0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}