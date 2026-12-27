package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class WaterHop extends Module {
   public boolean isBoosting = false;
   public int hopStage = 0;

   public WaterHop(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      PlayerMotionEvent var3 = (PlayerMotionEvent)var1;
      if (var3.isPre()) {
         if (mc.thePlayer.onGround || mc.thePlayer.isOnLadder()) {
            this.isBoosting = false;
         }

         if (mc.thePlayer.motionY > (double)0.0F && this.isBoosting) {
            if (mc.thePlayer.motionY <= (double)0.1127F) {
               EntityPlayerSP var10000 = mc.thePlayer;
               var10000.motionY *= (double)1.267F;
            }

            EntityPlayerSP var4 = mc.thePlayer;
            var4.motionY += (double)0.05172F;
         }

         if (isInLiquid() && !mc.thePlayer.isSneaking()) {
            if (this.hopStage < 3) {
               mc.thePlayer.motionY = (double)0.13F;
               ++this.hopStage;
               this.isBoosting = false;
            } else {
               mc.thePlayer.motionY = (double)0.5F;
               this.hopStage = 0;
               this.isBoosting = true;
            }
         }
      }

   }

   public static boolean isInLiquid() {
      AxisAlignedBB var1 = mc.thePlayer.boundingBox.D(0.001, 0.001, 0.001);
      int var2 = MathHelper.floorDouble(var1.minX);
      int var3 = MathHelper.floorDouble(var1.maxX + (double)1.0F);
      int var4 = MathHelper.floorDouble(var1.minY);
      int var5 = MathHelper.floorDouble(var1.maxY + (double)1.0F);
      int var6 = MathHelper.floorDouble(var1.minZ);
      int var7 = MathHelper.floorDouble(var1.maxZ + (double)1.0F);
      new Vec3((double)0.0F, (double)0.0F, (double)0.0F);

      for(int var8 = var2; var8 < var3; ++var8) {
         for(int var9 = var4; var9 < var5; ++var9) {
            for(int var10 = var6; var10 < var7; ++var10) {
               Block var11 = mc.theWorld.getBlockState(new BlockPos(var8, var9, var10)).getBlock();
               if (var11 instanceof BlockLiquid) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
