package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 展示框展示的书剥离（随实体同步是共享路径）。
 */
@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripFrameItem(ItemStack stack) {
        return SlimService.stripForShared(stack);
    }
}
