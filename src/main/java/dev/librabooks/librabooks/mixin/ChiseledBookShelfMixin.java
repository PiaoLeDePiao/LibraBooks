package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 雕文书架（1.21.1 实现 Container，不走 SimpleContainer）：放入剥离、取出补全。
 */
@Mixin(ChiseledBookShelfBlockEntity.class)
public abstract class ChiseledBookShelfMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 1)
    private ItemStack librabooks$stripOnSetItem(int slot, ItemStack stack) {
        return SlimService.stripForShared(stack);
    }

    @Inject(method = "removeItem", at = @At(value = "RETURN"))
    private void librabooks$hydrateOnRemoveItem(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(SlimService.hydrateForPlayer(cir.getReturnValue()));
    }
}
