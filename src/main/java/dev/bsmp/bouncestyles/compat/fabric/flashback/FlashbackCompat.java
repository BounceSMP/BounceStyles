//? if fabric {
//~ avatar
package dev.bsmp.bouncestyles.compat.fabric.flashback;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.action.ActionRegistry;
import com.moulberry.flashback.keyframe.KeyframeRegistry;
import com.moulberry.flashback.state.KeyframeTrack;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.api.style.Category;
import dev.bsmp.bouncestyles.mixin.compat.flashback.RecorderAccessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.entity.Avatar;

import javax.annotation.Nullable;
import java.util.Map;

public class FlashbackCompat {
    private static Int2ObjectOpenHashMap<StyleData> styleOverrides = new Int2ObjectOpenHashMap<>();

    public static void init() {
        ActionRegistry.register(ActionBounceStyles.INSTANCE);
        KeyframeRegistry.register(StyleKeyframe.StyleKeyframeType.INSTANCE);
    }

    public static boolean isRecording() {
        return Flashback.RECORDER != null;
    }

    public static boolean isReplay() {
        return Flashback.isInReplay();
    }

    //~ if >= 1.21.5 'Player' -> 'Avatar' {
    public static void recordStyleUpdate(Avatar entity, StyleData styleData) {
        ((RecorderAccessor) Flashback.RECORDER).getAsyncReplaySaver().submit(replayWriter -> {
            replayWriter.startAction(ActionBounceStyles.INSTANCE);
            ActionBounceStyles.writeToBuffer(replayWriter.friendlyByteBuf(), entity.getId(), styleData);
            replayWriter.finishAction(ActionBounceStyles.INSTANCE);
        });
    }

    public static void updateKeyframe(Avatar targetEntity, Map<Category, EquippedStyle> styleMap) {
        var replayServer = Flashback.getReplayServer();
        var editorState = replayServer.getEditorState();
        var stamp = editorState.acquireWrite();
        try {
            var scene = editorState.getCurrentScene(stamp);
            var tick = replayServer.getReplayTick();

            KeyframeTrack styleTrack = null;
            StyleKeyframe keyframe = null;

            for (KeyframeTrack track : scene.keyframeTracks) {
                if (track.keyframeType == StyleKeyframe.StyleKeyframeType.INSTANCE) {
                    styleTrack = track;
                    keyframe = (StyleKeyframe) track.keyframesByTick.computeIfAbsent(tick, x -> new StyleKeyframe());
                }
            }

            if (styleTrack == null) {
                styleTrack = new KeyframeTrack(StyleKeyframe.StyleKeyframeType.INSTANCE);
                scene.keyframeTracks.add(styleTrack);
            }
            if (keyframe == null)
                keyframe = new StyleKeyframe();

            keyframe.updateData(targetEntity.getId(), styleMap);
            styleTrack.keyframesByTick.put(tick, keyframe);

            editorState.markDirty();
        }
        finally {
            editorState.release(stamp);
        }
    }
    //~ }

    public static void setOverrides(Int2ObjectOpenHashMap<StyleKeyframeData> map) {
        var data = new Int2ObjectOpenHashMap<StyleData>();
        map.forEach((id, styleKeyframeData) ->
            data.put(id, styleKeyframeData.toStyleData())
        );
        styleOverrides = data;
    }

    public static @Nullable Map<Integer, StyleData> getReplayStyleOverrides() {
        return styleOverrides;
    }
}
//? }