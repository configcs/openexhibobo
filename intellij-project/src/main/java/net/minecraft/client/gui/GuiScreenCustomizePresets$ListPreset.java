package net.minecraft.client.gui;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class GuiScreenCustomizePresets$ListPreset extends GuiSlot {
   public int c;
   final GuiScreenCustomizePresets Y;

   public GuiScreenCustomizePresets$ListPreset(final GuiScreenCustomizePresets var1) {
      super(var1.mc, var1.width, var1.height, 80, var1.height - 32, 38);
      this.Y = var1;
      this.c = -1;
   }

   public int getSize() {
      return GuiScreenCustomizePresets.T.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.c = var1;
      this.Y.Q();
      this.Y.n.setText(((GuiScreenCustomizePresets$Info)GuiScreenCustomizePresets.T.get(this.Y.g.c)).s.toString());
   }

   public boolean isSelected(int var1) {
      return var1 == this.c;
   }

   public void drawBackground() {
   }

   public void C(int var1, int var2, ResourceLocation var3) {
      int var4 = var1 + 5;
      this.Y.l(var4 - 1, var4 + 32, var2 - 1, -2039584);
      this.Y.l(var4 - 1, var4 + 32, var2 + 32, -6250336);
      this.Y.q(var4 - 1, var2 - 1, var2 + 32, -2039584);
      this.Y.q(var4 + 32, var2 - 1, var2 + 32, -6250336);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(var3);
      boolean var5 = true;
      boolean var6 = true;
      Tessellator var7 = Tessellator.getInstance();
      WorldRenderer var8 = var7.getWorldRenderer();
      var8.begin(7, DefaultVertexFormats.POSITION_TEX);
      var8.pos((double)(var4 + 0), (double)(var2 + 32), (double)0.0F).tex((double)0.0F, (double)1.0F).w();
      var8.pos((double)(var4 + 32), (double)(var2 + 32), (double)0.0F).tex((double)1.0F, (double)1.0F).w();
      var8.pos((double)(var4 + 32), (double)(var2 + 0), (double)0.0F).tex((double)1.0F, (double)0.0F).w();
      var8.pos((double)(var4 + 0), (double)(var2 + 0), (double)0.0F).tex((double)0.0F, (double)0.0F).w();
      var7.draw();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      GuiScreenCustomizePresets$Info var7 = (GuiScreenCustomizePresets$Info)GuiScreenCustomizePresets.T.get(var1);
      this.C(var2, var3, var7.a);
      this.Y.fontRendererObj.drawStringWithShadow(var7.F, (float)(var2 + 32 + 10), (float)(var3 + 14), 16777215);
   }
}
