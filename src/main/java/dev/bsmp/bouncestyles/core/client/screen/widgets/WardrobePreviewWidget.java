//~ avatar
package dev.bsmp.bouncestyles.core.client.screen.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//? if >= 1.21.5 {
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Vector2i;
import net.minecraft.client.input.MouseButtonEvent;
//? }

public class WardrobePreviewWidget extends AbstractWidget implements WardrobeWidget {
    //~ if >= 1.21.5 'Player' -> 'Avatar'
    private Avatar previewEntity;
    float previewRotation;

    //~ if >= 1.21.5 'Player' -> 'Avatar'
    public WardrobePreviewWidget(int x, int y, int width, int height, Avatar target) {
        super(x, y, width, height, Component.literal("Avatar Preview"));
        this.previewEntity = target;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        float scale = getHeight() / 3f;

        //? if >= 1.21.5 {
        guiGraphics.pose().pushMatrix();
        //? } else {
        /*guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 1050);
        *///? }

        guiGraphics.enableScissor(this.getX() + 3, this.getY() + 3, this.getX() + getWidth() - 2, this.getY() + getHeight() - 3);

        float yBodyRot = previewEntity.yBodyRot;
        float yRot = previewEntity.getYRot();
        float xRot = previewEntity.getXRot();
        float yHeadRot0 = previewEntity.yHeadRotO;
        float yHeadRot = previewEntity.yHeadRot;
//
        previewEntity.yBodyRot = 180.0F;
        previewEntity.setYRot(180.0F);
        previewEntity.setXRot(0f);
        previewEntity.yHeadRot = previewEntity.getYRot();
        previewEntity.yHeadRotO = previewEntity.getYRot();

        //? if >= 1.21.5 {
        var pos1 = new Vector2i(this.getX() + 3, this.getY() + 3);
        var pos2 = new Vector2i(this.getX() + this.getWidth() - 3, this.getY() + this.getHeight() - 3);

        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(this.previewRotation));
        EntityRenderState entityRenderState = extractRenderState(previewEntity);

        guiGraphics.submitEntityRenderState(
                entityRenderState, scale,
                new Vector3f(0.0F, entityRenderState.boundingBoxHeight / 2.0F, 0.0F),
                rotation, null,
                pos1.x(), pos1.y(), pos2.x(), pos2.y()
        );
        //? } elif >= 1.21.1 {
        /*Vector3f translate = new Vector3f(0.0F,  (previewEntity.getBbHeight() / 2.0F) + 0.1f, 0.0F);
        InventoryScreen.renderEntityInInventory(guiGraphics, getX() + (getWidth() / 2), getY() + (getHeight() / 2), scale / previewEntity.getScale(), translate, new Quaternionf().rotateZ((float) Math.PI).rotateY(previewRotation), new Quaternionf(), previewEntity);
        *///? } else {
        /*guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, (this.height / 3f), 0);
        InventoryScreen.renderEntityInInventory(guiGraphics, getX() + (getWidth() / 2), getY() + (getHeight() / 2), (int) (scale / previewAvatar.getScale()), new Quaternionf().rotateZ((float) Math.PI).rotateY(previewRotation), new Quaternionf(), previewAvatar);
        guiGraphics.pose().popPose();
        *///? }

        previewEntity.yBodyRot = yBodyRot;
        previewEntity.setYRot(yRot);
        previewEntity.setXRot(xRot);
        previewEntity.yHeadRotO = yHeadRot0;
        previewEntity.yHeadRot = yHeadRot;

        guiGraphics.disableScissor();

        //? if >= 1.21.5 {
        guiGraphics.pose().pushMatrix();
        //? } else
        //guiGraphics.pose().popPose();
    }

    //? if >= 1.21.5 {
    private static EntityRenderState extractRenderState(LivingEntity entity) {
        EntityRenderState entityRenderState = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1.0F);
        entityRenderState.lightCoords = 15728880;
        entityRenderState.shadowPieces.clear();
        entityRenderState.outlineColor = 0;
        return entityRenderState;
    }
    //? }

    //? if >= 1.21.5 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return this.isValidClickButton(event.buttonInfo()) && this.isMouseOver(event.x(), event.y());
    }
    //? } else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return this.isValidClickButton(button) && this.clicked(mouseX, mouseY);
    }
    *///? }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {}

    //? if >= 1.21.5 {
    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        this.previewRotation += (float) dragX * 0.9f;
    }
    //? } else {
    /*@Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        this.previewRotation += (float) (dragX / (getWidth() / 3f));
    }
    *///? }
}
