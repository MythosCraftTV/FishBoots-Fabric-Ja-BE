package net.flyingfishboots;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SwimBoost {
    private static final Identifier ID =
            Identifier.fromNamespaceAndPath(FlyingFishBoots.MOD_ID, "swim_boost");
    private static final double BONUS = 0.5D;

    private SwimBoost() {
    }

    public static void update(ServerPlayer player, boolean equipped) {
        AttributeInstance attribute = player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (attribute == null) {
            return;
        }
        boolean active = attribute.hasModifier(ID);
        if (equipped && !active) {
            attribute.addTransientModifier(
                    new AttributeModifier(ID, BONUS, AttributeModifier.Operation.ADD_VALUE));
        } else if (!equipped && active) {
            attribute.removeModifier(ID);
        }
    }
}
