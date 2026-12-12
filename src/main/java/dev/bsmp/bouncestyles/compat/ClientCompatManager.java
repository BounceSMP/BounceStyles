package dev.bsmp.bouncestyles.compat;

//? if fabric
import dev.bsmp.bouncestyles.compat.fabric.flashback.FlashbackCompat;

public class ClientCompatManager {

    public static void init() {
        //? if fabric {
        if (isModLoaded("flashback")) initFlashbackCompat();
        //? }
    }

    //? if fabric {
    private static void initFlashbackCompat() {
        FlashbackCompat.init();
    }
    //? }

    public static boolean isModLoaded(String modId) {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
        //? } else {
        /*//~ if >=1.21.11 'FMLLoader.getLoadingModList()' -> 'FMLLoader.getCurrent().getLoadingModList()'
        return net.neoforged.fml.loading.FMLLoader.getLoadingModList().getModFileById(modId) != null;
        *///? }
    }

    public static boolean isFlashbackRecording() {
        //? if fabric {
        if (!isModLoaded("flashback")) return false;
        return FlashbackCompat.isRecording();
        //? } else
        //return false;
    }

    public static boolean isFlashbackReplay() {
        //? if fabric {
        if (!isModLoaded("flashback")) return false;
        return FlashbackCompat.isReplay();
        //? } else
        //return false;
    }

}
