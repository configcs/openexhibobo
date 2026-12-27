package exhibition.module.impl.render;

import client.event.BlockBoundsEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PreLivingUpdateEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.Setting;
import com.mojang.authlib.GameProfile;
import exhibition.Client;
import exhibition.module.impl.combat.AntiVelocity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook$EnumFlags;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class Freecam extends Module {
   public String speedKey = "SPEED";
   public EntityOtherPlayerMP entityOtherPlayerMP;
   public Vec3 vec3;
   public int positionUpdateTicks;
   float lastSentYaw;
   float lastSentPitch;
   double lastSentX;
   double lastSentY;
   double lastSentZ;

   public Freecam(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.speedKey, new Setting(this.speedKey, (double)1.0F, "Movement speed."));
   }

   public void onDisable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (this.entityOtherPlayerMP == null) {
            if (this.vec3 != null) {
               mc.thePlayer.setPositionAndRotation(this.vec3.k(), this.vec3.u(), this.vec3.j(), mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
            }

         } else {
            mc.thePlayer.Tx = this.positionUpdateTicks;
            mc.thePlayer.T7 = this.lastSentYaw;
            mc.thePlayer.Tg = this.lastSentPitch;
            mc.thePlayer.Tk = this.lastSentX;
            mc.thePlayer.TH = this.lastSentY;
            mc.thePlayer.To = this.lastSentZ;
            mc.thePlayer.lastTickPosX = this.entityOtherPlayerMP.posX;
            mc.thePlayer.lastTickPosY = this.entityOtherPlayerMP.posY;
            mc.thePlayer.lastTickPosZ = this.entityOtherPlayerMP.posZ;
            mc.thePlayer.setPositionAndRotation(this.entityOtherPlayerMP.posX, this.entityOtherPlayerMP.posY, this.entityOtherPlayerMP.posZ, this.entityOtherPlayerMP.rotationYaw, this.entityOtherPlayerMP.rotationPitch);
            mc.thePlayer.setVelocity(this.entityOtherPlayerMP.motionX, this.entityOtherPlayerMP.motionY, this.entityOtherPlayerMP.motionZ);
            mc.theWorld.removeEntityFromWorld(69420);
            mc.renderGlobal.loadRenderers();
            mc.thePlayer.noClip = false;
         }
      }
   }

   public void onEnable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         WorldClient var10003 = mc.theWorld;
         UUID var10006 = new UUID(69L, 96L);
         String var10007 = mc.thePlayer.getName();
         this.entityOtherPlayerMP = new EntityOtherPlayerMP(var10003, new GameProfile(var10006, var10007 + " [Bot]"));
         mc.theWorld.addEntityToWorld(69420, this.entityOtherPlayerMP);
         this.entityOtherPlayerMP.inventory = mc.thePlayer.inventory;
         this.entityOtherPlayerMP.inventoryContainer = mc.thePlayer.inventoryContainer;
         this.entityOtherPlayerMP.setPositionAndRotation(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
         this.entityOtherPlayerMP.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
         this.entityOtherPlayerMP.rotationYawHead = mc.thePlayer.rotationYawHead;
         this.entityOtherPlayerMP.onGround = mc.thePlayer.onGround;
         this.entityOtherPlayerMP.motionX = mc.thePlayer.motionX;
         this.entityOtherPlayerMP.motionY = mc.thePlayer.onGround ? (double)0.0F : mc.thePlayer.motionY;
         this.entityOtherPlayerMP.motionZ = mc.thePlayer.motionZ;
         this.entityOtherPlayerMP.capabilities = mc.thePlayer.capabilities;
         this.entityOtherPlayerMP.noClip = false;
         this.positionUpdateTicks = mc.thePlayer.Tx;
         this.lastSentYaw = mc.thePlayer.T7;
         this.lastSentPitch = mc.thePlayer.Tg;
         this.lastSentX = mc.thePlayer.Tk;
         this.lastSentY = mc.thePlayer.TH;
         this.lastSentZ = mc.thePlayer.To;
         this.vec3 = mc.thePlayer.getPositionVector();
         mc.renderGlobal.loadRenderers();
      } else {
         this.toggle();
      }
   }

   public static double getFreecamSpeed() {
      double var0 = 0.2873;
      if (Minecraft.getMinecraft().thePlayer.isPotionActive(Potion.moveSpeed)) {
         int var2 = Minecraft.getMinecraft().thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
         var0 *= (double)1.0F + 0.2 * (double)(var2 + 1);
      }

      return var0;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, PacketEvent.class, BlockBoundsEvent.class, MoveEvent.class, PreLivingUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         float var3 = ((Number)((Setting)this.settingMap.get(this.speedKey)).getValue()).floatValue() / 5.0F;
         if (var1 instanceof PlayerMotionEvent) {
            mc.thePlayer.noClip = true;
            PlayerMotionEvent var4 = (PlayerMotionEvent)var1.getEvent();
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var21 = (PacketEvent)var1.getEvent();
            Packet var5 = var21.getPacket();
            if (this.entityOtherPlayerMP == null) {
               return;
            }

            AntiVelocity var6 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
            if (var5 instanceof S08PacketPlayerPosLook) {
               S08PacketPlayerPosLook var7 = (S08PacketPlayerPosLook)var5;
               EntityOtherPlayerMP var8 = this.entityOtherPlayerMP;
               double var9 = var7.getX();
               double var11 = var7.getY();
               double var13 = var7.getZ();
               float var15 = var7.getYaw();
               float var16 = var7.getPitch();
               if (var7.F().contains(S08PacketPlayerPosLook$EnumFlags.X)) {
                  var9 += var8.posX;
               } else {
                  var8.motionX = (double)0.0F;
               }

               if (var7.F().contains(S08PacketPlayerPosLook$EnumFlags.Y)) {
                  var11 += var8.posY;
               } else {
                  var8.motionY = (double)0.0F;
               }

               if (var7.F().contains(S08PacketPlayerPosLook$EnumFlags.Z)) {
                  var13 += var8.posZ;
               } else {
                  var8.motionZ = (double)0.0F;
               }

               if (var7.F().contains(S08PacketPlayerPosLook$EnumFlags.X_ROT)) {
                  var16 += var8.rotationPitch;
               }

               if (var7.F().contains(S08PacketPlayerPosLook$EnumFlags.Y_ROT)) {
                  var15 += var8.rotationYaw;
               }

               ((EntityPlayer)var8).setPositionAndRotation(var9, var11, var13, var15, var16);
               PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var8.posX, ((EntityPlayer)var8).getEntityBoundingBox().minY, var8.posZ, var8.rotationYaw, var8.rotationPitch, false));
               var1.setCancelled(true);
            }

            if (var5 instanceof S12PacketEntityVelocity) {
               S12PacketEntityVelocity var27 = (S12PacketEntityVelocity)var5;
               if (var27.getEntityID() == mc.thePlayer.getEntityId()) {
                  double var31 = (double)var27.getMotionX() / (double)8000.0F;
                  double var33 = (double)var27.getMotionY() / (double)8000.0F;
                  double var12 = (double)var27.getMotionZ() / (double)8000.0F;
                  double var14 = (double)1.0F;
                  double var34 = (double)1.0F;
                  if (var6.isEnabled()) {
                     int var18 = ((Number)((Setting)var6.getSettingMap().get("VERTICAL")).getValue()).intValue();
                     int var19 = ((Number)((Setting)var6.getSettingMap().get("HORIZONTAL")).getValue()).intValue();
                     var14 = (double)var19 / (double)100.0F;
                     var34 = (double)var18 / (double)100.0F;
                  }

                  this.entityOtherPlayerMP.setVelocity(var31 * var14, var33 * var34, var12 * var14);
               }
            } else if (var5 instanceof S27PacketExplosion) {
               S27PacketExplosion var26 = (S27PacketExplosion)var5;
               if (var6.isEnabled()) {
                  double var30 = ((Number)((Setting)var6.getSettingMap().get("VERTICAL")).getValue()).doubleValue();
                  double var10 = ((Number)((Setting)var6.getSettingMap().get("HORIZONTAL")).getValue()).doubleValue();
                  if (var30 != (double)0.0F || var10 != (double)0.0F) {
                     var26.a = (float)((double)var26.a * (var10 / (double)100.0F));
                     var26.N = (float)((double)var26.N * (var30 / (double)100.0F));
                     var26.M = (float)((double)var26.M * (var10 / (double)100.0F));
                  }
               }

               EntityOtherPlayerMP var10000 = this.entityOtherPlayerMP;
               var10000.motionX += (double)var26.w();
               var10000 = this.entityOtherPlayerMP;
               var10000.motionY += (double)var26.I();
               var10000 = this.entityOtherPlayerMP;
               var10000.motionZ += (double)var26.t();
            }

            if (var5 instanceof C03PacketPlayer || var5.getClass().isAssignableFrom(C03PacketPlayer.class) || var5.getClass().isAssignableFrom(C03PacketPlayer$C04PacketPlayerPosition.class) || var5.getClass().isAssignableFrom(C03PacketPlayer$C05PacketPlayerLook.class) || var5.getClass().isAssignableFrom(C03PacketPlayer$C06PacketPlayerPosLook.class)) {
               this.updateMovementPacket(var21, this.entityOtherPlayerMP);
            }

            if (var5 instanceof C0BPacketEntityAction || var5 instanceof C08PacketPlayerBlockPlacement || var5 instanceof C07PacketPlayerDigging) {
               var1.setCancelled(true);
            }
         }

         if (var1 instanceof BlockBoundsEvent) {
            BlockBoundsEvent var22 = (BlockBoundsEvent)var1;
            var22.setBoundingBox((AxisAlignedBB)null);
         }

         if (var1 instanceof MoveEvent) {
            MoveEvent var23 = (MoveEvent)var1;
            if (mc.theWorld.isAreaLoaded(new BlockPos(this.vec3), 2)) {
               this.simulateMovement(this.entityOtherPlayerMP, 0.0F, 0.0F);
            }

            if (mc.thePlayer.movementInput.jump) {
               var23.computeMoveEvent_2(mc.thePlayer.motionY = (double)(var3 / 2.0F));
            } else if (mc.thePlayer.movementInput.sneak) {
               var23.computeMoveEvent_2(mc.thePlayer.motionY = (double)(-var3 / 2.0F));
            } else {
               var23.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.0F);
            }

            var3 = (float)Math.max((double)var3, getFreecamSpeed());
            double var25 = (double)mc.thePlayer.movementInput.moveForward;
            double var28 = (double)mc.thePlayer.movementInput.moveStrafe;
            float var32 = mc.thePlayer.rotationYaw;
            if (var25 == (double)0.0F && var28 == (double)0.0F) {
               var23.computeMoveEvent((double)0.0F);
               var23.computeMoveEvent_3((double)0.0F);
            } else {
               if (var25 != (double)0.0F) {
                  if (var28 > (double)0.0F) {
                     var28 = (double)1.0F;
                     var32 += (float)(var25 > (double)0.0F ? -45 : 45);
                  } else if (var28 < (double)0.0F) {
                     var32 += (float)(var25 > (double)0.0F ? 45 : -45);
                  }

                  var28 = (double)0.0F;
                  if (var25 > (double)0.0F) {
                     var25 = (double)1.0F;
                  } else {
                     var25 = (double)-1.0F;
                  }
               }

               var23.computeMoveEvent(var25 * (double)var3 * Math.cos(Math.toRadians((double)(var32 + 90.0F))) + var28 * (double)var3 * Math.sin(Math.toRadians((double)(var32 + 90.0F))));
               var23.computeMoveEvent_3(var25 * (double)var3 * Math.sin(Math.toRadians((double)(var32 + 90.0F))) - var28 * (double)var3 * Math.cos(Math.toRadians((double)(var32 + 90.0F))));
            }
         }

         if (var1 instanceof PreLivingUpdateEvent) {
            PreLivingUpdateEvent var24 = (PreLivingUpdateEvent)var1;
            var24.setCancelled(true);
         }

      }
   }

   public void updateMovementPacket(PacketEvent var1, EntityPlayer var2) {
      double var4 = var2.posX - this.lastSentX;
      double var6 = var2.getEntityBoundingBox().minY - this.lastSentY;
      double var8 = var2.posZ - this.lastSentZ;
      double var10 = (double)(var2.rotationYaw - this.lastSentYaw);
      double var12 = (double)(var2.rotationPitch - this.lastSentPitch);
      boolean var14 = var4 * var4 + var6 * var6 + var8 * var8 > 9.0E-4 || this.positionUpdateTicks >= 20;
      boolean var15 = var10 != (double)0.0F || var12 != (double)0.0F;
      if (var2.ridingEntity == null) {
         if (var14 && var15) {
            var1.setPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var2.posX, var2.getEntityBoundingBox().minY, var2.posZ, var2.rotationYaw, var2.rotationPitch, var2.onGround));
         } else if (var14) {
            var1.setPacket(new C03PacketPlayer$C04PacketPlayerPosition(var2.posX, var2.getEntityBoundingBox().minY, var2.posZ, var2.onGround));
         } else if (var15) {
            var1.setPacket(new C03PacketPlayer$C05PacketPlayerLook(var2.rotationYaw, var2.rotationPitch, var2.onGround));
         } else {
            var1.setPacket(new C03PacketPlayer(var2.onGround));
         }
      } else {
         var1.setPacket(new C03PacketPlayer$C06PacketPlayerPosLook(var2.motionX, (double)-999.0F, var2.motionZ, var2.rotationYaw, var2.rotationPitch, var2.onGround));
         var14 = false;
      }

      ++this.positionUpdateTicks;
      if (var14) {
         this.lastSentX = var2.posX;
         this.lastSentY = var2.posY;
         this.lastSentZ = var2.posZ;
         this.positionUpdateTicks = 0;
      }

      if (var15) {
         this.lastSentYaw = var2.rotationYaw;
         this.lastSentPitch = var2.rotationPitch;
      }

   }

   public void simulateMovement(EntityPlayer var1, float var2, float var3) {
      if (var1.isInWater() && !var1.capabilities.isFlying) {
         double var12 = var1.posY;
         float var14 = 0.8F;
         float var16 = 0.02F;
         float var17 = (float)EnchantmentHelper.C(var1);
         if (var17 > 3.0F) {
            var17 = 3.0F;
         }

         if (!var1.onGround) {
            var17 *= 0.5F;
         }

         if (var17 > 0.0F) {
            var14 += (0.54600006F - var14) * var17 / 3.0F;
            var16 += (var1.getAIMoveSpeed() * 1.0F - var16) * var17 / 3.0F;
         }

         var1.moveFlying(var2, var3, var16);
         var1.moveEntity(var1.motionX, var1.motionY, var1.motionZ);
         var1.motionX *= (double)var14;
         var1.motionY *= (double)0.8F;
         var1.motionZ *= (double)var14;
         var1.motionY -= 0.02;
         if (var1.isCollidedHorizontally && var1.isOffsetPositionInLiquid(var1.motionX, var1.motionY + (double)0.6F - var1.posY + var12, var1.motionZ)) {
            var1.motionY = (double)0.3F;
         }
      } else if (var1.isInLava() && !var1.capabilities.isFlying) {
         double var11 = var1.posY;
         var1.moveFlying(var2, var3, 0.02F);
         var1.moveEntity(var1.motionX, var1.motionY, var1.motionZ);
         var1.motionX *= (double)0.5F;
         var1.motionY *= (double)0.5F;
         var1.motionZ *= (double)0.5F;
         var1.motionY -= 0.02;
         if (var1.isCollidedHorizontally && var1.isOffsetPositionInLiquid(var1.motionX, var1.motionY + (double)0.6F - var1.posY + var11, var1.motionZ)) {
            var1.motionY = (double)0.3F;
         }
      } else {
         float var5 = 0.91F;
         if (var1.onGround) {
            var5 = mc.thePlayer.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(var1.posX), MathHelper.floorDouble(var1.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(var1.posZ))).getBlock().slipperiness * 0.91F;
         }

         float var6 = 0.16277136F / (var5 * var5 * var5);
         float var7;
         if (var1.onGround) {
            var7 = var1.getAIMoveSpeed() * var6;
         } else {
            var7 = var1.jumpMovementFactor;
         }

         var1.moveFlying(var2, var3, var7);
         var5 = 0.91F;
         if (var1.onGround) {
            var5 = mc.thePlayer.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(var1.posX), MathHelper.floorDouble(var1.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(var1.posZ))).getBlock().slipperiness * 0.91F;
         }

         if (var1.isOnLadder()) {
            float var8 = 0.15F;
            var1.motionX = MathHelper.clampDouble(var1.motionX, (double)(-var8), (double)var8);
            var1.motionZ = MathHelper.clampDouble(var1.motionZ, (double)(-var8), (double)var8);
            var1.fallDistance = 0.0F;
            if (var1.motionY < -0.15) {
               var1.motionY = -0.15;
            }

            boolean var9 = var1.isSneaking() && var1 instanceof EntityPlayer;
            if (var9 && var1.motionY < (double)0.0F) {
               var1.motionY = (double)0.0F;
            }
         }

         var1.moveEntity(var1.motionX, var1.motionY, var1.motionZ);
         if (var1.isCollidedHorizontally && var1.isOnLadder()) {
            var1.motionY = 0.2;
         }

         if (mc.thePlayer.worldObj.isRemote && (!mc.thePlayer.worldObj.isBlockLoaded(new BlockPos((int)var1.posX, 0, (int)var1.posZ)) || !mc.thePlayer.worldObj.getChunkFromBlockCoords(new BlockPos((int)var1.posX, 0, (int)var1.posZ)).isLoaded())) {
            if (var1.posY > (double)0.0F) {
               var1.motionY = -0.1;
            } else {
               var1.motionY = (double)0.0F;
            }
         } else {
            var1.motionY -= 0.08;
         }

         var1.motionY *= (double)0.98F;
         var1.motionX *= (double)var5;
         var1.motionZ *= (double)var5;
      }

      var1.q9 = var1.limbSwingAmount;
      double var13 = var1.posX - var1.prevPosX;
      double var15 = var1.posZ - var1.prevPosZ;
      float var18 = MathHelper.sqrt_double(var13 * var13 + var15 * var15) * 4.0F;
      if (var18 > 1.0F) {
         var18 = 1.0F;
      }

      var1.limbSwingAmount += (var18 - var1.limbSwingAmount) * 0.4F;
      var1.limbSwing += var1.limbSwingAmount;
   }
}
