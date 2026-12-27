package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuRecipient;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.categories.SpectatorDetails;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class GuiSpectator extends Gui implements ISpectatorMenuRecipient {
   public static final ResourceLocation L = new ResourceLocation("textures/gui/widgets.png");
   public static final ResourceLocation c = new ResourceLocation("textures/gui/spectator_widgets.png");
   public final Minecraft i;
   public long h;
   public SpectatorMenu n;
   public static final long d = 5000L;

   public GuiSpectator(Minecraft var1) {
      this.i = var1;
   }

   public void I(int var1) {
      this.h = Minecraft.getSystemTime();
      if (this.n != null) {
         this.n.V(var1);
      } else {
         this.n = new SpectatorMenu(this);
      }

   }

   public float O() {
      long var1 = this.h - Minecraft.getSystemTime() + d;
      return MathHelper.clamp_float((float)var1 / 2000.0F, 0.0F, 1.0F);
   }

   public void renderTooltip(ScaledResolution var1, float var2) {
      if (this.n != null) {
         float var4 = this.O();
         if (var4 <= 0.0F) {
            this.n.Y();
         } else {
            int var5 = var1.getScaledWidth() / 2;
            float var6 = this.zLevel;
            this.zLevel = -90.0F;
            float var7 = (float)var1.getScaledHeight() - 22.0F * var4;
            SpectatorDetails var8 = this.n.c();
            this.u(var1, var4, var5, var7, var8);
            this.zLevel = var6;
         }
      }

   }

   public void u(ScaledResolution var1, float var2, int var3, float var4, SpectatorDetails var5) {
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(1.0F, 1.0F, 1.0F, var2);
      this.i.getTextureManager().bindTexture(L);
      this.drawTexturedModalRect((float)(var3 - 91), var4, 0, 0, 182, 22);
      if (var5.u() >= 0) {
         this.drawTexturedModalRect((float)(var3 - 91 - 1 + var5.u() * 20), var4 - 1.0F, 0, 22, 24, 22);
      }

      RenderHelper.enableGUIStandardItemLighting();

      for(int var7 = 0; var7 < 9; ++var7) {
         this.Y(var7, var1.getScaledWidth() / 2 - 90 + var7 * 20 + 2, var4 + 3.0F, var2, var5.L(var7));
      }

      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableBlend();
   }

   public void Y(int var1, int var2, float var3, float var4, ISpectatorMenuObject var5) {
      this.i.getTextureManager().bindTexture(c);
      if (var5 != SpectatorMenu.H) {
         int var6 = (int)(var4 * 255.0F);
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)var2, var3, 0.0F);
         float var7 = var5.r() ? 1.0F : 0.25F;
         GlStateManager.color(var7, var7, var7, var4);
         var5.a(var7, var6);
         GlStateManager.popMatrix();
         String var8 = String.valueOf(GameSettings.getKeyDisplayString(this.i.gameSettings.keyBindsHotbar[var1].getKeyCode()));
         if (var6 > 3 && var5.r()) {
            this.i.fontRendererObj.drawStringWithShadow(var8, (double)((float)(var2 + 19 - 2 - this.i.fontRendererObj.getStringWidthCached(var8))), (double)(var3 + 6.0F + 3.0F), 16777215 + (var6 << 24));
         }
      }

   }

   public void renderSelectedItem(ScaledResolution var1) {
      int var2 = (int)(this.O() * 255.0F);
      if (var2 > 3 && this.n != null) {
         ISpectatorMenuObject var3 = this.n.U();
         String var4 = var3 != SpectatorMenu.H ? var3.getSpectatorName().getFormattedText() : this.n.s().b().getFormattedText();
         if (var4 != null) {
            int var5 = (var1.getScaledWidth() - this.i.fontRendererObj.getStringWidthCached(var4)) / 2;
            int var6 = var1.getScaledHeight() - 35;
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            this.i.fontRendererObj.drawStringWithShadow(var4, (double)((float)var5), (double)((float)var6), 16777215 + (var2 << 24));
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }
      }

   }

   public void Q(SpectatorMenu var1) {
      this.n = null;
      this.h = 0L;
   }

   public boolean A() {
      return this.n != null;
   }

   public void g(int var1) {
      int var3;
      for(var3 = this.n.getSelectedSlot() + var1; var3 >= 0 && var3 <= 8 && (this.n.e(var3) == SpectatorMenu.H || !this.n.e(var3).r()); var3 += var1) {
      }

      if (var3 >= 0 && var3 <= 8) {
         this.n.V(var3);
         this.h = Minecraft.getSystemTime();
      }

   }

   public void z() {
      this.h = Minecraft.getSystemTime();
      if (this.A()) {
         int var2 = this.n.getSelectedSlot();
         if (var2 != -1) {
            this.n.V(var2);
         }
      } else {
         this.n = new SpectatorMenu(this);
      }

   }
}
