package com.hollingsworth.arsnouveau.client.renderer.entity.familiar;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.hollingsworth.arsnouveau.api.client.CosmeticRenderUtil;
import com.hollingsworth.arsnouveau.client.renderer.entity.ArsEntityRenderer;
import com.hollingsworth.arsnouveau.client.renderer.entity.EntityItemLayer;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GenericFamiliarRenderer<T extends FamiliarEntity> extends ArsEntityRenderer<T> {
    private static final DataTicket<Identifier> TEXTURE = DataTicket.create("ars_nouveau:familiar_texture", Identifier.class);

    public GenericFamiliarRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
        withRenderLayer(new EntityItemLayer<>(context, this, CosmeticRenderUtil::attachments));
    }

    @Override
    public void addRenderData(T entity, Void related, State state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        Identifier texture = entity.getTexture();
        if (texture != null) {
            state.addGeckolibData(TEXTURE, texture);
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.getOrDefaultGeckolibData(TEXTURE, (java.util.function.Supplier<Identifier>) () -> super.getTextureLocation(state));
    }
}
