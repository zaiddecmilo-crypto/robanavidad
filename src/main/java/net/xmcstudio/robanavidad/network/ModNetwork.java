package net.xmcstudio.robanavidad.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.xmcstudio.robanavidad.RobanavidadMod;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            RobanavidadMod.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int i = 0;
        CHANNEL.registerMessage(i++, MissionPacket.class, MissionPacket::encode, MissionPacket::decode, MissionPacket::handle);
        CHANNEL.registerMessage(i++, SubtitlePacket.class, SubtitlePacket::encode, SubtitlePacket::decode, SubtitlePacket::handle);
        CHANNEL.registerMessage(i++, CreditsPacket.class, CreditsPacket::encode, CreditsPacket::decode, CreditsPacket::handle);
    }

    public static void sendToAll(Object msg) { CHANNEL.send(PacketDistributor.ALL.noArg(), msg); }
    public static void sendTo(ServerPlayer p, Object msg) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), msg); }
    private ModNetwork() {}
}
