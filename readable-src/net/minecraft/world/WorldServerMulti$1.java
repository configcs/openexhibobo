package net.minecraft.world;

import net.minecraft.world.border.IBorderListener;
import net.minecraft.world.border.WorldBorder;

public class WorldServerMulti$1 implements IBorderListener {
   final WorldServerMulti this$0;

   WorldServerMulti$1(WorldServerMulti var1) {
      this.this$0 = var1;
   }

   public void onSizeChanged(WorldBorder var1, double var2) {
      this.this$0.getWorldBorder().setTransition(var2);
   }

   public void onTransitionStarted(WorldBorder var1, double var2, double var4, long var6) {
      this.this$0.getWorldBorder().setTransition(var2, var4, var6);
   }

   public void onCenterChanged(WorldBorder var1, double var2, double var4) {
      this.this$0.getWorldBorder().setCenter(var2, var4);
   }

   public void r(WorldBorder var1, int var2) {
      this.this$0.getWorldBorder().H(var2);
   }

   public void k(WorldBorder var1, int var2) {
      this.this$0.getWorldBorder().G(var2);
   }

   public void k(WorldBorder var1, double var2) {
      this.this$0.getWorldBorder().k(var2);
   }

   public void D(WorldBorder var1, double var2) {
      this.this$0.getWorldBorder().m(var2);
   }
}
