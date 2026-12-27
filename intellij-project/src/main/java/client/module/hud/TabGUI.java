package client.module.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.KeyPressEvent;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.management.SettingGroup;
import client.module.Category;
import client.module.LegacyCategory;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import client.util.SmoothValue;
import client.util.SmoothVec2;
import client.util.ValueParser;
import exhibition.Client;
import exhibition.management.ModuleManager;
import exhibition.management.font.TTFFontRenderer;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public class TabGUI extends Module {
   public int baseX;
   public int unusedIntA;
   public int unusedIntB;
   public int selectedModuleIndex;
   public int selectedSettingIndex;
   public int settingsPanelX;
   public int categoryPanelHeight;
   public int maxCategoryWidth;
   public int selectedCategoryIndex;
   public int categoryIndicatorY;
   public int moduleIndicatorY;
   public int settingIndicatorY;
   public int modulePanelX;
   public int modulePanelTargetX;
   public int settingsPanelTargetX;
   public boolean modulesOpen;
   public boolean settingsOpen;
   public boolean editingSetting;
   public Module module;
   public Timer timer = new Timer();
   public int currentBackgroundAlpha = 45;
   public int targetBackgroundAlpha = 45;
   public boolean isActive;
   public SmoothValue smoothValue = new SmoothValue(0.0, 14.0);
   public SmoothValue smoothValue_2 = new SmoothValue(0.0, 14.0);
   public SmoothValue smoothValue_3 = new SmoothValue(0.0, 14.0);
   public SmoothVec2 smoothVec2;

   public TabGUI(ModuleInfo var1) {
      super(var1);
   }

   @Override
   public void onEnable() {
      this.categoryIndicatorY = 12;
      this.categoryPanelHeight = 0;
      this.selectedCategoryIndex = 0;
      this.modulesOpen = false;
      this.settingsOpen = false;
      this.editingSetting = false;
   }

   @Override
   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(x = {RenderGuiEvent.class, PlayerTickEvent.class, KeyPressEvent.class})
   @Override
   public void onEvent(Event var1) {
      if (!mc.gameSettings.showDebugInfo) {
         TTFFontRenderer var3 = Client.tTFFontRenderer_10;
         if (var1 instanceof KeyPressEvent var4) {
            if (!this.isActive && this.matches(var4.getKeyCode())) {
               this.isActive = true;
               this.targetBackgroundAlpha = 200;
               this.timer.reset();
            }

            if (this.isActive && this.matches(var4.getKeyCode())) {
               this.timer.reset();
            }

            if (!this.modulesOpen) {
               if (var4.getKeyCode() == 208) {
                  this.categoryIndicatorY += 12;
                  this.selectedCategoryIndex++;
                  if (this.selectedCategoryIndex > LegacyCategory.getLegacyCategoryArray().length - 1) {
                     this.categoryIndicatorY = 14;
                     this.selectedCategoryIndex = 0;
                  }
               } else if (var4.getKeyCode() == 200) {
                  this.categoryIndicatorY -= 12;
                  this.selectedCategoryIndex--;
                  if (this.selectedCategoryIndex < 0) {
                     this.categoryIndicatorY = this.categoryPanelHeight - 11;
                     this.selectedCategoryIndex = LegacyCategory.getLegacyCategoryArray().length - 1;
                  }
               } else if (var4.getKeyCode() == 205) {
                  this.modulesOpen = true;
                  this.selectedModuleIndex = 0;
                  this.smoothValue_2.setVal_2(14.0);
                  this.moduleIndicatorY = 14;
                  int var5 = 0;

                  for (Module var9 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var9.getLegacyCategory() == LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]
                        && var5 < var3.getStringWidth(var9.getMain())) {
                        var5 = (int)var3.getStringWidth(var9.getMain());
                     }
                  }

                  this.modulePanelTargetX = this.maxCategoryWidth + 3 + var5 + 7;
                  this.modulePanelX = this.maxCategoryWidth + 3;
               }
            } else if (!this.settingsOpen) {
               if (var4.getKeyCode() == 203) {
                  this.modulePanelTargetX = this.maxCategoryWidth + 3;
                  Thread var19 = new Thread(this::lambda$onEvent$0);
                  var19.start();
               }

               if (var4.getKeyCode() == 208) {
                  this.moduleIndicatorY += 12;
                  this.selectedModuleIndex++;
                  if (this.selectedModuleIndex > this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1) {
                     this.moduleIndicatorY = 14;
                     this.selectedModuleIndex = 0;
                  }
               } else if (var4.getKeyCode() == 200) {
                  this.moduleIndicatorY -= 12;
                  this.selectedModuleIndex--;
                  if (this.selectedModuleIndex < 0) {
                     this.moduleIndicatorY = (this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1)
                           * 12
                        + 14;
                     this.selectedModuleIndex = this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1;
                  }
               } else if (var4.getKeyCode() == 28) {
                  try {
                     Module var20 = (Module)this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex])
                        .get(this.selectedModuleIndex);
                     var20.toggle();
                  } catch (Exception var15) {
                     ChatUtil.sendClientMessage(
                        this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size()
                           + ", "
                           + this.selectedModuleIndex
                           + ", "
                     );
                  }
               } else if (var4.getKeyCode() == 205) {
                  this.module = (Module)this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex])
                     .get(this.selectedModuleIndex);
                  if (this.getListForModule(this.module) != null) {
                     this.settingsOpen = true;
                     this.smoothValue_3.setVal_2(14.0);
                     this.settingIndicatorY = 14;
                     this.selectedSettingIndex = 0;
                     int var21 = 0;

                     for (Setting var36 : client.util.DecompilerRuntime.<Setting>asIterable(this.getListForModule(this.module))) {
                        String var41 = var36.getValue() instanceof ModeSetting
                           ? ((ModeSetting)var36.getValue()).getText_2()
                           : (var36.getValue() instanceof SettingGroup ? "N/A" : var36.getValue().toString());
                        if (var21 < var3.getStringWidth(var36.getText() + ": §l" + var41)) {
                           var21 = (int)var3.getStringWidth(var36.getText() + ": §l" + var41);
                        }
                     }

                     this.settingsPanelTargetX = this.modulePanelX + var21 + 5;
                     this.settingsPanelX = this.modulePanelX + 1;
                  }
               }
            } else if (!this.editingSetting) {
               if (var4.getKeyCode() == 203) {
                  this.settingsPanelTargetX = this.modulePanelX + 1;
                  Thread var22 = new Thread(this::lambda$onEvent$1);
                  var22.start();
               } else if (var4.getKeyCode() == 208) {
                  this.settingIndicatorY += 12;
                  this.selectedSettingIndex++;
                  if (this.selectedSettingIndex > this.getListForModule(this.module).size() - 1) {
                     this.selectedSettingIndex = 0;
                     this.settingIndicatorY = 14;
                  }
               } else if (var4.getKeyCode() == 200) {
                  this.settingIndicatorY -= 12;
                  this.selectedSettingIndex--;
                  if (this.selectedSettingIndex < 0) {
                     this.settingIndicatorY = (this.getListForModule(this.module).size() - 1) * 12 + 14;
                     this.selectedSettingIndex = this.getListForModule(this.module).size() - 1;
                  }
               } else if (var4.getKeyCode() == 205) {
                  this.editingSetting = true;
               }
            } else if (this.editingSetting) {
               if (var4.getKeyCode() == 203) {
                  this.editingSetting = !this.editingSetting;
               } else if (var4.getKeyCode() == 200) {
                  Setting var23 = (Setting)this.getListForModule(this.module).get(this.selectedSettingIndex);
                  if (var23.getValue() instanceof Number) {
                     double var28 = var23.getVal();
                     String var42 = MathUtil.isWholeNumber(MathUtil.roundToMultiple(((Number)var23.getValue()).doubleValue() + var28, var28))
                        ? (MathUtil.roundToMultiple(((Number)var23.getValue()).doubleValue() + var28, var28) + "").replace(".0", "")
                        : MathUtil.roundToMultiple(((Number)var23.getValue()).doubleValue() + var28, var28) + "";
                     if (Double.parseDouble(var42) > var23.getVal_3() && var23.getVal() != 0.0) {
                        return;
                     }

                     Object var48 = ValueParser.parseValue(var42, var28);
                     if (var48 != null) {
                        var23.setValue(var48);
                        ModuleManager.saveSettings();
                        return;
                     }
                  } else if (var23.getValue().getClass().equals(Boolean.class)) {
                     boolean var29 = (Boolean)var23.getValue();
                     var23.setValue(!var29);
                     ModuleManager.saveSettings();
                  } else if (var23.getValue() instanceof ModeSetting) {
                     ArrayList var30 = new ArrayList();
                     Collections.addAll(var30, ((ModeSetting)var23.getValue()).getTextArray());

                     for (int var37 = 0; var37 <= var30.size() - 1; var37++) {
                        if (((String)var30.get(var37)).equalsIgnoreCase(((ModeSetting)var23.getValue()).getText_2())) {
                           if (var37 + 1 > var30.size() - 1) {
                              ((ModeSetting)var23.getValue()).setValue((String)var30.get(0));
                           } else {
                              ((ModeSetting)var23.getValue()).setValue((String)var30.get(var37 + 1));
                           }
                           break;
                        }
                     }
                  }
               } else if (var4.getKeyCode() == 208) {
                  Setting var24 = (Setting)this.getListForModule(this.module).get(this.selectedSettingIndex);
                  if (var24.getValue() instanceof Number) {
                     double var31 = var24.getVal();
                     String var43 = MathUtil.isWholeNumber(MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() - var31, var31))
                        ? (MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() - var31, var31) + "").replace(".0", "")
                        : MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() - var31, var31) + "";
                     if (Double.parseDouble(var43) < var24.getVal_2() && var31 != 0.0) {
                        return;
                     }

                     Object var49 = ValueParser.parseValue(var43, var31);
                     if (var49 != null) {
                        var24.setValue(var49);
                        ModuleManager.saveSettings();
                        return;
                     }
                  } else if (var24.getValue().getClass().equals(Boolean.class)) {
                     boolean var32 = (Boolean)var24.getValue();
                     var24.setValue(!var32);
                     ModuleManager.saveSettings();
                  } else if (var24.getValue() instanceof ModeSetting) {
                     ArrayList var33 = new ArrayList();
                     Collections.addAll(var33, ((ModeSetting)var24.getValue()).getTextArray());

                     for (int var38 = var33.size() - 1; var38 >= 0; var38--) {
                        if (((String)var33.get(var38)).equalsIgnoreCase(((ModeSetting)var24.getValue()).getText_2())) {
                           if (var38 - 1 < 0) {
                              ((ModeSetting)var24.getValue()).setValue((String)var33.get(var33.size() - 1));
                           } else {
                              ((ModeSetting)var24.getValue()).setValue((String)var33.get(var38 - 1));
                           }
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (var1 instanceof PlayerTickEvent && this.categoryPanelHeight == 0) {
            byte var17 = 13;
            int var25 = -1;

            for (LegacyCategory var50 : LegacyCategory.getLegacyCategoryArray()) {
               var17 += 12;
               if (Minecraft.getMinecraft().fontRendererObj.getStringWidthCached(var50.getText()) > var25) {
                  var25 = Minecraft.getMinecraft().fontRendererObj.getStringWidthCached(var50.getText());
               }
            }

            this.categoryPanelHeight = var17;
            this.maxCategoryWidth = var25 + 7;
            this.baseX = 2;
            this.categoryIndicatorY = 14;
         }

         if (var1 instanceof RenderGuiEvent var18) {
            if (this.timer.matches(4500L)) {
               this.targetBackgroundAlpha = 30;
               this.isActive = false;
            }

            int var26 = this.modulePanelTargetX - this.modulePanelX;
            int var35 = this.settingsPanelTargetX - this.settingsPanelX;
            int var40 = this.targetBackgroundAlpha - this.currentBackgroundAlpha;
            this.currentBackgroundAlpha = (int)(this.currentBackgroundAlpha + var40 * 0.1);
            this.smoothValue.transitionTo(this.baseX, this.categoryIndicatorY, 0.35F);
            this.smoothValue_2.transitionTo(this.maxCategoryWidth + 3, this.moduleIndicatorY, 0.35F);
            this.smoothValue_3.transitionTo(0.0, this.settingIndicatorY, 0.35F);
            this.modulePanelX = (int)(this.modulePanelX + MathUtil.round(var26 * 0.25, 0));
            if (var26 == 1) {
               this.modulePanelX++;
            } else if (var26 == -1) {
               this.modulePanelX--;
            }

            this.settingsPanelX = (int)(this.settingsPanelX + MathUtil.round(var35 * 0.25, 0));
            if (var35 == 1) {
               this.settingsPanelX++;
            } else if (var35 == -1) {
               this.settingsPanelX--;
            }

            RenderUtil.drawRectImmediate(
               2.0, 14.0, this.maxCategoryWidth + 2, this.categoryPanelHeight + 1, ColorUtil.toArgb(0, 0, 0, this.currentBackgroundAlpha)
            );
            RenderUtil.drawRectImmediate(
               this.baseX + 0.3,
               this.smoothValue.getSecondaryValue() + 0.3,
               this.maxCategoryWidth + 2 - 0.3,
               this.smoothValue.getSecondaryValue() + 12.0F - 0.3,
               ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, this.currentBackgroundAlpha + 64)
            );
            byte var45 = 15;

            for (LegacyCategory var12 : LegacyCategory.getLegacyCategoryArray()) {
               boolean var13 = Math.abs(var45 - this.smoothValue.getSecondaryValue()) < 6.0F || var45 - this.smoothValue.getSecondaryValue() == 6.0F;
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               var3.drawStringWithShadow(var12.getText(), var13 ? 6.0 : 4.0, var45 + 0.5F, ColorUtil.grayscale(175, this.currentBackgroundAlpha + 64));
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               var45 += 12;
            }

            var45 = 15;
            ScissorUtil.clearDepthIfEmpty();
            ScissorUtil.beginScissor();
            RenderUtil.drawRectImmediate(
               this.baseX + 0.3,
               this.smoothValue.getSecondaryValue() - 1.0F,
               this.maxCategoryWidth + 2 - 0.3,
               this.smoothValue.getSecondaryValue() + 13.0F,
               ColorUtil.grayscale(255, 255)
            );
            ScissorUtil.applyDepthFunc(514);

            for (LegacyCategory var64 : LegacyCategory.getLegacyCategoryArray()) {
               boolean var68 = Math.abs(var45 - this.smoothValue.getSecondaryValue()) < 6.0F || var45 - this.smoothValue.getSecondaryValue() == 6.0F;
               var3.drawString(var64.getText(), var68 ? 6.0 : 4.0, var45, ColorUtil.grayscale(255, this.currentBackgroundAlpha + 64));
               var45 += 12;
            }

            ScissorUtil.endScissor();
            if (this.modulesOpen) {
               List var53 = this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]);
               var45 = 15;
               RenderUtil.drawRectImmediate(
                  this.maxCategoryWidth + 3, 14.0, this.modulePanelX, var53.size() * 12 + 14, ColorUtil.toArgb(0, 0, 0, this.currentBackgroundAlpha)
               );
               RenderUtil.drawRectImmediate(
                  this.maxCategoryWidth + 3 + 0.3,
                  this.smoothValue_2.getSecondaryValue() + 0.3,
                  this.modulePanelX - 0.3,
                  this.smoothValue_2.getSecondaryValue() + 12.0F - 0.3,
                  ColorUtil.toArgb(
                     ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, this.currentBackgroundAlpha + 64
                  )
               );
               if (var26 == 0 && this.modulePanelX > this.maxCategoryWidth + 3) {
                  for (Module var61 : client.util.DecompilerRuntime.<Module>asIterable(this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]))) {
                     if (this.getListForModule(var61) != null && !this.settingsOpen) {
                        RenderUtil.drawRectImmediate(
                           this.modulePanelX + 1, var45, this.modulePanelX + 11, var45 + 10, ColorUtil.toArgb(0, 0, 0, this.currentBackgroundAlpha)
                        );
                        GlStateManager.pushMatrix();
                        GlStateManager.enableBlend();
                        var3.drawStringWithShadow("+", this.modulePanelX + 2.0F, var45 + 0.5F, ColorUtil.grayscale(255, this.currentBackgroundAlpha + 64));
                        GlStateManager.disableBlend();
                        GlStateManager.popMatrix();
                     }

                     boolean var65 = Math.abs(var45 - this.smoothValue_2.getSecondaryValue()) < 6.0F || var45 - this.smoothValue_2.getSecondaryValue() == 6.0F;
                     GlStateManager.pushMatrix();
                     GlStateManager.enableBlend();
                     var3.drawStringWithShadow(
                        var61.getMain(),
                        this.maxCategoryWidth + (var65 ? 8 : 6),
                        var45,
                        var61.isEnabled()
                           ? ColorUtil.grayscale(255, this.currentBackgroundAlpha + 64)
                           : ColorUtil.grayscale(175, this.currentBackgroundAlpha + 64)
                     );
                     GlStateManager.disableBlend();
                     GlStateManager.popMatrix();
                     var45 += 12;
                  }
               }
            }

            if (this.settingsOpen) {
               RenderUtil.drawRectImmediate(
                  this.modulePanelX + 1,
                  14.0,
                  this.settingsPanelX,
                  14 + this.module.getSettingMap().size() * 12,
                  ColorUtil.toArgb(0, 0, 0, this.currentBackgroundAlpha)
               );
               RenderUtil.drawRectImmediate(
                  this.modulePanelX + 1 + 0.3,
                  this.smoothValue_3.getSecondaryValue() + 0.3,
                  this.settingsPanelX - 0.3,
                  this.smoothValue_3.getSecondaryValue() + 12.0F - 0.3,
                  ColorUtil.toArgb(
                     ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, this.currentBackgroundAlpha + 64
                  )
               );
               byte var54 = 15;

               try {
                  for (Setting var62 : client.util.DecompilerRuntime.<Setting>asIterable(this.module.getSettingMap().values())) {
                     if (var62 != null && var35 == 0 && this.settingsPanelX > this.modulePanelX + 3) {
                        boolean var66 = Math.abs(var54 - this.smoothValue_3.getSecondaryValue()) < 6.0F
                           || var54 - this.smoothValue_3.getSecondaryValue() == 6.0F;
                        String var69 = var62.getText().charAt(0) + var62.getText().toLowerCase().substring(1);
                        String var14 = var62.getValue() instanceof ModeSetting
                           ? ((ModeSetting)var62.getValue()).getText_2()
                           : (var62.getValue() instanceof SettingGroup ? "N/A" : var62.getValue().toString());
                        var3.drawStringWithShadow(
                           var69 + ": §l" + var14, this.modulePanelX + (var66 ? 6 : 4), var54, ColorUtil.grayscale(175, this.currentBackgroundAlpha + 64)
                        );
                        var54 += 12;
                     }
                  }

                  ScissorUtil.clearDepthIfEmpty();
                  ScissorUtil.beginScissor();
                  RenderUtil.drawRectImmediate(
                     this.modulePanelX + 1 + 0.3,
                     this.smoothValue_3.getSecondaryValue() + 0.3,
                     this.settingsPanelX - 0.3,
                     this.smoothValue_3.getSecondaryValue() + 12.0F - 0.3,
                     ColorUtil.grayscale(255, 255)
                  );
                  ScissorUtil.applyDepthFunc(514);
                  var54 = 15;

                  for (Setting var63 : client.util.DecompilerRuntime.<Setting>asIterable(this.module.getSettingMap().values())) {
                     if (var63 != null && var35 == 0 && this.settingsPanelX > this.modulePanelX + 3) {
                        boolean var67 = Math.abs(var54 - this.smoothValue_3.getSecondaryValue()) < 6.0F
                           || var54 - this.smoothValue_3.getSecondaryValue() == 6.0F;
                        String var70 = var63.getValue() instanceof ModeSetting
                           ? ((ModeSetting)var63.getValue()).getText_2()
                           : (var63.getValue() instanceof SettingGroup ? "N/A" : var63.getValue().toString());
                        var3.drawStringWithShadow(
                           var63.getText().charAt(0) + var63.getText().toLowerCase().substring(1) + ": §l" + var70,
                           this.modulePanelX + (var67 ? 6 : 4),
                           var54,
                           ColorUtil.grayscale(255, this.currentBackgroundAlpha + 64)
                        );
                        var54 += 12;
                     }
                  }

                  ScissorUtil.endScissor();
               } catch (Exception var16) {
               }
            }

            if (this.editingSetting) {
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               RenderUtil.drawBorderedRect(
                  this.settingsPanelX + 1,
                  this.smoothValue_3.getSecondaryValue() + 1.0F,
                  this.settingsPanelX + 11,
                  this.smoothValue_3.getSecondaryValue() + 11.0F,
                  0.5,
                  ColorUtil.grayscale(0, this.currentBackgroundAlpha),
                  ColorUtil.toArgb(
                     ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, this.currentBackgroundAlpha + 64
                  )
               );
               var3.drawStringWithShadow(
                  "§l<",
                  this.settingsPanelX + 2.0F,
                  this.smoothValue_3.getSecondaryValue() + 1.5F,
                  ColorUtil.toArgb(255, 255, 255, this.currentBackgroundAlpha + 64)
               );
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
            }
         }
      }
   }

   public boolean matches(int var1) {
      boolean var3 = false;
      switch (var1) {
         case 28:
            var3 = true;
            break;
         case 200:
            var3 = true;
            break;
         case 203:
            var3 = true;
            break;
         case 205:
            var3 = true;
            break;
         case 208:
            var3 = true;
      }

      return var3;
   }

   public List getListForModule(Module var1) {
      ArrayList var2 = new ArrayList();
      var2.addAll(var1.getSettingMap().values());
      return var2.isEmpty() ? null : var2;
   }

   public List getListForLegacyCategory(LegacyCategory var1) {
      ArrayList var3 = new ArrayList();
      float var4 = 0.0F;
      TTFFontRenderer var5 = Client.tTFFontRenderer_10;

      for (Module var9 : (Module[])Client.getModuleManager().getObjArray()) {
         if (var9.getLegacyCategory() == var1) {
            var3.add(var9);
            if (var5.getStringWidth(var9.getMain()) > var4) {
               var4 = var5.getStringWidth(var9.getMain());
               this.smoothValue_2.setVal(var5.getStringWidth(var9.getMain()));
            }
         }
      }

      if (var3.isEmpty()) {
         return null;
      }

      var3.sort(Comparator.comparing(Module::getMain));
      return var3;
   }

   public void lambda$onEvent$1() {
      try {
         Thread.sleep(110L);
      } catch (InterruptedException var2) {
      }

      this.settingsOpen = false;
      this.module = null;
   }

   public void lambda$onEvent$0() {
      try {
         Thread.sleep(110L);
      } catch (InterruptedException var2) {
      }

      this.modulesOpen = false;
   }
}
