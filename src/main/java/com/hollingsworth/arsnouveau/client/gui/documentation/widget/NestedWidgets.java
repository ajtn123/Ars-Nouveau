// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.gui.components.AbstractWidget;

import java.util.List;

public interface NestedWidgets {

    default void addBeforeParent(List<AbstractWidget> widgets){
        widgets.addAll(getExtras());
    }

    @Deprecated(forRemoval = true)
    default List<AbstractWidget> getExtras(){
        return List.of();
    }

    default void addAfterParent(List<AbstractWidget> widgets){

    }
}
