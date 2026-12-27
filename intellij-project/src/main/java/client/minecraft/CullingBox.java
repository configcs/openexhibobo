package client.minecraft;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.util.AxisAlignedBB;

public class CullingBox extends AxisAlignedBB {
   public int lastCheckId = -1;
   public boolean isVisible = false;

   public CullingBox(double var1, double var3, double var5, double var7, double var9, double var11) {
      super(var1, var3, var5, var7, var9, var11);
   }

   public boolean isICamera(ICamera var1, int var2) {
      if (this.lastCheckId != var2) {
         this.isVisible = var1 instanceof Frustum && ((Frustum)var1).u(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
         this.lastCheckId = var2;
      }

      return this.isVisible;
   }
}
