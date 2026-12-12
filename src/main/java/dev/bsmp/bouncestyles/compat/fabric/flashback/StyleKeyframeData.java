package dev.bsmp.bouncestyles.compat.fabric.flashback;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.api.style.Category;
import dev.bsmp.bouncestyles.core.BounceStylesRegistries;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public class StyleKeyframeData {
    private Optional<KeyframeStyle> head = Optional.empty();
    private Optional<KeyframeStyle> body = Optional.empty();
    private Optional<KeyframeStyle> legs = Optional.empty();
    private Optional<KeyframeStyle> feet = Optional.empty();

    public StyleKeyframeData() {}

    public StyleKeyframeData(Optional<KeyframeStyle> head, Optional<KeyframeStyle> body, Optional<KeyframeStyle> legs, Optional<KeyframeStyle> feet) {
        this.head = head;
        this.body = body;
        this.legs = legs;
        this.feet = feet;
    }

    public Optional<KeyframeStyle> getHead() {
        return head;
    }

    public Optional<KeyframeStyle> getBody() {
        return body;
    }

    public Optional<KeyframeStyle> getLegs() {
        return legs;
    }

    public Optional<KeyframeStyle> getFeet() {
        return feet;
    }

    public void set(Category category, EquippedStyle style) {
        switch (category) {
            case Head -> head = Optional.of(new KeyframeStyle(style.getStyleId().get(), style.getVariant()));
            case Body -> body = Optional.of(new KeyframeStyle(style.getStyleId().get(), style.getVariant()));
            case Legs -> legs = Optional.of(new KeyframeStyle(style.getStyleId().get(), style.getVariant()));
            case Feet -> feet = Optional.of(new KeyframeStyle(style.getStyleId().get(), style.getVariant()));
        }
    }

    public StyleData toStyleData() {
        var styleData = new StyleData();
        head.ifPresent(keyframeStyle -> styleData.equipStyle(Category.Head, keyframeStyle.toEquipped()));
        body.ifPresent(keyframeStyle -> styleData.equipStyle(Category.Body, keyframeStyle.toEquipped()));
        legs.ifPresent(keyframeStyle -> styleData.equipStyle(Category.Legs, keyframeStyle.toEquipped()));
        feet.ifPresent(keyframeStyle -> styleData.equipStyle(Category.Feet, keyframeStyle.toEquipped()));
        return styleData;
    }

    public record KeyframeStyle(Identifier styleId, int variant) {
        public EquippedStyle toEquipped() {
            return new EquippedStyle(BounceStylesRegistries.getStyle(styleId).orElse(null), variant);
        }

        private static Codec<KeyframeStyle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("id").forGetter(KeyframeStyle::styleId),
                Codec.INT.optionalFieldOf("variant", -1).forGetter(KeyframeStyle::variant)
        ).apply(instance, KeyframeStyle::new));
    }

    public static Codec<StyleKeyframeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            KeyframeStyle.CODEC.optionalFieldOf("head").forGetter(StyleKeyframeData::getHead),
            KeyframeStyle.CODEC.optionalFieldOf("body").forGetter(StyleKeyframeData::getBody),
            KeyframeStyle.CODEC.optionalFieldOf("legs").forGetter(StyleKeyframeData::getLegs),
            KeyframeStyle.CODEC.optionalFieldOf("feet").forGetter(StyleKeyframeData::getFeet)
    ).apply(instance, StyleKeyframeData::new));

}
