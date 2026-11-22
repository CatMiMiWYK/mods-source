package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.List;

/**
 * 炼金刀剑·七宗罪。
 * <p>
 * 设定依据（《龙族》原文）：
 * “那里面是一共七柄致命的武器，由诺顿在公元开始的时候亲自铸造……它的名字是‘七宗罪’！”
 * “七柄刀剑，从斩马刀形制的重刀、曲刃的亚特坎长刀、古雅的直刃剑，一直到只有小臂长度的短刀……”
 * “除去那些繁复深奥的花纹，看刃口暗金色的光芒。”
 * “每一柄上都有不同的龙文铭刻……还有古希伯来文……傲慢、妒忌、暴怒、懒惰、贪婪、饕餮和色欲。”
 * “箱子里是暗金色的‘七宗罪’，那七柄……还插在沉重的金属匣子中，仿佛被锁在匣子中的是七条怒龙。”
 * “凡王之血，必以剑终！”
 * <p>
 * 因此游戏内做成一件「刀匣」道具：右键依次抽出七柄不同形制的刀剑（同一套武器、七种形态），
 * 每柄有独立配色与命中效果；对高生命值的龙王级目标按最大生命值追加“审判”伤害，
 * 对应原著“对手越强他也越强”。
 */
public class SaligiaItem extends SwordItem {
    public static final int FORM_COUNT = 7;
    /** 与 lang 键一一对应。 */
    public static final String[] FORM_KEYS = {
            "superbia", "invidia", "ira", "accidia", "avaritia", "gula", "luxuria"
    };
    private static final int[] FORM_COLORS = {
            0xD9B24C, 0x6FBF73, 0xC8433B, 0x8A9BB0, 0xC08A2E, 0x8B4A8E, 0xE07AB8
    };
    /** 低于该生命值的目标不触发审判伤害（对应“龙王级”）。 */
    private static final float JUDGEMENT_THRESHOLD = 40.0F;
    private static final float JUDGEMENT_RATIO = 0.08F;
    private static final float JUDGEMENT_CAP = 20.0F;

    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 3000;
        }

        @Override
        public float getSpeed() {
            return 10.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 5.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 20;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.NETHERITE_SCRAP);
        }
    };

    public SaligiaItem(Item.Properties properties) {
        super(TIER, properties);
    }

    /** 当前抽出的那柄刀（0 = 傲慢 … 6 = 色欲）。 */
    public static int getForm(ItemStack stack) {
        int form = stack.getOrDefault(UniversalScroll.SALIGIA_FORM.get(), 0);
        return Math.max(0, Math.min(FORM_COUNT - 1, form));
    }

    public static Component formName(int form) {
        return Component.translatable("item.universalscroll.saligia.form." + FORM_KEYS[form]);
    }

    public static Vector3f formColor(int form) {
        int color = FORM_COLORS[Math.max(0, Math.min(FORM_COUNT - 1, form))];
        return new Vector3f(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        int next = (getForm(stack) + 1) % FORM_COUNT;
        stack.set(UniversalScroll.SALIGIA_FORM.get(), next);
        player.getCooldowns().addCooldown(this, 8);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                UniversalScroll.SALIGIA_DRAW.get(), SoundSource.PLAYERS, 0.9F, 0.9F + next * 0.06F);
        player.displayClientMessage(formName(next), true);

        if (level instanceof ServerLevel server) {
            spawnFormAura(server, player, next);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int form = getForm(stack);
        Level level = attacker.level();

        if (!level.isClientSide) {
            applyFormEffect(form, target, attacker);

            // 凡王之血，必以剑终：只对高生命值目标生效，伤害随对方强度提升
            if (target.getMaxHealth() >= JUDGEMENT_THRESHOLD) {
                DamageSource source = attacker instanceof Player player
                        ? attacker.damageSources().playerAttack(player)
                        : attacker.damageSources().mobAttack(attacker);
                float judgement = Math.min(JUDGEMENT_CAP, target.getMaxHealth() * JUDGEMENT_RATIO);
                target.invulnerableTime = 0;
                target.hurt(source, judgement);
            }

            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.55D), target.getZ(),
                        2, 0.15D, 0.15D, 0.15D, 0.0D);
                server.sendParticles(new DustParticleOptions(formColor(form), 1.0F),
                        target.getX(), target.getY(0.55D), target.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.05D);
            }
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, attacker.getSoundSource(), 0.8F, 1.1F + form * 0.05F);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    /** 七柄刀剑各自对应一种罪恶的审判方式。 */
    private void applyFormEffect(int form, LivingEntity target, LivingEntity attacker) {
        switch (form) {
            case 0 -> { // 傲慢：击退
                Vec3 look = attacker.getLookAngle();
                target.push(look.x * 0.8D, 0.55D, look.z * 0.8D);
            }
            case 1 -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), attacker); // 妒忌
            case 2 -> target.igniteForSeconds(4.0F); // 暴怒
            case 3 -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1), attacker); // 懒惰
            case 4 -> { // 贪婪：汲取生命
                if (attacker instanceof Player player) {
                    player.heal(2.0F);
                    player.getFoodData().eat(1, 0.2F);
                }
            }
            case 5 -> target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160, 0), attacker); // 饕餮
            case 6 -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0), attacker); // 色欲
            default -> {
            }
        }
    }

    /** 抽刀时的环形气浪。 */
    private void spawnFormAura(ServerLevel server, Player player, int form) {
        DustParticleOptions dust = new DustParticleOptions(formColor(form), 1.2F);
        for (int i = 0; i <= 20; i++) {
            double angle = Math.PI * 2.0D * i / 20.0D;
            double x = player.getX() + Math.cos(angle) * 1.2D;
            double z = player.getZ() + Math.sin(angle) * 1.2D;
            server.sendParticles(dust, x, player.getY() + 0.9D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        server.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.2D, player.getZ(),
                12, 0.5D, 0.5D, 0.5D, 0.05D);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.saligia.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.saligia.current", formName(getForm(stack)))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.universalscroll.saligia.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.saligia.quote")
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}
