package exhibition.gui.click.ui;

import client.command.ColorPaletteDebug;
import client.gui.ClickGuiTheme;
import client.gui.PanelItem;
import client.gui.click.ClickGuiSettings;
import client.gui.click.component.CategoryPanel;
import client.gui.click.component.ColorModeButton;
import client.gui.click.component.ColorPresetButton;
import client.gui.click.component.SliderSetting;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.gui.component.ClickGuiModuleButton;
import client.gui.component.ConfigTextBox;
import client.gui.component.ContextMenuAction;
import client.gui.component.DropdownBox;
import client.gui.component.DropdownButton;
import client.gui.component.GuiSlider;
import client.gui.component.OptionPanel;
import client.gui.component.Panel;
import client.gui.component.PanelEntry;
import client.gui.component.SettingItem;
import client.gui.component.ToggleOption;
import client.gui.component.WindowActionMenu;
import client.management.NotificationType;
import client.management.SettingGroup;
import client.misc.FloatTuple;
import client.module.LegacyCategory;
import client.module.Module;
import client.util.ChatUtil;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.Keybind;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import exhibition.Client;
import exhibition.gui.click.ClickGui;
import exhibition.management.ChatOutput;
import exhibition.management.ModuleManager;
import exhibition.management.font.TTFFontRenderer;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.Timer;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class SkeetMenu extends ClickGuiTheme {
   public static SmoothTransition smoothTransition;
   public final Minecraft mc = Minecraft.getMinecraft();
   public ResourceLocation resource = new ResourceLocation("textures/tex.png");
   public ResourceLocation resource_2 = new ResourceLocation("textures/skeetchainmail.png");
   public ResourceLocation resource_3 = new ResourceLocation("textures/cursor.png");
   public SmoothValue smoothValue = new SmoothValue((double)0.0F, (double)0.0F);
   public static final float CATEGORY_CONTENT_OFFSET_X = 50.0F;
   public static final float CATEGORY_CONTENT_OFFSET_Y = 15.0F;
   public static final float MODULE_COLUMN_SPACING = 95.0F;
   public static final int MAGIC_VALUE;
   public static final float DROPDOWN_LIST_OFFSET = 10.0F;
   public static final float FIRST_CATEGORY_OFFSET_Y = 15.0F;
   public static final float CLIP_AREA_HEIGHT = 310.0F;
   public static final float CATEGORY_PANEL_MARGIN = 15.0F;
   public static final float CLIP_AREA_BOTTOM_OFFSET = 290.0F;
   public static final float CONTENT_VIEW_HEIGHT = 295.0F;
   public static final float SCROLL_THRESHOLD_HEIGHT = 285.0F;
   public static final float SCROLL_STEP = 25.0F;
   public static final float SCROLLBAR_MIN_THUMB = 2.0F;
   public static final float SCROLLBAR_X_OFFSET = 333.0F;
   public static final float CONTEXT_MENU_ITEM_HEIGHT = 8.0F;
   public static final float CATEGORY_BUTTON_SIZE = 40.0F;
   public static final float NO_SETTINGS_WRAP_WIDTH = 240.0F;
   Timer timer = new Timer();

   public void processClickGui(ClickGui var1) {
   }

   public void renderPanel(Panel var1, int var2, int var3) {
      this.mc.mcProfiler.startSection("background");
      smoothTransition.update(var1.isOpen ? 255.0F : 0.0F, 25);
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX) - 0.3, (double)(var1.y + var1.offsetY) - 0.3, (double)(var1.x + 340.0F + var1.offsetX) + (double)0.5F, (double)(var1.y + 340.0F + var1.offsetY) + 0.3, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX), (double)(var1.y + var1.offsetY), (double)(var1.x + 340.0F + var1.offsetX), (double)(var1.y + 340.0F + var1.offsetY), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(60, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX + 2.0F), (double)(var1.y + var1.offsetY + 2.0F), (double)(var1.x + 340.0F + var1.offsetX - 2.0F), (double)(var1.y + 340.0F + var1.offsetY - 2.0F), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(60, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX) + 0.6, (double)(var1.y + var1.offsetY) + 0.6, (double)(var1.x + 340.0F + var1.offsetX) - (double)0.5F, (double)(var1.y + 340.0F + var1.offsetY) - 0.6, 1.3, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(40, (int)smoothTransition.getIntValue()));
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      this.mc.mcProfiler.startSection("categories");
      float var5 = 15.0F;

      for(int var6 = 0; var6 <= var1.arrayList.size(); ++var6) {
         if (var6 <= var1.arrayList.size() - 1 && ((CategoryButton)var1.arrayList.get(var6)).categoryPanel.open && var6 > 0) {
            var5 = (float)(15 + var6 * 40);
         }
      }

      this.mc.mcProfiler.endSection();
      this.smoothValue.transitionTo((double)0.0F, (double)var5, 0.6F);
      var5 = this.smoothValue.getSecondaryValue();
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + 4.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY + var5), -1);
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + var5 + 40.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY) + (double)307.5F + (double)30.0F, -1);
      ScissorUtil.applyDepthFunc(513);
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX) + (double)2.5F, (double)(var1.y + var1.offsetY) + (double)2.5F, (double)(var1.x + 340.0F + var1.offsetX) - (double)2.5F, (double)(var1.y + 340.0F + var1.offsetY) - (double)2.5F, (double)0.5F, ColorUtil.grayscale(22, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(22, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      RenderUtil.drawHorizontalGradient((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + 3.0F), (double)(var1.x + 178.0F + var1.offsetX - 3.0F), (double)(var1.offsetY + var1.y + 4.0F), ColorUtil.toArgb(55, 177, 218, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(204, 77, 198, (int)smoothTransition.getIntValue()));
      RenderUtil.drawHorizontalGradient((double)(var1.x + var1.offsetX + 175.0F), (double)(var1.y + var1.offsetY + 3.0F), (double)(var1.x + 340.0F + var1.offsetX - 3.0F), (double)(var1.offsetY + var1.y + 4.0F), ColorUtil.toArgb(204, 77, 198, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(204, 227, 53, (int)smoothTransition.getIntValue()));
      int var15 = (int)smoothTransition.getIntValue() - 145;
      if (var15 < 0) {
         var15 = 0;
      }

      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY) + 3.3, (double)(var1.x + 340.0F + var1.offsetX - 3.0F), (double)(var1.offsetY + var1.y + 4.0F), ColorUtil.grayscale(0, var15));
      RenderUtil.drawHorizontalGradient((double)-1.0F, (double)-1.0F, (double)-1.0F, (double)-1.0F, ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      GlStateManager.pushMatrix();
      ScissorUtil.clearDepthIfEmpty();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      ScissorUtil.beginScissor();
      this.mc.mcProfiler.startSection("chainmail");
      this.mc.getTextureManager().bindTexture(this.resource_2);
      GlStateManager.translate(var1.x + var1.offsetX + 40.0F, var1.offsetY + var1.y + 3.0F, 0.0F);
      this.drawScaledTexture((double)0.0F, (double)0.0F, 0.0F, 0.5F, (double)297.0F, (double)334.0F, 406.0F, 344.0F);
      this.drawScaledTexture((double)-37.5F, (double)(var5 - 3.0F), 0.5F, 0.5F + var5, (double)37.5F, (double)40.0F, 406.0F, 344.0F);
      ScissorUtil.applyDepthFunc(514);
      this.mc.getTextureManager().bindTexture(this.resource);
      this.drawScaledTexture((double)-40.0F, (double)1.0F, 0.0F, 0.0F, (double)340.0F, (double)333.0F, 406.0F, 344.0F);
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      ScissorUtil.endScissor();
      GlStateManager.popMatrix();
      this.mc.mcProfiler.endSection();
      GlStateManager.pushMatrix();
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + 4.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY + var5 + 1.0F), -1);
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + var5 + 40.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY) + (double)307.5F + (double)30.0F, -1);
      ScissorUtil.applyEqualDepth();
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX + 2.0F), (double)(var1.y + var1.offsetY + 3.0F), (double)(var1.x + var1.offsetX) + (double)39.5F, (double)(var1.y + var1.offsetY + var5) - (double)0.5F, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX + 2.0F), (double)(var1.y + var1.offsetY + 3.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY + var5), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(48, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + 4.0F), (double)(var1.x + var1.offsetX + 39.0F), (double)(var1.y + var1.offsetY + var5 - 1.0F), ColorUtil.grayscale(12, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX + 2.0F), (double)(var1.y + var1.offsetY + var5) + (double)40.5F, (double)(var1.x + var1.offsetX) + (double)39.5F, (double)(var1.y + var1.offsetY + 308.0F + 30.0F), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var1.x + var1.offsetX + 2.0F), (double)(var1.y + var1.offsetY + var5 + 40.0F), (double)(var1.x + var1.offsetX + 40.0F), (double)(var1.y + var1.offsetY + 308.0F + 30.0F), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(48, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)(var1.x + var1.offsetX + 3.0F), (double)(var1.y + var1.offsetY + var5 + 41.0F), (double)(var1.x + var1.offsetX + 39.0F), (double)(var1.y + var1.offsetY) + (double)307.5F + (double)30.0F, ColorUtil.grayscale(12, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      GlStateManager.popMatrix();
      if (smoothTransition.getIntValue() != 0.0F) {
         this.mc.mcProfiler.startSection("SLButton");

         for(PanelItem var8 : client.util.DecompilerRuntime.<PanelItem>asIterable(var1.arrayList_3)) {
            var8.render((float)var2, (float)var3);
         }

         this.mc.mcProfiler.endStartSection("CategoryButton");

         for(CategoryButton var19 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var1.arrayList)) {
            var19.render((float)var2, (float)var3);
         }

         this.mc.mcProfiler.endSection();
         ScaledResolution var17 = new ScaledResolution(this.mc);
         double var20 = (double)var17.getScaleFactor() / Math.pow((double)var17.getScaleFactor(), (double)2.0F) * (double)2.0F;
         if (var1.isDragging) {
            var1.offsetX = (float)var2 - var1.dragOffsetX;
            var1.offsetY = (float)var3 - var1.dragOffsetY;
         }

         double var10 = (double)var17.getScaledWidth() / var20 - (double)392.0F;
         if ((double)var1.offsetX > var10) {
            var1.offsetX = (float)var10;
         }

         if (var1.offsetX < -48.0F) {
            var1.offsetX = -48.0F;
         }

         double var12 = (double)var17.getScaledHeight() / var20 - (double)392.0F;
         if ((double)var1.offsetY > var12) {
            var1.offsetY = (float)var12;
         }

         if (var1.offsetY < -48.0F) {
            var1.offsetY = -48.0F;
         }
      }

      if (var1.isOpen && !(Boolean)ClickGuiSettings.showCursor.getValue() && Mouse.isGrabbed()) {
         GlStateManager.pushMatrix();
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         this.mc.getTextureManager().bindTexture(this.resource_3);
         GlStateManager.translate((float)var2, (float)var3, 0.0F);
         ColorRGBA var18 = ColorPalette.colorRGBA_7;
         RenderUtil.applyColor(ColorUtil.toArgb(var18.getRed(), var18.getGreen(), var18.getBlue(), (int)(255.0F * smoothTransition.getNormalizedValue())));
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
         this.drawScaledTexture((double)0.0F, (double)0.0F, 0.0F, 0.0F, (double)12.0F, (double)19.0F, 12.0F, 19.0F);
         GL11.glColor4d((double)1.0F, (double)1.0F, (double)1.0F, (double)1.0F);
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.popMatrix();
      }

      this.mc.mcProfiler.endSection();
   }

   public void drawScaledTexture(double var1, double var3, float var5, float var6, double var7, double var9, float var11, float var12) {
      float var13 = 1.0F / var11;
      float var14 = 1.0F / var12;
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      var16.begin(7, DefaultVertexFormats.POSITION_TEX);
      var16.pos(var1, var3 + var9, (double)0.0F).tex((double)(var5 * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3 + var9, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)(var6 * var14)).w();
      var16.pos(var1, var3, (double)0.0F).tex((double)(var5 * var13), (double)(var6 * var14)).w();
      var15.draw();
   }

   public void onPanelKeyPressed(Panel var1, int var2) {
      boolean var4 = false;

      for(CategoryButton var6 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
         for(StringSettingField var8 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var6.categoryPanel.arrayList_8)) {
            if (var8.isTyping || var8.isFocused) {
               var4 = true;
            }
         }

         if (var6.categoryPanel.configTextBox != null) {
            ConfigTextBox var14 = var6.categoryPanel.configTextBox;
            if (var6.categoryPanel.open && (var14.isTyping || var14.isFocused)) {
               var4 = true;
            }
         }
      }

      if (!(smoothTransition.getIntValue() < 10.0F)) {
         if (var2 == 1) {
            for(CategoryButton var12 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var1.arrayList)) {
               for(ClickGuiModuleButton var18 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var12.categoryPanel.arrayList)) {
                  if (var18.isBinding) {
                     var4 = true;
                  }
               }

               for(ClickGuiModuleButton var19 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var12.categoryPanel.arrayList_9)) {
                  if (var19.isBinding) {
                     var4 = true;
                  }
               }
            }
         }

         if (!var4 && (var2 == 1 || var2 == 210 || var2 == 211 || var2 == 54)) {
            try {
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$1(((client.gui.component.CategoryButton) p0)));
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$3(((client.gui.component.CategoryButton) p0)));
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$5(((client.gui.component.CategoryButton) p0)));
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$7(((client.gui.component.CategoryButton) p0)));
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$9(((client.gui.component.CategoryButton) p0)));
               var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$11(((client.gui.component.CategoryButton) p0)));
               if (this.mc.currentScreen instanceof ClickGui) {
                  this.mc.displayGuiScreen((GuiScreen)null);
               }
            } catch (Exception var9) {
            }
         }

         var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$13(0, ((client.gui.component.CategoryButton) p0)));
         var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$15(0, ((client.gui.component.CategoryButton) p0)));
         var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$17(0, ((client.gui.component.CategoryButton) p0)));

         for(CategoryButton var13 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
            if (var13.categoryPanel.configTextBox != null) {
               ConfigTextBox var17 = var13.categoryPanel.configTextBox;
               if (var13.categoryPanel.open) {
                  var17.keyTyped(var2);
               }
            }
         }

      }
   }

   public void initPanel(Panel var1, float var2, float var3) {
      byte var5 = 15;

      for(LegacyCategory var9 : LegacyCategory.getLegacyCategoryArray()) {
         var1.arrayList.add(new CategoryButton(var1, var9.getText(), var2 + 3.0F, var3 + (float)var5));
         var3 += 40.0F;
      }

      var1.arrayList.add(new CategoryButton(var1, "Colors", var2 + 3.0F, var3 + (float)var5));
      var3 += 40.0F;
      var1.arrayList.add(new CategoryButton(var1, "Settings", var2 + 3.0F, var3 + (float)var5));
      ((CategoryButton)var1.arrayList.get(0)).isSelected = true;
      ((CategoryButton)var1.arrayList.get(0)).categoryPanel.open = true;
   }

   public void onPanelMouseClicked(Panel var1, int var2, int var3, int var4) {
      if (!(smoothTransition.getIntValue() < 220.0F)) {
         if ((float)var2 >= var1.x + var1.offsetX && (float)var3 >= var1.offsetY + var1.y && (float)var2 <= var1.offsetX + var1.x + 400.0F && (float)var3 <= var1.offsetY + var1.y + 12.0F && var4 == 0) {
            var1.isDragging = true;
            var1.dragOffsetX = (float)var2 - var1.offsetX;
            var1.dragOffsetY = (float)var3 - var1.offsetY;
         }

         var1.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$panelMouseClicked$18(0, 0, 0, ((client.gui.component.CategoryButton) p0)));
         var1.arrayList_3.forEach((java.lang.Object p0) -> SkeetMenu.lambda$panelMouseClicked$19(0, 0, 0, ((client.gui.PanelItem) p0)));
      }
   }

   public void onPanelMouseReleased(Panel var1, int var2, int var3, int var4) {
      if (!(smoothTransition.getIntValue() < 220.0F)) {
         if (var4 == 0) {
            var1.isDragging = false;
         }

         for(CategoryButton var7 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var1.arrayList)) {
            var7.handleMouseClick(var2, var3, var4);
         }

      }
   }

   public void initCategoryButton(CategoryButton var1, Panel var2) {
      var1.categoryPanel = new CategoryPanel(var1.label, var1, 0.0F, 0.0F);
   }

   public void onCategoryButtonMouseClicked(CategoryButton var1, Panel var2, int var3, int var4, int var5) {
      if ((float)var3 >= var1.x + var2.offsetX && (float)var4 >= var2.offsetY + var1.y && (float)var3 <= var2.offsetX + var1.x + 40.0F && (float)var4 <= var2.offsetY + var1.y + 40.0F && var5 == 0) {
         for(CategoryButton var8 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var2.arrayList)) {
            if (var8 == var1) {
               var1.isSelected = true;
               var1.categoryPanel.open = true;
               var1.categoryPanel.floatAnimation.setValue(0.0F);
               var1.categoryPanel.scrollOffset = 0.0F;
               var1.categoryPanel.scrollbarDragging = false;
            } else {
               var8.isSelected = false;
               var8.categoryPanel.open = false;
            }
         }
      }

   }

   public void renderCategoryButton(CategoryButton var1, float var2, float var3) {
      int var5 = var1.isSelected ? 210 : 91;
      boolean var6 = var2 >= var1.x + var1.panel.offsetX && var3 >= var1.panel.offsetY + var1.y && var2 <= var1.panel.offsetX + var1.x + 40.0F && var3 < var1.panel.offsetY + var1.y + 40.0F;
      if (var6 && !var1.isSelected) {
         var5 = 165;
      }

      if (var6) {
         Client.tTFFontRenderer_4.drawStringWithShadow(var1.label, (double)(var1.panel.x + 2.0F + var1.panel.offsetX + 55.0F), (double)(var1.panel.y + 9.0F + var1.panel.offsetY), ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()));
      }

      var1.smoothTransition.update((float)var5, 10);
      int var7 = ColorUtil.grayscale((int)var1.smoothTransition.getIntValue(), (int)smoothTransition.getIntValue());
      switch (var1.label) {
         case "Other" -> Client.tTFFontRenderer_6.drawCenteredString("I", (double)(var1.x + 19.0F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Combat" -> Client.tTFFontRenderer_6.drawCenteredString("E", (double)(var1.x + 19.0F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Player" -> Client.tTFFontRenderer_6.drawCenteredString("F", (double)(var1.x + 18.0F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Movement" -> Client.tTFFontRenderer_6.drawCenteredString("J", (double)(var1.x + 19.0F + var1.panel.offsetX), (double)(var1.y + 22.0F + var1.panel.offsetY), var7);
         case "Visuals" -> Client.tTFFontRenderer_6.drawCenteredString("C", (double)(var1.x + 18.0F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Colors" -> Client.tTFFontRenderer_6.drawCenteredString("H", (double)(var1.x + 18.5F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Minigames / Fun" -> Client.tTFFontRenderer_6.drawCenteredString("A", (double)(var1.x + 20.0F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         case "Settings" -> Client.tTFFontRenderer.drawCenteredString("[+]", (double)(var1.x + 18.5F + var1.panel.offsetX), (double)(var1.y + 20.0F + var1.panel.offsetY), var7);
         default -> Client.tTFFontRenderer.drawStringWithShadow(var1.label.substring(0, 1), (double)(var1.x + 12.0F + var1.panel.offsetX), (double)(var1.y + 13.0F + var1.panel.offsetY), var7);
      }

      this.mc.mcProfiler.startSection("CategoryPanel");
      if (var1.isSelected) {
         var1.categoryPanel.render(var2, var3);
      }

      this.mc.mcProfiler.endSection();
   }

   public List getListForModule(Module var1) {
      ArrayList var3 = new ArrayList();

      for(Setting var5 : client.util.DecompilerRuntime.<Setting>asIterable(var1.getSettingMap().values())) {
         var3.add(var5);
      }

      return var3.isEmpty() ? null : var3;
   }

   public float layoutModuleSettings(CategoryPanel var1, Module var2, float var3, float var4) {
      List var6 = this.getListForModule(var2);
      if (var6 == null) {
         return 0.0F;
      } else {
         float var7 = 20.0F;
         var1.arrayList.add(new ClickGuiModuleButton(var1, var2.getMain(), var3 + 0.5F, var4 + 10.0F, var2));
         float var8 = 0.5F;

         for(Setting var10 : client.util.DecompilerRuntime.<Setting>asIterable(var6)) {
            if (var10.getValue() instanceof Boolean) {
               var1.arrayList_5.add(new SettingItem(var1, var10.getText(), var3 + var8, var4 + var7, var10));
               var8 += 44.0F;
               if (var8 == 88.5F) {
                  var8 = 0.5F;
                  var7 += 10.0F;
               }
            }
         }

         if (var8 == 44.5F) {
            var7 += 10.0F;
         }

         var8 = 0.5F;
         byte var16 = 0;
         ArrayList var17 = new ArrayList();
         var6.forEach((java.lang.Object p0) -> SkeetMenu.lambda$addModuleWithSettings$20((java.util.List)null, ((client.util.Setting) p0)));
         var17.sort(Comparator.comparing(Setting::getText));

         for(Setting var12 : client.util.DecompilerRuntime.<Setting>asIterable(var17)) {
            var1.arrayList_2.add(new SliderSetting(var1, var3 + var8 + 1.0F, var4 + var7 + 4.0F, var12));
            var8 += 44.0F;
            var16 = 10;
            if (var8 == 88.5F) {
               var16 = 0;
               var8 = 0.5F;
               var7 += 12.0F;
            }
         }

         ArrayList var18 = new ArrayList(var6);
         Collections.reverse(var18);

         for(Setting var13 : client.util.DecompilerRuntime.<Setting>asIterable(var18)) {
            if (var13.getValue() instanceof ModeSetting || var13.getValue() instanceof SettingGroup) {
               if (var8 == 44.5F) {
                  var7 += 14.0F;
               }

               var8 = 0.5F;
            }
         }

         for(Setting var24 : client.util.DecompilerRuntime.<Setting>asIterable(var18)) {
            if (var24.getValue() instanceof ModeSetting) {
               var1.arrayList_3.add(new DropdownBox(var24, var3 + var8, var4 + var7 + 4.0F, var1));
               var16 = 17;
               var8 += 44.0F;
               if (var8 == 88.5F) {
                  var7 += 17.0F;
                  var16 = 0;
                  var8 = 0.5F;
               }
            }

            if (var24.getValue() instanceof SettingGroup) {
               var1.arrayList_4.add(new OptionPanel((SettingGroup)var24.getValue(), var24, var3 + var8, var4 + var7 + 4.0F, var1));
               var16 = 17;
               var8 += 44.0F;
               if (var8 == 88.5F) {
                  var7 += 17.0F;
                  var16 = 0;
                  var8 = 0.5F;
               }
            }
         }

         for(Setting var25 : client.util.DecompilerRuntime.<Setting>asIterable(var6)) {
            if (var25.getValue().getClass().equals(String.class)) {
               if (var8 == 44.5F) {
                  var7 += 11.0F;
               }

               var8 = 0.5F;
            }
         }

         for(Setting var26 : client.util.DecompilerRuntime.<Setting>asIterable(var6)) {
            if (var26.getValue().getClass().equals(String.class)) {
               var1.arrayList_8.add(new StringSettingField(var26, var3 + var8, var4 + var7 + 4.0F, var1));
               var16 = 16;
               var8 += 88.0F;
               if (var8 == 88.5F) {
                  var7 = (float)((double)var7 + (double)15.5F);
                  var16 = 0;
                  var8 = 0.5F;
               }
            }
         }

         var7 += (float)var16;
         float var23 = var7 == 34.0F ? 40.0F : var7 - 11.0F;
         var1.arrayList_7.add(new GuiSlider(var2.getMain(), var1, var3, var4, var23));
         return var23;
      }
   }

   public void populateCategoryModules(CategoryPanel var1, CategoryButton var2, LegacyCategory var3) {
      float var5 = 50.0F + var2.panel.x;
      float var6 = 15.0F + var2.panel.y;
      float var7 = 0.0F;
      float var8 = 0.0F;
      ArrayList var9 = new ArrayList();
      ArrayList var10 = new ArrayList();

      for(Module var14 : (Module[])Client.getModuleManager().getObjArray()) {
         if (var14.getLegacyCategory() == var3) {
            if (this.getListForModule(var14) != null) {
               var9.add(var14);
            } else {
               var10.add(var14);
            }
         }
      }

      for(int var17 = 0; var17 < 3; ++var17) {
         float var19 = var5 + (float)var17 * 95.0F;
         float var21 = var6;

         for(int var22 = var17; var22 < var9.size(); var22 += 3) {
            Module var15 = (Module)var9.get(var22);
            float var16 = this.layoutModuleSettings(var1, var15, var19, var21);
            var21 += var16 + 10.0F;
         }

         if (var21 - var6 > var8) {
            var8 = var21 - var6;
         }
      }

      var1.contentHeight = var8;

      for(Module var20 : client.util.DecompilerRuntime.<Module>asIterable(var10)) {
         if (var7 >= 240.0F) {
            var1.arrayList_9.add(new ClickGuiModuleButton(var1, var20.getMain(), var5 + 5.0F + var7 - 240.0F, 375.0F, var20));
         } else {
            var1.arrayList_9.add(new ClickGuiModuleButton(var1, var20.getMain(), var5 + 5.0F + var7, 360.0F, var20));
         }

         var7 += 40.0F;
      }

   }

   public void initCategoryPanel(CategoryPanel var1, CategoryButton var2, float var3, float var4) {
      float var6 = 50.0F + var2.panel.x;
      float var7 = 15.0F + var2.panel.y;
      if (var2.label.equalsIgnoreCase("Minigames / Fun")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory_6);
      } else if (var2.label.equalsIgnoreCase("Combat")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory);
      } else if (var2.label.equalsIgnoreCase("Player")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory_2);
      } else if (var2.label.equalsIgnoreCase("Movement")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory_3);
      } else if (var2.label.equalsIgnoreCase("Visuals")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory_4);
      } else if (var2.label.equalsIgnoreCase("Other")) {
         this.populateCategoryModules(var1, var2, LegacyCategory.legacyCategory_5);
      } else if (var2.label.equalsIgnoreCase("Settings")) {
         float var8 = var7 + var4;
         float var9 = var6 + 185.0F;
         var1.arrayList_7.add(new GuiSlider("Client Settings", var1, var9, var8, 90.0F, 40.5F, true));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 0.5F, var8 + 10.0F, ClickGuiSettings.centerNotifs));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 0.5F, var8 + 20.0F, ClickGuiSettings.scaleFix));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 0.5F, var8 + 30.0F, ClickGuiSettings.showCape));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 0.5F, var8 + 40.0F, ClickGuiSettings.showFlags));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 44.5F, var8 + 10.0F, ClickGuiSettings.showCursor));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 44.5F, var8 + 20.0F, ClickGuiSettings.debug));
         var1.arrayList_5.add(new SettingItem(var1, var9 + 44.5F, var8 + 30.0F, ClickGuiSettings.keepPriority));
         var1.arrayList_7.add(new GuiSlider("Configs", var1, var6, var8, 180.0F, 83.5F, true));
         var1.configTextBox = new ConfigTextBox(var6 + 89.0F, var8 + 67.5F, var1);
         var1.windowActionMenu = new WindowActionMenu(var6 + 1.0F, var8 + 10.0F, var1);
         var1.arrayList_5.add(new SettingItem(var1, ClickGuiSettings.loadBinds.getText(), var6 + 89.0F + 0.5F, var8 + 80.0F, ClickGuiSettings.loadBinds));
         var1.arrayList_5.add(new SettingItem(var1, ClickGuiSettings.loadVisuals.getText(), var6 + 89.0F + 44.5F, var8 + 80.0F, ClickGuiSettings.loadVisuals));
      }

      if (var2.label.equalsIgnoreCase("Colors")) {
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_3, "Friendly Visible", var6 + 77.5F, var4, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_4, "Friendly Invisible", var6 + 77.5F, var4 + 57.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_5, "Enemy Visible", var6 + 177.5F, var4, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_6, "Enemy Invisible", var6 + 177.5F, var4 + 57.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA, "Friendly Team", var6 + 77.5F, var4 + 114.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_2, "Enemy Team", var6 + 177.5F, var4 + 114.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_12, "TargetStrafe Active", var6 + 277.5F, var4 + 171.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_7, "HUD", var6 + 277.5F, var4, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_8, "HUD 2", var6 + 277.5F, var4 + 57.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_9, "Crosshair", var6 + 277.5F, var4 + 114.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_10, "Chams Visible", var6 + 77.5F, var4 + 171.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_11, "Chams Invisible", var6 + 177.5F, var4 + 171.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_13, "ChestESP", var6 + 277.5F, var4 + 228.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_14, "Target ESP", var6 + 77.5F, var4 + 228.0F, var2));
         var1.arrayList_6.add(new ColorPresetButton(ColorPalette.colorRGBA_15, "Enchant Effect", var6 + 177.5F, var4 + 228.0F, var2));
      }

   }

   public void onCategoryPanelMouseClicked(CategoryPanel var1, int var2, int var3, int var4) {
      float var6 = var1.categoryButton.panel.x + var1.categoryButton.panel.offsetX;
      float var7 = var1.categoryButton.panel.y + var1.categoryButton.panel.offsetY;
      if (!this.isCategoryPanel(var1, (float)var2, (float)var3, var4, var6, var7)) {
         float var8 = var1.floatAnimation.getAmount();
         int var9 = (int)((float)var3 + var8);
         boolean var10 = false;

         for(StringSettingField var12 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var1.arrayList_8)) {
            if (var12.isFocused || var12.isTyping) {
               var12.mouseClicked(var2, var9, var4);
               var10 = true;
               break;
            }
         }

         if (var1.configTextBox != null) {
            ConfigTextBox var16 = var1.configTextBox;
            if (var16.isFocused || var16.isTyping) {
               var16.mouseClicked(var2, var9, var4);
               var10 = true;
            }
         }

         for(DropdownBox var20 : client.util.DecompilerRuntime.<DropdownBox>asIterable(var1.arrayList_3)) {
            if (var20.isExpanded) {
               var20.mouseClicked(var2, var9, var4);
               var10 = true;
               break;
            }
         }

         for(OptionPanel var21 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var1.arrayList_4)) {
            if (var21.isExpanded) {
               var21.mouseClicked(var2, var9, var4);
               var10 = true;
               break;
            }
         }

         boolean var19 = this.isCategoryPanel(var1, (float)var2, (float)var3) || this.isCategoryPanel(var1);
         if (!var10) {
            if (var19) {
               if (var1.configTextBox != null && var1.open) {
                  ConfigTextBox var22 = var1.configTextBox;
                  var22.mouseClicked(var2, var9, var4);
                  var1.windowActionMenu.mouseClicked(var2, var9, var4);
               }

               var1.arrayList_8.forEach((java.lang.Object p0) -> SkeetMenu.lambda$categoryPanelMouseClicked$21(0, 0, 0, ((client.gui.click.component.StringSettingField) p0)));
               var1.arrayList_3.forEach((java.lang.Object p0) -> SkeetMenu.lambda$categoryPanelMouseClicked$22(0, 0, 0, ((client.gui.component.DropdownBox) p0)));

               for(OptionPanel var13 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var1.arrayList_4)) {
                  var13.mouseClicked(var2, var9, var4);
               }

               for(ClickGuiModuleButton var29 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList)) {
                  var29.mouseClicked(var2, var9, var4);
               }

               for(SettingItem var30 : client.util.DecompilerRuntime.<SettingItem>asIterable(var1.arrayList_5)) {
                  var30.mouseClicked(var2, var9, var4);
               }

               for(SliderSetting var31 : client.util.DecompilerRuntime.<SliderSetting>asIterable(var1.arrayList_2)) {
                  var31.mouseReleased(var2, var9, var4);
               }
            }

            for(ClickGuiModuleButton var32 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList_9)) {
               var32.mouseClicked(var2, var3, var4);
            }

            for(ColorPresetButton var33 : client.util.DecompilerRuntime.<ColorPresetButton>asIterable(var1.arrayList_6)) {
               for(PanelEntry var15 : client.util.DecompilerRuntime.<PanelEntry>asIterable(var33.arrayList)) {
                  var15.mouseClicked(var2, var3, var4);
               }
            }
         }

      }
   }

   public boolean isCategoryPanel(CategoryPanel var1, float var2, float var3) {
      float var4 = var1.categoryButton.panel.x + var1.categoryButton.panel.offsetX;
      float var5 = var1.categoryButton.panel.y + var1.categoryButton.panel.offsetY;
      return var2 >= var4 + 45.0F && var2 <= var4 + 333.0F && var3 >= var5 + 15.0F && var3 <= var5 + 290.0F;
   }

   public boolean isCategoryPanel(CategoryPanel var1) {
      String var2 = var1.categoryButton.label;
      return var2.equalsIgnoreCase("Colors") || var2.equalsIgnoreCase("Settings") || var2.equals("Minigames / Fun");
   }

   public float getFloatForCategoryPanel(CategoryPanel var1) {
      float var3 = var1.contentHeight + 10.0F;
      float var4 = var3;

      for(DropdownBox var6 : client.util.DecompilerRuntime.<DropdownBox>asIterable(var1.arrayList_3)) {
         if (var6.isExpanded && !var6.options.isEmpty()) {
            float var7 = var6.y + 10.0F + (float)(9 * var6.options.size());
            if (var7 > var4) {
               var4 = var7;
            }
         }
      }

      for(OptionPanel var9 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var1.arrayList_4)) {
         if (var9.isExpanded && !var9.options.isEmpty()) {
            float var10 = var9.y + 10.0F + (float)(9 * var9.options.size());
            if (var10 > var4) {
               var4 = var10;
            }
         }
      }

      return var4;
   }

   public FloatTuple computeFloatTuple(CategoryPanel var1, float var2, float var3, float var4) {
      float var5 = this.getFloatForCategoryPanel(var1);
      if (var5 <= 260.0F) {
         return FloatTuple.getFloatTuple();
      } else {
         float var6 = Math.max(0.0F, var5 - 285.0F);
         float var7 = var3 + 15.0F;
         float var8 = var3 + 310.0F;
         float var9 = var8 - var7;
         float var10 = Math.min(var9, Math.max(20.0F, var9 * 285.0F / Math.max(var5, 285.0F)));
         float var11 = Math.min(var4, var6);
         float var12 = var7 + (var6 > 0.0F ? (var9 - var10) * (var11 / var6) : 0.0F);
         return new FloatTuple(true, var2 + 333.0F, var7, var8, var9, var12, var10, var6);
      }
   }

   public void updateScrollbarDrag(CategoryPanel var1, float var2, FloatTuple var3) {
      float var4 = var3.viewHeight - var3.thumbHeight;
      if (var4 <= 0.0F) {
         var1.scrollOffset = 0.0F;
      } else {
         float var5 = var2 - var1.scrollbarDragOffset;
         var5 = MathHelper.clamp_float(var5, var3.viewTop, var3.viewTop + var4);
         float var6 = (var5 - var3.viewTop) / var4;
         var1.scrollOffset = MathHelper.clamp_float(var6 * var3.maxScroll, 0.0F, var3.maxScroll);
      }
   }

   public boolean matches(float var1, float var2, FloatTuple var3) {
      float var4 = var3.panelX - 3.0F;
      float var5 = var3.panelX + 2.0F + 3.0F;
      return var1 >= var4 && var1 <= var5 && var2 >= var3.viewTop && var2 <= var3.viewBottom;
   }

   public boolean isCategoryPanel(CategoryPanel var1, float var2, float var3, int var4, float var5, float var6) {
      if (var4 == 0 && var1.open && !this.isCategoryPanel(var1)) {
         FloatTuple var8 = this.computeFloatTuple(var1, var5, var6, var1.floatAnimation.getAmount());
         if (!var8.isValid) {
            return false;
         } else {
            float var9 = var8.panelX - 3.0F;
            float var10 = var8.panelX + 2.0F + 3.0F;
            if (!(var2 < var9) && !(var2 > var10) && !(var3 < var8.viewTop) && !(var3 > var8.viewBottom)) {
               if (var3 >= var8.thumbY && var3 <= var8.thumbY + var8.thumbHeight) {
                  var1.scrollbarDragOffset = var3 - var8.thumbY;
               } else {
                  float var11 = var8.viewHeight - var8.thumbHeight;
                  float var12 = var3 - var8.thumbHeight / 2.0F;
                  var12 = MathHelper.clamp_float(var12, var8.viewTop, var8.viewTop + var11);
                  float var13 = var11 > 0.0F ? (var12 - var8.viewTop) / var11 : 0.0F;
                  float var14 = MathHelper.clamp_float(var13 * var8.maxScroll, 0.0F, var8.maxScroll);
                  var1.scrollOffset = var14;
                  var1.floatAnimation.setValue(var14);
                  var1.scrollbarDragOffset = var8.thumbHeight / 2.0F;
               }

               var1.scrollbarDragging = true;
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void renderCategoryPanel(CategoryPanel var1, float var2, float var3) {
      float var5 = var1.categoryButton.panel.x + var1.categoryButton.panel.offsetX;
      float var6 = var1.categoryButton.panel.y + var1.categoryButton.panel.offsetY;
      float var7 = this.getFloatForCategoryPanel(var1);
      float var8 = Math.max(0.0F, var7 - 285.0F);
      if (var1.scrollbarDragging) {
         FloatTuple var9 = this.computeFloatTuple(var1, var5, var6, var1.scrollOffset);
         this.updateScrollbarDrag(var1, var3, var9);
         var1.scrollOffset = Math.min(var1.scrollOffset, var8);
         var1.floatAnimation.setValue(var1.scrollOffset);
      } else {
         float var30 = MathHelper.clamp_float(var1.floatAnimation.getAmount_3(), 0.0F, var8);
         if (var30 != var1.floatAnimation.getAmount_3()) {
            var1.floatAnimation.setTarget(var30);
         }

         var1.floatAnimation.animate();
         var1.scrollOffset = var1.floatAnimation.getAmount();
      }

      float var31 = var1.scrollOffset;
      FloatTuple var10 = this.computeFloatTuple(var1, var5, var6, var31);
      boolean var11 = var10.isValid;
      this.mc.mcProfiler.startSection("ColorPreview");

      for(ColorPresetButton var13 : client.util.DecompilerRuntime.<ColorPresetButton>asIterable(var1.arrayList_6)) {
         var13.render(var2, var3);
      }

      this.mc.mcProfiler.endStartSection("ScrollableContent");
      ScaledResolution var33 = new ScaledResolution(this.mc);
      int var34 = var33.getScaleFactor();
      double var14 = !(Boolean)ClickGuiSettings.scaleFix.getValue() ? (double)1.0F : (double)var34 / Math.pow((double)var34, (double)2.0F) * (double)2.0F;
      float var16 = (float)((double)(var5 + 45.0F) * var14);
      float var17 = (float)((double)(var6 + 15.0F) * var14);
      float var18 = (float)((double)(var5 + 333.0F) * var14);
      float var19 = (float)((double)(var6 + 290.0F) * var14);
      GL11.glEnable(3089);
      GL11.glScissor((int)(var16 * (float)var34), (int)(((float)var33.getScaledHeight() - var19) * (float)var34), (int)((var18 - var16) * (float)var34), (int)((var19 - var17) * (float)var34));
      GlStateManager.pushMatrix();
      if (var11) {
         GlStateManager.translate(0.0F, -var31, 0.0F);
      }

      float var20 = var3 + var31;

      for(GuiSlider var22 : client.util.DecompilerRuntime.<GuiSlider>asIterable(var1.arrayList_7)) {
         var22.render(var2, var20);
      }

      this.mc.mcProfiler.endStartSection("TextBox");

      for(StringSettingField var41 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var1.arrayList_8)) {
         if (var1.open) {
            var41.render(var2, var20);
         }
      }

      if (var1.configTextBox != null) {
         this.mc.mcProfiler.endStartSection("ConfigTextBox");
         ConfigTextBox var36 = var1.configTextBox;
         if (var1.open) {
            var36.render(var2, var20);
            var1.windowActionMenu.render(var2, var20);
         }
      }

      this.mc.mcProfiler.endStartSection("Button");

      for(ClickGuiModuleButton var42 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList)) {
         var42.render(var2, var20);
      }

      this.mc.mcProfiler.endStartSection("Checkbox");

      for(SettingItem var43 : client.util.DecompilerRuntime.<SettingItem>asIterable(var1.arrayList_5)) {
         var43.render(var2, var20);
      }

      this.mc.mcProfiler.endStartSection("Slider");

      for(SliderSetting var44 : client.util.DecompilerRuntime.<SliderSetting>asIterable(var1.arrayList_2)) {
         var44.render(var2, var20);
      }

      ArrayList var40 = new ArrayList(var1.arrayList_4);
      Collections.reverse(var40);
      this.mc.mcProfiler.endStartSection("MultiDropdownBoxDraw");

      for(OptionPanel var23 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var40)) {
         var23.render(var2, var20);
      }

      ArrayList var46 = new ArrayList(var1.arrayList_3);
      Collections.reverse(var46);
      this.mc.mcProfiler.endStartSection("DropdownBoxDraw");

      for(DropdownBox var24 : client.util.DecompilerRuntime.<DropdownBox>asIterable(var46)) {
         var24.render(var2, var20);
      }

      this.mc.mcProfiler.endStartSection("DropdownBoxDraw2");

      for(DropdownBox var51 : client.util.DecompilerRuntime.<DropdownBox>asIterable(var46)) {
         if (var51.isExpanded) {
            int var25 = var51.options.size();
            float var26 = var1.categoryButton.panel.offsetX;
            float var27 = var1.categoryButton.panel.offsetY;
            RenderUtil.drawRectImmediate((double)(var51.x + var26) - 0.3, (double)(var51.y + 10.0F + var27) - 0.3, (double)(var51.x + var26 + 40.0F) + 0.3, (double)(var51.y + var27 + 9.0F + (float)(9 * var25)) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
            RenderUtil.drawVerticalGradient((double)(var51.x + var26), (double)(var51.y + var27 + 10.0F), (double)(var51.x + var26 + 40.0F), (double)(var51.y + var27 + 9.0F + (float)(9 * var25)), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));

            for(DropdownButton var29 : client.util.DecompilerRuntime.<DropdownButton>asIterable(var51.options)) {
               var29.render(var2, var20);
            }
         }
      }

      this.mc.mcProfiler.endStartSection("MultiDropdownBox2");

      for(OptionPanel var52 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var40)) {
         if (var52.isExpanded) {
            int var56 = var52.options.size();
            float var60 = var1.categoryButton.panel.offsetX;
            float var62 = var1.categoryButton.panel.offsetY;
            RenderUtil.drawRectImmediate((double)(var52.x + var60) - 0.3, (double)(var52.y + 10.0F + var62) - 0.3, (double)(var52.x + var60 + 40.0F) + 0.3, (double)(var52.y + var62 + 9.0F + (float)(9 * var56)) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
            RenderUtil.drawVerticalGradient((double)(var52.x + var60), (double)(var52.y + var62 + 10.0F), (double)(var52.x + var60 + 40.0F), (double)(var52.y + var62 + 9.0F + (float)(9 * var56)), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));

            for(ToggleOption var64 : client.util.DecompilerRuntime.<ToggleOption>asIterable(var52.options)) {
               var64.render(var2, var20);
            }
         }
      }

      GlStateManager.popMatrix();
      GL11.glDisable(3089);
      this.updateScrollbar(var1, var2, var3, var31);
      this.mc.mcProfiler.endStartSection("NoSettings");
      String var50 = var1.categoryButton.label;
      if (!var50.equalsIgnoreCase("Colors") && !var50.equalsIgnoreCase("Settings") && !var50.equals("Minigames / Fun")) {
         float var53 = 100.0F + var1.categoryButton.panel.offsetX - 2.5F;
         float var57 = 322.0F + var1.categoryButton.panel.offsetY + 30.0F;
         RenderUtil.drawBorderedRect((double)var53, (double)(var57 - 6.0F), (double)(var53 + 280.0F), (double)(var57 + 33.0F), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawBorderedRect((double)var53 + (double)0.5F, (double)var57 - (double)5.5F, (double)(var53 + 280.0F) - (double)0.5F, (double)(var57 + 33.0F) - (double)0.5F, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(48, (int)smoothTransition.getIntValue()));
         RenderUtil.drawRectImmediate((double)(var53 + 1.0F), (double)(var57 - 5.0F), (double)(var53 + 279.0F), (double)(var57 + 33.0F - 1.0F), ColorUtil.grayscale(17, (int)smoothTransition.getIntValue()));
         RenderUtil.drawRectImmediate((double)(var53 + 5.0F), (double)(var57 - 6.0F), (double)(var53 + Client.tTFFontRenderer_2.getStringWidth("No Settings") + 5.0F), (double)(var57 - 4.0F), ColorUtil.grayscale(17, (int)smoothTransition.getIntValue()));
         Client.tTFFontRenderer_2.drawStringWithShadow("No Settings", (double)(var53 + 5.0F), (double)(var57 - 7.0F), ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()));
      }

      for(ClickGuiModuleButton var58 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList_9)) {
         var58.render(var2, var3);
      }

      if (var11) {
         this.mc.mcProfiler.endStartSection("Scrollbar");
         var10 = this.computeFloatTuple(var1, var5, var6, var31);
         float var55 = var10.panelX;
         boolean var59 = this.matches(var2, var3, var10) || var1.scrollbarDragging;
         int var61 = ColorUtil.grayscale(var59 ? 110 : 10, (int)smoothTransition.getIntValue());
         RenderUtil.drawRectImmediate((double)var55, (double)(var10.thumbY + 0.5F), (double)(var55 + 2.0F), (double)(var10.thumbY + var10.thumbHeight + 0.5F), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawBorderedRect((double)(var55 - 0.5F), (double)(var10.thumbY - 1.0F), (double)(var55 + 2.0F + 0.5F), (double)(var10.thumbY + var10.thumbHeight + 1.0F), (double)0.5F, ColorUtil.grayscale(50, (int)smoothTransition.getIntValue()), var61);
         RenderUtil.drawRectImmediate((double)var55, (double)(var10.thumbY + 1.0F), (double)(var55 + 2.0F), (double)(var10.thumbY + var10.thumbHeight), ColorUtil.grayscale(50, (int)smoothTransition.getIntValue()));
      }

      this.mc.mcProfiler.endSection();
   }

   public void onCategoryPanelMouseReleased(CategoryPanel var1, int var2, int var3, int var4) {
      if (var4 == 0) {
         var1.scrollbarDragging = false;
      }

      for(SliderSetting var7 : client.util.DecompilerRuntime.<SliderSetting>asIterable(var1.arrayList_2)) {
         var7.mouseClicked(var2, var3, var4);
      }

      for(ColorPresetButton var11 : client.util.DecompilerRuntime.<ColorPresetButton>asIterable(var1.arrayList_6)) {
         for(PanelEntry var9 : client.util.DecompilerRuntime.<PanelEntry>asIterable(var11.arrayList)) {
            var9.mouseReleased(var2, var3, var4);
         }
      }

   }

   public void initGuiSlider(GuiSlider var1, float var2, float var3) {
   }

   public void onGuiSliderMouseReleased(GuiSlider var1, int var2, int var3, int var4) {
   }

   public void renderGuiSlider(GuiSlider var1, float var2, float var3) {
      float var4 = var1.x + var1.categoryPanel.categoryButton.panel.offsetX - 2.5F;
      float var5 = var1.y + var1.categoryPanel.categoryButton.panel.offsetY + 10.0F;
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)var4 + (double)4.5F, (double)(var5 - 6.0F), (double)(var4 + Client.tTFFontRenderer_2.getStringWidth(var1.label)) + (double)6.5F, (double)var5 - (double)5.5F, -1);
      RenderUtil.drawRectImmediate((double)(var4 + 5.0F), (double)var5 - (double)5.5F, (double)(var4 + Client.tTFFontRenderer_2.getStringWidth(var1.label) + 6.0F), (double)(var5 - 5.0F), -1);
      ScissorUtil.applyDepthFunc(513);
      RenderUtil.drawBorderedRect((double)var4, (double)(var5 - 6.0F), (double)(var4 + var1.width), (double)(var5 + var1.height), (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)var4 + (double)4.5F, (double)(var5 - 6.0F), (double)(var4 + Client.tTFFontRenderer_2.getStringWidth(var1.label)) + (double)6.5F, (double)var5 - (double)5.5F, -1);
      RenderUtil.drawRectImmediate((double)(var4 + 5.0F), (double)var5 - (double)5.5F, (double)(var4 + Client.tTFFontRenderer_2.getStringWidth(var1.label) + 6.0F), (double)(var5 - 5.0F), -1);
      ScissorUtil.applyDepthFunc(513);
      RenderUtil.drawBorderedRect((double)var4 + (double)0.5F, (double)var5 - (double)5.5F, (double)(var4 + var1.width) - (double)0.5F, (double)(var5 + var1.height) - (double)0.5F, (double)0.5F, ColorUtil.grayscale(17, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(48, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      if (var1.showLabel) {
         Client.tTFFontRenderer_2.drawStringWithShadow(var1.label, (double)(var4 + 6.0F), (double)(var5 - 6.5F), ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()));
      }

   }

   public void onGuiSliderMouseClicked(GuiSlider var1, int var2, int var3, int var4) {
   }

   public void processPanel(Panel var1) {
      for(CategoryButton var4 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var1.arrayList)) {
         CategoryPanel var5 = var4.categoryPanel;
         if (var5.configTextBox != null) {
            var5.windowActionMenu.handleMouseScroll();
         }
      }

      int var18 = Mouse.getEventDWheel();
      if (var18 != 0 && var1.isOpen) {
         for(CategoryButton var20 : client.util.DecompilerRuntime.<CategoryButton>asIterable(var1.arrayList)) {
            if (var20.isSelected && var20.categoryPanel.open) {
               CategoryPanel var6 = var20.categoryPanel;
               float var7 = this.getFloatForCategoryPanel(var6);
               if (!(var7 <= 260.0F)) {
                  ScaledResolution var8 = new ScaledResolution(this.mc);
                  double var9 = (Boolean)ClickGuiSettings.scaleFix.getValue() ? (double)var8.getScaleFactor() / Math.pow((double)var8.getScaleFactor(), (double)2.0F) * (double)2.0F : (double)1.0F;
                  int var11 = Mouse.getEventX() * var8.getScaledWidth() / this.mc.displayWidth;
                  int var12 = var8.getScaledHeight() - Mouse.getEventY() * var8.getScaledHeight() / this.mc.displayHeight - 1;
                  var11 = (int)((double)var11 / var9);
                  var12 = (int)((double)var12 / var9);
                  float var13 = var1.x + var1.offsetX;
                  float var14 = var1.y + var1.offsetY;
                  if ((float)var11 >= var13 + 50.0F && (float)var11 <= var13 + 340.0F && (float)var12 >= var14 + 15.0F && (float)var12 <= var14 + 310.0F) {
                     float var15 = var18 > 0 ? -25.0F : 25.0F;
                     float var16 = var7 - 285.0F;
                     float var17 = var6.floatAnimation.getAmount_3() + var15;
                     var17 = Math.max(0.0F, Math.min(var17, var16));
                     var6.floatAnimation.setTarget(var17);
                     break;
                  }
               }
            }
         }
      }

   }

   public void renderColorModeButton(ColorModeButton var1, float var2, float var3) {
      float var4 = var1.windowActionMenu.categoryPanel.categoryButton.panel.offsetX;
      float var5 = var1.windowActionMenu.categoryPanel.categoryButton.panel.offsetY;
      boolean var6 = var2 >= var4 + var1.x && var3 >= var5 + var1.y && var2 <= var4 + var1.x + 85.0F && (double)var3 <= (double)(var5 + var1.y) + (double)7.5F;
      RenderUtil.drawRectImmediate((double)(var1.x + var4) - 0.3, (double)(var1.y + var5) - 0.3, (double)(var1.x + var4 + 85.0F) + 0.3, (double)(var1.y + var5) + (double)7.5F + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var4), (double)(var1.y + var5), (double)(var1.x + var4 + 85.0F), (double)(var1.y + var5) + (double)7.5F, ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      TTFFontRenderer var7 = Client.tTFFontRenderer_9;
      String var8 = var1.contextMenuAction.getText();
      var7.drawStringWithShadow(var8, (double)(var1.x + 42.5F + var4 - var7.getStringWidth(var8) / 2.0F), (double)(var1.y + 2.0F + var5), var6 ? ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(150, (int)smoothTransition.getIntValue()));
      if (var6) {
         RenderUtil.drawBorderedRect((double)(var1.x + var4), (double)(var1.y + var5), (double)(var1.x + var4 + 85.0F), (double)(var1.y + var5) + (double)7.5F, 0.3, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

   }

   public void processFile(ColorModeButton var1, float var2, float var3, int var4) {
      float var6 = var1.windowActionMenu.categoryPanel.categoryButton.panel.offsetX;
      float var7 = var1.windowActionMenu.categoryPanel.categoryButton.panel.offsetY;
      boolean var8 = var2 >= var6 + var1.x && var3 >= var7 + var1.y && var2 <= var6 + var1.x + 84.0F && (double)var3 <= (double)(var7 + var1.y) + (double)7.5F;
      if (var8 && var4 == 0 && var1.contextMenuAction == ContextMenuAction.contextMenuAction_4) {
         Client.configManager.createConfig(var1.windowActionMenu.configTextBox.inputText);
         var1.windowActionMenu.textArray = (String[])Client.configManager.getConfigNames().toArray(new String[0]);
      } else if (var8 && var4 == 0 && var1.contextMenuAction == ContextMenuAction.contextMenuAction_5) {
         try {
            Desktop.getDesktop().open(new File("./ArthimoWare/Configs"));
         } catch (Exception var11) {
            if (this.mc.thePlayer != null) {
               ChatUtil.sendClientMessage("Error opening Configs directory. " + var11.getMessage());
            } else {
               NotificationManager.getInstance().postNotification("Config Directory Error", var11.getMessage(), 5000L, NotificationType.notificationType_2);
            }
         }
      } else if (var8 && var4 == 0 && var1.windowActionMenu.textArray.length > 0 && var1.windowActionMenu.hoveredIndex != -1) {
         switch (var1.contextMenuAction.getText()) {
            case "Load":
               Client.configManager.loadConfig(var1.windowActionMenu.textArray[var1.windowActionMenu.hoveredIndex]);
               break;
            case "Save":
               Client.configManager.saveConfig(var1.windowActionMenu.textArray[var1.windowActionMenu.hoveredIndex]);
               break;
            case "Delete":
               Client.configManager.deleteConfig(var1.windowActionMenu.textArray[var1.windowActionMenu.hoveredIndex]);
               var1.windowActionMenu.hoveredIndex = -1;
            case "Open Folder":
         }

         var1.windowActionMenu.textArray = (String[])Client.configManager.getConfigNames().toArray(new String[0]);
      }

   }

   public void processWindowActionMenu(WindowActionMenu var1) {
      if (var1.textArray.length > 4 && var1.isHovered) {
         int var3 = Mouse.getEventDWheel();
         if (var3 != 0) {
            if (var3 > 0) {
               var3 = -1;
            } else if (var3 < 0) {
               var3 = 1;
            }

            var1.scrollOffset += (float)var3 * -8.0F / 2.0F;
            if (var1.scrollOffset > 0.0F) {
               var1.scrollOffset = 0.0F;
            }

            if (var1.scrollOffset < (float)(var1.textArray.length - 10) * -8.0F) {
               var1.scrollOffset = (float)(var1.textArray.length - 10) * -8.0F;
            }
         }

      }
   }

   public void renderWindowActionMenu(WindowActionMenu var1, float var2, float var3) {
      float var5 = var1.categoryPanel.categoryButton.panel.offsetX;
      float var6 = var1.categoryPanel.categoryButton.panel.offsetY;
      byte var7 = 80;
      if (var1.categoryPanel.open && this.timer.matches(1000L)) {
         var1.textArray = (String[])Client.configManager.getConfigNames().toArray(new String[0]);
         this.timer.reset();
      }

      boolean var8 = var1.isHovered = var2 >= var5 + var1.x && var3 >= var6 + var1.y && var2 <= var5 + var1.x + 84.0F && var3 <= var6 + var1.y + (float)var7;
      RenderUtil.drawRectImmediate((double)(var1.x + var5) - 0.3, (double)(var1.y + var6) - 0.3, (double)(var1.x + var5 + 84.0F) + (double)1.5F, (double)(var1.y + var6 + (float)var7) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 85.0F), (double)(var1.y + var6 + (float)var7), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      if (var8) {
         RenderUtil.drawBorderedRect((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 85.0F), (double)(var1.y + var6 + (float)var7), 0.3, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

      float var9 = 2.0F + var1.scrollOffset;
      float var10 = var1.scrollOffset / -8.0F;
      float var11 = (float)var1.textArray.length * 8.0F;
      if (var11 > (float)var7) {
         float var12 = (float)(var7 - 1) * ((float)var7 / var11);
         float var13 = (float)(var7 - 1) * (var10 / (float)var1.textArray.length);
         float var14 = var1.y + var6 + var13;
         RenderUtil.drawRectImmediate((double)(var1.x + var5 + 82.0F), (double)var14 + (double)0.5F, (double)(var1.x + var5 + 83.0F), (double)(var14 + var12) + (double)0.5F, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawBorderedRect((double)(var1.x + var5) + (double)81.5F, (double)(var14 + 1.0F), (double)(var1.x + var5) + (double)83.5F, (double)(var14 + var12), (double)0.5F, ColorUtil.grayscale(50, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawRectImmediate((double)(var1.x + var5 + 82.0F), (double)(var14 + 1.0F), (double)(var1.x + var5 + 83.0F), (double)(var14 + var12), ColorUtil.grayscale(50, (int)smoothTransition.getIntValue()));
      }

      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(var1.x + var5), (double)(var1.y + var6) + (double)0.5F, (double)(var1.x + var5 + 84.0F), (double)(var1.y + var6 + (float)var7) - (double)0.5F, -1);
      ScissorUtil.applyEqualDepth();
      int var20 = 0;

      for(String var16 : var1.textArray) {
         boolean var17 = var2 >= var5 + var1.x && var3 >= var6 + var1.y + var9 && var2 <= var5 + var1.x + 84.0F && var3 <= var6 + var1.y + var9 + 8.0F;
         TTFFontRenderer var18 = Client.tTFFontRenderer_9;
         int var19 = var1.hoveredIndex == var20 ? ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()) : (var17 ? ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(150, (int)smoothTransition.getIntValue()));
         var18.drawStringWithShadow(var16, (double)(var1.x + 1.5F + var5), (double)(var1.y + var9 + var6), var19);
         var9 += 8.0F;
         ++var20;
      }

      ScissorUtil.endScissor();
   }

   public void onWindowActionMenuMouseClicked(WindowActionMenu var1, float var2, float var3, int var4) {
      float var6 = var1.categoryPanel.categoryButton.panel.offsetX;
      float var7 = var1.categoryPanel.categoryButton.panel.offsetY;
      if (var1.categoryPanel.open) {
         byte var8 = 80;
         boolean var9 = var2 >= var6 + var1.x && var3 >= var7 + var1.y && var2 <= var6 + var1.x + 84.0F && var3 <= var7 + var1.y + (float)var8;
         float var10 = 2.0F + var1.scrollOffset;
         int var11 = 0;

         for(String var10000 : var1.textArray) {
            boolean var16 = var9 && var2 >= var6 + var1.x && var3 >= var7 + var1.y + var10 && var2 <= var6 + var1.x + 84.0F && var3 <= var7 + var1.y + var10 + 8.0F;
            var10 += 8.0F;
            if (var16) {
               var1.hoveredIndex = var11;
               break;
            }

            if (var9) {
               var1.hoveredIndex = -1;
            }

            ++var11;
         }

      }
   }

   public void initModuleButton(ClickGuiModuleButton var1, CategoryPanel var2) {
   }

   public void onModuleButtonMouseClicked(ClickGuiModuleButton var1, int var2, int var3, int var4, CategoryPanel var5) {
      if (var5.categoryButton.isSelected) {
         float var7 = var5.categoryButton.panel.offsetX;
         float var8 = var5.categoryButton.panel.offsetY;
         boolean var9 = (float)var2 >= var1.x + var7 && (float)var3 >= var1.y + var8 && (float)var2 <= var1.x + 35.0F + var7 && (float)var3 <= var1.y + 6.0F + var8;
         if (var9) {
            if (var4 == 0) {
               if (!var1.isBinding) {
                  var1.module.toggle();
                  var1.isEnabled = var1.module.isEnabled();
               } else {
                  var1.isBinding = false;
               }
            } else if (var4 == 1) {
               if (Keyboard.isKeyDown(42)) {
                  var1.module.setHoldMode(!var1.module.isHoldMode());
                  if (this.mc.thePlayer != null) {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var1.module.getMain() + " is now activated §a" + (!var1.module.isHoldMode() ? "on Toggle" : "on Held") + "§8.");
                  } else {
                     NotificationManager var10000 = NotificationManager.getInstance();
                     String var10002 = var1.module.getMain();
                     var10000.postTimed("Module State Changed", var10002 + " is now activated §a" + (!var1.module.isHoldMode() ? "on Toggle" : "on Held") + "§f.", 3000L);
                  }

                  ModuleManager.saveModules();
               } else if (var1.isBinding) {
                  var1.module.processKeybind(new Keybind(var1.module, Keyboard.getKeyIndex("NONE")));
                  var1.isBinding = false;
               } else {
                  var1.isBinding = true;
               }
            }
         } else if (var1.isBinding) {
            var1.isBinding = false;
         }
      }

   }

   public void renderModuleButton(ClickGuiModuleButton var1, float var2, float var3, CategoryPanel var4) {
      if (var4.categoryButton.isSelected) {
         GlStateManager.pushMatrix();
         float var5 = var4.categoryButton.panel.offsetX;
         float var6 = var4.categoryButton.panel.offsetY;
         RenderUtil.drawBorderedRect((double)(var1.x + var5) + 0.6, (double)(var1.y + var6) + 0.6, (double)(var1.x + 6.0F + var5) + -0.6, (double)(var1.y + 6.0F + var6) + -0.6, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawVerticalGradient((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + 6.0F + var5 + -1.0F), (double)(var1.y + 6.0F + var6 + -1.0F), ColorUtil.grayscale(76, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(51, (int)smoothTransition.getIntValue()));
         var1.isEnabled = var1.module.isEnabled();
         boolean var7 = var2 >= var1.x + var5 && var3 >= var1.y + var6 && var2 <= var1.x + 35.0F + var5 && var3 <= var1.y + 6.0F + var6;
         GlStateManager.pushMatrix();
         Client.tTFFontRenderer_2.drawStringWithShadow(var1.module.getMain(), (double)(var1.x + var5 + 3.0F), (double)(var1.y + 0.5F + var6 - 7.0F), ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()));
         Client.tTFFontRenderer_4.drawStringWithShadow("Enable", (double)(var1.x + 7.6F + var5), (double)(var1.y + 1.0F + var6), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
         String var8 = !var1.module.getKeybind().getText().equalsIgnoreCase("None") ? "[" + var1.module.getKeybind().getText() + "]" : "[-]";
         GlStateManager.pushMatrix();
         GlStateManager.translate(var1.x + var5 + 29.0F, var1.y + 1.0F + var6, 0.0F);
         GlStateManager.enableBlend();
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
         this.mc.fontRendererObj.drawStringWithShadow(var8, (double)0.0F, (double)0.0F, var1.isBinding ? ColorUtil.toArgb(216, 56, 56, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(75, (int)smoothTransition.getIntValue()));
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
         GlStateManager.popMatrix();
         if (var1.isEnabled) {
            RenderUtil.drawVerticalGradient((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + var5 + 5.0F), (double)(var1.y + var6 + 5.0F), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)(120.0F * (smoothTransition.getIntValue() / 255.0F))));
         }

         if (var7 && !var1.isEnabled) {
            RenderUtil.drawRectImmediate((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + var5 + 5.0F), (double)(var1.y + var6 + 5.0F), ColorUtil.grayscale(255, 40));
         }

         GlStateManager.popMatrix();
      }

   }

   public void onModuleButtonKeyPressed(ClickGuiModuleButton var1, int var2) {
      if (var1.isBinding && var2 != 0) {
         int var3 = var2;
         if (var2 == 1 || var2 == 14) {
            var3 = Keyboard.getKeyIndex("NONE");
         }

         Keybind var4 = new Keybind(var1.module, var3);
         var1.module.processKeybind(var4);
         ModuleManager.saveModules();
         var1.isBinding = false;
      }

   }

   public void onSettingItemMouseClicked(SettingItem var1, int var2, int var3, int var4, CategoryPanel var5) {
      if (var5.categoryButton.isSelected) {
         float var6 = var5.categoryButton.panel.offsetX;
         float var7 = var5.categoryButton.panel.offsetY;
         boolean var8 = (float)var2 >= var1.x + var6 && (float)var3 >= var1.y + var7 && (float)var2 <= var1.x + 35.0F + var6 && (float)var3 <= var1.y + 6.0F + var7;
         if (var8 && var4 == 0) {
            boolean var9 = (Boolean)var1.setting.getValue();
            var1.setting.setValue(!var9);
            ModuleManager.saveSettings();
         }
      }

   }

   public void renderSettingItem(SettingItem var1, float var2, float var3, CategoryPanel var4) {
      if (var4.categoryButton.isSelected) {
         GlStateManager.pushMatrix();
         float var5 = var4.categoryButton.panel.offsetX;
         float var6 = var4.categoryButton.panel.offsetY;
         GlStateManager.pushMatrix();
         char var10000 = var1.setting.getText().charAt(0);
         String var7 = var10000 + var1.setting.getText().toLowerCase().substring(1);
         Client.tTFFontRenderer_4.drawStringWithShadow(var7, (double)(var1.x + 7.5F + var5), (double)(var1.y + 1.0F + var6), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
         GlStateManager.popMatrix();
         RenderUtil.drawBorderedRect((double)(var1.x + var5) + 0.6, (double)(var1.y + var6) + 0.6, (double)(var1.x + 6.0F + var5) + -0.6, (double)(var1.y + 6.0F + var6) + -0.6, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawVerticalGradient((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + 6.0F + var5 + -1.0F), (double)(var1.y + 6.0F + var6 + -1.0F), ColorUtil.grayscale(76, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(51, (int)smoothTransition.getIntValue()));
         var1.isEnabled = (Boolean)var1.setting.getValue();
         boolean var8 = var2 >= var1.x + var5 && var3 >= var1.y + var6 && var2 <= var1.x + 35.0F + var5 && var3 <= var1.y + 6.0F + var6;
         if (var1.isEnabled) {
            RenderUtil.drawVerticalGradient((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + var5 + 5.0F), (double)(var1.y + var6 + 5.0F), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)(120.0F * (smoothTransition.getIntValue() / 255.0F))));
         }

         if (var8 && !var1.isEnabled) {
            RenderUtil.drawRectImmediate((double)(var1.x + var5 + 1.0F), (double)(var1.y + var6 + 1.0F), (double)(var1.x + var5 + 5.0F), (double)(var1.y + var6 + 5.0F), ColorUtil.grayscale(255, 40));
         }

         GlStateManager.popMatrix();
      }

   }

   public void initDropdownBox(DropdownBox var1, float var2, float var3, CategoryPanel var4) {
      int var6 = 10;

      for(String var10 : var1.modeSetting.getTextArray()) {
         var1.options.add(new DropdownButton(var10, var2, var3 + (float)var6, var1));
         var6 += 9;
      }

   }

   public void onDropdownBoxMouseClicked(DropdownBox var1, int var2, int var3, int var4, CategoryPanel var5) {
      for(DropdownButton var8 : client.util.DecompilerRuntime.<DropdownButton>asIterable(var1.options)) {
         if (var1.isExpanded && var1.categoryPanel.open) {
            var8.mouseClicked(var2, var3, var4);
         }
      }

      if ((float)var2 >= var5.categoryButton.panel.offsetX + var1.x && (float)var3 >= var5.categoryButton.panel.offsetY + var1.y && (float)var2 <= var5.categoryButton.panel.offsetX + var1.x + 40.0F && (float)var3 <= var5.categoryButton.panel.offsetY + var1.y + 8.0F && var4 == 0 && var1.categoryPanel.open) {
         var1.isExpanded = !var1.isExpanded;
      } else {
         var1.isExpanded = false;
      }

   }

   public void renderDropdownBox(DropdownBox var1, float var2, float var3, CategoryPanel var4) {
      float var5 = var4.categoryButton.panel.offsetX;
      float var6 = var4.categoryButton.panel.offsetY;
      boolean var7 = var2 >= var4.categoryButton.panel.offsetX + var1.x && var3 >= var4.categoryButton.panel.offsetY + var1.y && var2 <= var4.categoryButton.panel.offsetX + var1.x + 40.0F && var3 <= var4.categoryButton.panel.offsetY + var1.y + 9.0F;
      RenderUtil.drawRectImmediate((double)(var1.x + var5) - 0.3, (double)(var1.y + var6) - 0.3, (double)(var1.x + var5 + 40.0F) + 0.3, (double)(var1.y + var6 + 9.0F) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 40.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      if (var7) {
         RenderUtil.drawBorderedRect((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 40.0F), (double)(var1.y + var6 + 9.0F), 0.3, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

      Client.tTFFontRenderer_4.drawStringWithShadow(var1.modeSetting.getText(), (double)(var1.x + var5 + 1.0F), (double)(var1.y - 6.0F + var6), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
      GlStateManager.pushMatrix();
      GlStateManager.translate((double)(var1.x + var5 + 38.0F) - (var1.isExpanded ? (double)2.5F : (double)0.0F), (double)var1.y + (double)4.5F + (double)var6, (double)0.0F);
      GlStateManager.rotate(var1.isExpanded ? 270.0F : 90.0F, 0.0F, 0.0F, 90.0F);
      RenderUtil.drawRectImmediate((double)-1.0F, (double)0.0F, (double)-0.5F, (double)2.5F, ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)-0.5F, (double)0.0F, (double)0.0F, (double)2.5F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.5F, (double)0.5F, (double)2.0F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)0.5F, (double)1.0F, (double)1.0F, (double)1.5F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      Client.tTFFontRenderer_4.drawString(var1.modeSetting.getText_2(), (double)(var1.x + 4.0F + var5 - 1.0F), (double)(var1.y + 3.0F + var6), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      if (var1.modeSetting.getText_2().contains("180")) {
         this.mc.fontRendererObj.drawStringWithShadow("树屋", var1.x + 3.0F + var5 + Client.tTFFontRenderer_4.getStringWidth(var1.modeSetting.getText_2()), var1.y + var6 + 0.5F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      }

      ScissorUtil.applyEqualDepth();
      RenderUtil.drawRectImmediate((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 30.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawHorizontalGradient((double)(var1.x + var5 + 30.0F), (double)(var1.y + var6), (double)(var1.x + var5 + 35.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(151, 0));
      ScissorUtil.endScissor();
      GlStateManager.popMatrix();
   }

   public void onDropdownButtonMouseClicked(DropdownButton var1, DropdownBox var2, int var3, int var4, int var5) {
      if ((float)var3 >= var2.categoryPanel.categoryButton.panel.offsetX + var1.x && (float)var4 >= var2.categoryPanel.categoryButton.panel.offsetY + var1.y && (float)var3 <= var2.categoryPanel.categoryButton.panel.offsetX + var1.x + 40.0F && (double)var4 <= (double)(var2.categoryPanel.categoryButton.panel.offsetY + var1.y) + (double)8.5F && var5 == 0) {
         var2.modeSetting.setValue(var1.label);
         var2.isExpanded = false;
      }

   }

   public void renderDropdownButton(DropdownButton var1, DropdownBox var2, float var3, float var4) {
      float var5 = var2.categoryPanel.categoryButton.panel.offsetX;
      float var6 = var2.categoryPanel.categoryButton.panel.offsetY;
      boolean var7 = var3 >= var5 + var1.x && var4 >= var6 + var1.y && var3 <= var5 + var1.x + 40.0F && (double)var4 <= (double)(var6 + var1.y) + (double)8.5F;
      GlStateManager.pushMatrix();
      boolean var8 = var2.modeSetting.getText_2().equalsIgnoreCase(var1.label);
      TTFFontRenderer var9 = var7 ? Client.tTFFontRenderer_12 : Client.tTFFontRenderer_13;
      var9.drawStringWithShadow((!var7 && !var8 ? "" : "§l") + var1.label, (double)(var1.x + 3.0F + var5), (double)(var1.y + 2.0F + var6), var8 && !var7 ? ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      if (var1.label.contains("180")) {
         this.mc.fontRendererObj.drawStringWithShadow("树屋", (double)(var1.x + 3.0F + var5 + var9.getStringWidth(var1.label)), (double)(var1.y + var6 - 1.0F), var8 && !var7 ? ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      }

      GlStateManager.popMatrix();
   }

   public void initOptionPanel(OptionPanel var1, float var2, float var3, CategoryPanel var4) {
      int var6 = 10;

      for(Setting var8 : client.util.DecompilerRuntime.<Setting>asIterable(var1.settingGroup.getSettings())) {
         var1.options.add(new ToggleOption(var8.getText(), var2, var3 + (float)var6, var1, var8));
         var6 += 9;
      }

   }

   public void onOptionPanelMouseClicked(OptionPanel var1, int var2, int var3, int var4, CategoryPanel var5) {
      for(ToggleOption var8 : client.util.DecompilerRuntime.<ToggleOption>asIterable(var1.options)) {
         if (var1.isExpanded && var1.categoryPanel.open) {
            var8.mouseClicked(var2, var3, var4);
         }
      }

      if (var4 == 0) {
         if ((float)var2 >= var5.categoryButton.panel.offsetX + var1.x && (float)var3 >= var5.categoryButton.panel.offsetY + var1.y && (float)var2 <= var5.categoryButton.panel.offsetX + var1.x + 40.0F && (float)var3 <= var5.categoryButton.panel.offsetY + var1.y + 8.0F && var4 == 0 && var1.categoryPanel.open) {
            var1.isExpanded = !var1.isExpanded;
         } else if (!((float)var2 >= var5.categoryButton.panel.offsetX + var1.x) || !((float)var3 >= var5.categoryButton.panel.offsetY + var1.y + 8.0F) || !((float)var2 <= var5.categoryButton.panel.offsetX + var1.x + 40.0F) || !((float)var3 <= var5.categoryButton.panel.offsetY + var1.y + 8.0F + (float)(var1.options.size() * 9))) {
            var1.isExpanded = false;
         }
      }

   }

   public void renderOptionPanel(OptionPanel var1, float var2, float var3, CategoryPanel var4) {
      float var5 = var4.categoryButton.panel.offsetX;
      float var6 = var4.categoryButton.panel.offsetY;
      boolean var7 = var2 >= var4.categoryButton.panel.offsetX + var1.x && var3 >= var4.categoryButton.panel.offsetY + var1.y && var2 <= var4.categoryButton.panel.offsetX + var1.x + 40.0F && var3 <= var4.categoryButton.panel.offsetY + var1.y + 9.0F;
      RenderUtil.drawRectImmediate((double)(var1.x + var5) - 0.3, (double)(var1.y + var6) - 0.3, (double)(var1.x + var5 + 40.0F) + 0.3, (double)(var1.y + var6 + 9.0F) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 40.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      if (var7) {
         RenderUtil.drawBorderedRect((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 40.0F), (double)(var1.y + var6 + 9.0F), 0.3, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

      Client.tTFFontRenderer_4.drawStringWithShadow(var1.title, (double)(var1.x + var5 + 1.0F), (double)(var1.y - 6.0F + var6), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
      GlStateManager.pushMatrix();
      GlStateManager.translate((double)(var1.x + var5 + 38.0F) - (var1.isExpanded ? (double)2.5F : (double)0.0F), (double)var1.y + (double)4.5F + (double)var6, (double)0.0F);
      GlStateManager.rotate(var1.isExpanded ? 270.0F : 90.0F, 0.0F, 0.0F, 90.0F);
      RenderUtil.drawRectImmediate((double)-1.0F, (double)0.0F, (double)-0.5F, (double)2.5F, ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)-0.5F, (double)0.0F, (double)0.0F, (double)2.5F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.5F, (double)0.5F, (double)2.0F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)0.5F, (double)1.0F, (double)1.0F, (double)1.5F, ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      GlStateManager.popMatrix();
      ArrayList var8 = new ArrayList();
      var1.settingGroup.getSettings().forEach((java.lang.Object p0) -> SkeetMenu.lambda$multiDropDownDraw$23((java.util.List)null, ((client.util.Setting) p0)));
      GlStateManager.pushMatrix();
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      String var9 = var8.isEmpty() ? "None" : var8.toString().replace("[", "").replace("]", "");
      Client.tTFFontRenderer_4.drawString(var9, (double)(var1.x + 4.0F + var5 - 1.0F), (double)(var1.y + 3.0F + var6), -1);
      ScissorUtil.applyEqualDepth();
      RenderUtil.drawRectImmediate((double)(var1.x + var5), (double)(var1.y + var6), (double)(var1.x + var5 + 30.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      RenderUtil.drawHorizontalGradient((double)(var1.x + var5 + 30.0F), (double)(var1.y + var6), (double)(var1.x + var5 + 35.0F), (double)(var1.y + var6 + 9.0F), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(151, 0));
      ScissorUtil.endScissor();
      GlStateManager.popMatrix();
      if (var1.isExpanded) {
         int var10 = var1.options.size();
         RenderUtil.drawRectImmediate((double)(var1.x + var5) - 0.3, (double)(var1.y + 10.0F + var6) - 0.3, (double)(var1.x + var5 + 40.0F) + 0.3, (double)(var1.y + var6 + 9.0F + (float)(9 * var10)) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawVerticalGradient((double)(var1.x + var5), (double)(var1.y + var6 + 10.0F), (double)(var1.x + var5 + 40.0F), (double)(var1.y + var6 + 9.0F + (float)(9 * var10)), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      }

   }

   public void onToggleOptionMouseClicked(ToggleOption var1, OptionPanel var2, int var3, int var4, int var5) {
      if ((float)var3 >= var2.categoryPanel.categoryButton.panel.offsetX + var1.x && (float)var4 >= var2.categoryPanel.categoryButton.panel.offsetY + var1.y && (float)var3 <= var2.categoryPanel.categoryButton.panel.offsetX + var1.x + 40.0F && (double)var4 <= (double)(var2.categoryPanel.categoryButton.panel.offsetY + var1.y) + (double)8.5F && var5 == 0) {
         var1.setting.setValue(!(Boolean)var1.setting.getValue());
      }

   }

   public void renderToggleOption(ToggleOption var1, OptionPanel var2, float var3, float var4) {
      float var5 = var2.categoryPanel.categoryButton.panel.offsetX;
      float var6 = var2.categoryPanel.categoryButton.panel.offsetY;
      boolean var7 = var3 >= var5 + var1.x && var4 >= var6 + var1.y && var3 <= var5 + var1.x + 40.0F && (double)var4 <= (double)(var6 + var1.y) + (double)8.5F;
      boolean var8 = (Boolean)var1.setting.getValue();
      TTFFontRenderer var9 = var7 ? Client.tTFFontRenderer_12 : Client.tTFFontRenderer_13;
      var9.drawStringWithShadow((!var7 && !var8 ? "" : "§l") + var1.setting.getText().charAt(0) + var1.setting.getText().toLowerCase().substring(1), (double)(var1.x + 3.0F + var5), (double)(var1.y + 2.0F + var6), var8 && !var7 ? ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
   }

   public void onCategoryButtonMouseReleased(CategoryButton var1, int var2, int var3, int var4) {
      var1.categoryPanel.mouseReleased(var2, var3, var4);
   }

   public void renderPanelItem(PanelItem var1, float var2, float var3, Panel var4) {
      float var5 = var4.offsetX;
      float var6 = var4.offsetY + 75.0F;
      boolean var7 = var2 >= 55.0F + var1.x + var5 && var3 >= var1.y + var6 - 2.0F && var2 <= 55.0F + var1.x + var5 + 40.0F && var3 <= var1.y + 8.0F + var6 + 2.0F;
      RenderUtil.drawBorderedRect((double)(var1.x + var5 + 55.0F) - 0.3, (double)(var1.y + var6) - 0.3 - (double)2.0F, (double)(var1.x + var5 + 40.0F + 55.0F) + 0.3, (double)(var1.y + 8.0F + var6) + 0.3 + (double)2.0F, 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var5 + 55.0F), (double)(var1.y + var6 - 2.0F), (double)(var1.x + var5 + 40.0F + 55.0F), (double)(var1.y + 8.0F + var6 + 2.0F), ColorUtil.grayscale(46, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(27, (int)smoothTransition.getIntValue()));
      if (var7) {
         RenderUtil.drawBorderedRect((double)(var1.x + var5 + 55.0F), (double)(var1.y + var6 - 2.0F), (double)(var1.x + var5 + 40.0F + 55.0F), (double)(var1.y + 8.0F + var6 + 2.0F), 0.6, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

      float var8 = Client.tTFFontRenderer_2.getStringWidth(var1.label) / 2.0F;
      Client.tTFFontRenderer_2.drawStringWithShadow(var1.label, (double)(var5 + 25.0F + 55.0F - var8), (double)(var1.y + var6 + 1.5F), ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
   }

   public void onPanelItemMouseClicked(PanelItem var1, float var2, float var3, int var4, Panel var5) {
   }

   public void initColorPresetButton(ColorPresetButton var1, float var2, float var3) {
      var1.arrayList.add(new PanelEntry(var2 + 10.0F, var3, var1, var1.colorRGBA));
   }

   public void renderColorPresetButton(ColorPresetButton var1, float var2, float var3) {
      float var4 = var1.x + var1.categoryButton.panel.offsetX;
      float var5 = var1.y + var1.categoryButton.panel.offsetY + 75.0F;
      RenderUtil.drawBorderedRect((double)(var4 - 80.0F), (double)(var5 - 6.0F), (double)(var4 + 1.0F), (double)(var5 + 46.0F), 0.3, ColorUtil.grayscale(48, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)(var4 - 79.0F), (double)(var5 - 5.0F), (double)var4, (double)(var5 + 45.0F), ColorUtil.grayscale(17, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)(var4 - 74.0F), (double)(var5 - 6.0F), (double)(var4 - 73.0F + Client.tTFFontRenderer_2.getStringWidth(var1.label) + 1.0F), (double)(var5 - 4.0F), ColorUtil.grayscale(17, (int)smoothTransition.getIntValue()));
      Client.tTFFontRenderer_2.drawStringWithShadow(var1.label, (double)(var4 - 73.0F), (double)(var5 - 8.0F), ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      ((PanelEntry)var1.arrayList.get(0)).render(var2, var3);
   }

   public void initPanelEntry(PanelEntry var1, float var2, float var3) {
      Color var4 = new Color(var1.colorPresetButton.colorRGBA.toArgb());
      var1.alpha = (float)var1.colorPresetButton.colorRGBA.getAlpha() / 255.0F;
      var1.hue = Color.RGBtoHSB(var4.getRed(), var4.getGreen(), var4.getBlue(), (float[])null)[0];
      var1.saturation = Color.RGBtoHSB(var4.getRed(), var4.getGreen(), var4.getBlue(), (float[])null)[1];
      var1.brightness = Color.RGBtoHSB(var4.getRed(), var4.getGreen(), var4.getBlue(), (float[])null)[2];
   }

   public void renderPanelEntry(PanelEntry var1, float var2, float var3) {
      float var5 = var1.x + var1.colorPresetButton.categoryButton.panel.offsetX - 85.5F;
      float var6 = var1.y + var1.colorPresetButton.categoryButton.panel.offsetY + 74.0F;
      RenderUtil.drawRectImmediate((double)var5, (double)var6, (double)(var5 + 43.0F), (double)(var6 + 43.0F), ColorUtil.grayscale(32, (int)smoothTransition.getIntValue()));
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)var5 + (double)0.5F, (double)var6 + (double)0.5F, (double)var5 + (double)42.5F, (double)var6 + (double)42.5F, -1);
      ScissorUtil.applyEqualDepth();
      RenderUtil.drawHorizontalGradient((double)var5 + (double)0.5F, (double)var6 + (double)0.5F, (double)(var5 + 46.5F), (double)var6 + (double)42.5F, ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(var1.hue, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)var5 + (double)0.5F, (double)(var6 - 4.0F), (double)var5 + (double)42.5F, (double)var6 + (double)42.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      RenderUtil.drawBorderedRect((double)var5 + (double)42.5F * (double)var1.saturation - (double)1.0F, (double)var6 + (double)42.5F - (double)42.5F * (double)var1.brightness - (double)1.0F, (double)var5 + (double)42.5F * (double)var1.saturation + (double)1.0F, (double)var6 + (double)42.5F - (double)42.5F * (double)var1.brightness + (double)1.0F, (double)0.5F, ColorUtil.withAlpha(MathHelper.hsvToRGB(var1.hue, var1.saturation, var1.brightness), (int)smoothTransition.getIntValue()), ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      RenderUtil.drawRectImmediate((double)(var5 + 45.0F), (double)var6, (double)(var5 + 48.0F), (double)(var6 + 43.0F), ColorUtil.grayscale(32, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 0.5F), (double)(var5 + 47.5F), (double)(var6 + 8.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.0F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.2F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 8.0F), (double)(var5 + 47.5F), (double)(var6 + 13.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.2F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.3F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 13.0F), (double)(var5 + 47.5F), (double)(var6 + 17.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.3F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.4F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 17.0F), (double)(var5 + 47.5F), (double)(var6 + 22.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.4F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.5F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 22.0F), (double)(var5 + 47.5F), (double)(var6 + 26.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.5F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.6F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 26.0F), (double)(var5 + 47.5F), (double)(var6 + 30.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.6F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.7F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 30.0F), (double)(var5 + 47.5F), (double)(var6 + 34.0F), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.7F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(0.8F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var5 + 45.5F), (double)(var6 + 34.0F), (double)(var5 + 47.5F), (double)var6 + (double)42.5F, ColorUtil.withAlpha(MathHelper.hsvToRGB(0.8F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()), ColorUtil.withAlpha(MathHelper.hsvToRGB(1.0F, 1.0F, 1.0F), (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var5 + 45.0F), (double)var6 + (double)42.5F * (double)var1.hue - (double)1.5F, (double)(var5 + 48.0F), (double)var6 + (double)42.5F * (double)var1.hue + (double)1.5F, (double)0.5F, ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(var1.isDraggingHue ? 255 : 200, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var5 + 50.0F), (double)var6, (double)(var5 + 53.0F), (double)(var6 + 43.0F), (double)0.5F, ColorUtil.toArgb(var1.colorRGBA.getRed(), var1.colorRGBA.getGreen(), var1.colorRGBA.getBlue(), (int)smoothTransition.getIntValue()), ColorUtil.grayscale(32, (int)smoothTransition.getIntValue()));
      RenderUtil.drawBorderedRect((double)(var5 + 50.0F), (double)var6 + (double)42.5F * (double)var1.alpha - (double)1.5F, (double)(var5 + 53.0F), (double)var6 + (double)42.5F * (double)var1.alpha + (double)1.5F, (double)0.5F, ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(var1.isDraggingAlpha ? 255 : 200, (int)smoothTransition.getIntValue()));
      boolean var7 = var1.isDraggingHue || var1.isDraggingSaturation || var1.isDraggingAlpha;
      if (var7) {
         Color var8 = Color.getHSBColor(1.0F - var1.hue, var1.saturation, var1.brightness);
         var1.colorRGBA.set(var8.getRed(), var8.getBlue(), var8.getGreen(), (int)(255.0F * var1.alpha));
      } else {
         float[] var11 = new float[3];
         Color.RGBtoHSB(var1.colorRGBA.getRed(), var1.colorRGBA.getGreen(), var1.colorRGBA.getBlue(), var11);
         var1.alpha = (float)var1.colorRGBA.alpha / 255.0F;
         var1.hue = var11[0];
         var1.saturation = var11[1];
         var1.brightness = var11[2];
      }

      if (var1.isDraggingAlpha) {
         float var12 = var3;
         if (var3 > var6 + 42.0F) {
            var12 = var6 + 42.0F;
         } else if (var3 < var6) {
            var12 = var6;
         }

         var12 -= var6;
         var1.alpha = var12 / 42.0F;
      }

      if (var1.isDraggingHue) {
         float var14 = var3;
         if (var3 > var6 + 42.0F) {
            var14 = var6 + 42.0F;
         } else if (var3 < var6) {
            var14 = var6;
         }

         var14 -= var6;
         var1.hue = var14 / 42.0F;
      }

      if (var1.isDraggingSaturation) {
         float var16 = var3;
         float var9 = var2;
         if (var3 > var6 + 43.0F) {
            var16 = var6 + 43.0F;
         } else if (var3 < var6) {
            var16 = var6;
         }

         var16 -= var6;
         if (var2 > var5 + 43.0F) {
            var9 = var5 + 43.0F;
         } else if (var2 < var5) {
            var9 = var5;
         }

         var9 -= var5;
         var1.brightness = 1.0F - var16 / 43.0F;
         var1.saturation = var9 / 43.0F;
      }

      if (var2 > var5 + 57.0F && var3 > var6 && var2 < var5 + 72.0F && var3 < var6 + 30.0F) {
         String var18 = String.format("#%02X%02X%02X%02X", var1.colorRGBA.getAlpha(), var1.colorRGBA.getRed(), var1.colorRGBA.getGreen(), var1.colorRGBA.getBlue());
         Client.tTFFontRenderer_4.drawStringWithShadow(var18 + String.format(" rgba(%d, %d, %d, %d)", var1.colorRGBA.getRed(), var1.colorRGBA.getGreen(), var1.colorRGBA.getBlue(), var1.colorRGBA.getAlpha()), (double)(var1.colorPresetButton.categoryButton.panel.x + 2.0F + var1.colorPresetButton.categoryButton.panel.offsetX + 55.0F), (double)(var1.colorPresetButton.categoryButton.panel.y + 9.0F + var1.colorPresetButton.categoryButton.panel.offsetY), ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      }

      RenderUtil.drawRectImmediate((double)(var5 + 57.0F), (double)var6, (double)(var5 + 72.0F), (double)(var6 + 30.0F), ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      boolean var19 = false;

      for(int var21 = 0; var21 < 30; ++var21) {
         for(int var10 = var19 ? 0 : 1; var10 < 15; var10 += 2) {
            RenderUtil.drawRectImmediate((double)(var5 + 57.0F + (float)var10), (double)(var6 + (float)var21), (double)(var5 + 57.0F + (float)var10 + 1.0F), (double)(var6 + (float)var21 + 1.0F), ColorUtil.grayscale(190, (int)smoothTransition.getIntValue()));
         }

         var19 = !var19;
      }

      float var22 = smoothTransition.getIntValue() / 255.0F;
      int var23 = ColorUtil.toArgb(var1.colorPresetButton.colorRGBA.getRed(), var1.colorPresetButton.colorRGBA.getGreen(), var1.colorPresetButton.colorRGBA.getBlue(), (int)((float)var1.colorPresetButton.colorRGBA.getAlpha() * var22));
      RenderUtil.drawBorderedRect((double)(var5 + 59.0F), (double)(var6 + 2.0F), (double)(var5 + 70.0F), (double)(var6 + 28.0F), (double)0.5F, var23, ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
      GlStateManager.pushMatrix();
      GlStateManager.translate(var5 + 65.0F, var6 + 33.0F, 0.0F);
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
      GlStateManager.enableBlend();
      this.mc.fontRendererObj.drawStringWithShadow("Copy", (double)(0.0F - (float)this.mc.fontRendererObj.getStringWidthCached("Copy") / 2.0F), (double)0.0F, ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      this.mc.fontRendererObj.drawStringWithShadow("Paste", (double)(0.0F - (float)this.mc.fontRendererObj.getStringWidthCached("Paste") / 2.0F), (double)12.0F, ColorUtil.grayscale(255, (int)smoothTransition.getIntValue()));
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public boolean matches(float var1, float var2, float var3, float var4, float var5, float var6) {
      return var1 >= var3 && var2 >= var4 && var1 <= var3 + var5 && var2 <= var4 + var6;
   }

   public static String getClipboardString() {
      String var0 = "";
      Clipboard var1 = Toolkit.getDefaultToolkit().getSystemClipboard();
      Transferable var2 = var1.getContents((Object)null);
      if (var2 != null && var2.isDataFlavorSupported(DataFlavor.stringFlavor)) {
         try {
            var0 = (String)var2.getTransferData(DataFlavor.stringFlavor);
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }

      return var0;
   }

   public static void setClipboardString(String var0) {
      Clipboard var1 = Toolkit.getDefaultToolkit().getSystemClipboard();
      StringSelection var2 = new StringSelection(var0);
      var1.setContents(var2, (ClipboardOwner)null);
   }

   public void onPanelEntryMouseClicked(PanelEntry var1, float var2, float var3, int var4) {
      if (var1.colorPresetButton.categoryButton.isSelected) {
         float var6 = var1.x + var1.colorPresetButton.categoryButton.panel.offsetX - 85.5F;
         float var7 = var1.y + var1.colorPresetButton.categoryButton.panel.offsetY + 74.0F;
         if (var4 == 0) {
            try {
               if (this.matches(var2, var3, var6 + 59.0F, var7 + 33.0F, 12.0F, 4.0F)) {
                  String var8 = String.format("#%02X%02X%02X%02X", var1.colorRGBA.getAlpha(), var1.colorRGBA.getRed(), var1.colorRGBA.getGreen(), var1.colorRGBA.getBlue());
                  setClipboardString(var8);
                  ChatOutput.getInstance().print("Copied to clipboard hex: " + var8);
               }

               if (this.matches(var2, var3, var6 + 59.0F, var7 + 39.0F, 12.0F, 4.0F)) {
                  String var17 = getClipboardString().trim();
                  if (!Objects.equals(var17, "")) {
                     String var9 = var17.replace("#", "").replace("0x", "").trim();
                     if (var9.length() >= 6) {
                        String var10 = "0123456789ABCDEF";
                        var9 = var9.toUpperCase();
                        int var11 = 0;

                        for(int var12 = 0; var12 < var9.length(); ++var12) {
                           char var13 = var9.charAt(var12);
                           int var14 = var10.indexOf(var13);
                           var11 = 16 * var11 + var14;
                        }

                        int var19 = var11 >> 24 & 255;
                        if (var9.length() < 8) {
                           var19 = 255;
                        }

                        int var20 = var11 >> 16 & 255;
                        int var21 = var11 >> 8 & 255;
                        int var15 = var11 & 255;
                        var1.alpha = (float)var19 / 255.0F;
                        var1.hue = Color.RGBtoHSB(var20, var21, var15, (float[])null)[0];
                        var1.saturation = Color.RGBtoHSB(var20, var21, var15, (float[])null)[1];
                        var1.brightness = Color.RGBtoHSB(var20, var21, var15, (float[])null)[2];
                        var1.colorRGBA.set(var20, var21, var15, var19);
                     }
                  }

                  ChatOutput.getInstance().print("Pasted color to " + var1.colorPresetButton.label);
               }
            } catch (Exception var16) {
               var16.printStackTrace();
               ChatOutput.getInstance().print("§cInvalid color string!");
            }
         }

         if (!var1.isDraggingHue && !var1.isDraggingSaturation && !var1.isDraggingAlpha && var4 == 0) {
            if (this.matches(var2, var3, var6 + 50.0F, var7, 3.0F, 43.0F)) {
               var1.isDraggingAlpha = true;
            }

            if (this.matches(var2, var3, var6 + 45.0F, var7, 3.0F, 43.0F)) {
               var1.isDraggingHue = true;
            }

            if (this.matches(var2, var3, var6, var7, 43.0F, 43.0F)) {
               var1.isDraggingSaturation = true;
            }
         }

      }
   }

   public void onPanelEntryMouseReleased(PanelEntry var1, float var2, float var3, int var4) {
      if (var4 == 0 && (var1.isDraggingHue || var1.isDraggingSaturation || var1.isDraggingAlpha)) {
         ColorPaletteDebug.savePalette();
         var1.isDraggingAlpha = false;
         var1.isDraggingSaturation = false;
         var1.isDraggingHue = false;
      }

   }

   public void onSliderSettingMouseReleased(SliderSetting var1, int var2, int var3, int var4, CategoryPanel var5) {
      if (var4 == 0) {
         if (var1.isDragging) {
            double var7 = MathHelper.clampDouble(var1.sliderOffset / (double)38.0F, (double)0.0F, (double)1.0F);
            double var9;
            if (var7 <= (double)0.0F) {
               var9 = var1.setting.getVal_2();
            } else if (var7 >= (double)1.0F) {
               var9 = var1.setting.getVal_3();
            } else {
               var9 = MathUtil.roundToMultiple(var7 * (var1.setting.getVal_3() - var1.setting.getVal_2()) + var1.setting.getVal_2(), var1.setting.getVal());
            }

            var1.setting.setValue(var9);
         }

         if (((Number)var1.setting.getValue()).doubleValue() <= var1.setting.getVal_2()) {
            var1.setting.setValue(var1.setting.getVal_2());
         } else if (((Number)var1.setting.getValue()).doubleValue() >= var1.setting.getVal_3()) {
            var1.setting.setValue(var1.setting.getVal_3());
         }

         var1.isDragging = false;
      }

   }

   public void initSliderSetting(SliderSetting var1, CategoryPanel var2) {
      double var3 = (((Number)var1.setting.getValue()).doubleValue() - var1.setting.getVal_2()) / (var1.setting.getVal_3() - var1.setting.getVal_2());
      var1.sliderOffset = (double)40.0F * var3;
   }

   public void renderSliderSetting(SliderSetting var1, float var2, float var3, CategoryPanel var4) {
      if (var4.open) {
         GlStateManager.pushMatrix();
         float var6 = var4.categoryButton.panel.offsetX;
         float var7 = var4.categoryButton.panel.offsetY;
         double var8 = MathHelper.clampDouble(var1.sliderOffset / (double)38.0F, (double)0.0F, (double)1.0F);
         double var10;
         if (var8 <= (double)0.0F) {
            var10 = var1.setting.getVal_2();
         } else if (var8 >= (double)1.0F) {
            var10 = var1.setting.getVal_3();
         } else {
            var10 = MathUtil.roundToMultiple(var8 * (var1.setting.getVal_3() - var1.setting.getVal_2()) + var1.setting.getVal_2(), var1.setting.getVal());
         }

         float var12 = (float)((((Number)var1.setting.getValue()).doubleValue() - var1.setting.getVal_2()) / (var1.setting.getVal_3() - var1.setting.getVal_2()) * (double)38.0F);
         RenderUtil.drawRectImmediate((double)(var1.x + var6) - 0.3, (double)(var1.y + var7) - 0.3, (double)(var1.x + var6 + 38.0F) + 0.3, (double)(var1.y + var7) + (double)2.5F + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
         RenderUtil.drawVerticalGradient((double)(var1.x + var6), (double)(var1.y + var7), (double)(var1.x + var6 + 38.0F), (double)(var1.y + var7) + (double)2.5F, ColorUtil.grayscale(46, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(27, (int)smoothTransition.getIntValue()));
         if (var1.setting.getVal_2() < (double)0.0F && var1.setting.getVal_3() > (double)0.0F && var1.setting.getVal_3() == -var1.setting.getVal_2()) {
            if (var12 >= 19.0F) {
               RenderUtil.drawVerticalGradient((double)(var1.x + var6 + 19.0F), (double)(var1.y + var7), (double)(var1.x + var6 + var12), (double)(var1.y + var7) + (double)2.5F, ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)(120.0F * (smoothTransition.getIntValue() / 255.0F))));
            } else {
               RenderUtil.drawVerticalGradient((double)(var1.x + var6 + var12), (double)(var1.y + var7), (double)(var1.x + var6 + 19.0F), (double)(var1.y + var7) + (double)2.5F, ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)(120.0F * (smoothTransition.getIntValue() / 255.0F))));
            }
         } else {
            RenderUtil.drawVerticalGradient((double)(var1.x + var6), (double)(var1.y + var7), (double)(var1.x + var6 + var12), (double)(var1.y + var7) + (double)2.5F, ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)smoothTransition.getIntValue()), ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, (int)(120.0F * (smoothTransition.getIntValue() / 255.0F))));
         }

         boolean var13 = var2 >= var4.x + var6 + var1.x - 3.0F && var3 >= var7 + var4.y + var1.y && (double)var2 <= (double)(var6 + var4.x + var1.x) - (double)0.5F && var3 <= var7 + var4.y + var1.y + 2.0F;
         boolean var14 = (double)var2 >= (double)(var4.x + var6 + var1.x) + (double)38.5F && var3 >= var7 + var4.y + var1.y && var2 <= var6 + var4.x + var1.x + 41.0F && var3 <= var7 + var4.y + var1.y + 2.0F;
         RenderUtil.drawRectImmediate((double)(var1.x + var6) - (double)2.5F, (double)(var1.y + var7 + 1.0F), (double)(var1.x + var6 - 1.0F), (double)(var1.y + var7) + (double)1.5F, ColorUtil.grayscale(var13 ? 220 : 120, (int)smoothTransition.getIntValue()));
         RenderUtil.drawRectImmediate((double)(var1.x + var6 + 39.0F), (double)(var1.y + var7 + 1.0F), (double)(var1.x + var6) + (double)40.5F, (double)(var1.y + var7) + (double)1.5F, ColorUtil.grayscale(var14 ? 220 : 120, (int)smoothTransition.getIntValue()));
         RenderUtil.drawRectImmediate((double)(var1.x + var6) + (double)39.5F, (double)(var1.y + var7) + (double)0.5F, (double)(var1.x + var6 + 40.0F), (double)(var1.y + var7 + 2.0F), ColorUtil.grayscale(var14 ? 220 : 120, (int)smoothTransition.getIntValue()));
         char var10000 = var1.setting.getText().charAt(0);
         String var15 = var10000 + var1.setting.getText().toLowerCase().substring(1);
         double var16 = ((Number)var1.setting.getValue()).doubleValue();
         GlStateManager.pushMatrix();
         String var18 = MathUtil.isWholeNumber(var16) ? ("" + var16).replace(".0", "") : "" + var16;
         String var19 = var1.setting.getText().toLowerCase();
         if (var19.contains("fov")) {
            var18 = var18 + "°";
         } else if ((var19.contains("delay") || var19.contains("switch")) && var1.setting.getVal() != (double)1.0F) {
            var18 = var18 + "ms";
         } else if ((!var19.contains("delay") || var1.setting.getVal() != (double)1.0F) && !var19.equals("existed")) {
            if (var19.equals("range")) {
               var18 = var18 + "m";
            } else if ((var19.equals("horizontal") || var19.equals("vertical") || var19.equals("chance")) && var1.setting.getVal_2() == (double)-100.0F && var1.setting.getVal_3() == (double)100.0F) {
               var18 = var18 + "%";
            } else if (var19.equals("health")) {
               var18 = var18 + (var1.setting.getVal_3() == (double)20.0F ? "hp" : "hp");
            }
         } else {
            var18 = var18 + " tick";
         }

         if (var19.contains("mxax")) {
            var15 = var15.replace("Mxax", "Max");
         }

         float var20 = Client.tTFFontRenderer_2.getStringWidth(var18);
         Client.tTFFontRenderer_9.drawStringWithOutline(var18, (double)(var1.x + var6 + 42.0F - var20), (double)(var1.y - 6.0F + var7), ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(0, (int)smoothTransition.getIntValue()));
         GlStateManager.scale(1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
         Client.tTFFontRenderer_4.drawStringWithShadow(var15, (double)(var1.x + var6), (double)(var1.y - 6.0F + var7), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
         if (var1.isDragging) {
            float var21 = Math.abs(var3 - (var1.y + var7 + 2.0F)) / 4.0F;
            if (var21 < 1.0F) {
               var21 = 1.0F;
            }

            double var22 = (double)var2 - var1.dragMouseX;
            var1.sliderOffset += var22 / (double)var21;
            var1.dragMouseX = (double)var2;
            var1.setting.setValue(var10);
         }

         if (((Number)var1.setting.getValue()).doubleValue() <= var1.setting.getVal_2()) {
            var1.setting.setValue(var1.setting.getVal_2());
         } else if (((Number)var1.setting.getValue()).doubleValue() >= var1.setting.getVal_3()) {
            var1.setting.setValue(var1.setting.getVal_3());
         }

         GlStateManager.popMatrix();
      }

   }

   public void onSliderSettingMouseClicked(SliderSetting var1, int var2, int var3, int var4, CategoryPanel var5) {
      float var7 = var5.categoryButton.panel.offsetX;
      float var8 = var5.categoryButton.panel.offsetY;
      if (var5.open && (float)var2 >= var5.x + var7 + var1.x && (float)var3 >= var8 + var5.y + var1.y - 6.0F && (float)var2 <= var7 + var5.x + var1.x + 38.0F && (float)var3 <= var8 + var5.y + var1.y + 3.5F && var4 == 0) {
         var1.isDragging = true;
         var1.dragMouseX = (double)var2;
         var1.sliderOffset = (double)((float)var2 - (var1.x + var7));
      }

      if (var5.open && (float)var2 >= var5.x + var7 + var1.x - 3.0F && (float)var3 >= var8 + var5.y + var1.y && (double)var2 <= (double)(var7 + var5.x + var1.x) - (double)0.5F && (float)var3 <= var8 + var5.y + var1.y + 2.0F && var4 == 0) {
         Setting var12 = var1.setting;
         double var13 = ((Number)var12.getValue()).doubleValue();
         if (var13 - var12.getVal() >= var12.getVal_2()) {
            var12.setValue(MathUtil.roundToMultiple(var13 - var12.getVal(), var12.getVal()));
         } else {
            var12.setValue(var12.getVal_2());
         }
      } else if (var5.open && (double)var2 >= (double)(var5.x + var7 + var1.x) + (double)38.5F && (float)var3 >= var8 + var5.y + var1.y && (float)var2 <= var7 + var5.x + var1.x + 41.0F && (float)var3 <= var8 + var5.y + var1.y + 2.0F && var4 == 0) {
         Setting var9 = var1.setting;
         double var10 = ((Number)var9.getValue()).doubleValue();
         if (var10 + var9.getVal() <= var9.getVal_3()) {
            var9.setValue(MathUtil.roundToMultiple(var10 + var9.getVal(), var9.getVal()));
         } else {
            var9.setValue(var9.getVal_3());
         }
      }

   }

   public void renderStringSettingField(StringSettingField var1, float var2, float var3) {
      CategoryPanel var5 = var1.categoryPanel;
      float var6 = var5.categoryButton.panel.offsetX;
      float var7 = var5.categoryButton.panel.offsetY;
      if (var1.cursorPosition > var1.inputText.length()) {
         var1.cursorPosition = var1.inputText.length();
      } else if (var1.cursorPosition < 0) {
         var1.cursorPosition = 0;
      }

      if (!var1.isFocused && !var1.isTyping && !var1.inputText.equals((String)var1.setting.getValue())) {
         var1.inputText = (String)var1.setting.getValue();
      }

      int var8 = var1.cursorPosition;
      boolean var9 = var2 >= var6 + var1.x && var3 >= var7 + var1.y && var2 <= var6 + var1.x + 84.0F && var3 <= var7 + var1.y + 9.0F;
      RenderUtil.drawRectImmediate((double)(var1.x + var6) - 0.3, (double)(var1.y + var7) - 0.3, (double)(var1.x + var6 + 84.0F) + 0.3, (double)(var1.y + var7 + 7.5F) + 0.3, ColorUtil.grayscale(10, (int)smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(var1.x + var6), (double)(var1.y + var7), (double)(var1.x + var6 + 84.0F), (double)(var1.y + var7 + 7.5F), ColorUtil.grayscale(31, (int)smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)smoothTransition.getIntValue()));
      if (var9 || var1.isFocused) {
         RenderUtil.drawBorderedRect((double)(var1.x + var6), (double)(var1.y + var7), (double)(var1.x + var6 + 84.0F), (double)(var1.y + var7 + 7.5F), 0.3, ColorUtil.grayscale(0, 0), var1.isFocused ? ColorUtil.grayscale(130, (int)smoothTransition.getIntValue()) : ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      }

      char var10000 = var1.setting.getText().charAt(0);
      String var10 = var10000 + var1.setting.getText().toLowerCase().substring(1);
      Client.tTFFontRenderer_4.drawStringWithShadow(var10, (double)(var1.x + var6 + 1.0F), (double)(var1.y - 6.0F + var7), ColorUtil.grayscale(185, (int)smoothTransition.getIntValue()));
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(var1.x + var6 + 2.0F), (double)(var1.y + var7), (double)(var1.x + var6 + 82.0F), (double)(var1.y + var7 + 7.5F), ColorUtil.grayscale(90, (int)smoothTransition.getIntValue()));
      ScissorUtil.applyEqualDepth();
      Client.tTFFontRenderer_4.drawString(var1.inputText, (double)(var1.x + 1.5F + var6 - var1.scrollOffset), (double)(var1.y + 2.0F + var7), ColorUtil.grayscale(151, (int)smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      if (var1.smoothTransition.getIntValue() >= 270.0F) {
         var1.pulseDecreasing = true;
      } else if (var1.smoothTransition.getIntValue() <= 40.0F) {
         var1.pulseDecreasing = false;
      }

      var1.smoothTransition.update(var1.pulseDecreasing ? 40.0F : 270.0F, 7);
      if (var1.isFocused) {
         float var11 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var8));
         float var12 = var1.x + var6 + var11 - var1.scrollOffset;
         RenderUtil.drawRectImmediate((double)var12 - (double)0.5F, (double)(var1.y + var7) + (double)1.5F, (double)var12, (double)(var1.y + var7 + 6.0F), ColorUtil.grayscale(220, (int)var1.smoothTransition.getIntValue()));
      } else {
         var1.smoothTransition.setAmount(255.0F);
      }

   }

   public void onStringSettingFieldMouseClicked(StringSettingField var1, int var2, int var3, int var4) {
      CategoryPanel var6 = var1.categoryPanel;
      float var7 = var6.categoryButton.panel.offsetX;
      float var8 = var6.categoryButton.panel.offsetY;
      boolean var9 = (float)var2 >= var7 + var1.x && (float)var3 >= var8 + var1.y && (float)var2 <= var7 + var1.x + 84.0F && (float)var3 <= var8 + var1.y + 9.0F;
      if (var9 && var4 == 0 && !var1.isFocused) {
         float var14 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var1.cursorPosition));
         float var15 = var14 - var1.scrollOffset;
         if (var15 < 0.0F) {
            var1.scrollOffset += var15;
         }

         if (var15 > 82.0F) {
            var1.scrollOffset += var15 - 82.0F;
         }

         var1.isFocused = true;
         Keyboard.enableRepeatEvents(true);
         Keyboard.enableRepeatEvents(true);
         String var12 = var1.inputText;
         float var13 = (float)var2 - (var7 + var1.x) - 2.0F;
         var1.cursorPosition = Client.tTFFontRenderer_4.trimStringToWidth(var12, var1.scrollOffset + var13, false).length();
      } else if (!var9) {
         var1.isFocused = false;
         var1.isTyping = false;
         ModuleManager.saveSettings();
      } else if (var4 == 0) {
         String var10 = var1.inputText;
         float var11 = (float)var2 - (var7 + var1.x) - 2.5F;
         var1.cursorPosition = Client.tTFFontRenderer_4.trimStringToWidth(var10, var1.scrollOffset + var11, false).length();
      }

   }

   public void onStringSettingFieldKeyPressed(StringSettingField var1, int var2) {
      char var4 = Keyboard.getEventCharacter();
      if (var4 == '\r') {
         var1.isFocused = false;
         var1.isTyping = false;
         var1.setting.setValue(var1.inputText);
         ModuleManager.saveSettings();
      } else {
         if (var1.isFocused) {
            if (GuiScreen.isKeyComboCtrlC(var2)) {
               GuiScreen.setClipboardString(var1.inputText);
               return;
            }

            if (GuiScreen.isKeyComboCtrlV(var2)) {
               String var16 = var1.inputText;
               StringBuilder var22 = new StringBuilder(var16);
               String var24 = ChatAllowedCharacters.filterAllowedCharacters(GuiScreen.getClipboardString());
               var22.insert(var1.cursorPosition, var24);
               var1.inputText = ChatAllowedCharacters.filterAllowedCharacters(var22.toString());
               var1.cursorPosition += var24.length();
               var1.setting.setValue(var1.inputText);
               return;
            }

            switch (var2) {
               case 14:
                  try {
                     if (var1.inputText.length() != 0) {
                        String var14 = var1.inputText;
                        StringBuilder var20 = new StringBuilder(var14);
                        var20.charAt(var1.cursorPosition - 1);
                        var20.deleteCharAt(var1.cursorPosition - 1);
                        var1.inputText = ChatAllowedCharacters.filterAllowedCharacters(var20.toString());
                        --var1.cursorPosition;
                        if (Client.tTFFontRenderer_4.getStringWidth(var14) > 82.0F && var1.scrollOffset > 0.0F) {
                           float var8 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText);
                           float var9 = Client.tTFFontRenderer_4.getStringWidth(var14);
                           float var10 = var8 - var9;
                           if (var8 <= 82.0F && var9 - 82.0F > var10) {
                              var10 = 82.0F - var9;
                           }

                           var1.scrollOffset += var10;
                        }

                        if (var1.cursorPosition > var1.inputText.length()) {
                           var1.cursorPosition = var1.inputText.length();
                        }

                        var1.setting.setValue(var1.inputText);
                     }
                  } catch (Exception var11) {
                     var11.printStackTrace();
                  }
                  break;
               case 200:
                  var1.cursorPosition = 0;
                  var1.scrollOffset = 0.0F;
                  break;
               case 203:
                  if (var1.cursorPosition > 0) {
                     if (GuiScreen.isShiftKeyDown()) {
                        var1.cursorPosition = 0;
                     } else {
                        --var1.cursorPosition;
                     }
                  }

                  float var13 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var1.cursorPosition));
                  float var18 = var13 - var1.scrollOffset;
                  var18 -= 2.0F;
                  if (var18 < 0.0F) {
                     var1.scrollOffset += var18;
                  }
                  break;
               case 205:
                  if (var1.cursorPosition < var1.inputText.length()) {
                     if (GuiScreen.isShiftKeyDown()) {
                        var1.cursorPosition = var1.inputText.length();
                     } else {
                        ++var1.cursorPosition;
                     }
                  }

                  float var12 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var1.cursorPosition));
                  float var17 = var12 - var1.scrollOffset;
                  if (var17 > 82.0F) {
                     var1.scrollOffset += var17 - 82.0F;
                  }
                  break;
               case 208:
                  var1.cursorPosition = var1.inputText.length();
                  float var5 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var1.cursorPosition));
                  float var6 = var5 - var1.scrollOffset;
                  if (var6 > 82.0F) {
                     var1.scrollOffset += var6 - 82.0F;
                  }
            }
         }

         if (var1.isFocused && ChatAllowedCharacters.isAllowedCharacter(var4)) {
            if (!Keyboard.areRepeatEventsEnabled()) {
               Keyboard.enableRepeatEvents(true);
            }

            if (!var1.isTyping) {
               var1.isTyping = true;
            }

            String var15 = var1.inputText;
            StringBuilder var21 = new StringBuilder(var15);
            var21.insert(var1.cursorPosition, var4);
            var1.inputText = ChatAllowedCharacters.filterAllowedCharacters(var21.toString());
            if (var1.cursorPosition > var1.inputText.length()) {
               var1.cursorPosition = var1.inputText.length();
            } else if (var1.cursorPosition == var15.length() && var1.inputText.startsWith(var15)) {
               var1.cursorPosition += var1.inputText.length() - var15.length();
            } else {
               ++var1.cursorPosition;
               float var7 = Client.tTFFontRenderer_4.getStringWidth(var1.inputText.substring(0, var1.cursorPosition));
               float var25 = var7 - var1.scrollOffset;
               if (var25 > 82.0F) {
                  var1.scrollOffset += var25 - 82.0F;
               }
            }

            TTFFontRenderer var23 = Client.tTFFontRenderer_4;
            float var26 = var23.getStringWidth(var1.inputText);
            float var27 = var23.getStringWidth(var15);
            if (var26 > 82.0F) {
               if (var27 < 82.0F) {
                  var27 = 82.0F;
               }

               float var28 = var26 - var27;
               if (var1.cursorPosition == var1.inputText.length()) {
                  var1.scrollOffset += var28;
               }
            }

            var1.setting.setValue(var1.inputText);
         }

      }
   }

   public String getStringForSetting(Setting var1) {
      return var1.getText_2() != null && !var1.getText_2().equalsIgnoreCase("") ? var1.getText_2() : "ERROR: No Description Found.";
   }

   public void updateScrollbar(CategoryPanel var1, float var2, float var3, float var4) {
      if (var1.categoryButton.isSelected) {
         float var6 = var1.categoryButton.panel.offsetX;
         float var7 = var1.categoryButton.panel.offsetY;
         float var8 = var1.categoryButton.panel.x + 2.0F + var1.categoryButton.panel.offsetX + 55.0F;
         float var9 = var1.categoryButton.panel.y + 9.0F + var1.categoryButton.panel.offsetY;
         String var10 = null;
         float var11 = var7 - var4;
         boolean var12 = this.isCategoryPanel(var1, var2, var3) || this.isCategoryPanel(var1);
         if (var12) {
            for(ClickGuiModuleButton var14 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList)) {
               if (var2 >= var14.x + var6 && var2 <= var14.x + 35.0F + var6 && var3 >= var14.y + var11 && var3 <= var14.y + 6.0F + var11) {
                  var10 = var14.module.getDescription() != null && !var14.module.getDescription().equalsIgnoreCase("") ? var14.module.getDescription() : "ERROR: No Description Found.";
                  break;
               }
            }

            if (var10 == null) {
               for(SettingItem var25 : client.util.DecompilerRuntime.<SettingItem>asIterable(var1.arrayList_5)) {
                  if (var2 >= var25.x + var6 && var2 <= var25.x + 35.0F + var6 && var3 >= var25.y + var11 && var3 <= var25.y + 6.0F + var11) {
                     var10 = this.getStringForSetting(var25.setting);
                     break;
                  }
               }
            }

            if (var10 == null) {
               for(SliderSetting var26 : client.util.DecompilerRuntime.<SliderSetting>asIterable(var1.arrayList_2)) {
                  if (var2 >= var6 + var26.x && var3 >= var11 + var26.y - 6.0F && var2 <= var6 + var26.x + 38.0F && var3 <= var11 + var26.y + 3.0F) {
                     String var10000 = this.getStringForSetting(var26.setting);
                     double var10001 = var26.setting.getVal_2();
                     double var15 = var26.setting.getVal_3();
                     double var17 = var10001;
                     var10 = var10000 + " Min: " + var17 + " Max: " + var15;
                     break;
                  }
               }
            }

            if (var10 == null) {
               for(StringSettingField var27 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var1.arrayList_8)) {
                  if (var2 >= var6 + var27.x && var3 >= var11 + var27.y && var2 <= var6 + var27.x + 84.0F && var3 <= var11 + var27.y + 9.0F) {
                     var10 = this.getStringForSetting(var27.setting);
                     var9 = var1.categoryButton.panel.y + 7.5F + var1.categoryButton.panel.offsetY;
                     break;
                  }
               }
            }

            if (var10 == null) {
               for(DropdownBox var28 : client.util.DecompilerRuntime.<DropdownBox>asIterable(var1.arrayList_3)) {
                  if (var2 >= var6 + var28.x && var3 >= var11 + var28.y && var2 <= var6 + var28.x + 40.0F && var3 <= var11 + var28.y + 8.0F) {
                     var10 = this.getStringForSetting(var28.setting);
                     break;
                  }
               }
            }

            if (var10 == null) {
               for(OptionPanel var29 : client.util.DecompilerRuntime.<OptionPanel>asIterable(var1.arrayList_4)) {
                  if (var2 >= var6 + var29.x && var3 >= var11 + var29.y && var2 <= var6 + var29.x + 40.0F && var3 <= var11 + var29.y + 9.0F) {
                     var10 = this.getStringForSetting(var29.setting);
                     break;
                  }
               }
            }
         }

         if (var10 == null) {
            for(ClickGuiModuleButton var30 : client.util.DecompilerRuntime.<ClickGuiModuleButton>asIterable(var1.arrayList_9)) {
               if (var2 >= var30.x + var6 && var2 <= var30.x + 35.0F + var6 && var3 >= var30.y + var7 && var3 <= var30.y + 6.0F + var7) {
                  var10 = var30.module.getDescription() != null && !var30.module.getDescription().equalsIgnoreCase("") ? var30.module.getDescription() : "ERROR: No Description Found.";
                  break;
               }
            }
         }

         if (var10 != null) {
            Client.tTFFontRenderer_4.drawStringWithShadow(var10, (double)var8, (double)var9, ColorUtil.grayscale(220, (int)smoothTransition.getIntValue()));
         }

      }
   }

   public static void lambda$multiDropDownDraw$23(List var0, Setting var1) {
      if ((Boolean)var1.getValue()) {
         char var10001 = var1.getText().charAt(0);
         var0.add(var10001 + var1.getText().toLowerCase().substring(1));
      }

   }

   public static void lambda$categoryPanelMouseClicked$22(int var0, int var1, int var2, DropdownBox var3) {
      var3.mouseClicked(var0, var1, var2);
   }

   public static void lambda$categoryPanelMouseClicked$21(int var0, int var1, int var2, StringSettingField var3) {
      var3.mouseClicked(var0, var1, var2);
   }

   public static void lambda$addModuleWithSettings$20(List var0, Setting var1) {
      if (var1.getValue() instanceof Number) {
         var0.add(var1);
      }

   }

   public static void lambda$panelMouseClicked$19(int var0, int var1, int var2, PanelItem var3) {
      var3.mouseClicked(var0, var1, var2);
   }

   public static void lambda$panelMouseClicked$18(int var0, int var1, int var2, CategoryButton var3) {
      var3.selectCategory(var0, var1, var2);
      var3.categoryPanel.mouseClicked(var0, var1, var2);
   }

   public static void lambda$mainPanelKeyPress$17(int var0, CategoryButton var1) {
      var1.categoryPanel.arrayList_8.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$16(0, ((client.gui.click.component.StringSettingField) p0)));
   }

   public static void lambda$mainPanelKeyPress$16(int var0, StringSettingField var1) {
      var1.keyTyped(var0);
   }

   public static void lambda$mainPanelKeyPress$15(int var0, CategoryButton var1) {
      var1.categoryPanel.arrayList_9.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$14(0, ((client.gui.component.ClickGuiModuleButton) p0)));
   }

   public static void lambda$mainPanelKeyPress$14(int var0, ClickGuiModuleButton var1) {
      var1.keyTyped(var0);
   }

   public static void lambda$mainPanelKeyPress$13(int var0, CategoryButton var1) {
      var1.categoryPanel.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$12(0, ((client.gui.component.ClickGuiModuleButton) p0)));
   }

   public static void lambda$mainPanelKeyPress$12(int var0, ClickGuiModuleButton var1) {
      var1.keyTyped(var0);
   }

   public static void lambda$mainPanelKeyPress$11(CategoryButton var0) {
      var0.categoryPanel.arrayList_8.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$10(((client.gui.click.component.StringSettingField) p0)));
   }

   public static void lambda$mainPanelKeyPress$10(StringSettingField var0) {
      var0.isFocused = false;
   }

   public static void lambda$mainPanelKeyPress$9(CategoryButton var0) {
      var0.categoryPanel.arrayList_8.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$8(((client.gui.click.component.StringSettingField) p0)));
   }

   public static void lambda$mainPanelKeyPress$8(StringSettingField var0) {
      var0.isTyping = false;
   }

   public static void lambda$mainPanelKeyPress$7(CategoryButton var0) {
      var0.categoryPanel.arrayList_9.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$6(((client.gui.component.ClickGuiModuleButton) p0)));
   }

   public static void lambda$mainPanelKeyPress$6(ClickGuiModuleButton var0) {
      var0.isBinding = false;
   }

   public static void lambda$mainPanelKeyPress$5(CategoryButton var0) {
      var0.categoryPanel.arrayList.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$4(((client.gui.component.ClickGuiModuleButton) p0)));
   }

   public static void lambda$mainPanelKeyPress$4(ClickGuiModuleButton var0) {
      var0.isBinding = false;
   }

   public static void lambda$mainPanelKeyPress$3(CategoryButton var0) {
      var0.categoryPanel.arrayList_3.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$2(((client.gui.component.DropdownBox) p0)));
   }

   public static void lambda$mainPanelKeyPress$2(DropdownBox var0) {
      var0.isExpanded = false;
   }

   public static void lambda$mainPanelKeyPress$1(CategoryButton var0) {
      var0.categoryPanel.arrayList_4.forEach((java.lang.Object p0) -> SkeetMenu.lambda$mainPanelKeyPress$0(((client.gui.component.OptionPanel) p0)));
   }

   public static void lambda$mainPanelKeyPress$0(OptionPanel var0) {
      var0.isExpanded = false;
   }

   static {
      long var8 = 4841834293409873923L;
      MAGIC_VALUE = (int)var8;
      smoothTransition = new SmoothTransition(0.0F);
   }
}
