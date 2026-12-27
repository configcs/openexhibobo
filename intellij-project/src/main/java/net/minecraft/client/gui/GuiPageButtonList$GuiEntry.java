package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;

public class GuiPageButtonList$GuiEntry implements GuiListExtended$IGuiListEntry {
   public final Minecraft v = Minecraft.getMinecraft();
   public final Gui F;
   public final Gui E;
   public Gui f;

   public GuiPageButtonList$GuiEntry(Gui var1, Gui var2) {
      this.F = var1;
      this.E = var2;
   }

   public Gui O() {
      return this.F;
   }

   public Gui h() {
      return this.E;
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      this.a(this.F, var3, var6, var7, false);
      this.a(this.E, var3, var6, var7, false);
   }

   public void a(Gui var1, int var2, int var3, int var4, boolean var5) {
      if (var1 != null) {
         if (var1 instanceof GuiButton) {
            this.W((GuiButton)var1, var2, var3, var4, var5);
         } else if (var1 instanceof GuiTextField) {
            this.E((GuiTextField)var1, var2, var5);
         } else if (var1 instanceof GuiLabel) {
            this.G((GuiLabel)var1, var2, var3, var4, var5);
         }
      }

   }

   public void W(GuiButton var1, int var2, int var3, int var4, boolean var5) {
      var1.yPosition = var2;
      if (!var5) {
         var1.drawButton(this.v, var3, var4);
      }

   }

   public void E(GuiTextField var1, int var2, boolean var3) {
      var1.K = var2;
      if (!var3) {
         var1.drawTextBox();
      }

   }

   public void G(GuiLabel var1, int var2, int var3, int var4, boolean var5) {
      var1.g = var2;
      if (!var5) {
         var1.drawLabel(this.v, var3, var4);
      }

   }

   public void setSelected(int var1, int var2, int var3) {
      this.a(this.F, var3, 0, 0, true);
      this.a(this.E, var3, 0, 0, true);
   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      boolean var7 = this.t(this.F, var2, var3, var4);
      boolean var8 = this.t(this.E, var2, var3, var4);
      return var7 || var8;
   }

   public boolean t(Gui var1, int var2, int var3, int var4) {
      if (var1 == null) {
         return false;
      } else if (var1 instanceof GuiButton) {
         return this.A((GuiButton)var1, var2, var3, var4);
      } else {
         if (var1 instanceof GuiTextField) {
            this.V((GuiTextField)var1, var2, var3, var4);
         }

         return false;
      }
   }

   public boolean A(GuiButton var1, int var2, int var3, int var4) {
      boolean var5 = var1.mousePressed(this.v, var2, var3);
      if (var5) {
         this.f = var1;
      }

      return var5;
   }

   public void V(GuiTextField var1, int var2, int var3, int var4) {
      var1.mouseClicked(var2, var3, var4);
      if (var1.isFocused()) {
         this.f = var1;
      }

   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.Y(this.F, var2, var3, var4);
      this.Y(this.E, var2, var3, var4);
   }

   public void Y(Gui var1, int var2, int var3, int var4) {
      if (var1 != null && var1 instanceof GuiButton) {
         this.S((GuiButton)var1, var2, var3, var4);
      }

   }

   public void S(GuiButton var1, int var2, int var3, int var4) {
      var1.mouseReleased(var2, var3);
   }
}
