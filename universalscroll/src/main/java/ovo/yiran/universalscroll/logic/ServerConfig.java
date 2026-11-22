package ovo.yiran.universalscroll.logic;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 服务端配置：露天影院之夜、午夜彩蛋、鸭鸭军团三套活动的开关与参数。
 * <p>
 * 全部是「每秒最多检查一次」的轻量状态机，没有任何逐 tick 全服遍历；
 * 投票只是往一个 HashMap 里写一个 UUID→片名，绝不会阻塞主线程。
 */
public final class ServerConfig {
    private ServerConfig() {
    }

    public static final ModConfigSpec SPEC;

    // ---------------- 露天影院之夜 ----------------
    public static final ModConfigSpec.BooleanValue CINEMA_ENABLED;
    public static final ModConfigSpec.BooleanValue CINEMA_AUTO_START;
    public static final ModConfigSpec.IntValue CINEMA_AUTO_TIME;
    public static final ModConfigSpec.IntValue CINEMA_VOTE_SECONDS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CINEMA_FILMS;
    public static final ModConfigSpec.ConfigValue<String> CINEMA_DIMENSION;
    public static final ModConfigSpec.DoubleValue CINEMA_X;
    public static final ModConfigSpec.DoubleValue CINEMA_Y;
    public static final ModConfigSpec.DoubleValue CINEMA_Z;
    public static final ModConfigSpec.DoubleValue CINEMA_YAW;
    public static final ModConfigSpec.DoubleValue CINEMA_SCALE;
    public static final ModConfigSpec.IntValue CINEMA_AUDIENCE_RADIUS;
    public static final ModConfigSpec.BooleanValue CINEMA_SOUVENIR;

    // ---------------- 午夜彩蛋 ----------------
    public static final ModConfigSpec.BooleanValue NIGHT_ENABLED;
    public static final ModConfigSpec.BooleanValue NIGHT_TITLE;
    public static final ModConfigSpec.BooleanValue NIGHT_SHAKE;
    public static final ModConfigSpec.IntValue NIGHT_ALONE_RADIUS;
    public static final ModConfigSpec.IntValue NIGHT_DURATION_TICKS;
    public static final ModConfigSpec.IntValue NIGHT_COOLDOWN_MINUTES;

    // ---------------- 鸭鸭军团 ----------------
    public static final ModConfigSpec.BooleanValue DUCKS_ENABLED;
    public static final ModConfigSpec.IntValue DUCKS_THRESHOLD;
    public static final ModConfigSpec.IntValue DUCKS_COOLDOWN_SECONDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("露天影院之夜：到点投票选片，全场统一开演，散场发一张纪念票").push("cinema");
        CINEMA_ENABLED = builder.comment("总开关。关闭后 /cinema 命令与自动开演都不再生效。")
                .define("enabled", true);
        CINEMA_AUTO_START = builder.comment("是否每天到点自动开启投票。")
                .define("auto_start", false);
        CINEMA_AUTO_TIME = builder.comment("自动开启投票的世界时刻（0..24000，13000 约为入夜）。")
                .defineInRange("auto_time", 13000, 0, 23999);
        CINEMA_VOTE_SECONDS = builder.comment("投票窗时长（现实秒）。")
                .defineInRange("vote_seconds", 90, 10, 600);
        CINEMA_FILMS = builder.comment("候选片单，格式 片源id:时长秒，例如 builtin:31。",
                        "片源 id 必须是客户端本地存在的 TSS2 片源名。服务端不知道片长，所以时长要写在这里。")
                .defineList("films", List.of("builtin:31"),
                        o -> o instanceof String s && s.matches("[a-z0-9_.-]{1,48}:\\d{1,5}"));
        CINEMA_DIMENSION = builder.comment("放映所在地维度。")
                .define("dimension", "minecraft:overworld");
        CINEMA_X = builder.comment("幕布中心 X。").defineInRange("x", 0.0D, -30000000.0D, 30000000.0D);
        CINEMA_Y = builder.comment("幕布中心 Y。").defineInRange("y", 80.0D, -2048.0D, 8192.0D);
        CINEMA_Z = builder.comment("幕布中心 Z。").defineInRange("z", 0.0D, -30000000.0D, 30000000.0D);
        CINEMA_YAW = builder.comment("观众朝向（度，0=南，90=西，180=北，-90=东），幕布立在观众正前方。")
                .defineInRange("facing_yaw", 0.0D, -180.0D, 180.0D);
        CINEMA_SCALE = builder.comment("幕布尺寸倍率（1.0 = 120 格宽）。")
                .defineInRange("scale", 1.0D, 0.4D, 3.0D);
        CINEMA_AUDIENCE_RADIUS = builder.comment("散场时判定「在场」的半径（格），用于发纪念票。")
                .defineInRange("audience_radius", 128, 16, 512);
        CINEMA_SOUVENIR = builder.comment("散场是否给在场玩家发纪念票。")
                .define("souvenir", true);
        builder.pop();

        builder.comment("午夜彩蛋：世界时间到午夜、且玩家独处时，单独给这名玩家一次环境音；",
                        "弹窗（标题/副标题）与镜头摇晃默认关闭，需要时再在下面单独打开").push("midnight");
        NIGHT_ENABLED = builder.comment("总开关。").define("enabled", true);
        NIGHT_TITLE = builder.comment("是否弹出「午夜」标题与副标题。默认关闭。")
                .define("title", false);
        NIGHT_SHAKE = builder.comment("是否触发镜头旋转（复用眩晕效果）。默认关闭。")
                .define("shake", false);
        NIGHT_ALONE_RADIUS = builder.comment("「独处」判定半径（格）：这个范围内没有其他玩家才会触发。")
                .defineInRange("alone_radius", 64, 8, 256);
        NIGHT_DURATION_TICKS = builder.comment("标题与镜头旋转的持续时间（tick，20 = 1 秒）；两项都关闭时无效。")
                .defineInRange("duration_ticks", 160, 40, 1200);
        NIGHT_COOLDOWN_MINUTES = builder.comment("同一玩家的触发冷却（现实分钟）。")
                .defineInRange("cooldown_minutes", 20, 1, 1440);
        builder.pop();

        builder.comment("鸭鸭军团：同服同时戴小黄鸭头饰的人达到阈值时，来一段合唱版 Sakura").push("ducks");
        DUCKS_ENABLED = builder.comment("总开关。").define("enabled", true);
        DUCKS_THRESHOLD = builder.comment("触发所需的最少人数（同服统计，跨维度）。")
                .defineInRange("threshold", 3, 2, 32);
        DUCKS_COOLDOWN_SECONDS = builder.comment("两次合唱之间的冷却（现实秒）。")
                .defineInRange("cooldown_seconds", 300, 10, 86400);
        builder.pop();

        SPEC = builder.build();
    }

    /** 读取候选片单，返回 片源id → 时长秒；格式非法或重复的条目会被忽略。 */
    public static List<Film> films() {
        List<Film> out = new java.util.ArrayList<>();
        for (String raw : CINEMA_FILMS.get()) {
            if (raw == null) {
                continue;
            }
            int colon = raw.lastIndexOf(':');
            if (colon <= 0) {
                continue;
            }
            String id = raw.substring(0, colon).trim();
            try {
                int seconds = Integer.parseInt(raw.substring(colon + 1).trim());
                if (seconds > 0) {
                    out.add(new Film(id, seconds));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    public record Film(String id, int seconds) {
        public int durationTicks() {
            return seconds * 20;
        }
    }
}
