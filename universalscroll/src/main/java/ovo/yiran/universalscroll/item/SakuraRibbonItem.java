package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

import java.util.List;

/**
 * 小黄鸭头饰（沿用 sakura_ribbon 的注册 id，旧存档不受影响）。
 * <p>
 * 造型由 {@code client.SakuraRibbonModel} 用代码拼出：黄色鸭身、橙色鸭嘴、两点黑眼、头顶一小撮呆毛，
 * 蹲在头顶跟随头部朝向并轻微摆动。物品本身的定位仍是「绘梨衣留下的那点东西」。
 * <p>
 * 戴上后持续缓慢恢复生命；戴上瞬间播放的仍是那段“Sakura，最好啦！”的语音。
 */
public class SakuraRibbonItem extends ArmorItem {
    private static final int REGEN_INTERVAL = 40;
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "textures/models/armor/sakura_ribbon.png");

    public SakuraRibbonItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.sakura_ribbon.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.sakura_ribbon.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.sakura_ribbon.quote")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    /** 戴上瞬间：语音 + 花瓣/爱心粒子。 */
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.HEAD) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!(event.getTo().getItem() instanceof SakuraRibbonItem)) {
            return;
        }

        Level level = entity.level();
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                UniversalScroll.SAKURA_VOICE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + 1.9D, entity.getZ(),
                    8, 0.45D, 0.35D, 0.45D, 0.02D);
            server.sendParticles(ParticleTypes.CHERRY_LEAVES, entity.getX(), entity.getY() + 2.0D, entity.getZ(),
                    14, 0.6D, 0.4D, 0.6D, 0.01D);
        }
    }

    /** 戴着时持续缓慢恢复生命。 */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide()) {
            return;
        }
        if (!(player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof SakuraRibbonItem)) {
            return;
        }
        if (level.getGameTime() % REGEN_INTERVAL != 0L) {
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        if (level instanceof ServerLevel server && player.getRandom().nextInt(4) == 0) {
            server.sendParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 1.95D, player.getZ(),
                    2, 0.3D, 0.2D, 0.3D, 0.01D);
        }
    }
}
