package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;

public class ArchwoodChestRenderer<T extends BlockEntity & LidBlockEntity> extends ChestRenderer<T> {
    public ArchwoodChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SpriteId getCustomSprite(T chest, ChestRenderState state) {
        String name = switch (state.type) {
            case LEFT -> "left";
            case RIGHT -> "right";
            case SINGLE -> "archwood";
        };
        return new SpriteId(Sheets.CHEST_SHEET, ArsNouveau.prefix("model/chest/archwood/" + name));
    }
}
