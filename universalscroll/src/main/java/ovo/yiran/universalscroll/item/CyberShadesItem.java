package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 赛博朋克墨镜。
 * <p>
 * 造型由 {@code client.CyberShadesModel} 用代码拼出：两块深色镜片、石墨色镜框与镜腿、
 * 一条青色霓虹下缘和两端品红点缀，直接扣在脸上并跟着头部转。
 * <p>
 * 音频：戴上瞬间固定播放「早上好，夜之城！」；佩戴期间每隔 120–240 秒重播一遍 109.5 秒台词集锦
 * （整段作为一个音效，见 sounds/cyber_shades/lines_full.ogg），脱下即停。
 */
public class CyberShadesItem extends ArmorItem {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            UniversalScroll.MODID, "textures/models/armor/cyber_shades.png");

    /** 两次整段台词集锦之间的间隔（tick）：120–240 秒。整段有 109.5 秒，下限必须大于它，否则会叠在一起。 */
    private static final int MIN_GAP_TICKS = 20 * 120;
    private static final int MAX_GAP_TICKS = 20 * 240;

    /** 玩家 UUID -> 下一次该念台词的时刻（游戏刻）。只在服务端维护。 */
    private static final Map<UUID, Long> NEXT_LINE = new HashMap<>();

    public CyberShadesItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.cyber_shades.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.cyber_shades.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.cyber_shades.quote")
                .withStyle(ChatFormatting.AQUA));
    }

    /** 戴上瞬间：固定先来那句「早上好，夜之城！」，并排好下一次随机台词。 */
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.HEAD) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!(event.getTo().getItem() instanceof CyberShadesItem)) {
            return;
        }

        Level level = entity.level();
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                UniversalScroll.CYBER_SHADES_GREETING.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        NEXT_LINE.put(entity.getUUID(), level.getGameTime() + nextGap(entity));
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + 1.65D, entity.getZ(),
                    8, 0.35D, 0.15D, 0.35D, 0.02D);
        }
    }

    /** 佩戴期间：到点随机播一段台词；脱下就清掉计时。 */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide()) {
            return;
        }
        if (!(player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof CyberShadesItem)) {
            NEXT_LINE.remove(player.getUUID());
            return;
        }

        long now = level.getGameTime();
        Long next = NEXT_LINE.get(player.getUUID());
        if (next == null) {
            NEXT_LINE.put(player.getUUID(), now + nextGap(player));
            return;
        }
        if (now < next) {
            return;
        }

        SoundEvent line = UniversalScroll.CYBER_SHADES_LINES.get();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), line, SoundSource.PLAYERS, 1.0F, 1.0F);
        NEXT_LINE.put(player.getUUID(), now + nextGap(player));
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.65D, player.getZ(),
                    5, 0.3D, 0.12D, 0.3D, 0.015D);
        }
    }

    private static int nextGap(LivingEntity entity) {
        return MIN_GAP_TICKS + entity.getRandom().nextInt(MAX_GAP_TICKS - MIN_GAP_TICKS);
    }
}
