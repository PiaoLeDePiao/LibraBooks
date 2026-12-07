package dev.librabooks.librabooks;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * LibraBooks — 书瘦身模组。
 * written_book 进入多人共享存储（容器/雕文书架/展示框/掉落物）时剥离正文到外部存储，
 * 进入玩家物品栏时按 ID 补全。服务器与客户端都只加载需要的正文。
 */
@Mod(LibraBooks.MODID)
public class LibraBooks {

    public static final String MODID = "librabooks";
    private static final Logger LOGGER = LogUtils.getLogger();

    public LibraBooks(IEventBus modEventBus) {
        LOGGER.info("LibraBooks {} loaded", MODID);
    }
}
