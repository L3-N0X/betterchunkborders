package de.lenox.gametest;

import de.lenox.client.config.ConfigScreenProvider;
import de.lenox.client.config.ModConfig;
import de.lenox.client.config.Preset;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Smoke test for new Minecraft versions: creates a world, renders chunk borders (which applies the
 * ChunkBorderRenderer mixin) with a few presets, and opens the YACL config screen.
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
        }

        context.setScreen(() -> ConfigScreenProvider.INSTANCE.createScreen(new TitleScreen()));
        context.waitTicks(10);
        context.takeScreenshot("bcb-config-screen");
        context.setScreen(TitleScreen::new);
    }
}
