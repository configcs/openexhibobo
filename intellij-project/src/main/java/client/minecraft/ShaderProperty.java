package client.minecraft;

import java.util.Properties;
import net.minecraft.src.Config;
import org.apache.commons.lang3.ArrayUtils;

public class ShaderProperty {
   public int defaultValue = 0;
   public String name = null;
   public String[] textArray = null;
   public String label = null;
   public String[] textArray_2 = null;
   public int valueIndex = 0;

   public ShaderProperty(String var1, String[] var2, String var3, String[] var4, int var5) {
      this.name = var1;
      this.textArray = var2;
      this.label = var3;
      this.textArray_2 = var4;
      this.defaultValue = var5;
      if (var2.length != var4.length) {
         throw new IllegalArgumentException("Property and user values have different lengths: " + var2.length + " != " + var4.length);
      } else if (var5 >= 0 && var5 < var2.length) {
         this.valueIndex = var5;
      } else {
         throw new IllegalArgumentException("Invalid default value: " + var5);
      }
   }

   public boolean setValue(String var1) {
      if (var1 == null) {
         this.valueIndex = this.defaultValue;
         return false;
      } else {
         this.valueIndex = ArrayUtils.indexOf(this.textArray, var1);
         if (this.valueIndex >= 0 && this.valueIndex < this.textArray.length) {
            return true;
         } else {
            this.valueIndex = this.defaultValue;
            return false;
         }
      }
   }

   public void cycleValue(boolean var1) {
      byte var3 = 0;
      int var4 = this.textArray.length - 1;
      this.valueIndex = Config.clamp(this.valueIndex, var3, var4);
      if (var1) {
         ++this.valueIndex;
         if (this.valueIndex > var4) {
            this.valueIndex = var3;
         }
      } else {
         --this.valueIndex;
         if (this.valueIndex < var3) {
            this.valueIndex = var4;
         }
      }

   }

   public void setValueIndex(int var1) {
      this.valueIndex = var1;
      if (this.valueIndex < 0 || this.valueIndex >= this.textArray.length) {
         this.valueIndex = this.defaultValue;
      }

   }

   public int getValueIndex() {
      return this.valueIndex;
   }

   public String getValueText() {
      return this.textArray_2[this.valueIndex];
   }

   public String getConfigValue() {
      return this.textArray[this.valueIndex];
   }

   public String getText_2() {
      return this.label;
   }

   public String getText() {
      return this.name;
   }

   public void reset() {
      this.valueIndex = this.defaultValue;
   }

   public boolean isProperties(Properties var1) {
      this.reset();
      if (var1 == null) {
         return false;
      } else {
         String var2 = var1.getProperty(this.name);
         return var2 == null ? false : this.setValue(var2);
      }
   }

   public void processProperties(Properties var1) {
      if (var1 != null) {
         var1.setProperty(this.getText(), this.getConfigValue());
      }

   }

   public String toString() {
      String var10000 = this.name;
      String var10001 = this.getConfigValue();
      String var10002 = Config.join(this.textArray);
      int var1 = this.valueIndex;
      String var2 = var10002;
      String var3 = var10001;
      return var10000 + "=" + var3 + " [" + var2 + "], value: " + var1;
   }
}
