package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.parts.AEBasePart;

final class SourceAcceptorPart extends AEBasePart {
    private final SourceEnergyStorage storage;

    SourceAcceptorPart(IPartItem<?> item) {
        super(item);
        getMainNode().setIdlePowerUsage(0);
        storage = new SourceEnergyStorage(getMainNode());
    }

    SourceEnergyStorage getSourceStorage() { return storage; }

    @Override
    public void getBoxes(IPartCollisionHelper boxes) {
        boxes.addBox(4, 4, 12, 12, 12, 16);
        boxes.addBox(6, 6, 10, 10, 10, 12);
    }
}
