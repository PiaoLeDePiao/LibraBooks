package dev.librabooks.librabooks.store;

import com.mojang.logging.LogUtils;
import dev.librabooks.librabooks.LibraConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 书正文外部存储。
 * 条目寻址 = 完整物品 NBT 的 SHA-256（内容不可变，同书多副本自动去重）。
 * 单条目文件 = GZip 压缩 NBT，原子写（tmp + rename）。
 * 目录布局：&lt;world&gt;/data/librabooks/&lt;id[0:2]&gt;/&lt;id[2:]&gt;.nbt
 */
public class BookStore {

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String DIR_NAME = "librabooks";

    private final Path root;
    private final LinkedHashMap<String, CompoundTag> cache;
    private final MessageDigest digest;

    public BookStore(Path worldDir) {
        this.root = worldDir.resolve("data").resolve(DIR_NAME);
        this.cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CompoundTag> eldest) {
                return size() > LibraConfig.LRU_CACHE_SIZE.get();
            }
        };
        try {
            this.digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
        try {
            Files.createDirectories(root);
            LOGGER.info("[LibraBooks] 书存储目录: {}", root.toAbsolutePath());
        } catch (IOException e) {
            LOGGER.error("[LibraBooks] 无法创建书存储目录 {}", root, e);
        }
    }

    /** 存入正文，返回内容寻址 id（已存在则跳过写盘）。 */
    public String put(Tag fullTag) {
        if (!(fullTag instanceof CompoundTag compound)) {
            LOGGER.warn("[LibraBooks] 非 CompoundTag 正文，跳过");
            return hash(fullTag);
        }
        String id = hash(fullTag);
        Path file = fileFor(id);
        if (!Files.exists(file)) {
            Path tmp = file.resolveSibling(file.getFileName().toString() + ".tmp");
            try {
                Files.createDirectories(file.getParent());
                NbtIo.writeCompressed(compound, tmp);
                try {
                    Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file);
                }
                LOGGER.debug("[LibraBooks] 新书条目 {}", id);
            } catch (IOException e) {
                LOGGER.error("[LibraBooks] 写入书条目失败 {}", id, e);
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                }
            }
        }
        return id;
    }

    /** 按 id 取正文；无此条目返回 null。 */
    public CompoundTag get(String id) {
        CompoundTag cached = cache.get(id);
        if (cached != null) {
            return cached;
        }
        Path file = fileFor(id);
        if (!Files.exists(file)) {
            return null;
        }
        try {
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            cache.put(id, tag);
            return tag;
        } catch (IOException e) {
            LOGGER.error("[LibraBooks] 读取书条目失败 {}", id, e);
            return null;
        }
    }

    /** 条目数（用于 /librabooks stats）。 */
    public long countEntries() {
        try (var stream = Files.walk(root)) {
            return stream.filter(Files::isRegularFile).count();
        } catch (IOException e) {
            return -1;
        }
    }

    public int cacheSize() {
        return cache.size();
    }

    public Path root() {
        return root;
    }

    private Path fileFor(String id) {
        return root.resolve(id.substring(0, 2)).resolve(id.substring(2) + ".nbt");
    }

    /** SHA-256(NBT 快照字符串)。同内容同哈希，天然去重。 */
    private String hash(Tag tag) {
        byte[] bytes = tag.toString().getBytes(StandardCharsets.UTF_8);
        byte[] d = digest.digest(bytes);
        StringBuilder sb = new StringBuilder(64);
        for (byte b : d) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
