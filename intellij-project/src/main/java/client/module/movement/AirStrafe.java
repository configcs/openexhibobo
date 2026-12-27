package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.module.Module;
import client.module.ModuleInfo;

public class AirStrafe extends Module {
   int waterTicks;

   public AirStrafe(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {MoveEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof MoveEvent var3) {
         if (mc.thePlayer.isInWater()) {
            ++this.waterTicks;
            if (this.waterTicks == 4) {
               double var4 = (double)mc.thePlayer.movementInput.moveForward;
               double var6 = (double)mc.thePlayer.movementInput.moveStrafe;
               float var8 = mc.thePlayer.rotationYaw;
               if (var4 == (double)0.0F && var6 == (double)0.0F) {
                  var3.computeMoveEvent((double)0.0F);
                  var3.computeMoveEvent_3((double)0.0F);
               } else {
                  if (var4 != (double)0.0F) {
                     if (var6 > (double)0.0F) {
                        var6 = (double)1.0F;
                        var8 += (float)(var4 > (double)0.0F ? -45 : 45);
                     } else if (var6 < (double)0.0F) {
                        var8 += (float)(var4 > (double)0.0F ? 45 : -45);
                     }

                     var6 = (double)0.0F;
                     if (var4 > (double)0.0F) {
                        var4 = (double)1.0F;
                     } else if (var4 < (double)0.0F) {
                        var4 = (double)-1.0F;
                     }
                  }

                  var3.computeMoveEvent(var4 * 0.1000000059604645 * Math.cos(Math.toRadians((double)(var8 + 90.0F))) + var6 * 0.1000000059604645 * Math.sin(Math.toRadians((double)(var8 + 90.0F))));
                  var3.computeMoveEvent_3(var4 * 0.1000000059604645 * Math.sin(Math.toRadians((double)(var8 + 90.0F))) - var6 * 0.1000000059604645 * Math.cos(Math.toRadians((double)(var8 + 90.0F))));
               }
            }

            if (this.waterTicks >= 5) {
               double var9 = (double)mc.thePlayer.movementInput.moveForward;
               double var11 = (double)mc.thePlayer.movementInput.moveStrafe;
               float var13 = mc.thePlayer.rotationYaw;
               if (var9 == (double)0.0F && var11 == (double)0.0F) {
                  var3.computeMoveEvent((double)0.0F);
                  var3.computeMoveEvent_3((double)0.0F);
               } else {
                  if (var9 != (double)0.0F) {
                     if (var11 > (double)0.0F) {
                        var11 = (double)1.0F;
                        var13 += (float)(var9 > (double)0.0F ? -45 : 45);
                     } else if (var11 < (double)0.0F) {
                        var13 += (float)(var9 > (double)0.0F ? 45 : -45);
                     }

                     var11 = (double)0.0F;
                     if (var9 > (double)0.0F) {
                        var9 = (double)1.0F;
                     } else if (var9 < (double)0.0F) {
                        var9 = (double)-1.0F;
                     }
                  }

                  var3.computeMoveEvent(var9 * 0.21000001192092896 * Math.cos(Math.toRadians((double)(var13 + 90.0F))) + var11 * 0.21000001192092896 * Math.sin(Math.toRadians((double)(var13 + 90.0F))));
                  var3.computeMoveEvent_3(var9 * 0.21000001192092896 * Math.sin(Math.toRadians((double)(var13 + 90.0F))) - var11 * 0.21000001192092896 * Math.cos(Math.toRadians((double)(var13 + 90.0F))));
               }

               this.waterTicks = 0;
            }
         }
      }

   }
}
