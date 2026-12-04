/*
 * SPDX-License-Identifier: LGPL-3.0-only
 */
package dev.isxander.debugify;

import dev.isxander.debugify.client.DebugifyClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(Debugify.MOD_ID)
public class DebugifyMod {
    public DebugifyMod(IEventBus modEventBus, ModContainer modContainer) {
        Debugify.onInitialize();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(DebugifyClient::onClientSetup);
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, DebugifyClient::createConfigScreen);
        }
    }
}