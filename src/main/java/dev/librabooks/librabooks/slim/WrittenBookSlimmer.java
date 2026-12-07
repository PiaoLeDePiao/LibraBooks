package dev.librabooks.librabooks.slim;

import com.mojang.logging.LogUtils;
import dev.librabooks.librabooks.LibraComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WrittenBookContent;
import org.slf4j.Logger;

/**
 * written_book 瘦身实现（1.21.1 组件化 API）：
 * 剥离 WRITTEN_BOOK_CONTENT 组件（正文），保留书名显示（CUSTOM_NAME），
 * 占位组件 = librabooks:book_id；正文存外部存储（整物品 NBT 快照）。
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
        if (stack.has(LibraComponents.LIBRA_ID.get())) {
            return false;
        }
        WrittenBookContent content = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content == null) {
            return false;
        }
        int size = content.title().raw().length();
        for (var page : content.pages()) {
            size += page.raw().length();
        }
        return size > minSizeBytes;
    }

    @Override
    public ItemStack strip(ItemStack stack) {
        CompoundTag full = stack.save(SlimService.registries(), new CompoundTag());
        String id = SlimService.store().put(full);

        ItemStack slim = stack.copy();
        WrittenBookContent content = slim.get(DataComponents.WRITTEN_BOOK_CONTENT);
        slim.remove(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content != null && !content.title().raw().isEmpty()) {
            slim.set(DataComponents.CUSTOM_NAME, Component.literal(content.title().raw()));
        }
        slim.set(LibraComponents.LIBRA_ID.get(), id);
        LOGGER.debug("[LibraBooks] 剥离书 {} 正文", id.substring(0, 12));
        return slim;
    }

    @Override
    public ItemStack hydrate(ItemStack stack) {
        String id = stack.get(LibraComponents.LIBRA_ID.get());
        if (id == null) {
            return stack;
        }
        CompoundTag full = SlimService.store().get(id);
        if (full == null) {
            LOGGER.warn("[LibraBooks] 书条目缺失，无法补全: {}", id);
            return stack;
        }
        ItemStack out = ItemStack.parseOptional(SlimService.registries(), full).orElse(null);
        if (out == null) {
            LOGGER.warn("[LibraBooks] 书条目解析失败，无法补全: {}", id);
            return stack;
        }
        out.setCount(stack.getCount());
        LOGGER.debug("[LibraBooks] 补全书 {} 正文", id.substring(0, 12));
        return out;
    }
}
