package net.xmcstudio.robanavidad.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xmcstudio.robanavidad.RobanavidadMod;
import net.xmcstudio.robanavidad.block.GiftBlock;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, RobanavidadMod.MODID);
    public static final RegistryObject<Block> GIFT = BLOCKS.register("regalo_maldito",
            () -> new GiftBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0F).sound(SoundType.WOOL)));
}
