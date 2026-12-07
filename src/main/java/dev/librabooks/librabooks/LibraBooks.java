package dev.librabooks.librabooks;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import dev.librabooks.librabooks.slim.SlimService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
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

    public LibraBooks(IEventBus modEventBus, ModContainer container) {
        LibraComponents.REGISTRAR.register(modEventBus);
        container.registerConfig(ModConfig.Type.COMMON, LibraConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        LOGGER.info("[LibraBooks] {} 已加载", MODID);
    }

    private void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        SlimService.init(server.getWorldPath(LevelResource.ROOT), server.registryAccess());
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("librabooks")
                        .then(Commands.literal("stats").executes(this::cmdStats))
        );
    }

    private int cmdStats(CommandContext<CommandSourceStack> ctx) {
        var store = SlimService.store();
        if (store == null) {
            ctx.getSource().sendFailure(Component.literal("[LibraBooks] 存储未初始化"));
            return 0;
        }
        ctx.getSource().sendSuccess(
                () -> Component.literal("[LibraBooks] 存储条目: " + store.countEntries()
                        + "，缓存: " + store.cacheSize() + "，目录: " + store.root().toAbsolutePath()),
                false);
        return 1;
    }
}
