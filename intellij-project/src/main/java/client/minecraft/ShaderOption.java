package client.minecraft;

import client.util.StringPathUtils;
import java.util.Arrays;
import java.util.List;
import net.minecraft.src.Config;

public abstract class ShaderOption {
   public String name = null;
   public String description = null;
   public String value = null;
   public String[] textArray = null;
   public String defaultValue = null;
   public String[] textArray_2 = null;
   public boolean enabled = true;
   public boolean visible = true;
   public static final String COLOR_GREEN = "§a";
   public static final String COLOR_RED = "§c";
   public static final String COLOR_BLUE = "§9";

   public ShaderOption(String var1, String var2, String var3, String[] var4, String var5, String var6) {
      this.name = var1;
      this.description = var2;
      this.value = var3;
      this.textArray = var4;
      this.defaultValue = var5;
      if (var6 != null) {
         this.textArray_2 = new String[]{var6};
      }

   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.description;
   }

   public String getDescriptionText() {
      String var1 = Config.nullToEmpty(this.description);
      var1 = StringPathUtils.removePrefix(var1, "//");
      var1 = Shaders.translate("option." + this.getText() + ".comment", var1);
      return var1;
   }

   public void setText_2(String var1) {
      this.description = var1;
   }

   public String getText_3() {
      return this.value;
   }

   public boolean setValue(String var1) {
      int var2 = getValueIndex(var1, this.textArray);
      if (var2 < 0) {
         return false;
      } else {
         this.value = var1;
         return true;
      }
   }

   public String getText_4() {
      return this.defaultValue;
   }

   public void resetValue() {
      this.value = this.defaultValue;
   }

   public void nextValue() {
      int var1 = getValueIndex(this.value, this.textArray);
      if (var1 >= 0) {
         var1 = (var1 + 1) % this.textArray.length;
         this.value = this.textArray[var1];
      }

   }

   public void prevValue() {
      int var1 = getValueIndex(this.value, this.textArray);
      if (var1 >= 0) {
         var1 = (var1 - 1 + this.textArray.length) % this.textArray.length;
         this.value = this.textArray[var1];
      }

   }

   public static int getValueIndex(String var0, String[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         String var4 = var1[var3];
         if (var4.equals(var0)) {
            return var3;
         }
      }

      return -1;
   }

   public String[] getTextArray_2() {
      return this.textArray_2;
   }

   public void addPaths(String[] var1) {
      List var3 = Arrays.asList(this.textArray_2);

      for(int var4 = 0; var4 < var1.length; ++var4) {
         String var5 = var1[var4];
         if (!var3.contains(var5)) {
            this.textArray_2 = (String[])Config.append(this.textArray_2, var5);
         }
      }

   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean isValueChanged() {
      return !Config.equals(this.value, this.defaultValue);
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean var1) {
      this.visible = var1;
   }

   public boolean isValidValue(String var1) {
      return getValueIndex(var1, this.textArray) >= 0;
   }

   public String getDisplayName() {
      return Shaders.translate("option." + this.name, this.name);
   }

   public String getValueText(String var1) {
      return Shaders.translate("value." + this.name + "." + var1, var1);
   }

   public String getValueColor(String var1) {
      return "";
   }

   public boolean matchesOptionLine(String var1) {
      return false;
   }

   public boolean isSwitchOption() {
      return false;
   }

   public boolean matchesConditionLine(String var1) {
      return false;
   }

   public String getSourceLine() {
      return null;
   }

   public String[] getTextArray() {
      return (String[])this.textArray.clone();
   }

   public float getValueFraction() {
      if (this.textArray.length <= 1) {
         return 0.0F;
      } else {
         int var1 = getValueIndex(this.value, this.textArray);
         if (var1 < 0) {
            return 0.0F;
         } else {
            float var2 = 1.0F * (float)var1 / ((float)this.textArray.length - 1.0F);
            return var2;
         }
      }
   }

   public void setValueFraction(float var1) {
      if (this.textArray.length > 1) {
         var1 = Config.clamp(var1, 0.0F, 1.0F);
         int var2 = Math.round(var1 * (float)(this.textArray.length - 1));
         this.value = this.textArray[var2];
      }

   }

   public String toString() {
      String var10000 = this.name;
      String var10001 = this.value;
      String var10002 = this.defaultValue;
      String var1 = Config.join(this.textArray_2);
      String var2 = var10002;
      String var3 = var10001;
      return var10000 + ", value: " + var3 + ", valueDefault: " + var2 + ", paths: " + var1;
   }
}
