package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.EntityDistanceComparator;
import client.util.ItemUtil;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.TeamUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

public class AimAssist extends Module {
   public final Setting range = new Setting("RANGE", 4.2, "Maximum targeting range", 0.1, (double)1.0F, (double)8.0F);
   public final Setting speed = new Setting("SPEED", 2.8, "Aim assist speed", 0.1, 0.1, (double)10.0F);
   public final Setting fov = new Setting("FOV", 85, "Field of view for targeting", (double)1.0F, (double)10.0F, (double)180.0F);
   public final Setting player = new Setting("PLAYER", true, "Target players");
   public final Setting animals = new Setting("ANIMALS", false, "Target animals");
   public final Setting monsters = new Setting("MONSTERS", false, "Target monsters");
   public final Setting invisibles = new Setting("INVISIBLES", false, "Target invisible entities");
   public final Setting teams = new Setting("TEAMS", false, "Ignore teammates");
   public final Setting clickAim = new Setting("CLICK-AIM", true, "Only aim when clicking");
   public final Setting weaponOnly = new Setting("WEAPON-ONLY", true, "Only work with weapons");
   public final Setting breakBlocks = new Setting("BREAK-BLOCKS", false, "Aim while breaking blocks");
   public final Setting smoothing = new Setting("SMOOTHING", 0.65, "Aim smoothing factor", 0.01, 0.1, (double)2.0F);
   public final Setting randomization = new Setting("RANDOMIZATION", (double)0.25F, "Aim randomization", (double)0.0F, (double)0.0F, (double)1.0F);
   public final Setting maxAngle = new Setting("MAX-ANGLE", (double)15.0F, "Maximum angle per tick", 0.1, (double)1.0F, (double)180.0F);
   public final Setting vertical = new Setting("VERTICAL", true, "Enable vertical aiming");
   public final Setting verticalSpeed = new Setting("VERTICAL-SPEED", 0.8, "Vertical aim speed multiplier", 0.1, 0.1, (double)2.0F);
   public final ModeSetting modeSetting = new ModeSetting("AIMPOINT", "Head", new String[]{"Head", "Chest", "Legs", "Closest"});
   public final Setting aimOffset = new Setting("AIM-OFFSET", (double)0.0F, "Vertical aim offset", 0.01, (double)-1.0F, (double)1.0F);
   public final Random random = new Random();
   public float[] amountArray = new float[2];
   public boolean aimActive = false;
   public long lastUpdateTime = 0L;

