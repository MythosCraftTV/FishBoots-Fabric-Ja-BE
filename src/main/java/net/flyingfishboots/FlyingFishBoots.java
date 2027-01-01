package net.flyingfishboots;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;

public final class FlyingFishBoots implements ModInitializer {
    public static final String MOD_ID = "flyingfishboots";

    @Override
    public void onInitialize() {
        CatapultHandler catapult = new CatapultHandler();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                boolean equipped = BootsCheck.isWearing(player);
                SwimBoost.update(player, equipped);
                catapult.tick(player, equipped);
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof ServerPlayer player
                        && source.is(DamageTypeTags.IS_FALL)
                        && catapult.isFallProtected(player)));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                catapult.forget(handler.getPlayer().getUUID()));

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> catapult.clear());
    }
}
