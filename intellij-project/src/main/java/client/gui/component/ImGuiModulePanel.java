package client.gui.component;

import client.management.SettingGroup;
import client.module.LegacyCategory;
import client.module.Module;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.ModuleManager;
import imgui.ImGui;
import imgui.type.ImString;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class ImGuiModulePanel {
   public LegacyCategory legacyCategory;
   public final Map categoryModules;
   public Module module;

   public ImGuiModulePanel() {
      this.legacyCategory = LegacyCategory.legacyCategory;
      this.categoryModules = new HashMap();
   }

   public void render() {
      ImGui.setNextWindowSize(700.0F, 350.0F);
      if (ImGui.begin(Client.clientFolderName)) {
         if (ImGui.beginChild("categories", 150.0F, 0.0F, true)) {
            float var2 = ImGui.getContentRegionAvailX();
            LegacyCategory[] var3 = LegacyCategory.getLegacyCategoryArray();
            int var4 = var3.length;
            int var5 = 0;
            if (var5 < var4) {
               LegacyCategory var6 = var3[var5];
               String var7 = var6.getText();
               if (ImGui.button(var7, var2, 30.0F)) {
                  if (this.module != null) {
                     this.categoryModules.put(this.legacyCategory, this.module);
                  }

                  this.legacyCategory = var6;
                  this.module = (Module)this.categoryModules.getOrDefault(var6, (Object)null);
               }

               ++var5;
            }

            ImGui.endChild();
         }

         ImGui.sameLine();
         if (ImGui.beginChild("modules", 150.0F, 0.0F, true)) {
            float var8 = ImGui.getContentRegionAvailX();
            Iterator var10 = this.getListForLegacyCategory(this.legacyCategory).iterator();
            if (var10.hasNext()) {
               Module var12 = (Module)var10.next();
               String var10000 = var12.getMain();
               String var19 = var10000 + (var12.isEnabled() ? " [ON]" : " [OFF]");
               ImGui.button(var19, var8, 20.0F);
               if (ImGui.isItemClicked(0)) {
                  var12.toggle();
               }

               if (ImGui.isItemClicked(1)) {
                  this.module = var12;
                  this.categoryModules.put(this.legacyCategory, var12);
               }
            }

            ImGui.endChild();
         }

         ImGui.sameLine();
         if (this.module != null && ImGui.beginChild("settings", 0.0F, 0.0F, true)) {
            float var9 = ImGui.getContentRegionAvailX();
            ImGui.text(this.module.getMain());
            ImGui.separator();
            ArrayList var11 = new ArrayList(this.module.getSettingMap().values());
            Iterator var13 = var11.iterator();
            if (var13.hasNext()) {
               Setting var20 = (Setting)var13.next();
               if (var20.getValue() instanceof Boolean) {
                  this.renderSetting(var20, var9);
               }
            }

            var13 = var11.iterator();
            if (var13.hasNext()) {
               Setting var21 = (Setting)var13.next();
               if (var21.getValue() instanceof Number) {
                  this.renderSetting(var21, var9);
               }
            }

            var13 = var11.iterator();
            if (var13.hasNext()) {
               Setting var22 = (Setting)var13.next();
               if (var22.getValue() instanceof ModeSetting) {
                  this.renderSetting(var22, var9);
               }
            }

            var13 = var11.iterator();
            if (var13.hasNext()) {
               Setting var23 = (Setting)var13.next();
               if (var23.getValue() instanceof SettingGroup) {
                  this.renderSetting(var23, var9);
               }
            }

            var13 = var11.iterator();
            if (var13.hasNext()) {
               Setting var24 = (Setting)var13.next();
               if (var24.getValue() instanceof String) {
                  this.renderSetting(var24, var9);
               }
            }

            ImGui.endChild();
         }
      }

      ImGui.end();
   }

   public void renderSetting(Setting var1, float var2) {
      Object var4 = var1.getValue();
      if (var4 instanceof Boolean) {
         boolean var17 = (Boolean)var4;
         String var30 = var1.getDisplayName();
         String var20 = var30 + ": " + (var17 ? "Enabled" : "Disabled");
         if (ImGui.button(var20, var2, 20.0F)) {
            var1.setValue(!var17);
         }

      } else if (var4 instanceof Number) {
         double var16 = var1.getVal_2();
         double var23 = var1.getVal_3();
         ImGui.text(var1.getDisplayName());
         ImGui.sameLine();
         float var25 = ImGui.getContentRegionAvailX();
         ImGui.pushItemWidth(var25);
         float[] var27 = new float[]{((Number)var4).floatValue()};
         String var29 = "##" + var1.getText();
         if (ImGui.sliderFloat(var29, var27, (float)var16, (float)var23)) {
            if (var4 instanceof Integer) {
               var1.setValue((int)var27[0]);
            }

            if (var4 instanceof Long) {
               var1.setValue((long)var27[0]);
            }

            if (var4 instanceof Double) {
               var1.setValue((double)var27[0]);
            }

            var1.setValue(var27[0]);
         }

         ImGui.popItemWidth();
      } else if (var4 instanceof ModeSetting) {
         ModeSetting var15 = (ModeSetting)var4;
         String[] var19 = var15.getTextArray();
         String var22 = var15.getText_2();
         ImGui.text(var1.getDisplayName());
         ImGui.sameLine();
         float var24 = ImGui.getContentRegionAvailX();
         ImGui.pushItemWidth(var24);
         if (ImGui.beginCombo("##opt_" + var1.getText(), var22)) {
            int var26 = var19.length;
            int var11 = 0;
            if (var11 < var26) {
               String var12 = var19[var11];
               boolean var13 = var12.equalsIgnoreCase(var22);
               if (ImGui.selectable(var12, var13)) {
                  var15.setValue(var12);
               }

               if (var13) {
                  ImGui.setItemDefaultFocus();
               }

               ++var11;
            }

            ImGui.endCombo();
         }

         ImGui.popItemWidth();
      } else if (!(var4 instanceof SettingGroup)) {
         if (var4 instanceof String) {
            String var14 = (String)var4;
            ImGui.text(var1.getDisplayName());
            ImGui.sameLine();
            float var18 = ImGui.getContentRegionAvailX();
            ImGui.pushItemWidth(var18);
            ImString var21 = new ImString(var14, 128);
            if (ImGui.inputText("##str_" + var1.getText(), var21)) {
               var1.setValue(var21.get());
            }

            ImGui.popItemWidth();
         }

      } else {
         SettingGroup var5 = (SettingGroup)var4;
         String var10000 = var1.getDisplayName();
         String var6 = var10000 + " (" + var5.getEnabledCount() + " enabled)";
         ImGui.pushItemWidth(var2);
         if (ImGui.beginCombo("##multi_" + var1.getText(), var6)) {
            for(Setting var8 : client.util.DecompilerRuntime.<Setting>asIterable(var5.getSettings())) {
               if (var8.getValue() instanceof Boolean) {
                  boolean var9 = (Boolean)var8.getValue();
                  String var10 = var8.getDisplayName();
                  if (ImGui.selectable(var10, var9)) {
                     var8.setValue(!var9);
                  }

                  if (var9) {
                     ImGui.setItemDefaultFocus();
                  }
                  break;
               }
            }

            ImGui.endCombo();
         }

         ImGui.popItemWidth();
      }
   }

   public List getListForLegacyCategory(LegacyCategory var1) {
      ArrayList var3 = new ArrayList();
      ModuleManager var4 = Client.getModuleManager();
      Module[] var5 = (Module[])var4.getObjArray();
      int var6 = var5.length;
      int var7 = 0;
      if (var7 < var6) {
         Module var8 = var5[var7];
         if (var8.getLegacyCategory() == var1) {
            var3.add(var8);
         }

         ++var7;
      }

      return var3;
   }
}
