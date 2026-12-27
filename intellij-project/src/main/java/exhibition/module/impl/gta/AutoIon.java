package exhibition.module.impl.gta;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.AxisAlignedBB;

public class AutoIon extends Module {
   public static EntityPlayer entityPlayer;
   int olympiasSlot;
   public static float targetYaw = 0.0F;
   public float targetPitch;

   public AutoIon(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("OLYMPIAS", new Setting("OLYMPIAS", 5, "Oly count", (double)1.0F, (double)1.0F, (double)9.0F));
      this.settingMap.put("AIMBOT", new Setting("AIMBOT", false, "Silent Aim"));
      this.settingMap.put("SHOWAIM", new Setting("SHOWAIM", true, "Shows where Aimbot will aim."));
      this.settingMap.put("RANGE", new Setting("RANGE", 5, "Range"));
   }

   public void onEnable() {
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         if (AutoBandage.usingBandage) {
            return;
         }

         if (var3.isPre() && entityPlayer == null) {
            targetYaw = mc.thePlayer.rotationYaw;
         }

         if (mc.thePlayer.isSneaking()) {
            if (var3.isPre()) {
               if ((Boolean)((Setting)this.settingMap.get("AIMBOT")).getValue()) {
                  entityPlayer = (EntityPlayer)this.getEntityLivingBase();
                  if (entityPlayer != null) {
                     float[] var4 = this.getAmountArrayForEntity(entityPlayer);
                     var3.computePlayerMotionEvent_2(targetYaw = var4[0]);
                     var3.computePlayerMotionEvent(var4[1]);
                  }
               }

               if (!AutoBandage.usingBandage) {
                  mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(this.olympiasSlot));
               }
            }

            if (var3.isPost()) {
               mc.getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
               int var12 = ((Number)((Setting)this.settingMap.get("OLYMPIAS")).getValue()).intValue();
               if (this.olympiasSlot >= var12 - 1) {
                  this.olympiasSlot = 0;
               } else {
                  ++this.olympiasSlot;
               }
            }
         } else {
            entityPlayer = null;
            this.olympiasSlot = 0;
         }
      } else {
         Render3DEvent var11 = (Render3DEvent)var1;
         if (entityPlayer != null) {
            double[] var13 = this.getValArrayForEntity(entityPlayer);
            double var5 = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * (double)var11.partialTicks - RenderManager.P;
            double var7 = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * (double)var11.partialTicks - RenderManager.g;
            double var9 = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * (double)var11.partialTicks - RenderManager.m;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var5, var7, var9);
            RenderUtil.drawBoundingBoxStub(new AxisAlignedBB(var13[0] - (double)0.5F, var13[1], var13[2] - (double)0.5F, var13[0] + (double)0.5F, var13[1] + (double)2.0F, var13[2] + (double)0.5F), ColorUtil.toArgb(255, 0, 0, 100), true);
            GlStateManager.popMatrix();
         }
      }

   }

   public double[] getValArrayForEntity(Entity var1) {
      double var2 = var1.posX - var1.lastTickPosX;
      double var4 = var1.posZ - var1.lastTickPosZ;
      double var6 = var1.posY - var1.lastTickPosY;
      double var8 = (double)mc.thePlayer.getDistanceToEntity(var1);
      var8 -= var8 % 0.8;
      double var10 = (double)1.0F;
      double var12 = (double)1.0F;
      boolean var14 = var1.isSprinting();
      var10 = var8 / 0.8 * var2 * (var14 ? 1.2 : 1.1);
      var12 = var8 / 0.8 * var4 * (var14 ? 1.2 : 1.1);
      double var15 = var8 / 0.8 * var6 * 0.1;
      double var17 = var1.posX + var10 - mc.thePlayer.posX;
      double var19 = var1.posZ + var12 - mc.thePlayer.posZ;
      double var21 = var1.posY + var15 - mc.thePlayer.posY;
      return new double[]{var17, var21, var19};
   }

   public float[] getAmountArrayForEntity(Entity var1) {
      double var2 = var1.posX - var1.lastTickPosX;
      double var4 = var1.posZ - var1.lastTickPosZ;
      double var6 = var1.posY - var1.lastTickPosY;
      double var8 = (double)mc.thePlayer.getDistanceToEntity(var1);
      var8 -= var8 % 0.8;
      double var10 = (double)1.0F;
      double var12 = (double)1.0F;
      boolean var14 = var1.isSprinting();
      var10 = var8 / 0.8 * var2 * (var14 ? 1.2 : 1.1);
      var12 = var8 / 0.8 * var4 * (var14 ? 1.2 : 1.1);
      double var15 = var8 / 0.8 * var6 * 0.1;
      double var17 = var1.posX + var10 - mc.thePlayer.posX;
      double var19 = var1.posZ + var12 - mc.thePlayer.posZ;
      double var21 = mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight() - (var1.posY + (double)var1.getEyeHeight()) - var15;
      double var23 = (double)mc.thePlayer.getDistanceToEntity(var1);
      float var25 = (float)Math.toDegrees(Math.atan2(var19, var17)) - 90.0F;
      float var26 = (float)Math.toDegrees(Math.atan2(var21, var23));
      return new float[]{var25, var26};
   }

   public EntityLivingBase getEntityLivingBase() {
      ArrayList var2 = new ArrayList();

      for(Object var4 : mc.theWorld.getLoadedEntityList()) {
         if (var4 instanceof EntityLivingBase var5) {
            if (this.isEntity(var5)) {
               var2.add(var5);
            }
         }
      }

      if (var2.isEmpty()) {
         return null;
      } else {
         var2.sort(Comparator.comparingDouble(AutoIon::lambda$getBestEntity$0));
         return (EntityLivingBase)var2.get(0);
      }
   }

   public boolean isEntity(Entity var1) {
      if (var1 instanceof EntityLivingBase var2) {
         float var3 = ((Number)((Setting)this.settingMap.get("RANGE")).getValue()).floatValue();
         if (mc.thePlayer.isEntityAlive() && var2.isEntityAlive() && var2.getDistanceToEntity(mc.thePlayer) <= var3 && mc.thePlayer.canEntityBeSeen(var2) && var2 instanceof EntityPlayer var4) {
            return !FriendManager.isFriend(var4.getName());
         }
      }

      return false;
   }

   public static double lambda$getBestEntity$0(EntityLivingBase var0) {
      return (double)(Math.abs(RotationUtil.getYawDeltaTo(var0.posX, var0.posZ)) + Math.abs(RotationUtil.getAdjustedPitchDeltaTo(var0, var0.posY)));
   }
}
