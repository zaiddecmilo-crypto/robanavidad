package net.xmcstudio.robanavidad.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.xmcstudio.robanavidad.client.ClientState;

/** Muestra el cartel de créditos (el servidor solo lo envía una vez por mundo). */
public class CreditsPacket {
    public static void encode(CreditsPacket m, FriendlyByteBuf b) {}
    public static CreditsPacket decode(FriendlyByteBuf b) { return new CreditsPacket(); }

    public static void handle(CreditsPacket m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.applyCredits()));
        ctx.get().setPacketHandled(true);
    }
}
