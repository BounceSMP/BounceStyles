package dev.bsmp.bouncestyles.api.style;

//? if >= 1.21.11 {
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.constant.dataticket.DataTicket;
//? } elif >= 1.21.8 {
/*import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animatable.processing.AnimationController;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.constant.dataticket.DataTicket;
*///? } elif >= 1.21.1 {
/*import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.constant.dataticket.DataTicket;
*///? } else {
//import software.bernie.geckolib.animatable.GeoAnimatable;
//import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
//import software.bernie.geckolib.animation.AnimatableManager;
//import software.bernie.geckolib.animation.AnimationController;
//import software.bernie.geckolib.animation.AnimationState;
//import software.bernie.geckolib.animation.RawAnimation;
//import software.bernie.geckolib.object.DataTicket;
//import software.bernie.geckolib.object.PlayState;
//? }
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.core.BounceStylesRegistries;
import dev.bsmp.bouncestyles.core.data.animation.AnimationHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;

//~ if >= 1.21.11 'GeoAnimatable' -> 'SingletonGeoAnimatable'
public class Style implements SingletonGeoAnimatable {
    //~ if >= 1.21.11 'geo/missing_model.geo.json' -> 'missing_model'
    public static final Identifier MISSING_MODEL_ID = BounceStyles.id("missing_model");
    public static final Identifier MISSING_MODEL_TEXTURE_ID = BounceStyles.id("textures/missing_model.png");

