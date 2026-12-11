//? if fabric {
package dev.bsmp.bouncestyles.compat.flashback;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.record.Recorder;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.mixin.compat.flashback.RecorderAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;

import java.util.HashMap;
import java.util.Map;

public class StyleRecorder {

    private static Recorder lastRecorder = null;
    private static Int2ObjectOpenHashMap<StyleData> lastStyleDatas = new Int2ObjectOpenHashMap<>();

    public static void tick() {
        var recorder = Flashback.RECORDER;
        var connection = Minecraft.getInstance().getConnection();

        if (recorder != lastRecorder) reset(recorder);
        if (recorder == null || connection == null) return;
        if (!recorder.readyToWrite()) return;

        var changes = new Int2ObjectOpenHashMap<StyleData>();
        connection.getLevel().entitiesForRendering().forEach((entity) -> {
            if (entity instanceof Avatar avatar) {
                var styleData = StyleData.getEntityData(avatar);
                if (!styleData.equals(lastStyleDatas.get(avatar.getId()))) {
                    lastStyleDatas.put(avatar.getId(), styleData);
                    changes.put(avatar.getId(), styleData);
                }
            }
        });

        if (!changes.isEmpty()) {
            ((RecorderAccessor) recorder).getAsyncReplaySaver().submit(replayWriter -> {
                replayWriter.startAction(ActionBounceStyles.INSTANCE);
                ActionBounceStyles.writeToBuffer(replayWriter.friendlyByteBuf(), changes);
                replayWriter.finishAction(ActionBounceStyles.INSTANCE);
            });
        }
    }

    public static void reset(Recorder recorder) {
        lastRecorder = recorder;
        lastStyleDatas = new Int2ObjectOpenHashMap<>();
    }

}
//? }