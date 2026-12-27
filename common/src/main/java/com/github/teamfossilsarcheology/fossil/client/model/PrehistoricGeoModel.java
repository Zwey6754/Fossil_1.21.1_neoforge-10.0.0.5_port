package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.EmptyAnimation;
import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.loading.math.MolangQueries;
import software.bernie.geckolib.loading.math.value.Variable;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

import java.util.function.Function;

public class PrehistoricGeoModel<T extends Prehistoric> extends DefaultedEntityGeoModel<T> implements AdditiveAnimationModel {
    private final Function<ResourceLocation, RenderType> renderType;
    private float partialTick = 1;

    /**
     * @param assetName the asset files name (excluding extension)
     */
    public PrehistoricGeoModel(String assetName, Function<ResourceLocation, RenderType> renderType) {
        super(FossilMod.location(assetName), false);
        this.renderType = renderType;
    }

    /**
     * GeckoLib 4.9 compiles animation Molang expressions while loading resources and only accepts custom
     * variables that already exist in {@link MathParser}. Register our actor variables up front so they
     * can be bound later in {@link #applyMolangQueries(AnimationState, double)}.
     */
    public static void registerMolangVariables() {
        for (String name : new String[]{"rider_rot_x", "rider_rot_z", "head_delta_y", "tail_delta_y", "rotation_slowdown"}) {
            MathParser.registerVariable(new Variable(name, 0));
        }
    }

    @Override
    public void applyMolangQueries(AnimationState<T> state, double animTime) {
        super.applyMolangQueries(state, animTime);
        T animatable = state.getAnimatable();
        final float partial = partialTick;
        ProceduralTurnAnimation turnAnimation = animatable.proceduralTurnAnimation;
        if (animatable instanceof PrehistoricFlying && animatable.getControllingPassenger() instanceof Player) {
            MolangQueries.setActorVariable("rider_rot_x", actor -> turnAnimation.getFlyingPitch(partial));
            MolangQueries.setActorVariable("rider_rot_z", actor -> turnAnimation.getFlyingRoll(partial));
        }

        //ProceduralTurnAnimation handles y rotation of head, neck, tail and body bones. These are for the remaining bones and z/x axes in the rotation animation
        float maxRotation = 45;
        float delta = -Util.clampedMap(turnAnimation.getHeadYRot(partial), maxRotation, 1);
        MolangQueries.setActorVariable("head_delta_y", actor -> delta);
        float deltaTail = -Util.clampedMap(turnAnimation.getTailYRot(1, partial), maxRotation, 1);
        MolangQueries.setActorVariable("tail_delta_y", actor -> deltaTail);
        MolangQueries.setActorVariable("rotation_slowdown", actor -> 1 - Math.abs(delta));
    }

    public void setPartialTick(float partialTick) {
        this.partialTick = partialTick;
    }

    @Override
    public ResourceLocation getTextureResource(T object) {
        if (object.textureLocation == null) {
            //Fix for mods that call render on entities not placed in the world
            object.refreshTexturePath();
        }
        return object.textureLocation;
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture) {
        return renderType.apply(texture);
    }

    @Override
    public Animation getAnimation(T animatable, String name) {
        if (EmptyAnimation.NAME.equals(name)) {
            return EmptyAnimation.ANIMATION;
        }
        return super.getAnimation(animatable, name);
    }
}
