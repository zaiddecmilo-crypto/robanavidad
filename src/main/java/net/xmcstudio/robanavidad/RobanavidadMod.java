package net.xmcstudio.robanavidad;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.xmcstudio.robanavidad.network.ModNetwork;
import net.xmcstudio.robanavidad.registry.ModBlocks;
import net.xmcstudio.robanavidad.registry.ModEntities;
import net.xmcstudio.robanavidad.registry.ModItems;

/** Robanavidad.exe — mod de XMC Studio (Forge 1.20.1). Descarga oficial: xmcstudio.net */
@Mod(RobanavidadMod.MODID)
public class RobanavidadMod {
    public static final String MODID = "robanavidad_exe";

    public RobanavidadMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent e) {
        e.enqueueWork(ModNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
