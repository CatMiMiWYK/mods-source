package com.gametechbc.traveloptics.entity.visual.cut;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.fluids.FluidType;

public class SwordCutEntity extends Entity {
   private static final EntityDataAccessor<Float> DATA_DISTANCE = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_WIDTH = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_GLOW_SCALE = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_CORE_COLOR = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_EXPAND_TICKS = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_FADE_TICKS = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_CUT_YAW = SynchedEntityData.defineId(SwordCutEntity.class, EntityDataSerializers.FLOAT);
   private static final int SAMPLES_PER_BLOCK = 8;
   private static final int EDGE_REFINEMENTS = 10;
   private static final int MAX_FACE_SLICES = 24;
   private static final double PROBE_UP = 8.0;
   private static final double PROBE_DOWN = 16.0;
   private static final double FACE_LEAD = 0.5;
   private static final double FACE_REACH = 5.0;
   private static final double BOUNDARY_EPSILON = 1.0E-4;
   private static final float FLAT_EPSILON = 0.002F;
   private static final float BACKWARD_EPSILON = 0.001F;
   private static final float FLASH_TICKS = 3.0F;
   private static final float FLASH_BOOST = 1.6F;
   private SwordCutEntity.CutProfile profile;
   private float profileDistance = Float.NaN;
   private float profileYaw = Float.NaN;

   public SwordCutEntity(EntityType<SwordCutEntity> entityType, Level level) {
      super(entityType, level);
      this.noPhysics = true;
      this.blocksBuilding = false;
      this.noCulling = true;
   }

   public static SwordCutEntity spawn(EntityType<SwordCutEntity> type, Level level, Vec3 origin, float yaw, float distance, float width) {
      SwordCutEntity cut = new SwordCutEntity(type, level);
      cut.setPos(origin.x, origin.y, origin.z);
      cut.setCutYaw(yaw);
      cut.setDistance(distance);
      cut.setWidth(width);
      level.addFreshEntity(cut);
      return cut;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_DISTANCE, 15.0F);
      builder.define(DATA_WIDTH, 0.12F);
      builder.define(DATA_GLOW_SCALE, 5.0F);
      builder.define(DATA_COLOR, 10181887);
      builder.define(DATA_CORE_COLOR, 16777215);
      builder.define(DATA_DURATION, 120);
      builder.define(DATA_EXPAND_TICKS, 3);
      builder.define(DATA_FADE_TICKS, 40);
      builder.define(DATA_CUT_YAW, 0.0F);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      compound.putInt("Age", this.tickCount);
      compound.putFloat("Distance", this.getDistance());
      compound.putFloat("Width", this.getWidth());
      compound.putFloat("GlowScale", this.getGlowScale());
      compound.putInt("Color", this.getColor());
      compound.putInt("CoreColor", this.getCoreColor());
      compound.putInt("Duration", this.getDuration());
      compound.putInt("ExpandTicks", (Integer)this.getEntityData().get(DATA_EXPAND_TICKS));
      compound.putInt("FadeTicks", (Integer)this.getEntityData().get(DATA_FADE_TICKS));
      compound.putFloat("CutYaw", this.getCutYaw());
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      this.tickCount = compound.getInt("Age");
      if (compound.contains("Distance")) {
         this.setDistance(compound.getFloat("Distance"));
      }

      if (compound.contains("Width")) {
         this.setWidth(compound.getFloat("Width"));
      }

      if (compound.contains("GlowScale")) {
         this.setGlowScale(compound.getFloat("GlowScale"));
      }

      if (compound.contains("Color") && compound.contains("CoreColor")) {
         this.setColors(compound.getInt("Color"), compound.getInt("CoreColor"));
      }

      if (compound.contains("Duration")) {
         this.setDuration(compound.getInt("Duration"));
      }

      if (compound.contains("ExpandTicks")) {
         this.setExpandTicks(compound.getInt("ExpandTicks"));
      }

      if (compound.contains("FadeTicks")) {
         this.setFadeTicks(compound.getInt("FadeTicks"));
      }

