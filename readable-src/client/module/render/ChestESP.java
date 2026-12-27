package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ChestESP extends Module {
   public ChestESP(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      Render3DEvent var3 = (Render3DEvent)var1;
      RenderUtil.begin3D();

      for(Object var5 : mc.theWorld.c) {
         if (var5 instanceof TileEntityChest) {
            TileEntityLockable var6 = (TileEntityLockable)var5;
            this.renderChest(var6, (double)var6.getPos().getX(), (double)var6.getPos().getY(), (double)var6.getPos().getZ());
         } else if (var5 instanceof TileEntityEnderChest) {
            TileEntityEnderChest var8 = (TileEntityEnderChest)var5;
            AxisAlignedBB var7 = new AxisAlignedBB((double)var8.getPos().getX() + (double)0.0625F, (double)var8.getPos().getY(), (double)var8.getPos().getZ() + (double)0.0625F, (double)var8.getPos().getX() + (double)0.9375F, (double)var8.getPos().getY() + (double)0.875F, (double)var8.getPos().getZ() + (double)0.9375F);
            RenderUtil.applyColor(ColorUtil.toArgb(150, 0, 252, 75));
            RenderUtil.drawFilledBox(var7.offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }

      RenderUtil.end3D();
   }

   public void renderChest(TileEntityLockable var1, double var2, double var4, double var6) {
      if (!var1.isLocked()) {
         TileEntityChest var9 = (TileEntityChest)var1;
         Vec3 var10;
         Vec3 var11;
         if (var9.adjacentChestZNeg != null) {
            var10 = new Vec3(var2 + (double)0.0625F, var4, var6 - (double)0.9375F);
            var11 = new Vec3(var2 + (double)0.9375F, var4 + (double)0.875F, var6 + (double)0.9375F);
         } else if (var9.adjacentChestXNeg != null) {
            var10 = new Vec3(var2 + (double)0.9375F, var4, var6 + (double)0.0625F);
            var11 = new Vec3(var2 - (double)0.9375F, var4 + (double)0.875F, var6 + (double)0.9375F);
         } else {
            if (var9.adjacentChestXPos != null || var9.adjacentChestZPos != null) {
               return;
            }

            var10 = new Vec3(var2 + (double)0.0625F, var4, var6 + (double)0.0625F);
            var11 = new Vec3(var2 + (double)0.9375F, var4 + (double)0.875F, var6 + (double)0.9375F);
         }

         if (((TileEntityChest)var1).getChestType() != 0) {
            GL11.glColor4d(0.9, 0.3, 0.3, 0.3);
         } else if (!var9.G && !(var9.lidAngle > 0.0F)) {
            RenderUtil.applyColor(ColorPalette.colorRGBA_13.toArgb());
         } else {
            GL11.glColor4d(0.3, 0.3, 0.3, 0.3);
         }

         RenderUtil.drawFilledBox(new AxisAlignedBB(var10.xCoord - RenderManager.P, var10.yCoord - RenderManager.g, var10.zCoord - RenderManager.m, var11.xCoord - RenderManager.P, var11.yCoord - RenderManager.g, var11.zCoord - RenderManager.m));
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
