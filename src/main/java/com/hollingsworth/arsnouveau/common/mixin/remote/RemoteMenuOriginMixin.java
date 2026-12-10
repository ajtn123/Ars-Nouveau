package com.hollingsworth.arsnouveau.common.mixin.remote;

import com.hollingsworth.arsnouveau.common.util.RemoteMenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AbstractContainerMenu.class)
public abstract class RemoteMenuOriginMixin implements RemoteMenuAccess.Holder {
    @Unique private @Nullable RemoteMenuAccess.Target ars_nouveau$remoteTarget;

    @Override
    public @Nullable RemoteMenuAccess.Target ars_nouveau$getRemoteTarget() {
        return ars_nouveau$remoteTarget;
    }

    @Override
    public void ars_nouveau$setRemoteTarget(@Nullable RemoteMenuAccess.Target target) {
        ars_nouveau$remoteTarget = target;
    }
}