   public AimAssist(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.speed, this.fov, this.player, this.animals, this.monsters, this.invisibles, this.teams, this.clickAim, this.weaponOnly, this.breakBlocks, this.smoothing, this.randomization, this.maxAngle, this.vertical, this.verticalSpeed, this.aimOffset});
      this.registerSettings(new Setting[]{new Setting("AIMPOINT", this.modeSetting, "Where to aim on target.")});
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var2) {
         if (!var2.isPreTick()) {
            if (!this.canAim()) {
               this.resetAim();
               return;
            }

            Entity var3 = this.getEntity();
            if (var3 == null) {
               this.resetAim();
               return;
            }

            float[] var4 = this.getAmountArrayForEntity(var3);
            if (var4 != null) {
               this.applyAim(var4);
               this.aimActive = true;
            }
         }
      }

   }

   public boolean canAim() {
      if (mc.currentScreen == null && mc.inGameHasFocus) {
         if ((Boolean)this.weaponOnly.getValue() && !ItemUtil.isHoldingSword()) {
            return false;
         } else if ((Boolean)this.clickAim.getValue() && !Mouse.isButtonDown(0)) {
            return false;
         } else {
            return (Boolean)this.breakBlocks.getValue() || !mc.playerController.getIsHittingBlock();
         }
      } else {
         return false;
      }
   }

   public Entity getEntity() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = mc.theWorld.loadedEntityList.iterator();
      if (var3.hasNext()) {
         Entity var4 = (Entity)var3.next();
         if (this.isEntity(var4)) {
            var2.add(var4);
         }
      }

      if (var2.isEmpty()) {
         return null;
      } else {
         var2.sort(new EntityDistanceComparator(this));
         return (Entity)var2.get(0);
      }
   }

   public boolean isEntity(Entity var1) {
      if (var1 != mc.thePlayer && var1.isEntityAlive()) {
         double var3 = (double)mc.thePlayer.getDistanceToEntity(var1);
         if (var3 > ((Number)this.range.getValue()).doubleValue()) {
            return false;
         } else if (!(Boolean)this.invisibles.getValue() && var1.isInvisible()) {
            return false;
         } else {
            if (var1 instanceof EntityPlayer) {
               if (!(Boolean)this.player.getValue()) {
                  return false;
               }

               EntityPlayer var5 = (EntityPlayer)var1;
               if ((Boolean)this.teams.getValue() && TeamUtils.isEntityPlayer_2(var5)) {
                  return false;
               }

               if (AntiBot.isEntity(var1)) {
                  return false;
               }
            }

            if (var1 instanceof EntityLivingBase) {
               EntityLivingBase var8 = (EntityLivingBase)var1;
               boolean var6 = var8.getMaxHealth() <= 20.0F && !var8.isChild();
               boolean var7 = var8.getMaxHealth() > 20.0F || var8.isChild();
               if (var6 && !(Boolean)this.animals.getValue()) {
                  return false;
               }

               if (var7 && !(Boolean)this.monsters.getValue()) {
                  return false;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public double getDoubleForEntity(Entity var1) {
      double var2 = (double)mc.thePlayer.getDistanceToEntity(var1);
      float[] var4 = this.getAmountArrayForEntity(var1);
      double var5 = var4 != null ? this.computeAngleDelta(var4) : (double)180.0F;
      return var2 * 0.7 + var5 * 0.3;
   }

   public float[] getAmountArrayForEntity(Entity var1) {
      if (!(var1 instanceof EntityLivingBase var2)) {
         return null;
      } else {
         Vec3 var3 = this.getVec3ForEntityLivingBase(var2);
         Vec3 var4 = this.getVec3();
         return this.computeAmountArray(var4, var3);
      }
   }

   public Vec3 getVec3ForEntityLivingBase(EntityLivingBase var1) {
      double var3 = var1.posX;
      double var5 = var1.posY;
      double var7 = var1.posZ;
      switch (this.modeSetting.getText_2()) {
         case "Head":
            var5 += (double)var1.getEyeHeight();
            break;
         case "Chest":
            var5 += (double)var1.height * 0.6;
            break;
         case "Legs":
            var5 += (double)var1.height * 0.2;
            break;
         case "Closest":
            Vec3 var12 = this.getVec3();
            double var13 = Double.MAX_VALUE;
            double var15 = var5;

            for(double var17 = var1.posY; var17 <= var1.posY + (double)var1.height; var17 += 0.1) {
               double var19 = var12.distanceTo(new Vec3(var3, var17, var7));
               if (var19 < var13) {
                  var13 = var19;
                  var15 = var17;
               }
            }

            var5 = var15;
      }

      var5 += ((Number)this.aimOffset.getValue()).doubleValue();
      return new Vec3(var3, var5, var7);
   }

   public Vec3 getVec3() {
      return new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);
   }

   public float[] computeAmountArray(Vec3 var1, Vec3 var2) {
      double var3 = var2.xCoord - var1.xCoord;
      double var5 = var2.yCoord - var1.yCoord;
      double var7 = var2.zCoord - var1.zCoord;
      double var9 = Math.sqrt(var3 * var3 + var7 * var7);
      float var11 = (float)(Math.atan2(var7, var3) * (double)180.0F / Math.PI) - 90.0F;
      float var12 = (float)(-(Math.atan2(var5, var9) * (double)180.0F / Math.PI));
      return new float[]{var11, var12};
   }

   public void applyAim(float[] var1) {
      long var2 = System.currentTimeMillis();
      float var4 = (float)(var2 - this.lastUpdateTime) / 1000.0F;
      this.lastUpdateTime = var2;
      float var5 = var1[0];
      float var6 = var1[1];
      if (((Number)this.randomization.getValue()).doubleValue() > (double)0.0F) {
         float var7 = (float)((Number)this.randomization.getValue()).doubleValue();
         var5 = (float)((double)var5 + this.random.nextGaussian() * (double)var7);
         var6 = (float)((double)var6 + this.random.nextGaussian() * (double)var7 * (double)0.5F);
      }

      float var17 = mc.thePlayer.rotationYaw;
      float var8 = mc.thePlayer.rotationPitch;
      float var9 = MathHelper.wrapAngleTo180_float(var5 - var17);
      float var10 = var6 - var8;
      float var11 = (float)((Number)this.smoothing.getValue()).doubleValue();
      float var12 = (float)((Number)this.speed.getValue()).doubleValue();
      float var13 = (float)(((Number)this.maxAngle.getValue()).doubleValue() * (double)var12);
      float var14 = (Boolean)this.vertical.getValue() ? (float)(((Number)this.maxAngle.getValue()).doubleValue() * (double)var12 * ((Number)this.verticalSpeed.getValue()).doubleValue()) : 0.0F;
      var9 = MathHelper.clamp_float(var9, -var13, var13);
      var10 = MathHelper.clamp_float(var10, -var14, var14);
      var9 *= var11;
      var10 *= var11;
      float var15 = var17 + var9;
      float var16 = (Boolean)this.vertical.getValue() ? var8 + var10 : var8;
      var16 = MathHelper.clamp_float(var16, -90.0F, 90.0F);
      mc.thePlayer.rotationYaw = var15;
      if ((Boolean)this.vertical.getValue()) {
         mc.thePlayer.rotationPitch = var16;
      }

      this.amountArray[0] = var15;
      this.amountArray[1] = var16;
   }

   public double computeAngleDelta(float[] var1) {
      float var2 = MathHelper.wrapAngleTo180_float(var1[0] - mc.thePlayer.rotationYaw);
      float var3 = var1[1] - mc.thePlayer.rotationPitch;
      return Math.sqrt((double)(var2 * var2 + var3 * var3));
   }

   public void resetAim() {
      this.aimActive = false;
   }

   public void onDisable() {
      this.resetAim();
      super.onDisable();
   }
}
