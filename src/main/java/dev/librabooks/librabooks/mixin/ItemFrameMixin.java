package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 展示框展示的书剥离（随实体同步是共享路径）。
 * 主路径双参 setItem(ItemStack, boolean)；单参重载内部转调双参，双注入幂等兜底。
 */
@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin {

    @ModifyArg(method = "setItem(Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripSetItem(ItemStack stack, boolean update) {
        return SlimService.stripForShared(stack);
    }

    @ModifyArg(method = "setItem(Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripSetItemSimple(ItemStack stack) {
        return SlimService.stripForShared(stack);
    }
}
