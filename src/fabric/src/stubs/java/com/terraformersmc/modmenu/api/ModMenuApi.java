package com.terraformersmc.modmenu.api;

/** Compile-only stand-in for Mod Menu's interface of the same name. Not part of the jar. */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return screen -> null;
    }
}
