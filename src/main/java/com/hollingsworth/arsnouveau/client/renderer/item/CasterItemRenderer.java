package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;

import java.util.Map;

abstract class CasterItemRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
    private static final DataTicket<Integer> TINT = DataTicket.create("ars_nouveau:caster_item_tint", Integer.class);

    private final float opacity;
    private final float brightness;

    CasterItemRenderer(GeoModel<T> model, String bone, float opacity, float brightness) {
        super(model);
        this.opacity = opacity;
        this.brightness = brightness;
        withRenderLayer(new BoneTintLayer<>(this, state -> Map.of(bone, state.getOrDefaultGeckolibData(TINT, -1))));
    }

    @Override
    public void addRenderData(T casterItem, RenderData data, GeoRenderState state, float partialTick) {
        super.addRenderData(casterItem, data, state, partialTick);
        var caster = SpellCasterRegistry.from(data.itemStack());
        var color = caster == null ? ParticleColor.defaultParticleColor() : caster.getColor();
        state.addGeckolibData(TINT, ARGB.colorFromFloat(opacity, channel(color.getRed()), channel(color.getGreen()), channel(color.getBlue())));
    }

    private float channel(float value) {
        return Math.min(1f, value * brightness / 255f);
    }

    @Override
    public RenderType getRenderType(GeoRenderState state, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
