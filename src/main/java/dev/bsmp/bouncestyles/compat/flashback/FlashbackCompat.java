//? if fabric {
package dev.bsmp.bouncestyles.compat.flashback;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.action.ActionRegistry;
import com.moulberry.flashback.keyframe.KeyframeRegistry;
import com.moulberry.flashback.state.KeyframeTrack;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import dev.bsmp.bouncestyles.api.style.Category;
import net.minecraft.world.entity.Avatar;

import java.util.Map;

public class FlashbackCompat {

    public static void init() {
        ActionRegistry.register(ActionBounceStyles.INSTANCE);
        KeyframeRegistry.register(StyleKeyframe.StyleKeyframeType.INSTANCE);
    }

    public static boolean isReplay() {
        return Flashback.isInReplay();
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
}
//? }