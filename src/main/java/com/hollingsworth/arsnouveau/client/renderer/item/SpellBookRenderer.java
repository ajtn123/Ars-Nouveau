package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.SpellBook;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public class SpellBookRenderer extends GeoItemRenderer<SpellBook> {
    private static final DataTicket<Integer> TIER = DataTicket.create("ars_nouveau:spell_book_tier", Integer.class);
    private static final DataTicket<Identifier> TEXTURE = DataTicket.create("ars_nouveau:spell_book_texture", Identifier.class);

    public SpellBookRenderer() {
        super(new SpellBookModel(SpellBookModel.OPEN));
    }

    @Override
    public void addRenderData(SpellBook book, RenderData data, GeoRenderState state, float partialTick) {
        super.addRenderData(book, data, state, partialTick);
        state.addGeckolibData(TIER, book.getTier().value);
        DyeColor dye = data.itemStack().getOrDefault(DataComponents.BASE_COLOR, DyeColor.PURPLE);
        state.addGeckolibData(TEXTURE, ArsNouveau.prefix("textures/item/spellbook_" + dye.getName() + ".png"));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        int tier = pass.getOrDefaultGeckolibData(TIER, 1);
        bones.ifPresent("tier1", bone -> bone.skipRender(tier != 1));
        bones.ifPresent("tier2", bone -> bone.skipRender(tier != 2));
        bones.ifPresent("tier3", bone -> bone.skipRender(tier < 3));
    }

    @Override
    public Identifier getTextureLocation(GeoRenderState state) {
        return state.getOrDefaultGeckolibData(TEXTURE, (java.util.function.Supplier<Identifier>) () -> super.getTextureLocation(state));
    }

    @Override
    public RenderType getRenderType(GeoRenderState state, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
