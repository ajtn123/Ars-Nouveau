package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.client.renderer.ANGeoModel;
import com.hollingsworth.arsnouveau.common.items.EnchantersSword;

public class SwordRenderer extends CasterItemRenderer<EnchantersSword> {
    public SwordRenderer() {
        super(new ANGeoModel<>("sword", "textures/item/enchanters_sword.png", "sword"), "blade", 0.75f, 1f);
    }
}
