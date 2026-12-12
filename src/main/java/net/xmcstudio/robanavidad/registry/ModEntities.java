package net.xmcstudio.robanavidad.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xmcstudio.robanavidad.RobanavidadMod;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RobanavidadMod.MODID);
    public static final RegistryObject<EntityType<RobanavidadEntity>> ROBANAVIDAD = ENTITIES.register("robanavidad",
            () -> EntityType.Builder.of(RobanavidadEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.3F).clientTrackingRange(10).build("robanavidad"));
}
