package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.client.renderer.ANGeoModel;
import com.hollingsworth.arsnouveau.common.items.ScryCaster;

public class ScryCasterRenderer extends CasterItemRenderer<ScryCaster> {
    public ScryCasterRenderer() {
        super(new ANGeoModel<>("enchanters_eye", "textures/item/enchanters_eye.png", "enchanters_eye"), "eye", 0.85f, 1.2f);
    }
}
