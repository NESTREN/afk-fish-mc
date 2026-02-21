package dev.afkfish;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class AfkFishClient implements ClientModInitializer {
    private static final String KEY_CATEGORY = "category.afk-fish.main";
    private static final String KEY_TOGGLE = "key.afk-fish.toggle";

    private static KeyBinding toggleKey;

    private boolean running;
    private int recastCooldown;
    private boolean waitedForBobberSplash;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                KEY_TOGGLE,
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        while (toggleKey.wasPressed()) {
            running = !running;
            sendState(client, running ? "msg.afk-fish.started" : "msg.afk-fish.stopped");
            recastCooldown = 0;
            waitedForBobberSplash = false;
        }

        if (!running && shouldAutoStart(client)) {
            running = true;
            sendState(client, "msg.afk-fish.auto_started");
        }

        if (running) {
            tickFishing(client);
        }
    }

    private boolean shouldAutoStart(MinecraftClient client) {
        AfkFishConfig config = AfkFishConfig.get();
        if (!config.autoStartNearWater) {
            return false;
        }
        if (!isHoldingRod(client)) {
            return false;
        }
        return hasWaterNearby(client, config.scanRadius);
    }

    private void tickFishing(MinecraftClient client) {
        if (!isHoldingRod(client)) {
            running = false;
            sendState(client, "msg.afk-fish.no_rod");
            return;
        }

        if (recastCooldown > 0) {
            recastCooldown--;
            return;
        }

        FishingBobberEntity bobber = client.player.fishHook;
        if (bobber == null) {
            cast(client);
            waitedForBobberSplash = false;
            recastCooldown = Math.max(2, AfkFishConfig.get().recastDelayTicks);
            return;
        }

        if (didFishBite(bobber) && !waitedForBobberSplash) {
            reelIn(client);
            waitedForBobberSplash = true;
            recastCooldown = Math.max(2, AfkFishConfig.get().recastDelayTicks);
        }
    }

    private void cast(MinecraftClient client) {
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    private void reelIn(MinecraftClient client) {
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean didFishBite(FishingBobberEntity bobber) {
        return bobber.getVelocity().y < -0.05 && bobber.isTouchingWater();
    }

    private boolean isHoldingRod(MinecraftClient client) {
        ItemStack main = client.player.getMainHandStack();
        return main.getItem() instanceof FishingRodItem;
    }

    private boolean hasWaterNearby(MinecraftClient client, int radius) {
        BlockPos center = client.player.getBlockPos();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = center.add(x, y, z);
                    BlockState state = client.world.getBlockState(pos);
                    if (!state.getFluidState().isEmpty()) {
                        return true;
                    }
                }
            }
        }

        HitResult crosshair = client.crosshairTarget;
        if (crosshair != null && crosshair.getType() == HitResult.Type.BLOCK) {
            Vec3d p = crosshair.getPos();
            BlockPos pos = BlockPos.ofFloored(p);
            return !client.world.getBlockState(pos).getFluidState().isEmpty()
                    || !client.world.getBlockState(pos.offset(Direction.DOWN)).getFluidState().isEmpty();
        }

        return false;
    }

    private void sendState(MinecraftClient client, String key) {
        if (!AfkFishConfig.get().showActionBarState) {
            return;
        }
        client.player.sendMessage(Text.translatable(key), true);
    }
}
