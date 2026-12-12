package net.xmcstudio.robanavidad.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.xmcstudio.robanavidad.RobanavidadMod;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class RobanavidadModel extends GeoModel<RobanavidadEntity> {
    @Override public ResourceLocation getModelResource(RobanavidadEntity a) { return RobanavidadMod.id("geo/robanavidad.geo.json"); }
    @Override public ResourceLocation getTextureResource(RobanavidadEntity a) { return RobanavidadMod.id("textures/entity/robanavidad.png"); }
    @Override public ResourceLocation getAnimationResource(RobanavidadEntity a) { return RobanavidadMod.id("animations/robanavidad.animation.json"); }

    /** La cabeza mira al jugador/objetivo, sumada a la animación. */
    @Override
    public void setCustomAnimations(RobanavidadEntity animatable, long instanceId, AnimationState<RobanavidadEntity> state) {
        super.setCustomAnimations(animatable, instanceId, state);
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head == null) return;
        EntityModelData data = state.getData(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(head.getRotX() + data.headPitch() * Mth.DEG_TO_RAD);
        head.setRotY(head.getRotY() + data.netHeadYaw() * Mth.DEG_TO_RAD);
    }
}
