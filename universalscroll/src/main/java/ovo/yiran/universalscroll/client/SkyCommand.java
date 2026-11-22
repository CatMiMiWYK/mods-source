package ovo.yiran.universalscroll.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 客户端命令 {@code /skyscreen}：片源列表、重扫目录、转码。
 * <p>
 * 全部在客户端执行——片源只对客户端有意义，服务端既不需要也不该知道玩家本地有哪些片子。
 */
@EventBusSubscriber(modid = UniversalScroll.MODID, value = Dist.CLIENT)
public final class SkyCommand {
    private SkyCommand() {
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("skyscreen")
                .then(Commands.literal("sources").executes(ctx -> {
                    SkyClips.refresh();
                    Map<String, String> sources = SkyClips.sources();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "§6[天幕] 片源目录：" + SkyClips.directory()), false);
                    for (Map.Entry<String, String> entry : sources.entrySet()) {
                        String id = entry.getKey();
                        String status = SkyClips.status(id);
                        String line = String.format(Locale.ROOT, "§7- §f%s §8[%s] §7%s",
                                id, status, entry.getValue());
                        ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "§7共 " + sources.size() + " 个片源；预览态按 §fV §7切换。"), false);
                    return sources.size();
                }))
                .then(Commands.literal("reload").executes(ctx -> {
                    SkyClips.reload();
                    int size = SkyClips.ids().size();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "§a[天幕] 已重扫片源目录，共 " + size + " 个。"), false);
                    return size;
                }))
                .then(Commands.literal("convert")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .then(Commands.argument("source", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            String source = StringArgumentType.getString(ctx, "source");
                                            SkyConverter.convert(name, source);
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "§e[天幕] 已提交转码任务：" + name), false);
                                            return 1;
                                        }))))
                .then(Commands.literal("status").executes(ctx -> {
                    List<String> ids = SkyClips.ids();
                    String current = SkyScreenPreview.isActive()
                            ? SkyScreenPreview.sourceSummary() : "（不在预览态）";
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "§6[天幕] 片源 " + ids.size() + " 个；当前：" + current), false);
                    return ids.size();
                })));
    }
}
