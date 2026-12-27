package client.util;

import client.event.MoveEvent;
import client.event.PlayerMotionEvent;
import client.module.movement.Scaffold;
import client.network.PacketUtil;
import exhibition.Client;
import exhibition.module.impl.movement.Speed;
import exhibition.util.HypixelUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.util.AxisAlignedBB;

public class MovementUtil {
   public static void setJumpMotion(MoveEvent var0, Speed var1) {
      if (HypixelUtil.isOnHypixel() && (Boolean)var1.strafeFix.getValue() && var1.strafeFixTicks > 0) {
         var0.computeMoveEvent_2((double)0.424F + (double)1.0E-4F * Math.random());
      }

      var0.computeMoveEvent_2((double)0.42F);
   }

   public static void setStrafeFixJumpMotion(MoveEvent var0, Speed var1) {
      if (HypixelUtil.isOnHypixel() && (Boolean)var1.strafeFix.getValue()) {
         var0.computeMoveEvent_2(0.39999998688698);
      }

      var0.computeMoveEvent_2((double)0.42F);
   }

   public static void correctMotionY(PlayerMotionEvent var0, EntityPlayer var1) {
      boolean var3 = var1.worldObj.t((Entity)var1, (AxisAlignedBB)var1.boundingBox.p(0.2, (double)0.0F, 0.2).offset((double)0.0F, -0.6, (double)0.0F)).size() > 0;
      if (!Client.getModuleManager().isClass(Scaffold.class)) {
         double var4 = MathUtil.roundToMultiple(MathUtil.round(var0.getVal(), 3) % (double)1.0F, 0.001);
         if (var0.isOnGround() && MathUtil.round(var1.lastTickPosY - var1.posY, 3) == (double)0.375F) {
            var0.computePlayerMotionEvent_3(false);
         }

         if (Speed.speedState < 5 || var1.fallDistance == 0.0F) {
            return;
         }

         if (var3 && var4 % (double)0.015625F == (double)0.0F) {
            var0.computePlayerMotionEvent(MathUtil.roundToMultiple(var0.getVal(), (double)0.015625F));
            var0.computePlayerMotionEvent_3(true);
         }
      }

      if (!var0.isOnGround() && MathUtil.roundToMultiple(var0.getVal(), (double)0.015625F) % (double)1.0F == (double)0.015625F && var1.fallDistance > 0.0F) {
         var0.computePlayerMotionEvent(MathUtil.roundToMultiple(var0.getVal(), (double)0.015625F));
         var0.computePlayerMotionEvent_3(true);
      }

   }

   public static void applyHypixelMotion(PlayerMotionEvent var0, EntityPlayerSP var1) {
      if (HypixelUtil.isOnHypixel()) {
         var0.computePlayerMotionEvent(var0.getVal() + (double)0.005F + (double)1.0E-4F * Math.random());
         var1.setPosition(var1.posX, var0.getVal(), var1.posZ);
      }

   }

   public static void handlePlayerMotion(PlayerMotionEvent var0) {
      if (HypixelUtil.isOnHypixel()) {
         PacketUtil.processPacket(new C03PacketPlayer(true));
      }

      PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition((double)0.0F, var0.getVal() + 0.42, (double)0.0F, true));
   }
}
