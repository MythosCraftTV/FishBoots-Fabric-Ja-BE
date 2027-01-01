package net.flyingfishboots;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class BootsCheck {
    private static final String TAG = "flying_fish_boots";

    private BootsCheck() {
    }

    public static boolean isWearing(Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (!boots.is(Items.LEATHER_BOOTS)) {
            return false;
        }
        CustomData data = boots.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBooleanOr(TAG, false);
    }
}
