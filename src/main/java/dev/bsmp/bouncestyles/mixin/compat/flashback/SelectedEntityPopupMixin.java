//? if fabric {
package dev.bsmp.bouncestyles.mixin.compat.flashback;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.flashback.editor.ui.windows.SelectedEntityPopup;
import com.moulberry.flashback.state.EditorState;
import dev.bsmp.bouncestyles.api.data.StyleData;
import dev.bsmp.bouncestyles.core.BounceStyles;
import dev.bsmp.bouncestyles.core.networking.serverbound.OpenStyleScreenServerbound;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import imgui.moulberry90.ImGui;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SelectedEntityPopup.class)
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
public abstract class SelectedEntityPopupMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private static void bounceStyles$avatarStyles(Entity entity, EditorState editorState, CallbackInfo ci, @Local(name = "isHiddenDuringExport") boolean isHiddenDuringExport) {
        if (!isHiddenDuringExport && entity instanceof Avatar avatar) {
            if (ImGui.button("Override BounceStyles")) {
                new OpenStyleScreenServerbound(avatar.getId()).sendToServer();
            }
        }
    }

}
//? }