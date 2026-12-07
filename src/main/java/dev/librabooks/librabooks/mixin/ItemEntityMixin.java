package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 一切掉落物生成路径（丢弃/容器破坏/loot/命令）统一剥离。
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @ModifyArg(method = "setItem", at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripItem(ItemStack stack) {
        return SlimService.stripForShared(stack);
    }
}
