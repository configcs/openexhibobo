package client.module.combat;

import client.event.AttackEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.player.BedFucker;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.ItemUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.TeamUtils;
import java.util.Iterator;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class LagRange extends Module {
   public static final double CLOSE_DISTANCE_SQ = (double)9.0F;
   public static final long INTERPOLATION_MS = 80L;
   public static final double POSITION_EPSILON = 1.0E-6;
   public final Setting range = new Setting("RANGE", (double)6.0F, "Range to start lagging while closing on a target.", 0.1, (double)3.0F, (double)10.0F);
   public final Setting delay = new Setting("DELAY", 200, "Maximum outbound packet hold time (ms).", (double)5.0F, (double)50.0F, (double)1000.0F);
   public final Setting sprintReset = new Setting("SPRINT-RESET", true, "Flush lag when sprint starts.");
   public final Setting blockSword = new Setting("BLOCK-SWORD", true, "Flush lag when sword blocking starts.");
   public final Setting splashPot = new Setting("SPLASH-POT", true, "Flush lag when using splash potions.");
   public final Setting weaponOnly = new Setting("WEAPON-ONLY", true, "Only lag while holding a weapon.");
   public final Setting allowTools = new Setting("ALLOW-TOOLS", true, "Count tools as weapons.");
   public final Setting botCheck = new Setting("BOT-CHECK", true, "Ignore bot players.");
   public final Setting teams = new Setting("TEAMS", true, "Ignore teammates.");
   public final Setting showPos = new Setting("SHOW-POS", true, "Render delayed server position.");
   public EntityPlayer entityPlayer;
   public double previousDistanceSq = (double)-1.0F;
   public boolean lagActive;
   public int lastPlayerHurtTime;
   public int lastTargetHurtTime;
   public int vulnerableTargetId;
   public boolean wasSprinting;
   public boolean wasBlocking;
   public PacketQueueGate packetQueueGate;
   public Vec3 vec3;
   public Vec3 vec3_2;
   public long lastRenderTime;

   public LagRange(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.delay, this.sprintReset, this.blockSword, this.splashPot, this.weaponOnly, this.allowTools, this.botCheck, this.teams, this.showPos});
   }

   public void onEnable() {
      this.resetState();
   }

   public void onDisable() {
      this.stopLag();
      this.resetState();
   }

   @EventSubscribe(
      x = {GameTickEvent.class, AttackEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var3) {
         if (!var3.isPreTick()) {
            return;
         }

         int var10001 = ((Number)this.delay.getValue()).intValue();
         this.setText(var10001 + "ms");
         if (mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.isDead) {
            if (this.lagActive) {
               this.stopLag();
            }

            this.resetState();
            return;
         }

         if (mc.currentScreen != null) {
            if (this.lagActive) {
               this.stopLag();
            }

            this.resetState();
            return;
         }

         BedFucker var4 = (BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class);
         if (var4 != null && var4.isEnabled() && (var4.isTargeting() || var4.isBreaking())) {
            if (this.lagActive) {
               this.stopLag();
            }

            return;
         }

         if (this.shouldPauseLag()) {
            if (this.lagActive) {
               this.stopLag();
            }

            return;
         }

         if (mc.playerController.isHittingBlockNow()) {
            if (this.lagActive) {
               this.stopLag();
            }

            return;
         }

         double var5 = ((Number)this.range.getValue()).doubleValue() * ((Number)this.range.getValue()).doubleValue();
         boolean var7 = CombatUtil.isMoving();
         EntityPlayer var8 = this.computeEntityPlayer(var5);
         if (!this.isEntityPlayer(var8)) {
            if (this.lagActive) {
               this.stopLag();
            }

            this.previousDistanceSq = (double)-1.0F;
            this.vulnerableTargetId = -1;
            this.lastTargetHurtTime = var8 != null ? var8.hurtTime : 0;
         }

         this.entityPlayer = var8;
         if (this.entityPlayer == null) {
            if (this.lagActive) {
               this.stopLag();
            }

            this.previousDistanceSq = (double)-1.0F;
            this.vulnerableTargetId = -1;
            this.lastTargetHurtTime = 0;
            return;
         }

         double var9 = this.getDoubleForEntity(this.entityPlayer);
         if (this.lagActive) {
            if (var9 > var5) {
               this.stopLag();
               this.previousDistanceSq = var9;
               this.vulnerableTargetId = -1;
               this.lastTargetHurtTime = this.entityPlayer.hurtTime;
               return;
            }

            if (this.previousDistanceSq >= (double)0.0F && var9 >= this.previousDistanceSq) {
               boolean var33 = this.vulnerableTargetId == this.entityPlayer.getEntityId() && var9 <= (double)9.0F && mc.thePlayer.hurtTime == 0;
               if (!var33) {
                  this.stopLag();
                  this.previousDistanceSq = var9;
                  this.lastTargetHurtTime = this.entityPlayer.hurtTime;
                  return;
               }
            }

            int var34 = mc.thePlayer.hurtTime;
            if (var34 > this.lastPlayerHurtTime) {
               this.stopLag();
               this.vulnerableTargetId = -1;
               this.lastPlayerHurtTime = var34;
               this.previousDistanceSq = var9;
               this.lastTargetHurtTime = this.entityPlayer.hurtTime;
               return;
            }

            this.lastPlayerHurtTime = var34;
            Client.packetLag.releaseDelayedPackets(PacketDirection.OUTBOUND, ((Number)this.delay.getValue()).longValue());
            if ((Boolean)this.weaponOnly.getValue() && !this.isHoldingWeapon()) {
               this.stopLag();
               this.previousDistanceSq = var9;
               this.lastTargetHurtTime = this.entityPlayer.hurtTime;
               return;
            }

            if ((Boolean)this.sprintReset.getValue()) {
               boolean var36 = mc.thePlayer.isSprinting();
               if (var36 && !this.wasSprinting) {
                  this.stopLag();
                  this.wasSprinting = var36;
                  this.previousDistanceSq = var9;
                  this.lastTargetHurtTime = this.entityPlayer.hurtTime;
                  return;
               }

               this.wasSprinting = var36;
            }

            if ((Boolean)this.blockSword.getValue()) {
               boolean var37 = mc.thePlayer.isBlocking();
               if (var37 && !this.wasBlocking) {
                  this.stopLag();
                  this.wasBlocking = var37;
                  this.previousDistanceSq = var9;
                  this.lastTargetHurtTime = this.entityPlayer.hurtTime;
                  return;
               }

               this.wasBlocking = var37;
            }

            if ((Boolean)this.splashPot.getValue() && mc.thePlayer.isUsingItem()) {
               ItemStack var38 = mc.thePlayer.getHeldItem();
               if (var38 != null && var38.getItem() instanceof ItemPotion && ItemPotion.isSplash(var38.getItemDamage())) {
                  this.stopLag();
                  this.previousDistanceSq = var9;
                  this.lastTargetHurtTime = this.entityPlayer.hurtTime;
                  return;
               }
            }

            this.previousDistanceSq = var9;
            this.lastTargetHurtTime = this.entityPlayer.hurtTime;
            return;
         }

         int var11 = mc.thePlayer.hurtTime;
         if (var11 > this.lastPlayerHurtTime) {
            this.vulnerableTargetId = -1;
         }

         this.lastPlayerHurtTime = var11;
         this.wasSprinting = mc.thePlayer.isSprinting();
         this.wasBlocking = mc.thePlayer.isBlocking();
         if (var11 == 0 && this.lastTargetHurtTime == 0 && this.entityPlayer.hurtTime > 0) {
            this.vulnerableTargetId = this.entityPlayer.getEntityId();
         }

         this.lastTargetHurtTime = this.entityPlayer.hurtTime;
         boolean var12 = this.previousDistanceSq >= (double)0.0F && var9 < this.previousDistanceSq;
         boolean var13 = var9 > (double)9.0F;
         boolean var14 = !(Boolean)this.weaponOnly.getValue() || this.isHoldingWeapon();
         boolean var15 = this.vulnerableTargetId == this.entityPlayer.getEntityId();
         boolean var16 = var15 && var9 <= (double)9.0F && var11 == 0 && var7 && var14;
         this.previousDistanceSq = var9;
         if (var11 == 0 && var14 && var7 && (var12 && var13 || var16)) {
            this.startLag();
         }
      }

      if (var1 instanceof AttackEvent var25) {
         if (!var25.isPreAttack() || !this.lagActive || var25.getEntity() == null) {
            return;
         }

         this.stopLag();
      }

      if (var1 instanceof Render3DEvent var26) {
         if (!this.lagActive) {
            this.resetRenderPositions();
            return;
         }

         if (!(Boolean)this.showPos.getValue()) {
            return;
         }

         if (mc.gameSettings.thirdPersonView == 0) {
            return;
         }

         Vec3 var27 = Client.packetLag.getVec3();
         if (var27 == null) {
            this.resetRenderPositions();
            return;
         }

         long var28 = System.currentTimeMillis();
         if (this.vec3_2 == null) {
            this.vec3 = var27;
            this.vec3_2 = var27;
            this.lastRenderTime = var28;
         }

         if (isVec3(var27, this.vec3_2)) {
            double var29 = Math.min((double)1.0F, (double)(var28 - this.lastRenderTime) / (double)80.0F);
            this.vec3 = computeVec3(this.vec3, this.vec3_2, var29);
            this.vec3_2 = var27;
            this.lastRenderTime = var28;
         }

         double var30 = Math.min((double)1.0F, (double)(var28 - this.lastRenderTime) / (double)80.0F);
         Vec3 var31 = computeVec3(this.vec3, this.vec3_2, var30);
         float var10 = mc.thePlayer.width / 2.0F;
         float var32 = mc.thePlayer.height;
         AxisAlignedBB var35 = new AxisAlignedBB(var31.xCoord - (double)var10, var31.yCoord, var31.zCoord - (double)var10, var31.xCoord + (double)var10, var31.yCoord + (double)var32, var31.zCoord + (double)var10);
         double var39 = RenderManager.P;
         double var40 = RenderManager.g;
         double var17 = RenderManager.m;
         AxisAlignedBB var19 = var35.offset(-var39, -var40, -var17);
         ColorRGBA var20 = ColorPalette.colorRGBA_14;
         float var21 = (float)var20.red / 255.0F;
         float var22 = (float)var20.green / 255.0F;
         float var23 = (float)var20.blue / 255.0F;
         float var24 = (float)var20.alpha / 255.0F;
         GL11.glPushMatrix();
         GlStateManager.enableBlend();
         GlStateManager.disableTexture2D();
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         GL11.glBlendFunc(770, 771);
         RenderUtil.begin3D();
         RenderUtil.applyColor(ColorUtil.toArgb(var20.red, var20.green, var20.blue, var20.alpha));
         RenderUtil.drawFilledBox(var19);
         RenderUtil.end3D();
         GL11.glLineWidth(1.0F);
         GL11.glColor4f(var21, var22, var23, var24);
         RenderGlobal.drawSelectionBoundingBox(var19);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         GL11.glPopMatrix();
      }

   }

   public void startLag() {
      this.packetQueueGate = new PacketQueueGate(PacketDirection.ONLY_OUTBOUND, new PacketCondition(this));
      Client.packetLag.processPacketQueueGate(this.packetQueueGate);
      this.lagActive = true;
   }

   public void stopLag() {
      if (this.lagActive) {
         if (this.packetQueueGate != null) {
            this.packetQueueGate.getIPacketCondition().force();
            this.packetQueueGate = null;
         }

         this.lagActive = false;
         this.resetRenderPositions();
      }
   }

   public void resetState() {
      this.entityPlayer = null;
      this.previousDistanceSq = (double)-1.0F;
      this.lagActive = false;
      this.lastPlayerHurtTime = 0;
      this.lastTargetHurtTime = 0;
      this.vulnerableTargetId = -1;
      this.wasSprinting = false;
      this.wasBlocking = false;
      this.packetQueueGate = null;
      this.resetRenderPositions();
   }

   public void resetRenderPositions() {
      this.vec3 = null;
      this.vec3_2 = null;
      this.lastRenderTime = 0L;
   }

   public boolean shouldPauseLag() {
      LagBlock var1 = (LagBlock)Client.getModuleManager().getObjectForClass(LagBlock.class);
      if (var1 != null && var1.isBlockingActive()) {
         return true;
      } else {
         KillAura var2 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
         if (var2 != null && var2.isEnabled() && var2.isBlockingActive()) {
            String var3 = var2.getAutoBlockModeName();
            return var3.equalsIgnoreCase("Hypixel") || var3.equalsIgnoreCase("Watchdog") || var3.equalsIgnoreCase("Dev4");
         } else {
            return false;
         }
      }
   }

   public boolean isHoldingWeapon() {
      return ItemUtil.isHoldingWeapon() || ItemUtil.isHoldingSword() || (Boolean)this.allowTools.getValue() && ItemUtil.isHoldingTool();
   }

   public EntityPlayer computeEntityPlayer(double var1) {
      EntityPlayer var3 = this.computeEntityPlayer_3(var1);
      return var3 != null ? var3 : this.computeEntityPlayer_2(var1);
   }

   public EntityPlayer computeEntityPlayer_2(double var1) {
      EntityPlayer var4 = null;
      double var5 = Double.MAX_VALUE;
      Iterator var7 = mc.theWorld.playerEntities.iterator();
      if (var7.hasNext()) {
         EntityPlayer var8 = (EntityPlayer)var7.next();
         if (!this.isEntityPlayer(var8, var1)) {
         }

         double var9 = this.getDoubleForEntity(var8);
         if (var9 < var5) {
            var4 = var8;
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

   public boolean isEntityPlayer(EntityPlayer var1, double var2) {
      if (var1 != null && var1 != mc.thePlayer && !var1.isDead && var1.deathTime == 0) {
         if ((Boolean)this.botCheck.getValue() && AntiBot.isEntity(var1)) {
            return false;
         } else if (FriendManager.isFriend(var1.getName())) {
            return false;
         } else if ((Boolean)this.teams.getValue() && TeamUtils.isEntityPlayer_2(var1)) {
            return false;
         } else {
            return this.getDoubleForEntity(var1) <= var2;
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

   public static boolean isVec3(Vec3 var0, Vec3 var1) {
      return Math.abs(var0.xCoord - var1.xCoord) > 1.0E-6 || Math.abs(var0.yCoord - var1.yCoord) > 1.0E-6 || Math.abs(var0.zCoord - var1.zCoord) > 1.0E-6;
   }

   public static Vec3 computeVec3(Vec3 var0, Vec3 var1, double var2) {
      if (var2 <= (double)0.0F) {
         return var0;
      } else {
         return var2 >= (double)1.0F ? var1 : new Vec3(var0.xCoord + (var1.xCoord - var0.xCoord) * var2, var0.yCoord + (var1.yCoord - var0.yCoord) * var2, var0.zCoord + (var1.zCoord - var0.zCoord) * var2);
      }
   }

   public boolean isEntityPlayer(EntityPlayer var1) {
      if (this.entityPlayer != null && var1 != null) {
         return this.entityPlayer.getEntityId() == var1.getEntityId();
      } else {
         return this.entityPlayer == var1;
      }
   }
}
