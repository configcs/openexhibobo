package net.minecraft.world.border;

public interface IBorderListener {
   void onSizeChanged(WorldBorder var1, double var2);

   void onTransitionStarted(WorldBorder var1, double var2, double var4, long var6);

   void onCenterChanged(WorldBorder var1, double var2, double var4);

   void r(WorldBorder var1, int var2);

   void k(WorldBorder var1, int var2);

   void k(WorldBorder var1, double var2);

   void D(WorldBorder var1, double var2);
}
