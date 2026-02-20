package org.kdvcs.canecraft.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.kdvcs.canecraft.client.network.ClientPacketHandlers;

import java.util.function.Supplier;

public class JuicerSyncS2CPacket {
    private final FluidStack fluidStack;
    private final BlockPos pos;

    public JuicerSyncS2CPacket(FluidStack fluidStack, BlockPos pos) {
        this.fluidStack = fluidStack;
        this.pos = pos;
    }

    public JuicerSyncS2CPacket(FriendlyByteBuf buf) {
        this.fluidStack = buf.readFluidStack();
        this.pos = buf.readBlockPos();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeFluidStack(fluidStack);
        buf.writeBlockPos(pos);
    }

    public static void handle(JuicerSyncS2CPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                ClientPacketHandlers.handleJuicerSync(msg);
            });
        });
        ctx.setPacketHandled(true);
    }

    public FluidStack getFluidStack() {
        return fluidStack;
    }

    public BlockPos getPos() {
        return pos;
    }
}
