package dev.librabooks.librabooks.slim;

import com.mojang.logging.LogUtils;
import dev.librabooks.librabooks.store.BookStore;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.List;

/**
 * 瘦身服务：全服单例入口。
 * 服务端初始化后 store 非空；物理客户端 store 为 null，一切操作跳过。
 */
public final class SlimService {

    public static final String LIBRA_TAG = "librabooks";
    public static final String ID_KEY = "id";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<Slimmer> SLIMMERS = List.of(new WrittenBookSlimmer(WrittenBookSlimmer.DEFAULT_MIN_SIZE));

    private static volatile BookStore store = null;

    private SlimService() {
    }

    /** 服务端启动时调用（world 目录）。 */
    public static void init(Path worldDir) {
        store = new BookStore(worldDir, 64);
    }

    public static BookStore store() {
        return store;
    }

    public static CompoundTag makeIdTag(String id) {
        CompoundTag tag = new CompoundTag();
        tag.putString(ID_KEY, id);
        return tag;
    }

    /**
     * 容器写入分派：玩家侧（背包）补全；共享侧（箱子类）剥离。
     */
    public static ItemStack transformForContainer(Container container, ItemStack stack) {
        if (store == null || stack.isEmpty()) {
            return stack;
        }
        if (container instanceof Inventory) {
            return hydrate(stack);
        }
        if (container instanceof SimpleContainer
                && !(container instanceof PlayerEnderChestContainer)
                && !(container instanceof TransientCraftingContainer)) {
            return strip(stack);
        }
        return stack;
    }

    /** 共享路径（掉落物/展示框/雕文书架存入）一律剥离。 */
    public static ItemStack stripForShared(ItemStack stack) {
        if (store == null || stack.isEmpty()) {
            return stack;
        }
        return strip(stack);
    }

    /** 玩家路径（雕文书架取书）补全。 */
    public static ItemStack hydrateForPlayer(ItemStack stack) {
        if (store == null || stack.isEmpty()) {
            return stack;
        }
        return hydrate(stack);
    }

    private static ItemStack strip(ItemStack stack) {
        for (Slimmer slim : SLIMMERS) {
            if (slim.shouldSlim(stack)) {
                return slim.strip(stack);
            }
        }
        return stack;
    }

    private static ItemStack hydrate(ItemStack stack) {
        for (Slimmer slim : SLIMMERS) {
            ItemStack hydrated = slim.hydrate(stack);
            if (hydrated != stack) {
                return hydrated;
            }
        }
        return stack;
    }
}
