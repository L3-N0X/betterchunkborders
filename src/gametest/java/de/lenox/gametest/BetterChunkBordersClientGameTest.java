package de.lenox.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import de.lenox.client.config.ConfigScreenProvider;
import de.lenox.client.config.ModConfig;
import de.lenox.client.config.Preset;
import dev.isxander.yacl3.gui.YACLScreen;
import java.util.Arrays;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Smoke test for new Minecraft versions: creates a world, renders chunk borders (which applies the
 * ChunkBorderRenderer mixin) with a few presets, opens the config screen via the client command, the keybind and directly.
 * Note: gizmos (chunk border lines) are not captured in gametest screenshots, so watch the window instead.
 */
@SuppressWarnings("UnstableApiUsage")
public class BetterChunkBordersClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            context.getInput().lookAt(30f, 30f);
            context.runOnClient(client -> client.debugEntries.setStatus(DebugScreenEntries.CHUNK_BORDERS, DebugScreenEntryStatus.ALWAYS_ON));

            for (Preset preset : Preset.values()) {
                context.runOnClient(client -> preset.applyTo(ModConfig.getINSTANCE()));
                context.waitTicks(10);
            }

            context.setScreen(() -> new ChatScreen("", false));
            context.getInput().typeChars("/betterchunkborders");
            context.getInput().pressKey(InputConstants.KEY_RETURN);
            context.waitForScreen(YACLScreen.class);
            context.waitTicks(5);
            if (!context.computeOnClient(client -> client.gui.screen() instanceof YACLScreen)) {
                throw new AssertionError("Config screen did not stay open after /betterchunkborders");
            }
            context.setScreen(() -> null);

            context.runOnClient(client -> Preset.VANILLA.applyTo(ModConfig.getINSTANCE()));
            context.setScreen(() -> new ChatScreen("", false));
            context.getInput().typeChars("/betterchunkborders preset white_grid");
            context.getInput().pressKey(InputConstants.KEY_RETURN);
            context.waitTicks(5);
            if (context.computeOnClient(client -> ModConfig.getINSTANCE().getGridSpacing()) != 4) { // Vanilla uses 2, White Grid uses 4
                throw new AssertionError("/betterchunkborders preset white_grid did not apply the preset");
            }

            KeyMapping openConfigKey = context.computeOnClient(client -> Arrays.stream(client.options.keyMappings)
                    .filter(mapping -> mapping.getName().equals("key.betterchunkborders.open_config"))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Open config key mapping is not registered")));
            if (!openConfigKey.isUnbound()) {
                throw new AssertionError("Open config key mapping should be unbound by default");
            }
            context.runOnClient(client -> {
                openConfigKey.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_J));
                KeyMapping.resetMapping();
            });
            context.getInput().pressKey(openConfigKey);
            context.waitForScreen(YACLScreen.class);
            context.setScreen(() -> null);
            context.runOnClient(client -> {
                openConfigKey.setKey(InputConstants.UNKNOWN);
                KeyMapping.resetMapping();
            });
        }

        context.setScreen(() -> ConfigScreenProvider.INSTANCE.createScreen(new TitleScreen()));
        context.waitTicks(10);
        context.takeScreenshot("bcb-config-screen");
        context.setScreen(TitleScreen::new);
    }
}
