package net.minecraft.client.gui;

public class GuiPageButtonList$GuiSlideEntry extends GuiPageButtonList$GuiListEntry {
   public final GuiSlider$FormatHelper J;
   public final float K;
   public final float Q;
   public final float k;

   public GuiPageButtonList$GuiSlideEntry(int var1, String var2, boolean var3, GuiSlider$FormatHelper var4, float var5, float var6, float var7) {
      super(var1, var2, var3);
      this.J = var4;
      this.K = var5;
      this.Q = var6;
      this.k = var7;
   }

   public GuiSlider$FormatHelper O() {
      return this.J;
   }

   public float q() {
      return this.K;
   }

   public float L() {
      return this.Q;
   }

   public float Y() {
      return this.k;
   }
}
