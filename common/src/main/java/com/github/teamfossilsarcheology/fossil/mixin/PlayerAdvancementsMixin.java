package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.datafixers.ModDataFixers;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    // 1.21.1 parses/saves advancements through a Codec with JsonOps instead of DataFixTypes.updateToCurrentVersion.
    @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE", target = "Lcom/google/gson/internal/Streams;parse(Lcom/google/gson/stream/JsonReader;)Lcom/google/gson/JsonElement;"))
    private JsonElement injectDataFixers(JsonElement element) {
        Dynamic<JsonElement> dyn = new Dynamic<>(JsonOps.INSTANCE, element);
        dyn = ModDataFixers.injectDataFixers(DataFixTypes.ADVANCEMENTS, dyn);
        return dyn.getValue();
    }

    @WrapOperation(method = "save", at = @At(value = "INVOKE", target = "Lcom/google/gson/Gson;toJson(Lcom/google/gson/JsonElement;Lcom/google/gson/stream/JsonWriter;)V"))
    private void writeModDataVersion(Gson gson, JsonElement element, JsonWriter writer, Operation<Void> original) {
        if (element instanceof JsonObject jsonObject) {
            ModDataFixers.writeModDataVersion(jsonObject);
        }
        original.call(gson, element, writer);
    }
}
