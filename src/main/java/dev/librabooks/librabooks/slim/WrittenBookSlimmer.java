package dev.librabooks.librabooks.slim;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import org.slf4j.Logger;

/**
 * written_book 瘦身实现：剥离 pages 等正文标签，保留 title/author 等展示标签。
 */
public class WrittenBookSlimmer implements Slimmer {

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int DEFAULT_MIN_SIZE = 256;

    private final int minSizeBytes;

    public WrittenBookSlimmer(int minSizeBytes) {
        this.minSizeBytes = minSizeBytes;
    }

    @Override
    public boolean shouldSlim(ItemStack stack) {
        if (!(stack.getItem() instanceof WrittenBookItem)) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || tag.contains(SlimService.LIBRA_TAG)) {
            return false;
        }
        return tag.toString().length() > minSizeBytes;
    }

    @Override
    public ItemStack strip(ItemStack stack) {
        CompoundTag full = stack.getTag().copy();
        String id = SlimService.store().put(full);

        ItemStack slim = stack.copy();
        CompoundTag slimTag = slim.getOrCreateTag();
        slimTag.remove("pages");
        slimTag.remove("filtered_pages");
        slimTag.remove("filtered_title");
        slimTag.put(SlimService.LIBRA_TAG, SlimService.makeIdTag(id));
        LOGGER.debug("[LibraBooks] 剥离书 {} 正文", id.substring(0, 12));
        return slim;
    }

    @Override
    public ItemStack hydrate(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return stack;
        }
        String id = tag.getCompound(SlimService.LIBRA_TAG).getString(SlimService.ID_KEY);
        if (id.isEmpty()) {
            return stack;
        }
        CompoundTag full = SlimService.store().get(id);
        if (full == null) {
            LOGGER.warn("[LibraBooks] 书条目缺失，无法补全: {}", id);
            return stack;
        }
        ItemStack out = stack.copy();
        out.setTag(full.copy());
        LOGGER.debug("[LibraBooks] 补全书 {} 正文", id.substring(0, 12));
        return out;
    }
}