    //~ if >= 1.21.5 'new DataTicket<>' -> 'DataTicket.create'
    public static final DataTicket<Player> PLAYER = DataTicket.create("player_entity", Player.class);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, true);

    private Identifier styleId;
    private Identifier modelId;

    private Identifier textureId;
    private final @Nullable List<Identifier> textureVariants;

    private Optional<Identifier> animationId;
    private final @Nullable Map<String, RawAnimation> animationMap;

    private final int transitionTicks;
    private final RenderType renderType;

    private final List<Category> categories;
    private final @Nullable List<String> hiddenParts;
    private final @Nullable List<String> credits;

    public Style(Optional<Identifier> modelId, Optional<Identifier> textureId, Optional<Identifier> animationId, @Nullable Map<String, String> animationMap, List<Category> categories) {
        this(modelId, textureId, null, animationId, animationMap, 1, RenderType.Cull, null, categories, null);
    }

    public Style(Optional<Identifier> modelId, Optional<Identifier> textureId, @Nullable List<Identifier> textureVariants, Optional<Identifier> animationId, @Nullable Map<String, String> animationMap, int transitionTicks, List<Category> categories) {
        this(modelId, textureId, textureVariants, animationId, animationMap, transitionTicks, RenderType.Cull, null, categories, null);
    }

    public Style(Optional<Identifier> modelId, Optional<Identifier> textureId, @Nullable List<Identifier> textureVariants, Optional<Identifier> animationId, @Nullable Map<String, String> animationMap, int transitionTicks, RenderType renderType, @Nullable List<String> hiddenParts, List<Category> categories, @Nullable List<String> credits) {
        modelId.ifPresent(identifier -> this.modelId = parseId(identifier, "geo", ".geo.json"));
        textureId.ifPresent(identifier -> this.textureId = parseId(identifier, "textures", ".png"));
        animationId.ifPresent(identifier -> this.animationId = Optional.of(parseId(identifier, "animations", ".animation.json")));
        this.textureVariants = textureVariants;
        this.animationMap = animationMap != null ? buildAnimationMap(animationMap) : null;
        this.transitionTicks = transitionTicks;
        this.renderType = renderType;
        this.categories = categories;
        this.hiddenParts = hiddenParts;
        this.credits = credits;

        //? if >= 1.21.11
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        if (animationMap != null && !animationMap.isEmpty()) {
            //~ if >= 1.21.8 'this, this.getStyleId().toString()' -> 'this.getStyleId().toString()'
            registrar.add(new AnimationController<>(this.getStyleId().toString(), Math.max(transitionTicks, 0), AnimationHandler::handleAnimState));
        }
    }

    public boolean hasVariants() {
        return this.textureVariants != null && !this.textureVariants.isEmpty();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public Identifier getStyleId() {
        if (this.styleId == null) {
            BounceStylesRegistries.getRegistry().ifPresent(registry ->
                    this.styleId = registry.getKey(this)
            );
        }
        return styleId;
    }

    public Identifier getModelId() {
        if (this.modelId == null)
            this.modelId = parseId(this.getStyleId(), "geo", ".geo.json");
        return modelId;
    }

    public Identifier getTextureId() {
        if (this.textureId == null)
            this.textureId = parseId(this.getStyleId(), "textures", ".png");
        return textureId;
    }

    public Identifier getTextureId(int variant) {
        if (!this.hasVariants() || variant < 0 || variant >= this.textureVariants.size()) return this.getTextureId();
        return this.textureVariants.get(variant);
    }

    public Optional<List<Identifier>> getTextureVariants() {
        return Optional.ofNullable(this.textureVariants);
    }

    public Optional<List<String>> getHiddenParts() {
        return Optional.ofNullable(hiddenParts);
    }

    public List<Category> getCategories() {
        return categories;
    }

    public Optional<Identifier> getAnimationId() {
        if (this.animationId == null) {
            var id = parseId(this.getStyleId(), "animations", ".animation.json");
            //~ if >= 1.21.11 'GeckoLibCache.getBakedAnimations()' -> 'GeckoLibResources.getBakedAnimations().cache()'
            if (GeckoLibResources.getBakedAnimations().cache().containsKey(id))
                this.animationId = Optional.of(id);
            else
                this.animationId = Optional.empty();
        }
        return animationId;
    }

    public Optional<Map<String, RawAnimation>> getAnimationMap() {
        return Optional.ofNullable(this.animationMap);
    }

    public int getTransitionTicks() {
        return transitionTicks;
    }

    public RenderType getRenderType() {
        return this.renderType;
    }

    public Optional<Map<String, String>> getAnimationStringMap() {
        if (this.animationMap == null) return Optional.empty();

        Map<String, String> stringMap = new HashMap<>();
        this.animationMap.forEach((s, rawAnimation) -> {
            //ToDo If animation sequences are implemented, join them together with ';' or something, matching the input string
            stringMap.put(s, rawAnimation.getAnimationStages().get(rawAnimation.getAnimationStages().size() - 1).animationName());
        });
        return Optional.of(stringMap);
    }

    public Optional<List<String>> getCredits() {
        return Optional.ofNullable(this.credits);
    }

    @Override
    public String toString() {
        return String.format(
                "[style=%s, modelId=%s, textureId=%s, animationId=%s, animationMap=%s]",
                styleId, modelId, textureId, animationId, animationMap
        );
    }

    //? if <= 1.21.10 {
    /*@Override
    public double getTick(Object o) {
        return 0;
    }
    *///? }

    //ToDo Consider adding a way to define a sequence of animations to play, separated by ';' or something
    private static Map<String, RawAnimation> buildAnimationMap(Map<String, String> map) {
        Map<String, RawAnimation> animMap = new HashMap<>();
        map.forEach((state, anim) -> {
            animMap.put(state, RawAnimation.begin().thenLoop(anim));
        });
        return animMap;
    }

    private static Style decode(Optional<Identifier> modelId, Optional<Identifier> textureId, Optional<List<Identifier>> textureVariants, Optional<Identifier> animationId, Optional<Map<String, String>> animationMap, Integer transitionTicks, RenderType renderType, Optional<List<String>> hiddenParts, List<Category> categories, Optional<List<String>> credits) {
        if (textureVariants.isPresent()) {
            if (!textureVariants.get().isEmpty()) {
                List<Identifier> list = new ArrayList<>();
                for (Identifier id : textureVariants.get()) {
                    list.add(parseId(id, "textures", ".png"));
                }
                textureVariants = Optional.of(list);
            }
            else
                textureVariants = Optional.empty();
        }

        return new Style(
                modelId,
                textureId,
                textureVariants.orElse(null),
                animationId,
                animationMap.orElse(null),
                transitionTicks,
                renderType,
                hiddenParts.orElse(null),
                categories,
                credits.orElse(null)
        );
    }

    private static Identifier parseId(Identifier identifier, String directory, String suffix) {
        //? if >= 1.21.11 {
        if (directory.equalsIgnoreCase("textures")) {
            if (!identifier.getPath().startsWith(directory + "/")) identifier = identifier.withPath(directory + "/" + identifier.getPath());
            if (!identifier.getPath().endsWith(suffix)) identifier = identifier.withPath(identifier.getPath() + suffix);
            return identifier;
        }

        return GeckoLibResources.stripPrefixAndSuffix(identifier);
        //? } else {
        /*var path = identifier.getPath().endsWith(suffix) ? identifier.getPath() : identifier.getPath() + suffix;
        if (!path.startsWith(directory)) path = directory + "/" + path;
        //? if >= 1.21.1 {
        return Identifier.fromNamespaceAndPath(identifier.getNamespace(), path);
        //? } else {
        /^return new Identifier(identifier.getNamespace(), path);
        ^///? }
        *///? }
    }

    private static final Codec<Identifier> ID_CODEC = Codec.STRING.xmap(s -> {
        if (s.contains(":")) return Identifier.tryParse(s);
        return BounceStyles.id(s);
    }, Identifier::toString);

    public static final Codec<Style> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ID_CODEC.optionalFieldOf("model_id").forGetter(style -> Optional.ofNullable(style.getModelId())),
            ID_CODEC.optionalFieldOf("texture_id").forGetter(style -> Optional.ofNullable(style.getTextureId())),
            ID_CODEC.listOf().optionalFieldOf("texture_variants").forGetter(Style::getTextureVariants),
            ID_CODEC.optionalFieldOf("animation_id").forGetter(Style::getAnimationId),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("animations").forGetter(Style::getAnimationStringMap),
            Codec.INT.optionalFieldOf("transition_ticks", 0).forGetter(Style::getTransitionTicks),
            RenderType.CODEC.optionalFieldOf("render_type", RenderType.Cull).forGetter(Style::getRenderType),
            Codec.STRING.listOf().optionalFieldOf("hidden_parts").forGetter(Style::getHiddenParts),
            Category.CODEC.listOf().fieldOf("slots").forGetter(Style::getCategories),
            Codec.STRING.listOf().optionalFieldOf("credits").forGetter(Style::getCredits)
    ).apply(instance, Style::decode));

}
