package com.example.spacespam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/**
 * While the jump key is physically held, press and release it on alternating
 * game ticks. The game reads input once per tick, so this gives it a fresh
 * press every 2 ticks (the fastest rising edge it can see) instead of one
 * long held input.
 *
 * Runs at the START of every client tick, before the player reads input, so
 * OS key-repeat events that arrive between ticks get overwritten.
 */
public class SpaceSpamClient implements ClientModInitializer {
    private boolean pressPhase = false;
    private boolean spamming = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.getWindow() == null) {
            reset();
            return;
        }

        KeyBinding jump = mc.options.jumpKey;
        InputUtil.Key key = InputUtil.fromTranslationKey(jump.getBoundKeyTranslationKey());
        boolean held = key.getCategory() == InputUtil.Type.KEYSYM
                && InputUtil.isKeyPressed(mc.getWindow().getHandle(), key.getCode());

        if (held && mc.currentScreen == null) {
            spamming = true;
            pressPhase = !pressPhase;
            KeyBinding.setKeyPressed(key, pressPhase);
            if (pressPhase) {
                KeyBinding.onKeyPressed(key); // counts as a new press for wasPressed() users
            }
        } else if (spamming) {
            reset();
            // Hand control back: if still held with a screen open, normal input resumes.
            KeyBinding.setKeyPressed(key, held && mc.currentScreen == null);
        }
    }

    private void reset() {
        spamming = false;
        pressPhase = false;
    }
}
