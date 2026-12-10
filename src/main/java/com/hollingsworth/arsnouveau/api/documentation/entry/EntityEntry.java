package com.hollingsworth.arsnouveau.api.documentation.entry;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.documentation.SinglePageCtor;
import com.hollingsworth.arsnouveau.api.documentation.SinglePageWidget;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.gui.documentation.BaseDocScreen;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.Mth;
import org.joml.Vector2f;
import org.joml.Vector3f;
import net.minecraft.world.entity.LivingEntity;

public class EntityEntry extends SinglePageWidget {
    EntityType<?> entityType;
    Component description;
    float scale;
    LivingEntity entity;
    int yOffset = 0;

    public EntityEntry(EntityType<? extends LivingEntity> entityType, Component description, float scale, BaseDocScreen parent, int x, int y, int width, int height, int yOffset) {
        super(parent, x, y, width, height);
        this.entityType = entityType;
        this.description = description;
        this.scale = scale;
        var level = parent.getMinecraft().level;
        this.entity = level == null ? null : entityType.create(level, EntitySpawnReason.COMMAND);
        this.yOffset = yOffset;
    }

    public static SinglePageCtor create(EntityType<? extends LivingEntity> entityType){
        return (parent, x, y, width, height) -> new EntityEntry(entityType, Component.empty(), 1.0f, parent, x, y, width, height, 0);
    }

    public static SinglePageCtor create(EntityType<? extends LivingEntity> entityType, Component description){
        return (parent, x, y, width, height) -> new EntityEntry(entityType, description, 1.0f, parent, x, y, width, height, 0);
    }

    public static SinglePageCtor create(EntityType<? extends LivingEntity> entityType, Component description, float scale){
        return (parent, x, y, width, height) -> new EntityEntry(entityType, description, scale, parent, x, y, width, height, 0);
    }

    public static SinglePageCtor create(EntityType<? extends LivingEntity> entityType, Component description, float scale, int yOffset){
        return (parent, x, y, width, height) -> new EntityEntry(entityType, description, scale, parent, x, y, width, height, yOffset);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTick);
        DocClientUtils.blit(guiGraphics, DocAssets.IMAGE_FRAME, x + 4, y + 10);
        DocClientUtils.drawHeaderNoUnderline(entityType.getDescription(), guiGraphics, x, y, width, mouseX, mouseY, partialTick);
        if(this.description != null){
            DocClientUtils.drawParagraph(description, guiGraphics, x, y + 100, width, mouseX, mouseY, partialTick);
        }
        if (entity == null) return;
        float entityWidth = entity.getBbWidth();
        float entityHeight = entity.getBbHeight();

        float entitySize = Math.max(1F, Math.max(entityWidth, entityHeight));

        float renderScale = 100F / entitySize * 0.6F * scale;
        float offset = Math.max(entityHeight, entitySize) * 0.5F + yOffset;
        renderEntity(guiGraphics, entity, x + (float) width /2, y + offset + 80, (float) ClientInfo.ticksInGame + partialTick, renderScale, 0);
    }

    @Override
    public void renderBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
    }

    public static void renderEntity(GuiGraphicsExtractor graphics, Entity entity, float x, float y, float rotation, float renderScale, float offset) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        var state = dispatcher.extractEntity(entity, 1f);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;

        var pose = graphics.pose();
        float height = state.boundingBoxHeight;
        var center = pose.transformPosition(x, y - renderScale * (height / 2f - offset), new Vector2f());
        float scale = renderScale * (float) Math.hypot(pose.m00(), pose.m01());
        int halfWidth = Mth.ceil(scale * Math.max(height, state.boundingBoxWidth) * 0.6f) + 3;
        int halfHeight = Mth.ceil(scale * height / 2f) + 3;
        int centerX = Math.round(center.x);
        int centerY = Math.round(center.y);
        var orientation = Axis.ZP.rotationDegrees(180).mul(Axis.YP.rotationDegrees(rotation));
        graphics.entity(state, scale, new Vector3f(0, height / 2f, 0), orientation, null,
                centerX - halfWidth, centerY - halfHeight, centerX + halfWidth, centerY + halfHeight);
    }
}
