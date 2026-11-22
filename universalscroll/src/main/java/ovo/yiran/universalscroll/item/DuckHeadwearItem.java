package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.List;

/**
 * 小黄鸭头饰·小号。
 * <p>
 * 和 {@link SakuraRibbonItem}（原来的小黄鸭）同一套贴图与造型语言，但模型整体缩到 0.68 倍，
 * 扣在头顶只有原来三分之二大，不再显得笨重。
 * <p>
 * 护甲值 5（头盔位），戴上时播放同一段「Sakura，最好啦！」，但<b>没有任何生命恢复</b>——
 * 不要把回血逻辑加回来，这是这件头和原版小黄鸭的唯一机制差别。
 */
public class DuckHeadwearItem extends ArmorItem {
    /** 盔甲层贴图沿用原版小黄鸭那张，保证两件风格一致。 */
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "textures/models/armor/sakura_ribbon.png");

    public DuckHeadwearItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        return TEXTURE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.duck_headwear.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.duck_headwear.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.duck_headwear.quote")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    /** 戴上瞬间：同一段 Sakura 语音 + 一点爱心/樱花，但不加任何效果。 */
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.HEAD) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (!(event.getTo().getItem() instanceof DuckHeadwearItem)) {
            return;
        }

        Level level = entity.level();
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                UniversalScroll.SAKURA_VOICE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + 1.9D, entity.getZ(),
                    6, 0.4D, 0.3D, 0.4D, 0.02D);
            server.sendParticles(ParticleTypes.CHERRY_LEAVES, entity.getX(), entity.getY() + 2.0D, entity.getZ(),
                    10, 0.5D, 0.35D, 0.5D, 0.01D);
        }
    }
}
