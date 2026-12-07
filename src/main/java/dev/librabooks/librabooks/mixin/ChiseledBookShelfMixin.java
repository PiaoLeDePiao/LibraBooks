package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 雕文书架：放入剥离、取出补全（书架用私有数组，不走 Container）。
 */
@Mixin(ChiseledBookShelfBlockEntity.class)
public abstract class ChiseledBookShelfMixin {

    @ModifyArg(method = "addBook", at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripAdd(ItemStack stack) {
        return SlimService.stripForShared(stack);
    }

    @Redirect(method = "removeBook", at = @At(value = "RETURN"))
    private ItemStack librabooks$hydrateRemove(ItemStack original) {
        return SlimService.hydrateForPlayer(original);
    }
}
