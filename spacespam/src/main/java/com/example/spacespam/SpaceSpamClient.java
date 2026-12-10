package com.example.spacespam;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * While the physical spacebar is held, re-presses the jump key every 30 ms
 * instead of sending one single held input.
 */
public class SpaceSpamClient implements ClientModInitializer {
    private static final long INTERVAL_MS = 30;

    private final ScheduledExecutorService executor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "SpaceSpam");
                t.setDaemon(true);
                return t;
            });

    private boolean pulseState = false;
    private boolean wasSpamming = false;

    @Override
    public void onInitializeClient() {
        executor.scheduleAtFixedRate(this::pulse, 1000, INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void pulse() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getWindow() == null) return;

        long window = mc.getWindow().getHandle();
        boolean physicallyHeld = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_SPACE);
        boolean active = physicallyHeld && mc.currentScreen == null && mc.player != null;

        if (active) {
            pulseState = !pulseState;
            boolean down = pulseState;
            wasSpamming = true;
            mc.execute(() -> {
                KeyBinding jump = mc.options.jumpKey;
                InputUtil.Key key = InputUtil.fromTranslationKey(jump.getBoundKeyTranslationKey());
                KeyBinding.setKeyPressed(key, down);
                if (down) KeyBinding.onKeyPressed(key); // registers a fresh press each pulse
            });
        } else if (wasSpamming) {
            // Space released: hand control back to normal input handling.
            wasSpamming = false;
            pulseState = false;
            mc.execute(() -> {
                KeyBinding jump = mc.options.jumpKey;
                InputUtil.Key key = InputUtil.fromTranslationKey(jump.getBoundKeyTranslationKey());
                KeyBinding.setKeyPressed(key, false);
            });
        }
    }
}
