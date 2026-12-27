package exhibition.gui.click;

import client.gui.ClickGuiTheme;
import client.gui.click.ClickGuiSettings;
import client.gui.click.component.SliderSetting;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.gui.component.ClickGuiModuleButton;
import client.gui.component.Panel;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.gui.click.ui.SkeetMenu;
import exhibition.module.impl.hud.HUD;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ClickGui extends GuiScreen {
   public Panel panel;
   ArrayList arrayList;

   public ArrayList getArrayList() {
      return this.arrayList;
   }

   public ClickGui() {
      (this.arrayList = new ArrayList()).add(new SkeetMenu());
      this.panel = new Panel("Exhibition", 50.0F, 50.0F, (ClickGuiTheme)this.arrayList.get(0));
      this.mc = Minecraft.getMinecraft();
   }

   public static boolean isOpen() {
      if (Client.INSTANCE != null && Client.getModuleManager() != null) {
         HUD var0 = (HUD)Client.getModuleManager().getObjectForClass(HUD.class);
         boolean var1 = var0 == null || !var0.isModernTheme();
         return var1 && Client.INSTANCE != null && Client.getClickGui() != null && Client.getClickGui().panel.isOpen;
      } else {
         return Client.INSTANCE != null && Client.getClickGui() != null && Client.getClickGui().panel.isOpen;
      }
   }

   public void grabMouse() {
      if (!(Boolean)ClickGuiSettings.showCursor.getValue()) {
         Mouse.setGrabbed(true);
      }
   }

   public void releaseMouse() {
      if (!(Boolean)ClickGuiSettings.showCursor.getValue() && Mouse.isGrabbed()) {
         Mouse.setGrabbed(false);
      }

   }

   public void initGui() {
      super.initGui();
      this.grabMouse();
   }

   public void handleKeyboardInput() throws IOException {
      if (Keyboard.getEventKeyState()) {
         char var1 = Keyboard.getEventCharacter();
         int var2 = Keyboard.getEventKey();
         boolean var3 = this.mc.currentScreen != null && this.mc.currentScreen != Client.getClickGui();
         if (var3 && (var2 == 54 || var2 == 210 || var2 == 211 || var2 == 1) && Client.getClickGui().panel.isOpen) {
            this.panel.keyTyped(var2);
            this.panel.isOpen = false;
            Keyboard.enableRepeatEvents(false);
            this.releaseMouse();
            return;
         }

         this.keyTyped(var1, var2);
      }

      this.mc.dispatchKeypresses();
   }

   public void handleMouseInput() throws IOException {
      this.panel.handleMouseInput();
      if (this.mc.currentScreen == this) {
         super.handleMouseInput();
      } else {
         this.processMouseInput();
      }

   }

   public void processMouseInput() throws IOException {
      GuiScreen var2 = this.mc.currentScreen;
      int var3 = Mouse.getEventX() * var2.width / this.mc.displayWidth;
      int var4 = var2.height - Mouse.getEventY() * var2.height / this.mc.displayHeight - 1;
      int var5 = Mouse.getEventButton();
      if (Mouse.getEventButtonState()) {
         if (this.mc.gameSettings.touchscreen && var2.touchValue++ > 0) {
            return;
         }

         this.eventButton = var5;
         var2.lastMouseEvent = Minecraft.getSystemTime();
         this.mouseClicked(var3, var4, this.eventButton);
      } else if (var5 != -1) {
         if (this.mc.gameSettings.touchscreen && --var2.touchValue > 0) {
            return;
         }

         this.eventButton = -1;
         this.mouseReleased(var3, var4, var5);
      } else if (this.eventButton != -1 && var2.lastMouseEvent > 0L) {
         long var6 = Minecraft.getSystemTime() - var2.lastMouseEvent;
         this.mouseClickMove(var3, var4, this.eventButton, var6);
      }

   }

   public void renderClickGui(int var1, int var2) {
      if (SkeetMenu.smoothTransition.getIntValue() <= 0.0F && !this.panel.isOpen) {
         SkeetMenu.smoothTransition.update(0.0F);
      } else {
         GlStateManager.pushMatrix();
         ScaledResolution var3 = new ScaledResolution(this.mc);
         double var4 = !(Boolean)ClickGuiSettings.scaleFix.getValue() ? (double)1.0F : (double)var3.getScaleFactor() / Math.pow((double)var3.getScaleFactor(), (double)2.0F) * (double)2.0F;
         GlStateManager.scale(var4, var4, var4);
         this.mc.mcProfiler.startSection("mainPanel");
         this.panel.render((int)((double)var1 / var4), (int)((double)var2 / var4));
         this.mc.mcProfiler.endSection();
         GlStateManager.scale((double)1.0F / var4, (double)1.0F / var4, (double)1.0F / var4);
         if (this.mc.displayHeight <= 480) {
            String var6 = "§c§lbruh you really not playing on a minimized window, the gui cant even fit.";
            RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)this.mc.displayWidth, (double)12.0F, -1);
            this.mc.fontRendererObj.drawStringWithShadow(var6, 240.0F - (float)this.mc.fontRendererObj.getStringWidthCached(var6) / 2.0F, 2.0F, -1);
         }

         GlStateManager.popMatrix();
      }
   }

   public void mouseReleased(int var1, int var2, int var3) {
      ScaledResolution var5 = new ScaledResolution(this.mc);
      double var6 = !(Boolean)ClickGuiSettings.scaleFix.getValue() ? (double)1.0F : (double)var5.getScaleFactor() / Math.pow((double)var5.getScaleFactor(), (double)2.0F) * (double)2.0F;
      this.panel.mouseReleased((int)((double)var1 / var6), (int)((double)var2 / var6), var3);
      super.mouseReleased((int)((double)var1 / var6), (int)((double)var2 / var6), var3);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         ScaledResolution var4 = new ScaledResolution(this.mc);
         double var5 = !(Boolean)ClickGuiSettings.scaleFix.getValue() ? (double)1.0F : (double)var4.getScaleFactor() / Math.pow((double)var4.getScaleFactor(), (double)2.0F) * (double)2.0F;
         this.panel.mouseClicked((int)((double)var1 / var5), (int)((double)var2 / var5), var3);
         super.mouseClicked((int)((double)var1 / var5), (int)((double)var2 / var5), var3);
      } catch (IOException var7) {
         var7.printStackTrace();
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      boolean var4 = false;
      if (var2 == 1) {
         for(CategoryButton var6 : client.util.DecompilerRuntime.<CategoryButton>asIterable(this.panel.arrayList)) {
            for(ClickGuiModuleButton var8 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var6.categoryPanel.arrayList)) {
               if (var8.isBinding) {
                  var4 = true;
                  break;
               }
            }
         }
      }

      if (!var4) {
         super.keyTyped(var1, var2);
      }

      this.panel.keyTyped(var2);
   }

   public void onGuiClosed() {
      this.releaseMouse();
      this.panel.isOpen = false;
      Keyboard.enableRepeatEvents(false);

      for(CategoryButton var3 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
         for(StringSettingField var5 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var3.categoryPanel.arrayList_8)) {
            var5.isTyping = false;
            var5.isFocused = false;
            Keyboard.enableRepeatEvents(false);
         }

         for(SliderSetting var7 : client.util.DecompilerRuntime.<SliderSetting>asIterable(var3.categoryPanel.arrayList_2)) {
            var7.isDragging = false;
         }

         if (var3.categoryPanel.configTextBox != null) {
            var3.categoryPanel.configTextBox.isTyping = false;
            var3.categoryPanel.configTextBox.isFocused = false;
            Keyboard.enableRepeatEvents(false);
         }
      }

   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
