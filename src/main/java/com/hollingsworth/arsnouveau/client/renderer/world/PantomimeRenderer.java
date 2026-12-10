package com.hollingsworth.arsnouveau.client.renderer.world;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.item.ICasterTool;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.common.spell.method.MethodPantomime;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

public class PantomimeRenderer {
    private static final ContextKey<Outline> OUTLINE = new ContextKey<>(ArsNouveau.prefix("pantomime_outline"));

    public static void extractOutline(ExtractLevelRenderStateEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var held = player.getMainHandItem();
        if (!(held.getItem() instanceof ICasterTool)) return;
        var caster = SpellCasterRegistry.from(held);
        if (caster == null) return;
        var spell = caster.getSpell();
        if (!(spell.getCastMethod() instanceof MethodPantomime pantomime)) return;

        var stats = new SpellStats.Builder().setAugments(spell.getAugments(0, player)).addItemsFromEntity(player)
                .build(pantomime, null, player.level(), player, SpellContext.fromEntity(spell, player, held));
        if (stats.isSensitive()) {
            BlockPos position = pantomime.findPosition(player, stats).getBlockPos();
            event.getRenderState().setRenderData(OUTLINE, new Outline(position, ARGB.opaque(spell.color().getColor())));
        }
    }

    public static void submitOutline(SubmitCustomGeometryEvent event) {
        var level = event.getLevelRenderState();
        var outline = level.getRenderData(OUTLINE);
        if (outline == null) return;

        var camera = level.cameraRenderState.pos;
        BlockPos pos = outline.pos();
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.lines(), (matrix, vertices) -> {
            PoseStack pose = new PoseStack();
            pose.last().set(matrix);
            ShapeRenderer.renderShape(pose, vertices, Shapes.block(), pos.getX() - camera.x,
                    pos.getY() - camera.y, pos.getZ() - camera.z, outline.color(), 2.5f);
        });
    }

    private record Outline(BlockPos pos, int color) {}
}
