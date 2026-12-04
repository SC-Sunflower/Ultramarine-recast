package com.voxelutopia.ultramarine.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class WoodworkingWorkbenchScreen extends AbstractContainerScreen<WoodworkingWorkbenchMenu> {
    private static final ResourceLocation BG_LOCATION = new ResourceLocation("textures/gui/container/stonecutter.png");
    private static final int SCROLLER_X = 119;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int RECIPES_COLUMNS = 4;
    private static final int RECIPES_ROWS = 3;
    private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
    private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
    private static final int VISIBLE_RECIPES = RECIPES_ROWS * RECIPES_COLUMNS;
    private static final int SCROLLER_FULL_HEIGHT = RECIPES_ROWS * RECIPES_IMAGE_SIZE_HEIGHT;
    private static final int SCROLLER_TRAVEL = SCROLLER_FULL_HEIGHT - SCROLLER_HEIGHT;
    private static final int RECIPES_X = 52;
    private static final int RECIPES_Y = 15;
    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;
    private boolean displayRecipes;

    public WoodworkingWorkbenchScreen(WoodworkingWorkbenchMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        pMenu.registerUpdateListener(this::containerChanged);
        this.titleLabelY--;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(guiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(guiGraphics, pMouseX, pMouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pX, int pY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BG_LOCATION);
        int i = this.leftPos;
        int j = this.topPos;
        guiGraphics.blit(BG_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
        int gridX = i + RECIPES_X;
        int gridY = j + RECIPES_Y;
        int thumbOffset = Math.round(SCROLLER_TRAVEL * this.scrollOffs);
        guiGraphics.blit(BG_LOCATION, i + SCROLLER_X, gridY + thumbOffset,
                176 + (this.isScrollBarActive() ? 0 : SCROLLER_WIDTH), 0, SCROLLER_WIDTH, SCROLLER_HEIGHT);
        int end = Math.min(this.startIndex + VISIBLE_RECIPES, this.menu.getNumRecipes());
        this.renderButtons(guiGraphics, this.recipeAt(pX, pY), gridX, gridY, end);
        this.renderRecipes(guiGraphics, gridX, gridY, end);
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int pX, int pY) {
        super.renderTooltip(guiGraphics, pX, pY);
        int index = this.recipeAt(pX, pY);
        if (index >= 0) {
            guiGraphics.renderTooltip(this.font, this.menu.getRecipes().get(index).getResultItem(this.minecraft.level.registryAccess()), pX, pY);
        }
    }

    private int recipeAt(double mouseX, double mouseY) {
        double x = mouseX - (this.leftPos + RECIPES_X);
        double y = mouseY - (this.topPos + RECIPES_Y);
        if (!this.displayRecipes || x < 0 || x >= RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH
                || y < 0 || y >= RECIPES_ROWS * RECIPES_IMAGE_SIZE_HEIGHT) {
            return -1;
        }
        int column = (int) x / RECIPES_IMAGE_SIZE_WIDTH;
        int row = (int) y / RECIPES_IMAGE_SIZE_HEIGHT;
        int index = this.startIndex + row * RECIPES_COLUMNS + column;
        return index < this.menu.getNumRecipes() ? index : -1;
    }

    private void renderButtons(GuiGraphics guiGraphics, int hovered, int gridX, int gridY, int end) {
        for (int index = this.startIndex; index < end; index++) {
            int cell = index - this.startIndex;
            int x = gridX + cell % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int y = gridY + cell / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT;
            int textureY = this.imageHeight;
            if (index == this.menu.getSelectedRecipeIndex()) {
                textureY += RECIPES_IMAGE_SIZE_HEIGHT;
            } else if (index == hovered) {
                textureY += 2 * RECIPES_IMAGE_SIZE_HEIGHT;
            }
            guiGraphics.blit(BG_LOCATION, x, y, 0, textureY, RECIPES_IMAGE_SIZE_WIDTH, RECIPES_IMAGE_SIZE_HEIGHT);
        }
    }

    private void renderRecipes(GuiGraphics guiGraphics, int gridX, int gridY, int end) {
        List<WoodworkingRecipe> list = ((WoodworkingWorkbenchMenu)this.menu).getRecipes();
        for (int index = this.startIndex; index < end; index++) {
            int cell = index - this.startIndex;
            int x = gridX + cell % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int y = gridY + cell / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT + 1;
            guiGraphics.renderItem(list.get(index).getResultItem(this.minecraft.level.registryAccess()), x, y);
        }
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        this.scrolling = false;
        int index = this.recipeAt(pMouseX, pMouseY);
        if (index >= 0 && this.menu.clickMenuButton(this.minecraft.player, index)) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
            return true;
        }

        int trackX = this.leftPos + SCROLLER_X;
        int trackY = this.topPos + RECIPES_Y;
        if (this.isScrollBarActive() && pMouseX >= trackX && pMouseX < trackX + SCROLLER_WIDTH
                && pMouseY >= trackY && pMouseY < trackY + SCROLLER_FULL_HEIGHT) {
            this.scrolling = true;
            return true;
        }
        return super.mouseClicked(pMouseX, pMouseY, pButton);
    }

    @Override
    public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
        if (this.scrolling && this.isScrollBarActive()) {
            double y = pMouseY - (this.topPos + RECIPES_Y);
            this.scrollOffs = (float) ((y - SCROLLER_HEIGHT / 2.0) / SCROLLER_TRAVEL);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = (int)(this.scrollOffs * this.getOffscreenRows() + 0.5) * RECIPES_COLUMNS;
            return true;
        } else {
            return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
        }
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
        if (this.isScrollBarActive()) {
            int i = this.getOffscreenRows();
            float f = (float)pDelta / i;
            this.scrollOffs = Mth.clamp(this.scrollOffs - f, 0.0F, 1.0F);
            this.startIndex = (int)(this.scrollOffs * i + 0.5) * RECIPES_COLUMNS;
        }

        return true;
    }

    private boolean isScrollBarActive() {
        return this.displayRecipes && ((WoodworkingWorkbenchMenu)this.menu).getNumRecipes() > VISIBLE_RECIPES;
    }

    protected int getOffscreenRows() {
        return (((WoodworkingWorkbenchMenu)this.menu).getNumRecipes() + RECIPES_COLUMNS - 1) / RECIPES_COLUMNS - RECIPES_ROWS;
    }

    private void containerChanged() {
        this.displayRecipes = ((WoodworkingWorkbenchMenu)this.menu).hasInputItem();
        if (!this.displayRecipes) {
            this.scrollOffs = 0.0F;
            this.startIndex = 0;
        }
    }
}
