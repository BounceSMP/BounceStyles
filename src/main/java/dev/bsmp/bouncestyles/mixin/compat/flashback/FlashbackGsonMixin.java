//? if fabric {
package dev.bsmp.bouncestyles.mixin.compat.flashback;

import com.google.gson.GsonBuilder;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.flashback.FlashbackGson;
import dev.bsmp.bouncestyles.compat.fabric.flashback.StyleKeyframe;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlashbackGson.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public abstract class FlashbackGsonMixin {

    @ModifyReturnValue(method = "build", at = @At("RETURN"))
    private static GsonBuilder bounceStyles$modifyBuilder(GsonBuilder original) {
        return original.registerTypeAdapter(StyleKeyframe.class, new StyleKeyframe.TypeAdapter());
    }

}
//?}
