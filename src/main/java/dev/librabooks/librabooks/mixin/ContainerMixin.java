package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 所有容器写入的必经点：玩家背包补全，箱子类容器剥离。
 */
@Mixin(Container.class)
public interface ContainerMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 1)
    default ItemStack librabooks$transformSetItem(int slot, ItemStack stack) {
        return SlimService.transformForContainer((Container) this, stack);
    }
}
