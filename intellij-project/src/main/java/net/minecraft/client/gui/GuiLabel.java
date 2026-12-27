package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

public class GuiLabel extends Gui {
   public int h = 200;
   public int W = 20;
   public int Y;
   public int g;
   public List L;
   public int R;
   public boolean centered;
   public boolean visible = true;
   public boolean K;
   public int M;
   public int G;
   public int C;
   public int Z;
   public FontRenderer fontRenderer;
   public int S;

   public GuiLabel(FontRenderer var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      this.fontRenderer = var1;
      this.R = var2;
      this.Y = var3;
      this.g = var4;
      this.h = var5;
      this.W = var6;
      this.L = Lists.newArrayList();
      this.centered = false;
      this.K = false;
      this.M = var7;
      this.G = -1;
      this.C = -1;
      this.Z = -1;
      this.S = 0;
   }

   public void C(String var1) {
      this.L.add(I18n.format(var1, new Object[0]));
   }

   public GuiLabel setCentered() {
      this.centered = true;
      return this;
   }

   public void drawLabel(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         this.o(var1, var2, var3);
         int var5 = this.g + this.W / 2 + this.S / 2;
         int var6 = var5 - this.L.size() * 10 / 2;

         for(int var7 = 0; var7 < this.L.size(); ++var7) {
            if (this.centered) {
               this.drawCenteredString(this.fontRenderer, (String)this.L.get(var7), this.Y + this.h / 2, var6 + var7 * 10, this.M);
            } else {
               this.Q(this.fontRenderer, (String)this.L.get(var7), this.Y, var6 + var7 * 10, this.M);
            }
         }
      }

   }

   public void o(Minecraft var1, int var2, int var3) {
      if (this.K) {
         int var4 = this.h + this.S * 2;
         int var5 = this.W + this.S * 2;
         int var6 = this.Y - this.S;
         int var7 = this.g - this.S;
         H((float)var6, (float)var7, (float)(var6 + var4), (float)(var7 + var5), this.G);
         this.l(var6, var6 + var4, var7, this.C);
         this.l(var6, var6 + var4, var7 + var5, this.Z);
         this.q(var6, var7, var7 + var5, this.C);
         this.q(var6 + var4, var7, var7 + var5, this.Z);
      }

   }
}
