package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.Vec3;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class PlayerPath {
   public EntityPlayer entityPlayer;
   public PathFinder pathFinder = new PathFinder(new WalkNodeProcessor());
   public float unusedAmount;
   public static float targetYaw;
   public static float targetPitch;

   public PlayerPath(String var1) {
      for(Object var4 : Minecraft.getMinecraft().theWorld.loadedEntityList) {
         if (var4 instanceof EntityPlayer var5 && var4 != null) {
            if (var5.getName().contains(var1)) {
               this.entityPlayer = var5;
            }
         }
      }

      if (this.entityPlayer != null) {
         this.updatePath();
         float[] var6 = this.getAmountArrayForVec3(this.entityPlayer.getPositionVector());
         targetYaw = var6[0];
         targetPitch = var6[1];
      }

   }

   public void updatePath() {
   }

   public static float angleDifference(float var0, float var1) {
      return ((var0 - var1) % 360.0F + 540.0F) % 360.0F - 180.0F;
   }

   public float[] getAmountArrayForVec3(Vec3 var1) {
      double var2 = Minecraft.getMinecraft().thePlayer.posX - var1.xCoord;
      double var4 = Minecraft.getMinecraft().thePlayer.posY + (double)Minecraft.getMinecraft().thePlayer.getEyeHeight() - var1.yCoord;
      double var6 = Minecraft.getMinecraft().thePlayer.posZ - var1.zCoord;
      double var8 = Math.atan2(var6, var2);
      double var10 = Math.atan2(var4, Math.sqrt(Math.pow(var2, (double)2.0F) + Math.pow(var6, (double)2.0F)));
      return new float[]{(float)Math.toDegrees(var8) + 90.0F, (float)Math.toDegrees(var10)};
   }
}
