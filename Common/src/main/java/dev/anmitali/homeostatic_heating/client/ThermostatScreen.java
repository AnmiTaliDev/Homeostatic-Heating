package dev.anmitali.homeostatic_heating.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.heating.HeatingConfig;
import dev.anmitali.homeostatic_heating.menu.ThermostatMenu;

public class ThermostatScreen extends AbstractContainerScreen<ThermostatMenu> {

    private static final ResourceLocation TEXTURE = HeatingMod.id("textures/gui/thermostat.png");
    private static final int PANEL_X = 14;
    private static final int PANEL_TEXT = 0x24331f;
    private static final String[] BUTTON_LABELS = {"-5", "-1", "+1", "+5"};

    public ThermostatScreen(ThermostatMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 108;
        titleLabelX = 8;
    }

    @Override
    protected void init() {
        super.init();

        for (int i = 0; i < BUTTON_LABELS.length; i++) {
            int id = i;

            addRenderableWidget(Button.builder(Component.literal(BUTTON_LABELS[i]), button -> press(id))
                .bounds(leftPos + 22 + i * 34, topPos + 80, 30, 20)
                .build());
        }
    }

    private void press(int id) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);

        Component reading = menu.hasReading()
            ? Component.translatable("gui.homeostatic_heating.temperature", String.format("%.1f", menu.temperature()), String.format("%.0f", menu.temperature() * 1.8F + 32.0F))
            : Component.translatable("gui.homeostatic_heating.no_reading");
        Component target = Component.translatable("gui.homeostatic_heating.setpoint", menu.setpoint(), Math.round(menu.setpoint() * 1.8F + 32.0F));
        Component output = Component.translatable("gui.homeostatic_heating.output", menu.output());
        Component linked = Component.translatable("gui.homeostatic_heating.thermostat_radiators", menu.radiators(), HeatingConfig.THERMOSTAT_ZONE);

        graphics.drawString(font, reading, PANEL_X, 22, PANEL_TEXT, false);
        graphics.drawString(font, target, PANEL_X, 34, PANEL_TEXT, false);
        graphics.drawString(font, output, PANEL_X, 46, menu.output() > 0 ? 0xA04020 : 0x207040, false);
        graphics.drawString(font, linked, PANEL_X, 58, PANEL_TEXT, false);
    }

}
