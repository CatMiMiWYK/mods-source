package com.gametechbc.traveloptics.item.debug;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class BossPhaseDebugItem extends Item {
   private static final float HP_NUDGE = 1.5F;
   private static final float RANGE = 32.0F;
   private static final Map<Class<? extends LivingEntity>, List<Float>> BOSS_THRESHOLDS = Map.of(
      NightwardenBossEntity.class, List.of(0.8F, 0.4F), ZaevorathBossEntity.class, List.of(0.6667F, 0.3333F)
   );

   public BossPhaseDebugItem() {
      super(new Properties().stacksTo(1));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (level.isClientSide) {
         return InteractionResultHolder.pass(stack);
      } else {
         Optional<LivingEntity> targetOpt = level.getEntitiesOfClass(LivingEntity.class, new AABB(player.blockPosition()).inflate(32.0))
            .stream()
            .filter(e -> !e.isDeadOrDying() && this.isTracked(e))
            .min(Comparator.comparingDouble(e -> (double)e.distanceTo(player)));
         if (targetOpt.isEmpty()) {
            player.displayClientMessage(Component.literal("§c[Debug] No tracked boss within range!"), true);
            return InteractionResultHolder.fail(stack);
         } else {
            LivingEntity boss = targetOpt.get();
            List<Float> thresholds = this.getThresholds(boss);
            if (thresholds != null && !thresholds.isEmpty()) {
               float currentHp = boss.getHealth();
               float maxHp = boss.getMaxHealth();
               int nextIndex = 0;

               for (int i = 0; i < thresholds.size(); i++) {
                  float thresholdHp = thresholds.get(i) * maxHp;
                  boolean atThisThreshold = Math.abs(currentHp - (thresholdHp - 1.5F)) < 2.0F;
                  if (atThisThreshold) {
                     nextIndex = (i + 1) % thresholds.size();
                     break;
                  }

                  if (currentHp > thresholdHp) {
                     nextIndex = i;
                     break;
                  }
               }

               float targetHp = Math.max(1.0F, thresholds.get(nextIndex) * maxHp - 1.5F);
               boss.setHealth(targetHp);
               return InteractionResultHolder.success(stack);
            } else {
               player.displayClientMessage(Component.literal("§c[Debug] Boss has no registered thresholds!"), true);
               return InteractionResultHolder.fail(stack);
            }
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.literal("§e[Dev Tool] §7Boss Phase Debugger"));
      tooltip.add(Component.literal("§7Right-click near a boss to cycle its HP through each phase threshold one step at a time."));
      tooltip.add(Component.literal("§8Range: 32 blocks."));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.literal("§7Tracked Bosses:"));
      BOSS_THRESHOLDS.keySet().forEach(cls -> tooltip.add(Component.literal("§8  ◆ §f" + cls.getSimpleName())));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   private boolean isTracked(LivingEntity entity) {
      return BOSS_THRESHOLDS.containsKey(entity.getClass());
   }

   private List<Float> getThresholds(LivingEntity entity) {
      return BOSS_THRESHOLDS.get(entity.getClass());
   }
}
