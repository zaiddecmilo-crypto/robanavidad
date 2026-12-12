package net.xmcstudio.robanavidad.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.xmcstudio.robanavidad.client.ClientState;

/** Estado de la tarjeta de misión (objetivo, progreso n/m y destino de la flecha). */
public class MissionPacket {
    public final boolean visible;
    public final String objective;
    public final int cur, max;
    public final boolean hasTarget;
    public final double tx, ty, tz;

    public MissionPacket(boolean visible, String objective, int cur, int max, boolean hasTarget, double tx, double ty, double tz) {
        this.visible = visible; this.objective = objective; this.cur = cur; this.max = max;
        this.hasTarget = hasTarget; this.tx = tx; this.ty = ty; this.tz = tz;
    }

    public static void encode(MissionPacket m, FriendlyByteBuf b) {
        b.writeBoolean(m.visible); b.writeUtf(m.objective); b.writeVarInt(m.cur); b.writeVarInt(m.max);
        b.writeBoolean(m.hasTarget); b.writeDouble(m.tx); b.writeDouble(m.ty); b.writeDouble(m.tz);
    }

    public static MissionPacket decode(FriendlyByteBuf b) {
        return new MissionPacket(b.readBoolean(), b.readUtf(), b.readVarInt(), b.readVarInt(),
                b.readBoolean(), b.readDouble(), b.readDouble(), b.readDouble());
    }

    public static void handle(MissionPacket m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.applyMission(m)));
        ctx.get().setPacketHandled(true);
    }
}
