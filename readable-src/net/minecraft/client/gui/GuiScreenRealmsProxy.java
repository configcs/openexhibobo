package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

public class GuiScreenRealmsProxy extends GuiScreen {
   public RealmsScreen Z;

   public GuiScreenRealmsProxy(RealmsScreen var1) {
      this.Z = var1;
      super.buttonList = Collections.synchronizedList(Lists.newArrayList());
   }

   public RealmsScreen e() {
      return this.Z;
   }

   public void initGui() {
      this.Z.init();
      super.initGui();
   }

   public void z(String var1, int var2, int var3, int var4) {
      super.drawCenteredString(this.fontRendererObj, var1, var2, var3, var4);
   }

   public void R(String var1, int var2, int var3, int var4, boolean var5) {
      if (var5) {
         super.Q(this.fontRendererObj, var1, var2, var3, var4);
      } else {
         this.fontRendererObj.drawStringWithShadow(var1, (float)var2, (float)var3, var4);
      }

   }

   public void drawTexturedModalRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.Z.blit(var1, var2, var3, var4, var5, var6);
      super.drawTexturedModalRect(var1, var2, var3, var4, var5, var6);
   }

   public void drawGradientRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      super.drawGradientRect(var1, var2, var3, var4, var5, var6);
   }

   public void drawDefaultBackground() {
      super.drawDefaultBackground();
   }

   public boolean doesGuiPauseGame() {
      return super.doesGuiPauseGame();
   }

   public void drawWorldBackground(int var1) {
      super.drawWorldBackground(var1);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.Z.render(var1, var2, var3);
   }

   public void renderToolTip(ItemStack var1, int var2, int var3) {
      super.renderToolTip(var1, var2, var3);
   }

   public void drawCreativeTabHoveringText(String var1, int var2, int var3) {
      super.drawCreativeTabHoveringText(var1, var2, var3);
   }

   public void drawHoveringText(List var1, int var2, int var3) {
      super.drawHoveringText(var1, var2, var3);
   }

   public void updateScreen() {
      this.Z.a();
      super.updateScreen();
   }

   public int t() {
      return this.fontRendererObj.FONT_HEIGHT;
   }

   public int F(String var1) {
      return this.fontRendererObj.getStringWidthCached(var1);
   }

   public void G(String var1, int var2, int var3, int var4) {
      this.fontRendererObj.drawStringWithShadow(var1, (double)((float)var2), (double)((float)var3), var4);
   }

   public List v(String var1, int var2) {
      return this.fontRendererObj.listFormattedStringToWidth(var1, var2);
   }

   public final void actionPerformed(GuiButton var1) throws IOException {
      this.Z.buttonClicked(((GuiButtonRealmsProxy)var1).getRealmsButton());
   }

   public void l() {
      super.buttonList.clear();
   }

   public void r(RealmsButton var1) {
      super.buttonList.add(var1.getProxy());
   }

   public List h() {
      ArrayList var2 = Lists.newArrayListWithExpectedSize(super.buttonList.size());

      for(GuiButton var4 : client.util.DecompilerRuntime.<GuiButton>asIterable(super.buttonList)) {
         var2.add(((GuiButtonRealmsProxy)var4).getRealmsButton());
      }

      return var2;
   }

   public void c(RealmsButton var1) {
      super.buttonList.remove(var1.getProxy());
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      this.Z.b(var1, var2, var3);
      super.mouseClicked(var1, var2, var3);
   }

   public void handleMouseInput() throws IOException {
      this.Z.N();
      super.handleMouseInput();
   }

   public void handleKeyboardInput() throws IOException {
      this.Z.e();
      super.handleKeyboardInput();
   }

   public void mouseReleased(int var1, int var2, int var3) {
      this.Z.v(var1, var2, var3);
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      this.Z.mouseDragged(var1, var2, var3, var4);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      this.Z.keyPressed(var1, var2);
   }

   public void confirmClicked(boolean var1, int var2) {
      this.Z.confirmResult(var1, var2);
   }

   public void onGuiClosed() {
      this.Z.V();
      super.onGuiClosed();
   }
}
