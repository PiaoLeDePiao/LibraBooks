package dev.librabooks.librabooks.mixin;

import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 玩家丢弃（含死亡掉落经过 drop）剥离兜底。
 */
@Mixin(Player.class)
public abstract class PlayerDropMixin {

    @ModifyArg(method = "drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(value = "HEAD"), index = 0)
    private ItemStack librabooks$stripDrop(ItemStack stack, boolean includeThrowerName) {
        return SlimService.stripForShared(stack);
    }
}
