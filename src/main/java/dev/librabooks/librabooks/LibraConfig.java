package dev.librabooks.librabooks;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 配置。注册期只注册 SPEC（硬编码默认值），读取全部发生在运行期。
 */
public final class LibraConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MIN_SIZE_BYTES;
    public static final ModConfigSpec.IntValue LRU_CACHE_SIZE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MIN_SIZE_BYTES = builder
                .comment("书正文长度阈值（字符数），正文超过该值的书进入共享存储时才剥离正文")
                .defineInRange("minSizeBytes", 256, 0, Integer.MAX_VALUE);
        LRU_CACHE_SIZE = builder
                .comment("正文 LRU 缓存条目数")
                .defineInRange("lruCacheSize", 64, 1, 4096);
        SPEC = builder.build();
    }

    private LibraConfig() {
    }
}
