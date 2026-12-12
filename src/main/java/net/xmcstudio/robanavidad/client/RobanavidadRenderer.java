package net.xmcstudio.robanavidad.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class RobanavidadRenderer extends GeoEntityRenderer<RobanavidadEntity> {
    public RobanavidadRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RobanavidadModel());
        this.shadowRadius = 0.6F;
        addRenderLayer(new AutoGlowingGeoLayer<>(this)); // ojos brillantes (robanavidad_glowmask.png)
    }

    /** La animación de muerte ya tumba al personaje; sin la caída de vanilla encima. (Sin @Override a propósito.) */
    protected float getDeathMaxRotation(RobanavidadEntity animatable) {
        return 0.0F;
    }
}
