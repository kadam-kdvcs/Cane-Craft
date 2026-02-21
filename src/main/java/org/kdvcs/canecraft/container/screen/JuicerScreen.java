package org.kdvcs.canecraft.container.screen;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.container.menu.JuicerMenu;
import org.kdvcs.canecraft.util.gui.GuiTextUtil;
import org.kdvcs.canecraft.util.gui.MouseUtil;
import org.kdvcs.canecraft.util.renderer.FluidTankRenderer;

import java.util.List;
import java.util.Optional;

public class JuicerScreen extends AbstractContainerScreen<JuicerMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(CaneCraft.MODID,"textures/container/juicer.png");

    private FluidTankRenderer renderer;

    public JuicerScreen(JuicerMenu menu, Inventory inventory, Component component) {
        super(menu, inventory, component);

        this.imageWidth = 176;
        this.imageHeight = 174;
    }

    @Override
    protected void init() {
        super.init();

        assignFluidRenderer();
        assignEnergyInfoArea();
        this.titleLabelY = 5;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 81;
    }

    private void assignEnergyInfoArea() {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
    }

    private void assignFluidRenderer() {
        renderer = new FluidTankRenderer(4000, true, 16, 57);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int pMouseX, int pMouseY) {

        GuiTextUtil.drawCenteredStringNoShadow(guiGraphics, font, title, imageWidth / 2, titleLabelY, 0x2A241E);
        guiGraphics.drawString(font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x2A241E, false);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        renderFluidAreaTooltips(guiGraphics, pMouseX, pMouseY, x, y);
    }

    private void renderFluidAreaTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY, int x, int y) {
        if (isMouseAboveArea(mouseX, mouseY, x, y, 98, 18)) {
            FluidStack fluidStack = menu.getFluidStack();

            if (!fluidStack.isEmpty()) {
                List<Component> tooltip = renderer.getTooltip(fluidStack,
                        Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
                guiGraphics.renderTooltip(font, tooltip, Optional.empty(), mouseX - x, mouseY - y);
            }

        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        renderProgressArrow(guiGraphics, x, y);
        renderer.render(guiGraphics.pose(), x + 98, y + 18, menu.getFluidStack());

        //METER
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 200);
        guiGraphics.blit(TEXTURE, x + 98, y + 18, 176, 0, 16, 57);
        guiGraphics.pose().popPose();

    }

    private void renderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(TEXTURE, x + 54, y + 40, 16, 174, menu.getScaledProgress(), 16);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private boolean isMouseAboveArea(int mouseX, int mouseY, int x, int y, int offsetX, int offsetY) {
        return MouseUtil.isMouseOver(mouseX, mouseY, x + offsetX, y + offsetY, renderer.getWidth(), renderer.getHeight());
    }

}
