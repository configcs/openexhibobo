package exhibition.gui.click.ui;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.KeyPressEvent;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.misc.DelayedResetTaskA;
import client.misc.DelayedResetTaskB;
import client.module.Category;
import client.module.LegacyCategory;
import client.module.Module;
import client.module.ModuleComparator;
import client.module.ModuleInfo;
import client.module.hud.TabGUI;
import client.util.ChatUtil;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import client.util.ValueParser;
import exhibition.Client;
import exhibition.management.ModuleManager;
import exhibition.util.Timer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;

public class Menu extends Module {
   public int selectedSettingIndex;
   public int selectedCategoryIndex;
   public int selectedModuleIndex;
   public int categoryAngle = -180;
   public int settingsAngle = -180;
   public int moduleAngle = -180;
   public int targetCategoryAngle = -180;
   public int targetSettingsAngle = -180;
   public int targetModuleAngle = -180;
   public int categoryOffset;
   public int targetCategoryOffset;
   public int moduleTargetOffset;
   public int moduleOffset;
   public int hiddenPanelTargetOffset;
   public int hiddenPanelOffset;
   public int settingTargetOffset;
   public int settingOffset;
   public boolean moduleListOpen;
   public boolean settingsOpen;
   public boolean editingSlider;
   public Module module;
   Timer timer = new Timer();
   int panelX = 45;
   int panelTargetX = 45;
   boolean menuOpen;
   public static final long AUTO_CLOSE_TIMEOUT_MS = 4500L;

   public Menu(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_6;
   }

   public void onEnable() {
      this.moduleListOpen = false;
      this.settingsOpen = false;
      this.editingSlider = false;
      this.targetCategoryOffset = 0;
      this.categoryAngle = -180;
      this.targetCategoryAngle = -180;
   }

