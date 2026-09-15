package de.lenox.client

import com.mojang.blaze3d.platform.InputConstants
import de.lenox.client.config.ConfigScreenProvider
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.resources.Identifier

object BetterChunkBordersClient : ClientModInitializer {
    private val CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("betterchunkborders", "main"))

    // Unbound by default, players can assign a key in Options > Controls > Key Binds
    private val openConfigKey = KeyMappingHelper.registerKeyMapping(
        KeyMapping(
            "key.betterchunkborders.open_config",
            InputConstants.UNKNOWN.value,
            CATEGORY
        )
    )

    override fun onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            while (openConfigKey.consumeClick()) {
                client.gui.setScreen(ConfigScreenProvider.createScreen(client.gui.screen()))
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("betterchunkborders").executes { context ->
                    val client = context.source.client
                    // The chat screen closes itself after running the command, so open the config screen afterwards
                    client.schedule(Runnable {
                        client.gui.setScreen(ConfigScreenProvider.createScreen(null))
                    })
                    1
                }
            )
        }
    }
}
