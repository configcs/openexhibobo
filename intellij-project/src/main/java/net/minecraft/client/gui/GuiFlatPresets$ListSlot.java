package net.minecraft.client.gui;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class GuiFlatPresets$ListSlot extends GuiSlot {
   public int u;
   final GuiFlatPresets K;
   public static final long a = 6826761473746796543L;

   public GuiFlatPresets$ListSlot(final GuiFlatPresets var1) {
      super(var1.mc, var1.width, var1.height, 80, var1.height - 37, 24);
      this.K = var1;
      this.u = -1;
   }

   public void C(int var1, int var2, Item var3, int var4) {
      this.Q(var1 + 1, var2 + 1);
      GlStateManager.enableRescaleNormal();
      RenderHelper.enableGUIStandardItemLighting();
      this.K.itemRender.renderItemIntoGUI(new ItemStack(var3, 1, var4), var1 + 2, var2 + 2);
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
   }

   public void Q(int var1, int var2) {
      this.a(var1, var2, 0, 0);
   }

   public void a(int var1, int var2, int var3, int var4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.A);
      float var5 = 0.0078125F;
      float var6 = 0.0078125F;
      boolean var7 = true;
      boolean var8 = true;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      var10.begin(7, DefaultVertexFormats.POSITION_TEX);
      var10.pos((double)(var1 + 0), (double)(var2 + 18), (double)this.K.zLevel).tex((double)((float)(var3 + 0) * 0.0078125F), (double)((float)(var4 + 18) * 0.0078125F)).w();
      var10.pos((double)(var1 + 18), (double)(var2 + 18), (double)this.K.zLevel).tex((double)((float)(var3 + 18) * 0.0078125F), (double)((float)(var4 + 18) * 0.0078125F)).w();
      var10.pos((double)(var1 + 18), (double)(var2 + 0), (double)this.K.zLevel).tex((double)((float)(var3 + 18) * 0.0078125F), (double)((float)(var4 + 0) * 0.0078125F)).w();
      var10.pos((double)(var1 + 0), (double)(var2 + 0), (double)this.K.zLevel).tex((double)((float)(var3 + 0) * 0.0078125F), (double)((float)(var4 + 0) * 0.0078125F)).w();
      var9.draw();
   }

   public int getSize() {
      return GuiFlatPresets.FLAT_WORLD_PRESETS.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.u = var1;
      this.K.w();
      this.K.w.setText(((GuiFlatPresets$LayerItem)GuiFlatPresets.FLAT_WORLD_PRESETS.get(this.K.g.u)).S);
   }

   public boolean isSelected(int var1) {
      return var1 == this.u;
   }

   public void drawBackground() {
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      GuiFlatPresets$LayerItem var7 = (GuiFlatPresets$LayerItem)GuiFlatPresets.FLAT_WORLD_PRESETS.get(var1);
      this.C(var2, var3, var7.Q, var7.R);
      this.K.fontRendererObj.drawStringWithShadow(var7.D, (float)(var2 + 18 + 5), (float)(var3 + 6), (int)a);
   }
}
