package com.github.teamfossilsarcheology.fossil.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class FriendlyPiglinTrigger extends SimpleCriterionTrigger<FriendlyPiglinTrigger.TriggerInstance> {

    public void trigger(ServerPlayer player, boolean tamed) {
        trigger(player, triggerInstance -> triggerInstance.tamed() == tamed);
    }

    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player,
                                  boolean tamed) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.BOOL.optionalFieldOf("tamed", false).forGetter(TriggerInstance::tamed)
        ).apply(instance, TriggerInstance::new));

        public static TriggerInstance tamedInstance() {
            return new TriggerInstance(Optional.empty(), true);
        }

        public static TriggerInstance buffed() {
            return new TriggerInstance(Optional.empty(), false);
        }
    }
}
