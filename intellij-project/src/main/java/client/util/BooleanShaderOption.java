package client.util;

import client.minecraft.ShaderProperty;

public class BooleanShaderOption extends ShaderProperty {
   public static final String[] textArray = new String[]{"default", "true", "false"};
   public static final String[] textArray_2 = new String[]{"Default", "ON", "OFF"};

   public BooleanShaderOption(String var1, String var2, int var3) {
      super(var1, textArray, var2, textArray_2, var3);
   }

   public String getValueText() {
      return this.isDefault() ? LanguageFileLoader.getDefaultText() : (this.isTrue() ? LanguageFileLoader.getOnText() : (this.isFalse() ? LanguageFileLoader.getOffText() : super.getValueText()));
   }

   public boolean isDefault() {
      return this.getValueIndex() == 0;
   }

   public boolean isTrue() {
      return this.getValueIndex() == 1;
   }

   public boolean isFalse() {
      return this.getValueIndex() == 2;
   }
}
