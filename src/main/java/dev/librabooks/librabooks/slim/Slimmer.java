package dev.librabooks.librabooks.slim;

import net.minecraft.world.item.ItemStack;

/**
 * 大 NBT 物品瘦身器接口（通用框架）。
 * 书是第一个实现；未来可扩展地图、潜影盒等。
 */
public interface Slimmer {

    /** 该物品是否需要瘦身（阈值、类型、是否已处理）。 */
    boolean shouldSlim(ItemStack stack);

    /** 返回瘦身后的物品（不修改原物品）。 */
    ItemStack strip(ItemStack stack);

    /** 返回补全后的物品；无法补全时返回原物品。 */
    ItemStack hydrate(ItemStack stack);
}
