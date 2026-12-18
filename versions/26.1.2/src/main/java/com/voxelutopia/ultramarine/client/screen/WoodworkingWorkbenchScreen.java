package com.voxelutopia.ultramarine.client.screen;

import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class WoodworkingWorkbenchScreen extends AbstractContainerScreen<WoodworkingWorkbenchMenu> {
    private static final Identifier BG_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final Identifier RECIPE_SELECTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final Identifier RECIPE_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
    private static final Identifier RECIPE_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
    private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
    private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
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
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int i = this.leftPos;
        int j = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        int gridX = i + RECIPES_X;
        int gridY = j + RECIPES_Y;
        int thumbOffset = Math.round(SCROLLER_TRAVEL * this.scrollOffs);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.isScrollBarActive() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE,
                i + SCROLLER_X, gridY + thumbOffset, SCROLLER_WIDTH, SCROLLER_HEIGHT);
        int end = Math.min(this.startIndex + VISIBLE_RECIPES, this.menu.getNumRecipes());
        this.renderButtons(graphics, this.recipeAt(mouseX, mouseY), gridX, gridY, end);
        this.renderRecipes(graphics, gridX, gridY, end);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        int index = this.recipeAt(mouseX, mouseY);
        if (index >= 0) {
            graphics.setTooltipForNextFrame(this.font, this.menu.getRecipeResult(index), mouseX, mouseY);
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

    private void renderButtons(GuiGraphicsExtractor graphics, int hovered, int gridX, int gridY, int end) {
        for (int index = this.startIndex; index < end; index++) {
            int cell = index - this.startIndex;
            int x = gridX + cell % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int y = gridY + cell / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT;
            Identifier sprite;
            if (index == this.menu.getSelectedRecipeIndex()) {
                sprite = RECIPE_SELECTED_SPRITE;
            } else if (index == hovered) {
                sprite = RECIPE_HIGHLIGHTED_SPRITE;
            } else {
                sprite = RECIPE_SPRITE;
            }
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, RECIPES_IMAGE_SIZE_WIDTH, RECIPES_IMAGE_SIZE_HEIGHT);
        }
    }

    private void renderRecipes(GuiGraphicsExtractor graphics, int gridX, int gridY, int end) {
        for (int index = this.startIndex; index < end; index++) {
            int cell = index - this.startIndex;
            int x = gridX + cell % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int y = gridY + cell / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT + 1;
            graphics.item(this.menu.getRecipeResult(index), x, y);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isHovered) {
        double pMouseX = event.x();
        double pMouseY = event.y();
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
        return super.mouseClicked(event, isHovered);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double pDragX, double pDragY) {
        double pMouseY = event.y();
        if (this.scrolling && this.isScrollBarActive()) {
            double y = pMouseY - (this.topPos + RECIPES_Y);
            this.scrollOffs = (float) ((y - SCROLLER_HEIGHT / 2.0) / SCROLLER_TRAVEL);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = (int)(this.scrollOffs * this.getOffscreenRows() + 0.5) * RECIPES_COLUMNS;
            return true;
        } else {
            return super.mouseDragged(event, pDragX, pDragY);
        }
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        if (super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY)) {
            return true;
        }
        if (this.isScrollBarActive()) {
            int i = this.getOffscreenRows();
            float f = (float)pScrollY / i;
            this.scrollOffs = Mth.clamp(this.scrollOffs - f, 0.0F, 1.0F);
            this.startIndex = (int)(this.scrollOffs * i + 0.5) * RECIPES_COLUMNS;
        }

        return true;
    }

    private boolean isScrollBarActive() {
        return this.displayRecipes && this.menu.getNumRecipes() > VISIBLE_RECIPES;
    }

    protected int getOffscreenRows() {
        return (this.menu.getNumRecipes() + RECIPES_COLUMNS - 1) / RECIPES_COLUMNS - RECIPES_ROWS;
    }

    private void containerChanged() {
        this.displayRecipes = this.menu.hasInputItem();
        if (!this.displayRecipes) {
            this.scrollOffs = 0.0F;
            this.startIndex = 0;
        }
    }
}
