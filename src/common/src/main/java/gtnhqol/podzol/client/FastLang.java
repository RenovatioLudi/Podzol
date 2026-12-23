package gtnhqol.podzol.client;

import gtnhqol.podzol.PodzolConfig;
import net.minecraft.client.Minecraft;

/** fastLang: switching language reloads only the language files, not every resource pack. */
public final class FastLang {

    private FastLang() {
    }

    /** True when the language is reloaded and vanilla's full reload should not run. */
    public static boolean reload(Minecraft mc) {
        if (!PodzolConfig.fastLang) return false;
        mc.getLanguageManager().onResourceManagerReload(mc.getResourceManager());
        //#if 1.20.1
        // 1.20.1 indexes item and recipe names for search in a reload listener of its own
        ((SearchReload) mc).podzol$reloadSearch();
        //#endif
        return true;
    }

    //#if 1.20.1
    /** Added to Minecraft by a mixin. */
    public interface SearchReload {
        void podzol$reloadSearch();
    }
    //#endif
}
