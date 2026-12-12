//? if fabric {
package dev.bsmp.bouncestyles.compat.flashback;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.moulberry.flashback.keyframe.Keyframe;
import com.moulberry.flashback.keyframe.KeyframeType;
import com.moulberry.flashback.keyframe.change.KeyframeChange;
import com.moulberry.flashback.keyframe.handler.KeyframeHandler;
import com.moulberry.flashback.keyframe.handler.ReplayServerKeyframeHandler;
import com.moulberry.flashback.keyframe.interpolation.InterpolationType;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.api.style.Category;
import dev.bsmp.bouncestyles.core.BounceStyles;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.TreeMap;

public class StyleKeyframe extends Keyframe {

    private Int2ObjectOpenHashMap<StyleKeyframeData> dataMap = new Int2ObjectOpenHashMap<>();

    public StyleKeyframe() {
        this.interpolationType(InterpolationType.HOLD);
    }

    private StyleKeyframe(Map<Integer, StyleKeyframeData> data) {
        this.dataMap = new Int2ObjectOpenHashMap<>(data);
    }

    private StyleKeyframe(Int2ObjectOpenHashMap<StyleKeyframeData> data) {
        this.dataMap = new Int2ObjectOpenHashMap<>(data);
    }

    public void updateData(Integer entityId, Map<Category, EquippedStyle> map) {
        var styleData = this.dataMap.computeIfAbsent(entityId, x -> new StyleKeyframeData());
        map.forEach(styleData::set);
    }

    @Override
    public KeyframeType<?> keyframeType() {
        return StyleKeyframeType.INSTANCE;
    }

    @Override
    public Keyframe copy() {
        return new StyleKeyframe(this.dataMap);
    }

    @Override
    public @Nullable KeyframeChange createChange() {
        return new StyleKeyframeChange(new Int2ObjectOpenHashMap<>(this.dataMap));
    }

    @Override
    public @Nullable KeyframeChange createSmoothInterpolatedChange(Keyframe keyframe, Keyframe keyframe1, Keyframe keyframe2, float v, float v1, float v2, float v3, float v4) {
        return null;
    }

    @Override
    public @Nullable KeyframeChange createHermiteInterpolatedChange(Map<Float, Keyframe> map, float v) {
        return null;
    }

    public static class StyleKeyframeType implements KeyframeType<StyleKeyframe> {
        public static final StyleKeyframeType INSTANCE = new StyleKeyframeType();

        @Override
        public String name() {
            return "BounceStyles";
        }

        @Override
        public String id() {
            return BounceStyles.modId+"_keyframe";
        }

        @Override
        public boolean allowChangingInterpolationType() {
            return false;
        }

        @Override
        public boolean cullKeyframesInTimelineToTheLeft() {
            return false;
        }

        @Override
        public @org.jspecify.annotations.Nullable StyleKeyframe createDirect() {
            return new StyleKeyframe();
        }

        @Override
        public @Nullable KeyframeCreatePopup<StyleKeyframe> createPopup() {
            return StyleKeyframe::new;
        }

        @Override
        public @Nullable Class<? extends KeyframeChange> keyframeChangeType() {
            return StyleKeyframeChange.class;
        }

        @Override
        public boolean canBeCreatedNormally() {
            return false;
        }

        @Override
        public boolean supportsHandler(KeyframeHandler handler) {
            return handler instanceof ReplayServerKeyframeHandler;
        }

        @Override
        public boolean hasCustomKeyframeChangeCalculation() {
            return true;
        }

        @Override
        public KeyframeChange customKeyframeChange(TreeMap<Integer, Keyframe> keyframes, float tick) {
            if (keyframes.isEmpty()) return null;
            var keyframe = keyframes.floorEntry((int) tick);
            if (keyframe != null) return keyframe.getValue().createChange();
            return new StyleKeyframeChange();
        }
    }

    public record StyleKeyframeChange(Int2ObjectOpenHashMap<StyleKeyframeData> dataMap) implements KeyframeChange {
        private StyleKeyframeChange() {
            this(new Int2ObjectOpenHashMap<>());
        }

        @Override
        public void apply(KeyframeHandler keyframeHandler) {
            FlashbackCompat.setOverrides(this.dataMap);
        }

        @Override
        public KeyframeChange interpolate(KeyframeChange to, double v) {
            return this;
        }
    }

    public static class TypeAdapter implements JsonSerializer<StyleKeyframe>, JsonDeserializer<StyleKeyframe> {
        @Override
        public StyleKeyframe deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            var jsonObj = json.getAsJsonObject();
            var map = new Int2ObjectOpenHashMap<StyleKeyframeData>();

            jsonObj.get("data").getAsJsonArray().forEach(jsonElement -> {
                var obj = jsonElement.getAsJsonObject();
                StyleKeyframeData.CODEC
                        .parse(JsonOps.INSTANCE, obj.get("style_data"))
                        .resultOrPartial(BounceStyles.LOGGER::error).
                        ifPresent(data -> map.put(obj.get("entity_id").getAsInt(), data));
            });

            return new StyleKeyframe(map);
        }

        @Override
        public JsonElement serialize(StyleKeyframe keyframe, Type type, JsonSerializationContext context) {
            var json = new JsonObject();
            var array = new JsonArray();

            keyframe.dataMap.forEach((id, styleData) -> {
                var obj = new JsonObject();
                StyleKeyframeData.CODEC
                        .encodeStart(JsonOps.INSTANCE, styleData)
                        .resultOrPartial(BounceStyles.LOGGER::error)
                        .ifPresent(style_data -> {
                            obj.addProperty("entity_id", id);
                            obj.add("style_data", style_data);
                            array.add(obj);
                        });
            });

            json.add("data", array);
            json.addProperty("type", StyleKeyframeType.INSTANCE.id());
            return json;
        }
    }

}
//? }