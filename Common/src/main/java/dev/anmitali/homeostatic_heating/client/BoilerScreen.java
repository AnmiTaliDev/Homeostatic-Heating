package dev.anmitali.homeostatic_heating.client;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.menu.BoilerMenu;

public class BoilerScreen extends AbstractContainerScreen<BoilerMenu> {

    private static final ResourceLocation TEXTURE = HeatingMod.id("textures/gui/boiler.png");
    private static final int FLAME_X = 26;
    private static final int FLAME_Y = 30;
    private static final int FLAME_SIZE = 14;
    private static final int PANEL_X = 54;
    private static final int PANEL_Y = 23;
    private static final int PANEL_WIDTH = 76;
    private static final int PANEL_TEXT = 0xB8F0C8;
    private static final int GAUGE_X = 140;
    private static final int GAUGE_Y = 18;
    private static final int GAUGE_WIDTH = 16;
    private static final int GAUGE_HEIGHT = 52;

    public BoilerScreen(BoilerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        titleLabelX = 8;
        inventoryLabelY = 73;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(GAUGE_X, GAUGE_Y, GAUGE_WIDTH, GAUGE_HEIGHT, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.homeostatic_heating.water", menu.water(), menu.capacity()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int flame = menu.scaledBurn(FLAME_SIZE);

        if (flame > 0) {
            graphics.blit(TEXTURE, leftPos + FLAME_X, topPos + FLAME_Y + FLAME_SIZE - flame, 176, FLAME_SIZE - flame, FLAME_SIZE, flame);
        }

        int water = menu.scaledWater(GAUGE_HEIGHT);

        if (water > 0) {
            graphics.blit(TEXTURE, leftPos + GAUGE_X, topPos + GAUGE_Y + GAUGE_HEIGHT - water, 190, GAUGE_HEIGHT - water, GAUGE_WIDTH, water);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);

        List<Component> lines = List.of(
            Component.translatable("gui.homeostatic_heating.radiators", menu.radiatorsLit(), menu.radiatorsTotal()),
            Component.translatable(statusKey())
        );

        int y = PANEL_Y;

        for (Component line : lines) {
            for (FormattedCharSequence part : font.split(line, PANEL_WIDTH)) {
                graphics.drawString(font, part, PANEL_X, y, PANEL_TEXT, false);
                y += 10;
            }

            y += 3;
        }
    }

    private String statusKey() {
        return switch (menu.status()) {
            case BoilerMenu.STATUS_NO_TANK -> "gui.homeostatic_heating.status.no_tank";
            case BoilerMenu.STATUS_NO_WATER -> "gui.homeostatic_heating.status.no_water";
            case BoilerMenu.STATUS_NO_FUEL -> "gui.homeostatic_heating.status.no_fuel";
            case BoilerMenu.STATUS_HEATING -> "gui.homeostatic_heating.status.heating";
            case BoilerMenu.STATUS_NO_RADIATORS -> "gui.homeostatic_heating.status.no_radiators";
            default -> "gui.homeostatic_heating.status.idle";
        };
    }

}
