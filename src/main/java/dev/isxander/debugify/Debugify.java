// SPDX-License-Identifier: LGPL-3.0-only
package dev.isxander.debugify;

import dev.isxander.debugify.api.DebugifyApi;
import dev.isxander.debugify.config.DebugifyConfig;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.BugFixData;
import dev.isxander.debugify.mixinplugin.DebugifyErrorHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixins;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Debugify {
    public static final String MOD_ID = "neobugify";

    public static final Logger LOGGER = LoggerFactory.getLogger("NeoBugify");
    public static final DebugifyConfig CONFIG = new DebugifyConfig();

    private static final Map<String, DebugifyApi> APIS = new ConcurrentHashMap<>();

    private static String version;

    /**
     * Called from mixin plugin to manage
     * disabled bug fixes
     */
    public static void onPreInitialize() {
        CONFIG.preload();
        Mixins.registerErrorHandlerClass(DebugifyErrorHandler.class.getName());
    }

    public static void onInitialize() {
        List<String> enabledBugs = CONFIG.getBugFixes().entrySet()
                .stream()
                .filter(Map.Entry::getValue)
                .map(entry -> entry.getKey().bugId())
                .toList();
        LOGGER.info("Enabled {} bug fixes: {}", enabledBugs.size(), enabledBugs);
        LOGGER.info("NeoBugify initialized");
    }

    public static BugFix.Env getEnv() {
        return FMLEnvironment.dist == Dist.CLIENT ? BugFix.Env.CLIENT : BugFix.Env.SERVER;
    }

    public static boolean isModLoaded(String id) {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(id);
    }

    public static String getModName(String id) {
        ModList modList = ModList.get();
        if (modList == null) return id;
        return modList.getModContainerById(id)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(id);
    }

    public static Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static String getVersion() {
        if (version == null) {
            ModList modList = ModList.get();
            version = modList == null ? "unknown" : modList.getModContainerById(MOD_ID)
                    .map(container -> container.getModInfo().getVersion().toString())
                    .orElse("unknown");
        }
        return version;
    }

    // Register an API and apply its conflicts
    public static void registerApi(String modId, DebugifyApi api) {
        APIS.put(modId, api);
        applyApi(modId, api);
    }

    public static void applyRegisteredApis() {
        APIS.forEach(Debugify::applyApi);
    }

    private static void applyApi(String modId, DebugifyApi api) {
        for (String bugId : api.getDisabledFixes()) {
            BugFixData.registerApiConflict(modId, bugId);
        }

        api.getProvidedDisabledFixes().forEach((otherModId, bugs) -> {
            if (isModLoaded(otherModId)) {
                bugs.forEach(bugId -> BugFixData.registerApiConflict(otherModId, bugId));
            }
        });
    }
}
