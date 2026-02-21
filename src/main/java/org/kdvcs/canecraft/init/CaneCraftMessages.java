package org.kdvcs.canecraft.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.kdvcs.canecraft.CaneCraft;
import org.kdvcs.canecraft.networking.packet.JuicerSyncS2CPacket;

public class CaneCraftMessages {
    private static SimpleChannel INSTANCE;

    public static SimpleChannel getChannel() {
        return INSTANCE;
    }

    private static int packetId = 0;
    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(CaneCraft.MODID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        //region Messages Registration
        net.messageBuilder(JuicerSyncS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(JuicerSyncS2CPacket::new)
                .encoder(JuicerSyncS2CPacket::toBytes)
                .consumerMainThread(JuicerSyncS2CPacket::handle)
                .add();
        //endregion
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToClients(MSG message) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), message);
    }
}