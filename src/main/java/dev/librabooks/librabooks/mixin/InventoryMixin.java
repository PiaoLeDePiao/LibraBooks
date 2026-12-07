package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 玩家背包写入（setItem 与主副手 setItemSlot）：补全。
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 1)
    private ItemStack librabooks$hydrateOnSetItem(int slot, ItemStack stack) {
        return SlimService.transformOnPlayerSide(stack);
    }

    @ModifyArg(method = "setItemSlot", at = @At(value = "HEAD"), index = 1)
    private ItemStack librabooks$hydrateOnSetItemSlot(EquipmentSlot slot, ItemStack stack) {
        return SlimService.transformOnPlayerSide(stack);
    }
}
