package net.xmcstudio.robanavidad.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xmcstudio.robanavidad.RobanavidadMod;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RobanavidadMod.MODID);
    public static final RegistryObject<Item> GIFT_ITEM = ITEMS.register("regalo_maldito",
            () -> new BlockItem(ModBlocks.GIFT.get(), new Item.Properties()));
}
