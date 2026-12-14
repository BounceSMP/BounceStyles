package dev.bsmp.bouncestyles.core.client.renderer;

import dev.bsmp.bouncestyles.api.style.Style;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.model.GeoModel;
//? if >= 1.21.5 {
import software.bernie.geckolib.renderer.base.GeoRenderState;
import dev.bsmp.bouncestyles.api.data.EquippedStyle;
import software.bernie.geckolib.cache.animation.Animation;
import static dev.bsmp.bouncestyles.core.client.renderer.StyleDataTickets.TICKET_EQUIPPED;
//? } else {
/*import software.bernie.geckolib.animation.Animation;
*///? }

public class StyleGeoModel extends GeoModel<Style> {

    //? if >= 1.21.5 {
    public @NonNull Identifier getModelResource(GeoRenderState renderState) {
        var style = renderState.getOrDefaultGeckolibData(TICKET_EQUIPPED, new EquippedStyle());
        return getModelId(style.getStyle().orElse(null));
    }

    public @NonNull Identifier getTextureResource(GeoRenderState renderState) {
        var style = renderState.getOrDefaultGeckolibData(TICKET_EQUIPPED, new EquippedStyle());
        return getTextureId(style.getStyle().orElse(null), style.getVariant());
    }
    //? } else {
    /*@Override
    public Identifier getModelResource(Style style) {
        return getModelId(style);
    }

    @Override
    public Identifier getTextureResource(Style style) {
        return getTextureId(style);
    }
    *///? }

    public @NonNull Identifier getAnimationResource(Style style) {
        if (style != null && style.getAnimationId().isPresent())
            return style.getAnimationId().get();
        return Identifier.withDefaultNamespace("");
    }

    private Identifier getModelId(Style style) {
        if (style == null) return Style.MISSING_MODEL_ID;
        var id = style.getModelId();

        //~ if >= 1.21.11 'GeckoLibCache.getBakedModels()' -> 'GeckoLibResources.getBakedModels().cache()'
        if (!GeckoLibResources.getBakedModels().cache().containsKey(id))
            id = Style.MISSING_MODEL_ID;

        return id;
    }

    private Identifier getTextureId(Style style) {
        return this.getTextureId(style, -1);
    }

    private Identifier getTextureId(Style style, int variant) {
        if (style == null) return Style.MISSING_MODEL_TEXTURE_ID;
        return style.getTextureId(variant);
    }

    //? if > 1.21.5 {
    @Override
    public @Nullable Animation getBakedAnimation(Style style, String animName) throws RuntimeException {
        if (style.getAnimationId().isEmpty()) return null;
        if (!GeckoLibResources.getBakedAnimations().cache().containsKey(style.getAnimationId().get())) return null;
        return GeckoLibResources.getBakedAnimations().cache().get(style.getAnimationId().get()).getAnimation(animName);
    }
    //? } else {
    /*@Override
    public @Nullable Animation getAnimation(Style style, String animName) {
        if (!GeckoLibCache.getBakedAnimations().containsKey(getAnimationResource(style)))
            return null;
        return super.getAnimation(style, animName);
    }
    *///? }

}
