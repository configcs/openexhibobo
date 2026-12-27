package client.util;

import exhibition.module.impl.gta.ZombieAim;

public class ProjectedPoint {
   public double distance;
   public RenderPoint renderPoint;

   public ProjectedPoint(final ZombieAim var1, double var2, RenderPoint var4) {
      this.distance = var2;
      this.renderPoint = var4;
   }

   public double getVal() {
      return this.distance;
   }

   public void setVal(double var1) {
      this.distance = var1;
   }

   public RenderPoint getRenderPoint() {
      return this.renderPoint;
   }
}
