package net.xmcstudio.robanavidad.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.xmcstudio.robanavidad.RobanavidadMod;
import net.xmcstudio.robanavidad.registry.ModEntities;

public final class ClientSetup {
    @Mod.EventBusSubscriber(modid = RobanavidadMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ModEntities.ROBANAVIDAD.get(), RobanavidadRenderer::new);
        }

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("robanavidad_mission", (gui, g, pt, w, h) -> HudOverlays.renderMission(g, pt, w, h));
            e.registerAboveAll("robanavidad_subtitle", (gui, g, pt, w, h) -> HudOverlays.renderSubtitle(g, pt, w, h));
            e.registerAboveAll("robanavidad_credits", (gui, g, pt, w, h) -> HudOverlays.renderCredits(g, pt, w, h));
        }
    }

    @Mod.EventBusSubscriber(modid = RobanavidadMod.MODID, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase == TickEvent.Phase.END && !Minecraft.getInstance().isPaused()) ClientState.tick();
        }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ClientState.reset(); }
    }
}