   public static int getIntForLegacyCategory(LegacyCategory var0) {
      int var2 = -1;
      switch (var0.getText()) {
         case "Combat" -> var2 = ColorUtil.toArgb(135, 39, 39);
         case "Player" -> var2 = ColorUtil.toArgb(90, 90, 90);
         case "Movement" -> var2 = ColorUtil.toArgb(161, 180, 196);
         case "Visuals" -> var2 = ColorUtil.toArgb(27, 198, 190);
         case "Other" -> var2 = ColorUtil.toArgb(90, 90, 90);
      }

      return var2;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, PlayerTickEvent.class, KeyPressEvent.class}
   )
   public void onEvent(Event var1) {
      if (!mc.gameSettings.showDebugInfo) {
         if (var1 instanceof RenderGuiEvent) {
            RenderGuiEvent var3 = (RenderGuiEvent)var1;
            if (this.timer.matches(AUTO_CLOSE_TIMEOUT_MS)) {
               this.targetCategoryOffset = -150;
               this.settingTargetOffset = -150;
               this.moduleTargetOffset = -150;
               this.moduleListOpen = false;
               this.settingsOpen = false;
               this.editingSlider = false;
               this.menuOpen = false;
            }

            this.updateAnimations();
            int var4 = this.settingsAngle;
            if (this.settingsOpen) {
               Color[] var5 = new Color[this.getListForModule(this.module).size()];
               int var6 = 0;

               for(Setting var8 : client.util.DecompilerRuntime.<Setting>asIterable(this.getListForModule(this.module))) {
                  byte var9 = 93;
                  byte var10 = 0;
                  float var11 = (float)Math.cos(Math.toRadians((double)var4));
                  float var12 = (float)Math.sin(Math.toRadians((double)var4));
                  float var13 = -((float)var10 * var11 - (float)var9 * var12);
                  float var14 = -((float)var9 * var11 + (float)var10 * var12);
                  byte var15 = 110;
                  int var16 = -mc.fontRendererObj.FONT_HEIGHT / 2;
                  float var17 = -((float)var16 * var11 - (float)var15 * var12);
                  float var18 = -((float)var15 * var11 + (float)var16 * var12);
                  var5[var6] = new Color((int)(Math.sin((double)var6) * (double)127.0F + (double)128.0F), (int)(Math.sin((double)var6 + (Math.PI / 2D)) * (double)127.0F + (double)128.0F), (int)(Math.sin((double)var6 + Math.PI) * (double)127.0F + (double)128.0F));
                  RenderUtil.drawCircleWithShadow(this.settingOffset + (int)var14, (int)var13 + var3.getScaledResolution().getScaledHeight() / 2, (double)10.0F, (double)1.0F, ColorUtil.toArgb(var5[var6].getRed(), var5[var6].getGreen(), var5[var6].getBlue(), this.computeAlpha(var4, 2.35F)), ColorUtil.toArgb(20, 20, 20, this.computeAlpha(var4, 2.35F)));
                  char var10000 = var8.getText().charAt(0);
                  String var19 = var10000 + var8.getText().toLowerCase().substring(1);
                  GlStateManager.pushMatrix();
                  GlStateManager.enableBlend();
                  mc.fontRendererObj.drawStringWithShadow(var19 + " " + String.valueOf(this.getListForModule(this.module).get(this.selectedSettingIndex) == var8 ? (var8.getValue() instanceof ModeSetting ? "Unsupported." : var8.getValue()) : ""), (double)(this.settingOffset + (int)var18), (double)((int)var17 + var3.getScaledResolution().getScaledHeight() / 2), ColorUtil.toArgb(255, 255, 255, this.computeAlpha(var4, 2.35F)));
                  GlStateManager.disableBlend();
                  GlStateManager.popMatrix();
                  var4 -= 19;
                  ++var6;
               }
            }

            var4 = this.moduleAngle;
            if (this.moduleListOpen) {
               Color[] var30 = new Color[this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size()];
               int var39 = 0;
               int var43 = 0;

               for(Module var51 : client.util.DecompilerRuntime.<Module>asIterable(this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]))) {
                  ++var43;
                  byte var53 = 66;
                  byte var55 = 0;
                  float var57 = (float)Math.cos(Math.toRadians((double)var4));
                  float var59 = (float)Math.sin(Math.toRadians((double)var4));
                  float var61 = -((float)var55 * var57 - (float)var53 * var59);
                  float var63 = -((float)var53 * var57 + (float)var55 * var59);
                  byte var65 = 83;
                  int var67 = -mc.fontRendererObj.FONT_HEIGHT / 2;
                  float var69 = -((float)var67 * var57 - (float)var65 * var59);
                  float var71 = -((float)var65 * var57 + (float)var67 * var59);
                  if (Math.abs(this.selectedModuleIndex - var43) < 5) {
                     var30[var39] = new Color((int)(Math.sin((double)var39) * (double)127.0F + (double)128.0F), (int)(Math.sin((double)var39 + (Math.PI / 2D)) * (double)127.0F + (double)128.0F), (int)(Math.sin((double)var39 + Math.PI) * (double)127.0F + (double)128.0F));
                     RenderUtil.drawCircleWithShadow(this.moduleOffset + (int)var63, (int)var61 + var3.getScaledResolution().getScaledHeight() / 2, (double)10.0F, (double)1.0F, ColorUtil.toArgb(var30[var39].getRed(), var30[var39].getGreen(), var30[var39].getBlue(), this.computeAlpha(var4, 2.25F)), ColorUtil.toArgb(20, 20, 20, this.computeAlpha(var4, 2.25F)));
                     if (!this.settingsOpen) {
                        GlStateManager.pushMatrix();
                        GlStateManager.enableBlend();
                        mc.fontRendererObj.drawStringWithShadow(var51.getMain(), (double)(this.moduleOffset + (int)var71), (double)((int)var69 + var3.getScaledResolution().getScaledHeight() / 2), var51.isEnabled() ? ColorUtil.toArgb(255, 255, 255, this.computeAlpha(var4, 2.25F)) : ColorUtil.toArgb(175, 175, 175, this.computeAlpha(var4, 2.25F)));
                        GlStateManager.disableBlend();
                        GlStateManager.popMatrix();
                     }
                  }

                  var4 -= 27;
                  ++var39;
               }
            }

            var4 = this.categoryAngle;

            for(LegacyCategory var48 : LegacyCategory.getLegacyCategoryArray()) {
               byte var52 = 40;
               byte var54 = 0;
               float var56 = (float)Math.cos(Math.toRadians((double)var4));
               float var58 = (float)Math.sin(Math.toRadians((double)var4));
               float var60 = -((float)var54 * var56 - (float)var52 * var58);
               float var62 = -((float)var52 * var56 + (float)var54 * var58);
               byte var64 = 58;
               int var66 = -mc.fontRendererObj.FONT_HEIGHT / 2;
               float var68 = -((float)var66 * var56 - (float)var64 * var58);
               float var70 = -((float)var64 * var56 + (float)var66 * var58);
               Color var72 = new Color(getIntForLegacyCategory(var48));
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               RenderUtil.drawCircleWithShadow(this.categoryOffset + (int)var62, (int)var60 + var3.getScaledResolution().getScaledHeight() / 2, (double)10.0F, (double)1.0F, ColorUtil.toArgb(var72.getRed(), var72.getGreen(), var72.getBlue(), this.computeAlpha(var4, 2.2F)), ColorUtil.toArgb(20, 20, 20, this.computeAlpha(var4, 2.2F)));
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               if (!this.moduleListOpen) {
                  GlStateManager.pushMatrix();
                  GlStateManager.enableBlend();
                  mc.fontRendererObj.drawStringWithShadow(var48.getText(), (double)(this.categoryOffset + (int)var70 + 5), (double)((int)var68 + var3.getScaledResolution().getScaledHeight() / 2), ColorUtil.toArgb(255, 255, 255, this.computeAlpha(var4, 2.2F)));
                  GlStateManager.disableBlend();
                  GlStateManager.popMatrix();
               }

               var4 -= 45;
            }

            RenderUtil.drawCircleWithShadow(this.categoryOffset / 8, var3.getScaledResolution().getScaledHeight() / 2, (double)24.0F, (double)1.0F, ColorUtil.toArgb(50, 255, 163), ColorUtil.toArgb(20, 20, 20));
         }

         if (var1 instanceof KeyPressEvent) {
            KeyPressEvent var21 = (KeyPressEvent)var1;
            if (this.menuOpen && this.matches(var21.getKeyCode())) {
               this.timer.reset();
            }

            if (!this.menuOpen && this.matches(var21.getKeyCode())) {
               this.menuOpen = true;
               this.moduleListOpen = false;
               this.targetCategoryOffset = 0;
               this.moduleTargetOffset = -150;
               this.timer.reset();
               return;
            }

            if (!this.moduleListOpen && this.menuOpen) {
               if (var21.getKeyCode() == 208) {
                  this.targetCategoryAngle += 45;
                  ++this.selectedCategoryIndex;
                  if (this.selectedCategoryIndex > LegacyCategory.getLegacyCategoryArray().length - 1) {
                     this.targetCategoryAngle = -180;
                     this.selectedCategoryIndex = 0;
                  }
               } else if (var21.getKeyCode() == 200) {
                  this.targetCategoryAngle -= 45;
                  --this.selectedCategoryIndex;
                  if (this.selectedCategoryIndex < 0) {
                     this.selectedCategoryIndex = LegacyCategory.getLegacyCategoryArray().length - 1;
                     this.targetCategoryAngle = -180 + (LegacyCategory.getLegacyCategoryArray().length - 1) * 45;
                  }
               } else if (var21.getKeyCode() == 205) {
                  this.moduleListOpen = true;
                  this.targetModuleAngle = -180;
                  this.moduleAngle = -180;
                  this.selectedModuleIndex = 0;
                  this.moduleTargetOffset = 0;
               } else if (var21.getKeyCode() == 203) {
                  this.menuOpen = false;
                  this.targetCategoryOffset = -150;
                  this.moduleOffset = -175;
               }
            } else if (this.moduleListOpen && !this.settingsOpen && this.menuOpen && !this.editingSlider) {
               if (var21.getKeyCode() == 203) {
                  Thread var28 = new Thread(new DelayedResetTaskA(this));
                  var28.start();
               }

               if (var21.getKeyCode() == 208) {
                  this.targetModuleAngle += 27;
                  ++this.selectedModuleIndex;
                  if (this.selectedModuleIndex > this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1) {
                     this.targetModuleAngle = -180;
                     this.selectedModuleIndex = 0;
                  }
               } else if (var21.getKeyCode() == 200) {
                  this.targetModuleAngle -= 27;
                  --this.selectedModuleIndex;
                  if (this.selectedModuleIndex < 0) {
                     this.targetModuleAngle = -180 + (this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1) * 27;
                     this.selectedModuleIndex = this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size() - 1;
                  }
               } else if (var21.getKeyCode() == 28) {
                  try {
                     Module var29 = (Module)this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).get(this.selectedModuleIndex);
                     if (var29 != this || var29 != Client.getModuleManager().getObjectForClass(TabGUI.class)) {
                        var29.toggle();
                     }
                  } catch (Exception var20) {
                     int var73 = this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).size();
                     ChatUtil.sendClientMessage(var73 + ", " + this.selectedModuleIndex + ", ");
                  }
               } else if (var21.getKeyCode() == 205) {
                  this.module = (Module)this.getListForLegacyCategory(LegacyCategory.getLegacyCategoryArray()[this.selectedCategoryIndex]).get(this.selectedModuleIndex);
                  if (this.getListForModule(this.module) != null) {
                     this.settingsOpen = true;
                     this.settingTargetOffset = 0;
                     this.selectedSettingIndex = 0;
                     this.settingsAngle = -180;
                     this.targetSettingsAngle = -180;
                  } else if (this.module != Client.getModuleManager().getObjectForClass(Menu.class) || this.module != Client.getModuleManager().getObjectForClass(TabGUI.class)) {
                     this.module.toggle();
                  }
               }
            } else if (this.settingsOpen && !this.editingSlider) {
               if (var21.getKeyCode() == 203) {
                  Thread var26 = new Thread(new DelayedResetTaskB(this));
                  var26.start();
               } else if (var21.getKeyCode() == 208) {
                  this.targetSettingsAngle += 19;
                  ++this.selectedSettingIndex;
                  if (this.selectedSettingIndex > this.getListForModule(this.module).size() - 1) {
                     this.targetSettingsAngle = -180;
                     this.selectedSettingIndex = 0;
                  }
               } else if (var21.getKeyCode() == 200) {
                  this.targetSettingsAngle -= 19;
                  --this.selectedSettingIndex;
                  if (this.selectedSettingIndex < 0) {
                     this.targetSettingsAngle = -180 + (this.getListForModule(this.module).size() - 1) * 19;
                     this.selectedSettingIndex = this.getListForModule(this.module).size() - 1;
                  }
               } else if (var21.getKeyCode() == 205) {
                  Setting var27 = (Setting)this.getListForModule(this.module).get(this.selectedSettingIndex);
                  if (var27.getValue() instanceof Number) {
                     this.editingSlider = true;
                  } else if (var27.getValue().getClass().equals(Boolean.class)) {
                     boolean var38 = (Boolean)var27.getValue();
                     var27.setValue(!var38);
                     ModuleManager.saveSettings();
                  }
               }
            } else if (this.editingSlider) {
               if (var21.getKeyCode() == 203) {
                  this.editingSlider = false;
               } else if (var21.getKeyCode() == 200) {
                  Setting var24 = (Setting)this.getListForModule(this.module).get(this.selectedSettingIndex);
                  if (var24.getValue() instanceof Number) {
                     double var32 = var24.getVal();
                     String var45 = MathUtil.isWholeNumber(MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() + var32, var32)) ? ("" + MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() + var32, var32)).replace(".0", "") : "" + MathUtil.roundToMultiple(((Number)var24.getValue()).doubleValue() + var32, var32);
                     if (Double.parseDouble(var45) > var24.getVal_3() && var24.getVal() != (double)0.0F) {
                        return;
                     }

                     Object var49 = ValueParser.parseValue(var45, var32);
                     if (var49 != null) {
                        var24.setValue(var49);
                        ModuleManager.saveSettings();
                        return;
                     }
                  } else if (var24.getValue().getClass().equals(Boolean.class)) {
                     boolean var33 = (Boolean)var24.getValue();
                     var24.setValue(!var33);
                     ModuleManager.saveSettings();
                  } else if (var24.getValue() instanceof ModeSetting) {
                     ArrayList var34 = new ArrayList();
                     Collections.addAll(var34, ((ModeSetting)var24.getValue()).getTextArray());

                     for(int var41 = 0; var41 <= var34.size() - 1; ++var41) {
                        if (((String)var34.get(var41)).equalsIgnoreCase(((ModeSetting)var24.getValue()).getText_2())) {
                           if (var41 + 1 > var34.size() - 1) {
                              ((ModeSetting)var24.getValue()).setValue((String)var34.get(0));
                           } else {
                              ((ModeSetting)var24.getValue()).setValue((String)var34.get(var41 + 1));
                           }
                           break;
                        }
                     }
                  }
               } else if (var21.getKeyCode() == 208) {
                  Setting var25 = (Setting)this.getListForModule(this.module).get(this.selectedSettingIndex);
                  if (var25.getValue() instanceof Number) {
                     double var35 = var25.getVal();
                     String var46 = MathUtil.isWholeNumber(MathUtil.roundToMultiple(((Number)var25.getValue()).doubleValue() - var35, var35)) ? ("" + MathUtil.roundToMultiple(((Number)var25.getValue()).doubleValue() - var35, var35)).replace(".0", "") : "" + MathUtil.roundToMultiple(((Number)var25.getValue()).doubleValue() - var35, var35);
                     if (Double.parseDouble(var46) < var25.getVal_2() && var35 != (double)0.0F) {
                        return;
                     }

                     Object var50 = ValueParser.parseValue(var46, var35);
                     if (var50 != null) {
                        var25.setValue(var50);
                        ModuleManager.saveSettings();
                        return;
                     }
                  } else if (var25.getValue().getClass().equals(Boolean.class)) {
                     boolean var36 = (Boolean)var25.getValue();
                     var25.setValue(!var36);
                     ModuleManager.saveSettings();
                  } else if (var25.getValue() instanceof ModeSetting) {
                     ArrayList var37 = new ArrayList();
                     Collections.addAll(var37, ((ModeSetting)var25.getValue()).getTextArray());

                     for(int var42 = var37.size() - 1; var42 >= 0; --var42) {
                        if (((String)var37.get(var42)).equalsIgnoreCase(((ModeSetting)var25.getValue()).getText_2())) {
                           if (var42 - 1 < 0) {
                              ((ModeSetting)var25.getValue()).setValue((String)var37.get(var37.size() - 1));
                           } else {
                              ((ModeSetting)var25.getValue()).setValue((String)var37.get(var42 - 1));
                           }
                           break;
                        }
                     }
                  }
               }
            }
         }

      }
   }

   public void updateAnimations() {
      int var2 = this.targetCategoryAngle - this.categoryAngle;
      this.categoryAngle += (int)((double)var2 * 0.1);
      if (var2 > 0) {
         ++this.categoryAngle;
      } else if (var2 < 0) {
         --this.categoryAngle;
      }

      int var3 = this.targetModuleAngle - this.moduleAngle;
      this.moduleAngle += (int)((double)var3 * 0.15);
      if (var3 > 0) {
         ++this.moduleAngle;
      } else if (var3 < 0) {
         --this.moduleAngle;
      }

      int var4 = this.targetSettingsAngle - this.settingsAngle;
      this.settingsAngle += (int)((double)var4 * 0.2);
      if (var4 > 0) {
         ++this.settingsAngle;
      } else if (var4 < 0) {
         --this.settingsAngle;
      }

      int var5 = this.targetCategoryOffset - this.categoryOffset;
      this.categoryOffset += var5 / 9;
      if (var5 > 0) {
         ++this.categoryOffset;
      } else if (var5 < 0) {
         --this.categoryOffset;
      }

      int var6 = this.moduleTargetOffset - this.moduleOffset;
      this.moduleOffset += var6 / 7;
      if (var6 > 0) {
         ++this.moduleOffset;
      } else if (var6 < 0) {
         --this.moduleOffset;
      }

      int var7 = this.hiddenPanelTargetOffset - this.hiddenPanelOffset;
      this.hiddenPanelOffset += var7 / 7;
      if (var7 > 0) {
         ++this.hiddenPanelOffset;
      } else if (var7 < 0) {
         --this.hiddenPanelOffset;
      }

      int var8 = this.settingTargetOffset - this.settingOffset;
      this.settingOffset += var8 / 7;
      if (var8 > 0) {
         ++this.settingOffset;
      } else if (var8 < 0) {
         --this.settingOffset;
      }

      int var9 = this.panelTargetX - this.panelX;
      this.panelX = (int)((double)this.panelX + (double)var9 * (double)0.25F);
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
            if (!this.moduleListOpen) {
               var3 = true;
            }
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
      ArrayList var3 = new ArrayList();

      for(Setting var5 : client.util.DecompilerRuntime.<Setting>asIterable(var1.getSettingMap().values())) {
         var3.add(var5);
      }

      return var3.isEmpty() ? null : var3;
   }

   public int computeAlpha(int var1, float var2) {
      float var3 = RotationUtil.getAngleDifference(-180.0F, (float)var1);
      int var4 = (int)Math.abs((double)(var3 * var2) / (double)2.5F * (double)0.01F * (double)0.0F + ((double)1.0F - (double)(var3 * var2) / (double)2.5F * (double)0.01F) * (double)255.0F);
      if (var3 > 90.0F) {
         var4 = 20;
      }

      return var4;
   }

   public List getListForLegacyCategory(LegacyCategory var1) {
      ArrayList var3 = new ArrayList();

      for(Module var7 : (Module[])Client.getModuleManager().getObjArray()) {
         if (var7.getLegacyCategory() == var1) {
            var3.add(var7);
            int var8 = 0;
            if (mc.fontRendererObj.getStringWidthCached(var7.getMain()) > var8) {
               var8 = mc.fontRendererObj.getStringWidthCached(var7.getMain());
            }
         }
      }

      if (var3.isEmpty()) {
         return null;
      } else {
         var3.sort(new ModuleComparator(this));
         return var3;
      }
   }
}
