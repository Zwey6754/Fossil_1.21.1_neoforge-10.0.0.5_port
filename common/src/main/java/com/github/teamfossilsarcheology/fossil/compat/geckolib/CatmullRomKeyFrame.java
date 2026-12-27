package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib.animation.EasingType;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.loading.math.MathValue;

import java.util.List;

/**
 * A {@link EasingType#CATMULLROM} {@link Keyframe} that stores the two neighboring values in its {@link Keyframe#easingArgs()}.
 * GeckoLib 4 keyframes are records, so this can't be a subclass
 */
public class CatmullRomKeyFrame {

    public static Keyframe<MathValue> create(double length, MathValue startValue, MathValue endValue, MathValue p0, MathValue p3) {
        return new Keyframe<>(length, startValue, endValue, EasingType.CATMULLROM, List.of(p0, p3));
    }

    public static boolean isCatmullRom(Keyframe<?> keyFrame) {
        return keyFrame != null && keyFrame.easingType() == EasingType.CATMULLROM && keyFrame.easingArgs().size() == 2;
    }

    public static MathValue p0(Keyframe<?> keyFrame) {
        return (MathValue) keyFrame.easingArgs().get(0);
    }

    public static MathValue p3(Keyframe<?> keyFrame) {
        return (MathValue) keyFrame.easingArgs().get(1);
    }

    public static Keyframe<MathValue> reversed(Keyframe<MathValue> keyFrame) {
        return create(keyFrame.length(), keyFrame.endValue(), keyFrame.startValue(), p3(keyFrame), p0(keyFrame));
    }
}
