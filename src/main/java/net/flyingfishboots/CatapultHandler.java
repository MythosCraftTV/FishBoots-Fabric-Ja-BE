package net.flyingfishboots;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class CatapultHandler {
    private static final double UPWARD = 0.75D;
    private static final double FORWARD = 0.62D;
    private static final int COOLDOWN_TICKS = 12;
    private static final int ARM_AFTER_SUBMERGED_TICKS = 3;
    private static final int PROTECTION_MAX_TICKS = 80;

    private final Map<UUID, CatapultState> states = new HashMap<>();

    public void tick(ServerPlayer player, boolean equipped) {
        UUID id = player.getUUID();
        if (!equipped || !player.isAlive() || player.isSpectator()) {
            states.remove(id);
            return;
        }

        CatapultState state = states.computeIfAbsent(id, key -> new CatapultState(player.getY()));
        boolean submerged = player.isUnderWater();
        double rise = player.getY() - state.lastY;

        if (state.cooldown > 0) {
            state.cooldown--;
        }
        updateProtection(player, state);

        if (submerged) {
            state.submergedTicks++;
            if (state.submergedTicks >= ARM_AFTER_SUBMERGED_TICKS) {
                state.armed = true;
            }
        } else {
            state.submergedTicks = 0;
        }

        boolean surfaced = state.wasSubmerged && !submerged && player.isInWater();
        boolean goingUp = player.getLastClientInput().jump() || rise > 0.08D;
        boolean blocked = player.getAbilities().flying || player.isPassenger()
                || player.isFallFlying();

        if (surfaced && goingUp && !blocked && state.armed && state.cooldown == 0) {
            launch(player, state);
        }

        state.wasSubmerged = submerged;
        state.lastY = player.getY();
    }

    private void launch(ServerPlayer player, CatapultState state) {
        double yaw = Math.toRadians(player.getYRot());
        Vec3 velocity = new Vec3(-Math.sin(yaw) * FORWARD, UPWARD, Math.cos(yaw) * FORWARD);

        player.setDeltaMovement(velocity);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        player.resetFallDistance();

        state.armed = false;
        state.cooldown = COOLDOWN_TICKS;
        state.fallProtected = true;
        state.airTicks = 0;
        state.launchY = player.getY();
    }

    private void updateProtection(ServerPlayer player, CatapultState state) {
        if (!state.fallProtected) {
            return;
        }
        state.airTicks++;
        boolean landed = state.airTicks > 5 && (player.onGround() || player.isInWater());
        if (landed || state.airTicks > PROTECTION_MAX_TICKS) {
            state.fallProtected = false;
            player.resetFallDistance();
        }
    }

    public boolean isFallProtected(ServerPlayer player) {
        CatapultState state = states.get(player.getUUID());
        return state != null && state.fallProtected && player.getY() >= state.launchY - 2.0D;
    }

    public void forget(UUID id) {
        states.remove(id);
    }

    public void clear() {
        states.clear();
    }
}
