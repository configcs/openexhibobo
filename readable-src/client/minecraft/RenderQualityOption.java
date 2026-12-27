package client.minecraft;

import net.minecraft.src.Config;

public class RenderQualityOption extends ShaderProperty {
   public static final String[] textArray = new String[]{"default", "fast", "fancy", "off"};
   public static final String[] textArray_2 = new String[]{"Default", "Fast", "Fancy", "OFF"};

   public RenderQualityOption(String var1, String var2, int var3) {
      super(var1, textArray, var2, textArray_2, var3);
   }

   public boolean isDefault() {
      return this.getValueIndex() == 0;
   }

   public boolean isFast() {
      return this.getValueIndex() == 1;
   }

   public boolean isFancy() {
      return this.getValueIndex() == 2;
   }

   public boolean isOff() {
      return this.getValueIndex() == 3;
   }

   public boolean setValue(String var1) {
      if (Config.equals(var1, "none")) {
         var1 = "off";
      }

      return super.setValue(var1);
   }
}
