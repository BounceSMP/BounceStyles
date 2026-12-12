//? if >= 1.21.5 {
package dev.bsmp.bouncestyles.mixin.client;

import dev.bsmp.bouncestyles.compat.ClientCompatManager;
import dev.bsmp.bouncestyles.core.client.renderer.StyleDataTickets;
import dev.bsmp.bouncestyles.core.client.renderer.StyleEntityState;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.base.GeoRenderState;
//? if fabric
import dev.bsmp.bouncestyles.compat.fabric.flashback.FlashbackCompat;

@Mixin(AvatarRenderer.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public abstract class AvatarRendererMixin<E extends Avatar & ClientAvatarEntity> {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void setupStyleStateData(E entity, AvatarRenderState state, float f, CallbackInfo ci) {
        if (entity instanceof Avatar avatar && state instanceof StyleEntityState styleState) {
            var styleData = StyleData.getEntityData(avatar);
            //? if fabric {
            if (ClientCompatManager.isFlashbackReplay()) {
                var data = FlashbackCompat.getReplayStyleOverrides().get(state.id);
                if (data != null) styleData = data;
            }
            //? }
            styleData.getHiddenParts().forEach(styleState::bounceStyles$addHiddenPart);

            var geoState = ((GeoRenderState) state);
            geoState.addGeckolibData(StyleDataTickets.TICKET_STYLE_DATA, styleData);
            geoState.addGeckolibData(StyleDataTickets.TICKET_ON_GROUND, avatar.onGround());
            geoState.addGeckolibData(DataTickets.IS_MOVING, avatar.walkAnimation.speed() >= 0.05f);
            geoState.addGeckolibData(StyleDataTickets.TICKET_SPRINTING, avatar.isSprinting());
        }
    }

}
//? }