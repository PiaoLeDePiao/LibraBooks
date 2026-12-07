package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 箱子类容器（SimpleContainer 有实现体的 setItem）写入：剥离。
 * 末影箱与合成格在 SlimService 中豁免。
 */
@Mixin(SimpleContainer.class)
public abstract class SimpleContainerMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 1)
    private ItemStack librabooks$stripOnSetItem(int slot, ItemStack stack) {
        return SlimService.transformOnSharedContainer((SimpleContainer) (Object) this, stack);
    }
}
