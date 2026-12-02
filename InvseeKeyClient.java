package de.invseekey;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

public class InvseeKeyClient implements ClientModInitializer {

    private static KeyBinding invseeKey;

    public static KeyBinding getKeyBinding() {
        return invseeKey;
    }

    @Override
    public void onInitializeClient() {
        InvseeConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("invseekey", "main"));

        // Standardmäßig unbelegt – Taste unter Optionen > Steuerung oder im Mod-Menu-Menü festlegen.
        invseeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.invseekey.invsee",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (invseeKey.wasPressed()) {
                runInvsee(client);
            }
        });
    }

    private static void runInvsee(MinecraftClient client) {
        if (client.player == null || client.world == null || client.player.networkHandler == null) {
            return;
        }

        InvseeConfig cfg = InvseeConfig.get();
        AbstractClientPlayerEntity target = cfg.requireLookAt
                ? findLookedAt(client, cfg.maxDistance)
                : findNearest(client, cfg.maxDistance);

        if (target == null) {
            String key = cfg.requireLookAt ? "message.invseekey.no_look" : "message.invseekey.none";
            client.player.sendMessage(Text.translatable(key), true);
            return;
        }

        client.player.networkHandler.sendChatCommand("invsee " + target.getName().getString());
    }

    /** Nächster Spieler innerhalb von maxDistance Blöcken. */
    private static AbstractClientPlayerEntity findNearest(MinecraftClient client, double maxDistance) {
        AbstractClientPlayerEntity nearest = null;
        double best = maxDistance * maxDistance;

        for (AbstractClientPlayerEntity other : client.world.getPlayers()) {
            if (other == client.player || other.isSpectator()) {
                continue;
            }
            double dist = other.squaredDistanceTo(client.player);
            if (dist < best) {
                best = dist;
                nearest = other;
            }
        }
        return nearest;
    }

    /** Spieler, auf den du gerade zielst (Blickstrahl), bis maxDistance Blöcke. Blöcke dazwischen werden ignoriert. */
    private static AbstractClientPlayerEntity findLookedAt(MinecraftClient client, double maxDistance) {
        Vec3d eye = client.player.getEyePos();
        Vec3d end = eye.add(client.player.getRotationVec(1.0F).multiply(maxDistance));

        AbstractClientPlayerEntity found = null;
        double bestDist = Double.MAX_VALUE;

        for (AbstractClientPlayerEntity other : client.world.getPlayers()) {
            if (other == client.player || other.isSpectator()) {
                continue;
            }
            Optional<Vec3d> hit = other.getBoundingBox().expand(0.1).raycast(eye, end);
            if (hit.isPresent()) {
                double dist = eye.squaredDistanceTo(hit.get());
                if (dist < bestDist) {
                    bestDist = dist;
                    found = other;
                }
            }
        }
        return found;
    }
}