      if (compound.contains("CutYaw")) {
         this.setCutYaw(compound.getFloat("CutYaw"));
      }
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getDuration()) {
         this.discard();
      } else {
         float locked = this.getCutYaw();
         this.setYRot(locked);
         this.yRotO = locked;
         this.setDeltaMovement(Vec3.ZERO);
      }
   }

   public SwordCutEntity.CutProfile getSurfaceProfile() {
      float distance = this.getDistance();
      float yaw = this.getCutYaw();
      if (this.profile == null || distance != this.profileDistance || yaw != this.profileYaw) {
         SwordCutEntity.CutProfile built = this.buildProfile(distance, yaw);
         if (built == null) {
            return null;
         }

         this.profile = built;
         this.profileDistance = distance;
         this.profileYaw = yaw;
      }

      return this.profile;
   }

   private SwordCutEntity.CutProfile buildProfile(float distance, float yaw) {
      if (distance <= 0.0F) {
         return null;
      } else {
         int steps = Mth.clamp(Mth.ceil(distance * 2.0F * 8.0F), 8, 1024);
         float span = distance * 2.0F;
         float yawRad = yaw * (float) (Math.PI / 180.0);
         double dirX = (double)(-Mth.sin(yawRad));
         double dirZ = (double)Mth.cos(yawRad);
         SwordCutEntity.CutProfile builder = new SwordCutEntity.CutProfile(steps);
         float previousHeight = 0.0F;
         float previousLocal = -distance;

         for (int i = 0; i <= steps; i++) {
            float local = -distance + span * ((float)i / (float)steps);
            double px = this.getX() + dirX * (double)local;
            double pz = this.getZ() + dirZ * (double)local;
            if (!this.level().hasChunkAt(BlockPos.containing(px, this.getY(), pz))) {
               return null;
            }

            float height = this.sampleSurface(px, pz, previousHeight);
            if (i > 0 && Math.abs(height - previousHeight) > 0.002F) {
               float edge = this.refineEdge(dirX, dirZ, previousLocal, local, previousHeight);
               builder.push(edge, previousHeight);
               this.traceFace(builder, dirX, dirZ, edge, previousHeight, height);
            }

            builder.push(local, height);
            previousHeight = height;
            previousLocal = local;
         }

         return builder.count() < 2 ? null : builder;
      }
   }

   private float refineEdge(double dirX, double dirZ, float flatLocal, float stepLocal, float flatHeight) {
      for (int i = 0; i < 10; i++) {
         float mid = (flatLocal + stepLocal) * 0.5F;
         float height = this.sampleSurface(this.getX() + dirX * (double)mid, this.getZ() + dirZ * (double)mid, flatHeight);
         if (Math.abs(height - flatHeight) < 0.002F) {
            flatLocal = mid;
         } else {
            stepLocal = mid;
         }
      }

      return stepLocal;
   }

   private void traceFace(SwordCutEntity.CutProfile out, double dirX, double dirZ, float edge, float fromHeight, float toHeight) {
      boolean descending = toHeight < fromHeight;
      float height = fromHeight;
      float local = edge;

      for (int slice = 0; slice < 24 && !(Math.abs(height - toHeight) <= 0.002F); slice++) {
         float next = descending ? Math.max(toHeight, this.boundaryBelow(height)) : Math.min(toHeight, this.boundaryAbove(height));
         float face = this.findFace(dirX, dirZ, edge, (height + next) * 0.5F, descending);
         if (Math.abs(face - local) > 0.002F) {
            out.push(face, height);
            local = face;
         }

         out.push(local, next);
         height = next;
      }

      if (Math.abs(height - toHeight) > 0.002F) {
         out.push(local, toHeight);
      }
   }

   private float boundaryBelow(float height) {
      return (float)(Math.floor(this.getY() + (double)height - 1.0E-4) - this.getY());
   }

   private float boundaryAbove(float height) {
      return (float)(Math.ceil(this.getY() + (double)height + 1.0E-4) - this.getY());
   }

   private float findFace(double dirX, double dirZ, float edge, float height, boolean descending) {
      double start = descending ? (double)edge + 0.5 : (double)edge - 0.5;
      double end = descending ? (double)edge - 5.0 : (double)edge + 5.0;
      double y = this.getY() + (double)height;
      Vec3 from = new Vec3(this.getX() + dirX * start, y, this.getZ() + dirZ * start);
      Vec3 to = new Vec3(this.getX() + dirX * end, y, this.getZ() + dirZ * end);
      BlockHitResult hit = this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this));
      if (hit.getType() == Type.MISS) {
         return edge;
      } else {
         Vec3 point = hit.getLocation();
         float local = (float)((point.x - this.getX()) * dirX + (point.z - this.getZ()) * dirZ);
         return descending ? Math.min(local, edge) : local;
      }
   }

   private float sampleSurface(double x, double z, float fallback) {
      Vec3 from = new Vec3(x, this.getY() + 8.0, z);
      Vec3 to = new Vec3(x, this.getY() - 16.0, z);
      BlockHitResult hit = this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this));
      return hit.getType() == Type.MISS ? fallback : (float)(hit.getLocation().y - this.getY());
   }

   public float getExpandProgress(float partialTicks) {
      int expand = this.getExpandTicks();
      return expand <= 0 ? 1.0F : Mth.clamp(((float)this.tickCount + partialTicks) / (float)expand, 0.0F, 1.0F);
   }

   public float getIntensity(float partialTicks) {
      float age = (float)this.tickCount + partialTicks;
      float intensity = 1.0F;
      int fade = this.getFadeTicks();
      float remaining = (float)this.getDuration() - age;
      if (fade > 0 && remaining < (float)fade) {
         float t = Mth.clamp(remaining / (float)fade, 0.0F, 1.0F);
         intensity *= t * t;
      }

      if (age < 3.0F) {
         intensity *= 1.0F + (1.0F - age / 3.0F) * 1.6F;
      }

      return Math.max(0.0F, intensity);
   }

   public void setDistance(float distance) {
      this.getEntityData().set(DATA_DISTANCE, Math.max(0.0F, distance));
   }

   public float getDistance() {
      return (Float)this.getEntityData().get(DATA_DISTANCE);
   }

   public void setWidth(float width) {
      this.getEntityData().set(DATA_WIDTH, Math.max(0.01F, width));
   }

   public float getWidth() {
      return (Float)this.getEntityData().get(DATA_WIDTH);
   }

   public void setGlowScale(float scale) {
      this.getEntityData().set(DATA_GLOW_SCALE, Math.max(1.0F, scale));
   }

   public float getGlowScale() {
      return (Float)this.getEntityData().get(DATA_GLOW_SCALE);
   }

   public void setCutYaw(float yaw) {
      this.getEntityData().set(DATA_CUT_YAW, yaw);
      this.setYRot(yaw);
      this.yRotO = yaw;
   }

   public float getCutYaw() {
      return (Float)this.getEntityData().get(DATA_CUT_YAW);
   }

   public void setColors(int glowColor, int coreColor) {
      this.getEntityData().set(DATA_COLOR, glowColor);
      this.getEntityData().set(DATA_CORE_COLOR, coreColor);
   }

   public int getColor() {
      return (Integer)this.getEntityData().get(DATA_COLOR);
   }

   public int getCoreColor() {
      return (Integer)this.getEntityData().get(DATA_CORE_COLOR);
   }

   public float[] getRGBColor() {
      return unpack(this.getColor());
   }

   public float[] getCoreRGBColor() {
      return unpack(this.getCoreColor());
   }

   private static float[] unpack(int color) {
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   public void setTiming(int duration, int expandTicks, int fadeTicks) {
      this.setDuration(duration);
      this.setExpandTicks(expandTicks);
      this.setFadeTicks(fadeTicks);
   }

   public void setDuration(int duration) {
      this.getEntityData().set(DATA_DURATION, Math.max(1, duration));
   }

   public int getDuration() {
      return (Integer)this.getEntityData().get(DATA_DURATION);
   }

   public void setExpandTicks(int ticks) {
      this.getEntityData().set(DATA_EXPAND_TICKS, Math.max(0, ticks));
   }

   public int getExpandTicks() {
      return Math.min((Integer)this.getEntityData().get(DATA_EXPAND_TICKS), this.getDuration());
   }

   public void setFadeTicks(int ticks) {
      this.getEntityData().set(DATA_FADE_TICKS, Math.max(0, ticks));
   }

   public int getFadeTicks() {
      return Math.min((Integer)this.getEntityData().get(DATA_FADE_TICKS), this.getDuration());
   }

   public void refreshDimensions() {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      super.refreshDimensions();
      this.setPos(x, y, z);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushedByFluid(FluidType type) {
      return false;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean isPickable() {
      return false;
   }

   public static final class CutProfile {
      private float[] zs;
      private float[] ys;
      private boolean[] hidden;
      private int count;

      private CutProfile(int steps) {
         int capacity = Math.max(16, (steps + 1) * 2);
         this.zs = new float[capacity];
         this.ys = new float[capacity];
         this.hidden = new boolean[capacity];
      }

      private void push(float z, float y) {
         if (this.count == 0) {
            this.zs[0] = z;
            this.ys[0] = y;
            this.count = 1;
         } else {
            boolean underside = z < this.zs[this.count - 1] - 0.001F && Math.abs(y - this.ys[this.count - 1]) < 0.002F;
            if (this.count >= 2
               && this.hidden[this.count - 2] == underside
               && Math.abs(this.ys[this.count - 1] - y) < 0.002F
               && Math.abs(this.ys[this.count - 2] - y) < 0.002F) {
               this.zs[this.count - 1] = z;
            } else {
               if (this.count == this.zs.length) {
                  this.zs = Arrays.copyOf(this.zs, this.count * 2);
                  this.ys = Arrays.copyOf(this.ys, this.count * 2);
                  this.hidden = Arrays.copyOf(this.hidden, this.count * 2);
               }

               this.hidden[this.count - 1] = underside;
               this.zs[this.count] = z;
               this.ys[this.count] = y;
               this.count++;
            }
         }
      }

      public int count() {
         return this.count;
      }

      public float z(int index) {
         return this.zs[index];
      }

      public float y(int index) {
         return this.ys[index];
      }

      public boolean hidden(int index) {
         return this.hidden[index];
      }
   }
}
