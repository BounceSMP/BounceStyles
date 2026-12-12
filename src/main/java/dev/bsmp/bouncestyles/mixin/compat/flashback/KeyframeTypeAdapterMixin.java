//? if fabric {
package dev.bsmp.bouncestyles.mixin.compat.flashback;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.moulberry.flashback.keyframe.Keyframe;
import com.moulberry.flashback.keyframe.interpolation.InterpolationType;
import dev.bsmp.bouncestyles.compat.flashback.StyleKeyframe;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Type;

@Mixin(Keyframe.TypeAdapter.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public abstract class KeyframeTypeAdapterMixin {

    @Inject(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lcom/moulberry/flashback/keyframe/Keyframe;", at = @At("HEAD"), cancellable = true)
    private void bounceStyles$deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context, CallbackInfoReturnable<Keyframe> cir) {
        JsonObject jsonObject = json.getAsJsonObject();
        if (jsonObject.has("type") && jsonObject.get("type").getAsString().equalsIgnoreCase(StyleKeyframe.StyleKeyframeType.INSTANCE.id())) {
            BounceStyles.LOGGER.info("DESERIALIZE STYLE KEYFRAME");
            Keyframe keyframe = (Keyframe) context.deserialize(json, StyleKeyframe.class);
            keyframe.interpolationType(InterpolationType.HOLD);
            cir.setReturnValue(keyframe);
        }
    }

    @Inject(method = "serialize(Lcom/moulberry/flashback/keyframe/Keyframe;Ljava/lang/reflect/Type;Lcom/google/gson/JsonSerializationContext;)Lcom/google/gson/JsonElement;", at = @At("HEAD"), cancellable = true)
    private void bounceStyles$serialize(Keyframe src, Type typeOfSrc, JsonSerializationContext context, CallbackInfoReturnable<JsonElement> cir) {
        if (src instanceof StyleKeyframe keyframe) {
            BounceStyles.LOGGER.info("SERIALIZE STYLE KEYFRAME");
            var jsonObject = (JsonObject) context.serialize(keyframe);
            jsonObject.addProperty("type", StyleKeyframe.StyleKeyframeType.INSTANCE.id());
            jsonObject.add("interpolation_type", context.serialize(InterpolationType.HOLD));
            cir.setReturnValue(jsonObject);
        }
    }

}
//? }