package org.kdvcs.canecraft.client.network;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fluids.FluidStack;
import org.kdvcs.canecraft.blockentity.JuicerBlockEntity;
import org.kdvcs.canecraft.container.menu.JuicerMenu;
import org.kdvcs.canecraft.networking.packet.JuicerSyncS2CPacket;

public class ClientPacketHandlers {
    public static void handleJuicerSync(JuicerSyncS2CPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        FluidStack fluid = msg.getFluidStack();

        if (mc.level.getBlockEntity(msg.getPos()) instanceof JuicerBlockEntity blockEntity) {
            blockEntity.setFluid(fluid);

            if (mc.player != null && mc.player.containerMenu instanceof JuicerMenu menu
                    && menu.getBlockEntity().getBlockPos().equals(msg.getPos())) {
                menu.setFluid(fluid);
            }
        }
    }
}
