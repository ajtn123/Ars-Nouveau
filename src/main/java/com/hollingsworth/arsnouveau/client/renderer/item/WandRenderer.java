package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.common.items.Wand;

public class WandRenderer extends CasterItemRenderer<Wand> {
    public WandRenderer() {
        super(new WandModel(), "gem", 0.75f, 1f);
    }
}
