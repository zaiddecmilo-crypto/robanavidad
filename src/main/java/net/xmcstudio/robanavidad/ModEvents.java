package net.xmcstudio.robanavidad;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;
import net.xmcstudio.robanavidad.registry.ModEntities;
import net.xmcstudio.robanavidad.registry.ModItems;

@Mod.EventBusSubscriber(modid = RobanavidadMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.ROBANAVIDAD.get(), RobanavidadEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(ModItems.GIFT_ITEM);
    }
}
