package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import com.hollingsworth.arsnouveau.common.armor.AnimatedMagicArmor;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

public class ArmorRenderer<R extends HumanoidRenderState & GeoRenderState> extends GeoArmorRenderer<AnimatedMagicArmor, R> {
    private static final DataTicket<Identifier> DYED_TEXTURE = DataTicket.create("ars_nouveau:dyed_armor_texture", Identifier.class);

    public ArmorRenderer(GeoModel<AnimatedMagicArmor> model) {
        super(model);
    }

    @Override
    public void addRenderData(AnimatedMagicArmor armor, RenderData data, R state, float partialTick) {
        super.addRenderData(armor, data, state, partialTick);
        if (getGeoModel() instanceof GenericModel<AnimatedMagicArmor> model) {
            state.addGeckolibData(DYED_TEXTURE, ArsNouveau.prefix(
                    "textures/" + model.textPathRoot + "/" + model.name + "_" + armor.getColor(data.itemStack()) + ".png"
            ));
        }
    }

    @Override
    public Identifier getTextureLocation(R state) {
        return state.getOrDefaultGeckolibData(DYED_TEXTURE, (java.util.function.Supplier<Identifier>) () -> super.getTextureLocation(state));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        bones.ifPresent("armorRightArmSlim", bone -> bone.skipRender(true));
        bones.ifPresent("armorLeftArmSlim", bone -> bone.skipRender(true));
    }
}
