package gtnhqol.podzol;

import org.spongepowered.asm.service.MixinService;

/** Other mods that take over one of our features. */
public final class OtherMods {

    private OtherMods() {
    }

    /**
     * The name of an installed mod with a fast language switch of its own, or null. Both change the same call as ours,
     * so ours stays out of the way and theirs decides.
     */
    public static String languageSwitcher() {
        if (has("toni.sodiumextras.mixin.client.LanguageScreenMixin")) return "Sodium Extras";
        if (has("me.srrapero720.chloride.mixins.impl.QuickLanguageReloadMixin")) return "Chloride";
        return null;
    }

    /** Looks for a class through Mixin, which can read it without loading it, early enough and on every loader. */
    private static boolean has(String name) {
        try {
            MixinService.getService().getBytecodeProvider().getClassNode(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (Exception e) {
            Podzol.LOGGER.warn("Could not check for {}", name, e);
            return false;
        }
    }
}
