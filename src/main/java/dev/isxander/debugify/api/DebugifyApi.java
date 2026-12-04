/*
 * SPDX-License-Identifier: LGPL-3.0-only
 */
package dev.isxander.debugify.api;

import java.util.Map;
import java.util.Set;

public interface DebugifyApi {
    // Fixes to disable, e.g. MC-577
    default String[] getDisabledFixes() {
        return new String[0];
    }

    // Other mods and the fixes they disable
    default Map<String, Set<String>> getProvidedDisabledFixes() {
        return Map.of();
    }
}
