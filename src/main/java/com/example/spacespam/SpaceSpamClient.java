package com.example.spacespam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * While Space is physically held, press and release the jump key on
 * alternating game ticks. The game reads input once per tick, so this gives it
 * a fresh press every 2 ticks (the fastest rising edge it can see) instead of
 * one long held input.
 *
 * Runs at the START of every client tick, before the player reads input, so
 * OS key-repeat events that arrive between ticks get overwritten.
 *
 * Uses only GLFW for the physical key check, so it does not depend on
 * Minecraft's InputUtil/InputConstants signatures (which change between versions).
 */
public class SpaceSpamClient implements ClientModInitializer {
    private boolean pressPhase = false;
    private boolean spamming = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        if (mc.player == null) {
            reset();
            return;
        }

        long window = GLFW.glfwGetCurrentContext();
        boolean held = window != 0L
                && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
        KeyMapping jump = mc.options.keyJump;

        if (held && mc.screen == null) {
            spamming = true;
            pressPhase = !pressPhase;
            jump.setDown(pressPhase);
        } else if (spamming) {
            reset();
            jump.setDown(held && mc.screen == null);
        }
    }

    private void reset() {
        spamming = false;
        pressPhase = false;
    }
}
