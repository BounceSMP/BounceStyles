package dev.bsmp.bouncestyles.compat;

import dev.bsmp.bouncestyles.compat.flashback.FlashbackCompat;

public class ClientCompatManager {

    public static void init() {
        if (isModLoaded("flashback")) initFlashbackCompat();
    }

    private static void initFlashbackCompat() {
        FlashbackCompat.init();
    }

    public static boolean isModLoaded(String modId) {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
        //? } else {
        /*//~ if >=1.21.11 'FMLLoader.getLoadingModList()' -> 'FMLLoader.getCurrent().getLoadingModList()'
        return net.neoforged.fml.loading.FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
        *///? }
    }

    public static boolean isFlashbackRecording() {
        if (!isModLoaded("flashback")) return false;
        return FlashbackCompat.isRecording();
    }

    public static boolean isFlashbackReplay() {
        if (!isModLoaded("flashback")) return false;
        return FlashbackCompat.isReplay();
    }

}
