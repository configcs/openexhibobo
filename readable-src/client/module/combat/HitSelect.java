package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PostTickEvent;
import client.event.UpdateEvent;
import client.management.FriendManager;
import client.misc.HitResultType;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.PlayerCombatData;
import client.util.Setting;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.TeamUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class HitSelect extends Module {
   public final Setting delay = new Setting("DELAY", 500, "Delay between valid hits (ms).", (double)50.0F, (double)0.0F, (double)500.0F);
   public final ModeSetting modeSetting = new ModeSetting("Mode", "Burst", new String[]{"Burst", "Criticals"});
   public final Setting first = new Setting("FIRST", 0, "Wait before first hit on new target (ms).", (double)50.0F, (double)0.0F, (double)500.0F);
   public final Setting knockback = new Setting("KNOCKBACK", false, "Disable filtering while taking knockback.");
   public final Setting damage = new Setting("DAMAGE", false, "only filter when you have been hit(only for \"Criticals\").");
   public final Setting servertime = new Setting("SERVERTIME", false, "Use server-confirmed target hurt time for burst windows.");
   public final Setting combat = new Setting("COMBAT", 100, "Cancel rate for valid combat clicks (%).", (double)1.0F, (double)0.0F, (double)100.0F);
   public EntityPlayer entityPlayer;
   public final Map playerCombatDataMap = new HashMap();
   public int lastHurtTime;
   public boolean knockbackActive;
   public boolean targetAcquired;
   public int targetAcquiredTick = -1;
   public boolean targetEngaged;
   public int tickCount;
   public static final long SERVER_TIME_HIT_FLAG = -6151854367285706744L;

   public HitSelect(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.delay, new Setting("MODE", this.modeSetting, "Burst filters extra hits in hurt window; Criticals blocks non-crit air hits."), this.first, this.knockback, this.damage, this.servertime, this.combat});
   }

   public void onEnable() {
      this.tickCount = 0;
      this.resetAll();
   }

   public void onDisable() {
      this.resetAll();
   }

   public static int toTicks(double var0) {
      return var0 <= (double)0.0F ? 0 : (int)Math.ceil(var0 / (double)50.0F);
   }

   @EventSubscribe(
      x = {PostTickEvent.class, UpdateEvent.class}
   )
   public void onEvent(Event var1) {
      this.setText(this.modeSetting.getText_2());
      if (mc.thePlayer != null && mc.theWorld != null && !mc.thePlayer.isDead) {
         if (var1 instanceof PostTickEvent) {
            ++this.tickCount;
            int var8 = this.tickCount;
            this.cleanupDeadTargets();
            EntityPlayer var9 = this.computeEntityPlayer((double)9.0F);
            this.setTarget(var9, var8);
            this.trackHurtTime(var8);
            this.trackServerHurtTime(var8);
         } else {
            if (var1 instanceof UpdateEvent) {
               if (!this.isPlayerAlive()) {
                  return;
               }

               int var2 = this.tickCount;
               HitResultType var3 = this.computeHitResultType(mc.objectMouseOver);
               if (var3 == HitResultType.BLOCK_INTERACTION) {
                  return;
               }

               if (var3 == HitResultType.MISSED_SWING) {
                  this.cancelEvent(var1);
                  return;
               }

               EntityPlayer var4 = this.computeEntityPlayer(mc.objectMouseOver == null ? null : mc.objectMouseOver.entityHit, (double)9.0F);
               if (var4 == null) {
                  return;
               }

               this.setTarget(var4, var2);
               PlayerCombatData var5 = this.computePlayerCombatData(var4, var2);
               int var6 = this.computeHitFlags(var5, var2);
               boolean var7 = (var6 & 1) != 0 || (var6 & 16) != 0 || this.isPlayerCombatData(var5, var6 & -32, var2);
               if (var7 && this.matches(((Number)this.combat.getValue()).doubleValue())) {
                  this.cancelEvent(var1);
                  return;
               }

               this.updatePlayerState(var4, var2);
            }

         }
      } else {
         this.resetAll();
      }
   }

   public boolean isPlayerAlive() {
      return mc.theWorld != null && mc.thePlayer != null && !mc.thePlayer.isDead;
   }

   public HitResultType computeHitResultType(MovingObjectPosition var1) {
      if (var1 == null) {
         return HitResultType.MISSED_SWING;
      } else if (var1.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
         return HitResultType.BLOCK_INTERACTION;
      } else if (var1.typeOfHit == MovingObjectPosition$MovingObjectType.ENTITY) {
         return this.computeEntityPlayer(var1.entityHit, (double)9.0F) != null ? HitResultType.VALID_HIT : HitResultType.MISSED_SWING;
      } else {
         return HitResultType.MISSED_SWING;
      }
   }

   public void cancelEvent(Event var1) {
      var1.setCancelled(true);
   }

   public void setTarget(EntityPlayer var1, int var2) {
      if (this.isEntityPlayer(var1)) {
         if (var1 != null) {
            this.entityPlayer = var1;
            this.computePlayerCombatData(var1, var2);
         }

      } else {
         this.entityPlayer = var1;
         if (var1 == null) {
            this.resetTargetTracking();
         }

         if (!this.targetAcquired) {
            this.targetAcquired = true;
            this.targetAcquiredTick = var2;
            this.targetEngaged = false;
         }

         if (var1 != null) {
            this.computePlayerCombatData(var1, var2);
         }

      }
   }

   public void trackHurtTime(int var1) {
      int var2 = mc.thePlayer.hurtTime;
      boolean var3 = var2 > this.lastHurtTime;
      if (var3) {
         if (this.targetAcquired && !this.targetEngaged) {
            this.targetEngaged = true;
         }

         if (!this.knockbackActive) {
            this.knockbackActive = true;
         }

         if (this.entityPlayer != null) {
            PlayerCombatData var4 = this.computePlayerCombatData(this.entityPlayer, var1);
            var4.wasDamaged = true;
         }
      }

      if (this.knockbackActive && mc.thePlayer.onGround && !var3) {
         this.knockbackActive = false;
      }

      this.lastHurtTime = var2;
   }

   public void trackServerHurtTime(int var1) {
      if (this.entityPlayer != null && (Boolean)this.servertime.getValue()) {
         PlayerCombatData var2 = this.computePlayerCombatData(this.entityPlayer, var1);
         int var3 = this.entityPlayer.hurtTime;
         if (var2.lastAttackTick >= 0 && var1 - var2.lastAttackTick > 30) {
            var2.lastAttackTick = -1;
         }

         if (var2.lastAttackTick >= 0 && var3 > var2.previousHurtTime) {
            var2.lastAttackTick = -1;
            var2.serverHurtTick = var1;
            var2.lastWindowMask = (int)SERVER_TIME_HIT_FLAG;
            var2.windowStartTick = var1;
         }

         var2.previousHurtTime = var3;
      }
   }

   public int computeHitFlags(PlayerCombatData var1, int var2) {
      if (this.entityPlayer == null) {
         return 0;
      } else if ((Boolean)this.knockback.getValue() && this.hasKnockback()) {
         return 0;
      } else {
         int var3 = 0;
         if (this.matches(var2)) {
            var3 |= 1;
         }

         var3 |= this.computeDelayFlags(var1, var2);
         if (this.isPlayerCombatData(var1, var2)) {
            var3 |= 32;
         }

         return var3;
      }
   }

   public int computeDelayFlags(PlayerCombatData var1, int var2) {
      if ((Boolean)this.servertime.getValue()) {
         return var1.serverHurtTick >= 0 && var2 - var1.serverHurtTick < 10 ? 8 : 0;
      } else if (!this.isPlayerCombatData_2(var1, var2)) {
         return 0;
      } else {
         int var3 = toTicks(((Number)this.delay.getValue()).doubleValue());
         return var3 > 0 && var2 - var1.lastHitTick < var3 ? 16 : 0;
      }
   }

   public boolean isPlayerCombatData(PlayerCombatData var1, int var2) {
      if (!this.modeSetting.getText_2().equalsIgnoreCase("Criticals")) {
         return false;
      } else if (mc.thePlayer.onGround) {
         return false;
      } else if ((Boolean)this.damage.getValue() && !var1.wasDamaged) {
         return false;
      } else if ((Boolean)this.knockback.getValue() && this.hasKnockback()) {
         return false;
      } else {
         return !this.isFalling();
      }
   }

   public boolean matches(int var1) {
      if (!(((Number)this.first.getValue()).doubleValue() <= (double)0.0F) && this.entityPlayer != null && this.targetAcquired && !this.targetEngaged && this.targetAcquiredTick >= 0) {
         int var2 = toTicks(((Number)this.first.getValue()).doubleValue());
         return var2 > 0 && var1 - this.targetAcquiredTick < var2;
      } else {
         return false;
      }
   }

   public boolean isFalling() {
      return mc.thePlayer.fallDistance > 0.0F && !mc.thePlayer.onGround && !mc.thePlayer.isOnLadder() && !mc.thePlayer.isInWater() && !mc.thePlayer.isPotionActive(Potion.blindness) && mc.thePlayer.ridingEntity == null;
   }

   public boolean hasKnockback() {
      return this.knockbackActive || mc.thePlayer.hurtTime > 0;
   }

   public boolean isPlayerCombatData(PlayerCombatData var1, int var2, int var3) {
      if (var2 == 0) {
         var1.lastWindowMask = 0;
         var1.windowStartTick = -1;
         return false;
      } else if (((Number)this.delay.getValue()).doubleValue() <= (double)0.0F) {
         var1.lastWindowMask = var2;
         var1.windowStartTick = var3;
         return false;
      } else {
         if (var2 != var1.lastWindowMask) {
            var1.lastWindowMask = var2;
            var1.windowStartTick = var3;
         }

         if (var1.windowStartTick < 0) {
            var1.windowStartTick = var3;
         }

         int var5 = toTicks(((Number)this.delay.getValue()).doubleValue());
         return var5 > 0 && var3 - var1.windowStartTick < var5;
      }
   }

   public void updatePlayerState(EntityPlayer var1, int var2) {
      if (var1 != null) {
         this.setTarget(var1, var2);
         PlayerCombatData var3 = this.computePlayerCombatData(var1, var2);
         if ((Boolean)this.servertime.getValue()) {
            var3.lastAttackTick = var2;
            var3.serverHurtTick = -1;
         } else {
            if (!this.isPlayerCombatData_2(var3, var2)) {
               this.updateHitWindow(var3, var2, 10);
            }

         }
      }
   }

   public boolean matches(double var1) {
      if (var1 <= (double)0.0F) {
         return false;
      } else if (var1 >= (double)100.0F) {
         return true;
      } else {
         return Math.random() * (double)100.0F < var1;
      }
   }

   public boolean isEntityPlayer(EntityPlayer var1) {
      if (this.entityPlayer != null && var1 != null) {
         return this.entityPlayer.getEntityId() == var1.getEntityId();
      } else {
         return this.entityPlayer == var1;
      }
   }

   public void resetTargetTracking() {
      this.targetAcquired = false;
      this.targetAcquiredTick = -1;
      this.targetEngaged = false;
   }

   public boolean isPlayerCombatData_2(PlayerCombatData var1, int var2) {
      return var1.hitWindowEndTick >= 0 && var2 < var1.hitWindowEndTick;
   }

   public void updateHitWindow(PlayerCombatData var1, int var2, int var3) {
      int var4 = Math.max(1, var3);
      var1.lastHitTick = var2;
      var1.hitWindowEndTick = var2 + var4;
   }

   public PlayerCombatData computePlayerCombatData(EntityPlayer var1, int var2) {
      PlayerCombatData var3 = (PlayerCombatData)this.playerCombatDataMap.get(var1.getEntityId());
      if (var3 == null) {
         var3 = new PlayerCombatData();
         if ((Boolean)this.servertime.getValue()) {
            var3.previousHurtTime = var1.hurtTime;
         }

         this.playerCombatDataMap.put(var1.getEntityId(), var3);
      }

      return var3;
   }

   public void cleanupDeadTargets() {
      if (mc.theWorld == null) {
         this.playerCombatDataMap.clear();
      } else {
         Iterator var2 = this.playerCombatDataMap.entrySet().iterator();
         if (var2.hasNext()) {
            Map.Entry var3 = (Map.Entry)var2.next();
            Entity var4 = mc.theWorld.getEntityByID((Integer)var3.getKey());
            if (!(var4 instanceof EntityPlayer) || var4.isDead || ((EntityPlayer)var4).deathTime != 0) {
               var2.remove();
            }
         }

      }
   }

   public void resetAll() {
      this.entityPlayer = null;
      this.playerCombatDataMap.clear();
      this.lastHurtTime = 0;
      this.knockbackActive = false;
      this.resetTargetTracking();
   }

   public EntityPlayer computeEntityPlayer(double var1) {
      EntityPlayer var3 = this.computeEntityPlayer_3(var1);
      return var3 != null ? var3 : this.computeEntityPlayer_2(var1);
   }

   public EntityPlayer computeEntityPlayer_2(double var1) {
      EntityPlayer var4 = null;
      double var5 = Double.MAX_VALUE;

      for(EntityPlayer var8 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
         if (this.isEntityPlayer(var8, var1)) {
            double var9 = this.getDoubleForEntity(var8);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   public EntityPlayer computeEntityPlayer_3(double var1) {
      if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityPlayer) {
         EntityPlayer var3 = (EntityPlayer)mc.objectMouseOver.entityHit;
         return this.isEntityPlayer(var3, var1) ? var3 : null;
      } else {
         return null;
      }
   }

   public EntityPlayer computeEntityPlayer(Entity var1, double var2) {
      if (!(var1 instanceof EntityPlayer var4)) {
         return null;
      } else {
         return this.isEntityPlayer(var4, var2) ? var4 : null;
      }
   }

   public boolean isEntityPlayer(EntityPlayer var1, double var2) {
      if (var1 != null && var1 != mc.thePlayer && !var1.isDead && var1.deathTime == 0) {
         if (!AntiBot.isEntity(var1) && !FriendManager.isEntityPlayer(var1)) {
            if (TeamUtils.isEntityPlayer_2(var1)) {
               return false;
            } else {
               return this.getDoubleForEntity(var1) <= var2;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public double getDoubleForEntity(Entity var1) {
      Vec3 var2 = mc.thePlayer.getPositionEyes(1.0F);
      float var3 = var1.getCollisionBorderSize();
      AxisAlignedBB var4 = var1.getEntityBoundingBox().p((double)var3, (double)var3, (double)var3);
      Vec3 var5 = this.computeVec3(var4, var2);
      double var6 = var2.xCoord - var5.xCoord;
      double var8 = var2.yCoord - var5.yCoord;
      double var10 = var2.zCoord - var5.zCoord;
      return var6 * var6 + var8 * var8 + var10 * var10;
   }

   public Vec3 computeVec3(AxisAlignedBB var1, Vec3 var2) {
      double var3 = Math.max(var1.minX, Math.min(var1.maxX, var2.xCoord));
      double var5 = Math.max(var1.minY, Math.min(var1.maxY, var2.yCoord));
      double var7 = Math.max(var1.minZ, Math.min(var1.maxZ, var2.zCoord));
      return new Vec3(var3, var5, var7);
   }
}
