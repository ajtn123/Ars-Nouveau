package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.constant.dataticket.DataTicket;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.client.CosmeticRenderUtil;
import com.hollingsworth.arsnouveau.client.registry.ShaderRegistry;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class StarbuncleRenderer extends ArsEntityRenderer<Starbuncle> {
    public static final DataTicket<String> STARBUNCLE_NAME = DataTicket.create("ars_nouveau:starbuncle_name", String.class);
    public static final Map<String, Function<Identifier, RenderType>> specialShaders = new HashMap<>();

    static {
        specialShaders.put("Splonk", texture -> ShaderRegistry.blamed(texture, true));
        specialShaders.put("Bailey", texture -> ShaderRegistry.rainbowEntity(texture, ArsNouveau.prefix("textures/entity/starbuncle_mask.png"), true));
        specialShaders.put("Gootastic", RenderTypes::entityTranslucent);
    }

    public StarbuncleRenderer(EntityRendererProvider.Context context) {
        super(context, new StarbuncleModel());
        withRenderLayer(new EntityItemLayer<>(context, this, StarbuncleRenderer::attachments));
    }

    private static List<EntityItemLayer.Attachment> attachments(Starbuncle animal) {
        var stack = animal.dynamicBehavior == null ? animal.getHeldStack() : animal.dynamicBehavior.getStackForRender();
        var attachments = new ArrayList<>(CosmeticRenderUtil.attachments(animal));
        attachments.add(EntityItemLayer.Attachment.heldItem(stack, 0.75));
        return attachments;
    }

    @Override
    public void addRenderData(Starbuncle animal, Void related, State state, float partialTick) {
        super.addRenderData(animal, related, state, partialTick);
        state.addGeckolibData(STARBUNCLE_NAME, animal.getName().getString());
    }

    @Override
    public RenderType getRenderType(State state, Identifier texture) {
        return specialShaders.getOrDefault(state.getGeckolibData(STARBUNCLE_NAME), RenderTypes::entityCutout).apply(texture);
    }
}
