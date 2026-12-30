package com.efsane.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EfsaneClient implements ClientModInitializer {
    public static final Set<UUID> DANCING = new HashSet<>();

    @Override
    public void onInitializeClient() {
        EfsaneMod.openBook = () -> MinecraftClient.getInstance().setScreen(new AnimatedBookScreen());
        EntityRendererRegistry.register(EfsaneMod.FATIH, FatihRenderer::new);

        String[] names = {"ates", "sicra", "goz", "lazer", "dans"};
        int[] codes = {GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_H};
        KeyBinding[] keys = new KeyBinding[names.length];
        for (int i = 0; i < names.length; i++) {
            keys[i] = KeyBindingHelper.registerKeyBinding(
                    new KeyBinding("key.efsane." + names[i], codes[i], "category.efsane"));
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (int i = 0; i < names.length; i++) {
                while (keys[i].wasPressed()) {
                    if (client.player != null) ClientPlayNetworking.send(EfsaneMod.id(names[i]), PacketByteBufs.create());
                }
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(EfsaneMod.id("dans_durum"), (client, handler, buf, sender) -> {
            UUID id = buf.readUuid();
            boolean dancing = buf.readBoolean();
            client.execute(() -> {
                if (dancing) DANCING.add(id); else DANCING.remove(id);
                if (client.player != null && client.player.getUuid().equals(id)) {
                    client.options.setPerspective(dancing ? Perspective.THIRD_PERSON_FRONT : Perspective.FIRST_PERSON);
                }
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> DANCING.clear());
    }
}
