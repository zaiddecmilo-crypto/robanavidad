package net.xmcstudio.robanavidad.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.xmcstudio.robanavidad.client.ClientState;

/** Línea de diálogo. duration <= 0 limpia el subtítulo actual. */
public class SubtitlePacket {
    public final String speaker, text;
    public final int color, duration;
    public final boolean portrait;

    public SubtitlePacket(String speaker, int color, String text, int duration, boolean portrait) {
        this.speaker = speaker; this.color = color; this.text = text; this.duration = duration; this.portrait = portrait;
    }

    public static void encode(SubtitlePacket m, FriendlyByteBuf b) {
        b.writeUtf(m.speaker); b.writeInt(m.color); b.writeUtf(m.text, 1024); b.writeVarInt(m.duration); b.writeBoolean(m.portrait);
    }

    public static SubtitlePacket decode(FriendlyByteBuf b) {
        return new SubtitlePacket(b.readUtf(), b.readInt(), b.readUtf(1024), b.readVarInt(), b.readBoolean());
    }

    public static void handle(SubtitlePacket m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.applySubtitle(m)));
        ctx.get().setPacketHandled(true);
    }
}
