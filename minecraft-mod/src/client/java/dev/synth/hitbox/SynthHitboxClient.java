package dev.synth.hitbox;

import net.fabricmc.api.ClientModInitializer;

public final class SynthHitboxClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SynthConfig.load();
        System.out.println("[Synth Hitbox] Client initialized. Settings loaded from config.");
    }
}
