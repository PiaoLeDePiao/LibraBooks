package dev.librabooks.librabooks;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * LibraBooks 自定义数据组件注册。
 */
public final class LibraComponents {

    public static final DeferredRegister.DataComponents REGISTRAR =
            DeferredRegister.createDataComponents(LibraBooks.MODID);

    /** 占位书标签：正文外置后的书 ID（SHA-256）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> LIBRA_ID =
            REGISTRAR.register("book_id",
                    () -> DataComponentType.<String>builder().persistent(Codec.STRING).build());

    private LibraComponents() {
    }
}
