package ovo.yiran.universalscroll.logic;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@code /cinema}：露天影院之夜的开关与投票。
 * <p>
 * 投票对所有人开放（每人一票、可改票），开演/中止需要权限等级 2。
 */
public final class CinemaCommand {
    private CinemaCommand() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cinema")
                .then(Commands.literal("vote")
                        .then(Commands.argument("film", StringArgumentType.greedyString())
                                .suggests((context, builder) -> SharedSuggestionProvider
                                        .suggest(CinemaEvent.candidateNames(), builder))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    String arg = StringArgumentType.getString(context, "film");
                                    context.getSource().sendSuccess(
                                            () -> CinemaEvent.vote(player, arg), false);
                                    return 1;
                                })))
                .then(Commands.literal("status").executes(context -> {
                    MinecraftServer server = context.getSource().getServer();
                    context.getSource().sendSuccess(() -> CinemaEvent.status(server), false);
                    return CinemaEvent.state().ordinal();
                }))
                .then(Commands.literal("start")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> start(context.getSource(),
                                ServerConfig.CINEMA_VOTE_SECONDS.get()))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(10, 600))
                                .executes(context -> start(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "seconds")))))
                .then(Commands.literal("stop")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            CinemaEvent.stop(context.getSource().getServer());
                            return 1;
                        })));
    }

    private static int start(CommandSourceStack source, int seconds) {
        MinecraftServer server = source.getServer();
        boolean started = CinemaEvent.startVote(server, seconds);
        if (!started) {
            source.sendFailure(Component.literal("无法开始投票：片单为空，或正在放映中。"));
            LOGGER.warn("[universalscroll] /cinema start 被拒绝（片单={} 状态={}）",
                    ServerConfig.films().size(), CinemaEvent.state());
            return 0;
        }
        source.sendSuccess(() -> Component.literal("§a[露天影院] 投票已开启，时长 " + seconds + " 秒。"), true);
        return 1;
    }
}
