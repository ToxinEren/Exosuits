package com.toxineren.exoframes.core.module;

import java.util.Objects;

/**
 * Un modulo montato su un pezzo, e se li' funziona adesso ({@code FrameRules.moduleWorks}): in ordine e con l'energia
 * normale (design moduli §5.1, §5.3). Un modulo che funziona puo' essere spento dal giocatore: qui non si vede.
 */
public record MountedModule(ModuleType type, boolean works) {

    public MountedModule {
        Objects.requireNonNull(type, "type");
    }
}
