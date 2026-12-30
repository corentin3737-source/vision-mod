package fr.perso.vision;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisionMod implements ClientModInitializer {
    private static boolean showPlayers = false;
    private static boolean showOres = false;

    private final OreScanner scanner = new OreScanner();

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("vision", "main"));

        KeyMapping playersKey = register("key.vision.players", GLFW.GLFW_KEY_H, category);
        KeyMapping oresKey = register("key.vision.ores", GLFW.GLFW_KEY_J, category);
        KeyMapping filterKey = register("key.vision.filter", GLFW.GLFW_KEY_K, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (playersKey.consumeClick()) {
                showPlayers = !showPlayers;
                message(client, "Joueurs : " + (showPlayers ? "ON" : "OFF"));
            }
            while (oresKey.consumeClick()) {
                showOres = !showOres;
                scanner.reset();
                message(client, "Minerais : " + (showOres ? "ON" : "OFF"));
            }
            while (filterKey.consumeClick()) {
                scanner.nextFilter();
                message(client, "Filtre : " + scanner.filterName());
            }
            if (showOres) {
                scanner.tick(client);
            }
        });

        // Appele a chaque image, juste avant que le jeu dessine ses "gizmos".
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (client.level == null || client.player == null) {
                return;
            }
            if (showPlayers) {
                PlayerEsp.draw(client);
            }
            if (showOres) {
                scanner.draw();
            }
        });
    }

    private static KeyMapping register(String name, int key, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, category));
    }

    private static void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
