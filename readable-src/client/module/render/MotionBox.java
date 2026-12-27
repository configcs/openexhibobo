package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.AxisAlignedBB;

public class MotionBox extends Module {
   public MotionBox(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      EntityPlayerSP var2 = mc.thePlayer;
      double var3 = 0.01;
      AxisAlignedBB var5 = var2.getEntityBoundingBox();
      double var6 = (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * (double)1.5F;
      double var8 = (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * (double)1.5F;
      AxisAlignedBB var10 = (new AxisAlignedBB(var5.minX - var2.posX + var6, var5.minY - var2.posY, var5.minZ - var2.posZ + var8, var5.maxX - var2.posX + var6, var5.minY - var2.posY + (double)0.01F, var5.maxZ - var2.posZ + var8)).p(var3, var3, var3);
   }
}
