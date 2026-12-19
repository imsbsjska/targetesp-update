package ru.example.targetesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class TargetEspClient implements ClientModInitializer {
    public static final String MOD_ID = "targetesp";

    private static KeyMapping openSettingsKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        MenuShader.init();

        // Подмена обычного главного меню на меню с шейдером
        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen.getClass() == TitleScreen.class) {
                client.setScreenAndShow(new ShaderTitleScreen());
            }
        });

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openSettingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.targetesp.open", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) {
                TargetEsp.setTarget(living);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TargetEsp.tick();
            while (openSettingsKey.consumeClick()) {
                client.setScreenAndShow(new SettingsScreen());
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "target_esp"),
                (graphics, deltaTracker) -> TargetEsp.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false)));
    }
}
