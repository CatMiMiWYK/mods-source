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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.List;

/**
 * 路明非的短弧刀。
 * <p>
 * 设定依据（《龙族IV·奥丁之渊》）：
 * “公文箱中两支银色的沙漠之鹰，两柄弧形短刀，形制接近于日本的小太刀，但装饰却是现代的简洁风。”
 * “那对短弧刀则是日本分部寄给新任主席的贺礼，楚子航倒也表示这样的武器很适合路明非，灵活多变，边打边跑。”
 * “可能就是炼金术制造的古刀重新做了刀装。”
 * <p>
 * 因此：银色弧刃、圆形镡、现代简洁装具；原著中没有变形形态，
 * 这里把“炼金古刀”的特性表现为蓄力时刀身发亮，蓄满后打出二刀流范围爆发。
 */
public class ShortArcBladeItem extends SwordItem {
    /** 蓄力所需 tick（约 1.5 秒）。 */
    public static final int CHARGE_TICKS = 30;
    /** 蓄满时的基础爆发伤害。 */
    private static final float BURST_DAMAGE = 12.0F;
    /** 爆发范围（格）。 */
    private static final double BURST_RANGE = 4.5D;
    /** 爆发冷却（tick）。 */
    private static final int BURST_COOLDOWN = 55;

    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 2600;
        }

        @Override
        public float getSpeed() {
            return 9.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 4.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 18;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(net.minecraft.world.item.Items.AMETHYST_SHARD);
        }
    };

    public ShortArcBladeItem(Item.Properties properties) {
        super(TIER, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        int elapsed = getUseDuration(stack, living) - remainingUseDuration;
        if (elapsed == 0) {
            level.playSound(null, living.getX(), living.getY(), living.getZ(),
                    UniversalScroll.BLADE_CHARGE.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        }

        if (level instanceof ServerLevel server && elapsed % 3 == 0 && elapsed <= CHARGE_TICKS) {
            spawnChargeParticles(server, living, Math.min(1.0F, elapsed / (float) CHARGE_TICKS));
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player)) {
            return;
        }

        int elapsed = getUseDuration(stack, living) - timeLeft;
        float progress = Math.min(1.0F, elapsed / (float) CHARGE_TICKS);
        // 蓄力不足一半时直接松开，不触发爆发，避免误触
        if (progress < 0.5F || level.isClientSide) {
            return;
        }

        performBurst(player, progress);
    }

    /** 二刀流范围爆发：前方锥形内多段切割 + 击退 + 刀光粒子 + 音效。 */
    private void performBurst(Player player, float progress) {
        Level level = player.level();
        Vec3 look = player.getLookAngle();
        double range = BURST_RANGE + progress;
        float damage = BURST_DAMAGE * (0.6F + 0.4F * progress);

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                candidate -> candidate != player && candidate.isAlive() && !candidate.isSpectator());

        int hits = 0;
        for (LivingEntity target : targets) {
            Vec3 offset = target.position().subtract(player.position());
            if (offset.lengthSqr() < 1.0E-4D) {
                continue;
            }
            if (offset.normalize().dot(look) < 0.25D) {
                continue;
            }

            target.hurt(player.damageSources().playerAttack(player), damage);
            Vec3 push = offset.normalize().scale(0.9D).add(0.0D, 0.45D, 0.0D);
            target.push(push.x, push.y, push.z);
            hits++;

            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.6D), target.getZ(),
                        3, 0.2D, 0.2D, 0.2D, 0.0D);
                server.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6D), target.getZ(),
                        10, 0.3D, 0.3D, 0.3D, 0.15D);
            }
        }

        if (level instanceof ServerLevel server) {
            spawnBurstArc(server, player, look, progress);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                UniversalScroll.BLADE_RELEASE.get(), SoundSource.PLAYERS, 1.0F, hits > 0 ? 1.0F : 0.85F);
        player.getCooldowns().addCooldown(this, BURST_COOLDOWN);
    }

    /** 沿挥砍弧线生成刀光粒子。 */
    private void spawnBurstArc(ServerLevel server, Player player, Vec3 look, float progress) {
        DustParticleOptions gold = new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.42F), 1.1F);
        DustParticleOptions white = new DustParticleOptions(new Vector3f(1.0F, 0.98F, 0.85F), 0.9F);
        double radius = 1.6D + 2.4D * progress;

        for (int i = 0; i <= 28; i++) {
            double angle = Math.toRadians(-65.0D + 130.0D * i / 28.0D);
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double dx = look.x * cos - look.z * sin;
            double dz = look.x * sin + look.z * cos;

            double x = player.getX() + dx * radius;
            double z = player.getZ() + dz * radius;
            double y = player.getY() + 0.9D + 0.25D * Math.sin(i * 0.5D);

            server.sendParticles(i % 3 == 0 ? white : gold, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        server.sendParticles(ParticleTypes.END_ROD, player.getX() + look.x * 1.2D,
                player.getY() + 1.0D, player.getZ() + look.z * 1.2D, 12, 0.4D, 0.4D, 0.4D, 0.06D);
    }

    /** 蓄力期间在刀身周围汇聚粒子。 */
    private void spawnChargeParticles(ServerLevel server, LivingEntity living, float progress) {
        DustParticleOptions glow = new DustParticleOptions(new Vector3f(1.0F, 0.78F + 0.2F * progress, 0.35F),
                0.8F + 0.6F * progress);
        Vec3 hand = living.getEyePosition().add(living.getLookAngle().scale(0.6D)).add(0.0D, -0.25D, 0.0D);

        server.sendParticles(ParticleTypes.ENCHANT, hand.x, hand.y, hand.z,
                4, 0.35D, 0.35D, 0.35D, 0.08D);
        server.sendParticles(glow, hand.x, hand.y, hand.z, 3, 0.25D, 0.25D, 0.25D, 0.0D);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Level level = attacker.level();
        if (!level.isClientSide) {
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5D), target.getZ(),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                server.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.55F), 0.9F),
                        target.getX(), target.getY(0.5D), target.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, attacker.getSoundSource(), 0.7F, 1.45F);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.short_arc_blade.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.short_arc_blade.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
