//? fabric {
package dev.bsmp.bouncestyles.mixin.compat.flashback;

import com.moulberry.flashback.io.AsyncReplaySaver;
import com.moulberry.flashback.record.Recorder;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Recorder.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public interface RecorderAccessor {
    @Accessor("asyncReplaySaver") AsyncReplaySaver getAsyncReplaySaver();
}
//? }