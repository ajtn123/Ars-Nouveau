package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.config.PowerUnit;
import appeng.api.parts.IPartItem;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import com.hollingsworth.arsnouveau.api.source.ISourceCap;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

final class SourceTunnelPart extends CapabilityP2PTunnelPart<SourceTunnelPart, ISourceCap> {
    private long buffer;

    SourceTunnelPart(IPartItem<?> item) {
        super(item, CapabilityRegistry.SOURCE_CAPABILITY);
        inputHandler = new TunnelInput();
        outputHandler = new TunnelOutput();
        emptyHandler = new SourceStorage(0);
    }

    private long limit() { return ArsAE2.OUTPUT_P2P_BUFFER.get(); }

    @Override
    public void writeToNBT(ValueOutput data) {
        super.writeToNBT(data);
        data.putLong("source", buffer);
    }

    @Override
    public void readFromNBT(ValueInput data) {
        super.readFromNBT(data);
        buffer = Math.max(0, data.getLongOr("source", 0));
    }

    private long deliver(long amount, boolean simulate) {
        try (var guard = getAdjacentCapability()) {
            ISourceCap target = guard.get();
            if (target != emptyHandler && target != null) {
                return target.receiveSource(amount, simulate);
            }
        }
        long moved = Math.min(Math.max(0, limit() - buffer), amount);
        if (!simulate && moved > 0) {
            buffer += moved;
            getHost().markForSave();
        }
        return moved;
    }

    private abstract class TunnelStorage extends AE2SourceStorage {
        @Override public long getMaxReceiveLong() { return Long.MAX_VALUE; }
        @Override public long getMaxExtractLong() { return Long.MAX_VALUE; }
        @Override public long getSourceCapacityLong() { return limit(); }

        @Override
        public void setSource(long amount) {
            long delta = Math.max(0, amount) - getSourceLong();
            if (delta > 0) refundSource(delta);
            else if (delta < 0) extractSource(-delta, false);
        }
    }

    private final class TunnelInput extends TunnelStorage {
        @Override public long getSourceLong() { return 0; }
        @Override public boolean allowsNearbyExtraction() { return false; }
        @Override public long getMaxExtractLong() { return 0; }
        @Override public long extractSource(long amount, boolean simulate) { return 0; }

        @Override
        public long receiveSource(long amount, boolean simulate) {
            if (amount <= 0) return 0;
            var targets = getOutputStream().filter(part -> part.deliver(1, true) != 0).toList();
            if (targets.isEmpty()) return 0;
            long total = 0;
            long share = amount / targets.size();
            long remainder = amount % targets.size();
            for (int i = 0; i < targets.size(); i++) {
                long offered = share + (i < remainder ? 1 : 0);
                if (offered > 0) total += targets.get(i).deliver(offered, simulate);
            }
            if (!simulate && total > 0) deductEnergyCost(total / 100.0, PowerUnit.AE);
            return total;
        }
    }

    private final class TunnelOutput extends TunnelStorage {
        @Override public boolean allowsNearbyInsertion() { return false; }
        @Override public long getMaxReceiveLong() { return 0; }
        @Override public long receiveSource(long amount, boolean simulate) { return 0; }

        @Override
        public long getSourceLong() {
            try (var guard = getInputCapability()) {
                var input = guard.get();
                return input == null ? buffer : buffer + Math.min(Long.MAX_VALUE - buffer, input.getSourceLong());
            }
        }

        @Override
        public long getSourceCapacityLong() {
            try (var guard = getInputCapability()) {
                var input = guard.get();
                return input == null ? limit() : limit() + Math.min(Long.MAX_VALUE - limit(), input.getSourceCapacityLong());
            }
        }

        @Override
        public long extractSource(long amount, boolean simulate) {
            if (amount <= 0) return 0;
            long local = Math.min(buffer, amount);
            if (!simulate && local != 0) {
                buffer -= local;
                getHost().markForSave();
            }
            if (local == amount) return local;
            try (var guard = getInputCapability()) {
                var input = guard.get();
                long remote = input == null ? 0 : input.extractSource(amount - local, simulate);
                if (!simulate && remote > 0) deductTransportCost(remote, SourceKey.TYPE);
                return local + remote;
            }
        }

        @Override
        public long refundSource(long amount) {
            long local = Math.min(Math.max(0, limit() - buffer), amount);
            if (local > 0) {
                buffer += local;
                getHost().markForSave();
            }
            if (local == amount) return local;
            try (var guard = getInputCapability()) {
                var input = guard.get();
                return input == null ? local : local + input.refundSource(amount - local);
            }
        }
    }
}
