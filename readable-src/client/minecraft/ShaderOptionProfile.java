package client.minecraft;

import client.minecraft.optifine.ShaderOptionMatcher;
import client.util.LanguageFileLoader;
import java.util.ArrayList;

public class ShaderOptionProfile extends ShaderOption {
   public ShaderProfile[] shaderProfileArray = null;
   public ShaderOption[] shaderOptionArray = null;
   public static final String PROFILE_NAME = "<profile>";
   public static final String CUSTOM_PROFILE = "<custom>";

   public ShaderOptionProfile(ShaderProfile[] var1, ShaderOption[] var2) {
      super("<profile>", "", computeProfileName(var1, var2), computeTextArray(var1), computeProfileName(var1, var2, true), (String)null);
      this.shaderProfileArray = var1;
      this.shaderOptionArray = var2;
   }

   public void nextValue() {
      super.nextValue();
      if (this.getText_3().equals("<custom>")) {
         super.nextValue();
      }

      this.resetValue();
   }

   public void prevValue() {
      ShaderProfile var1 = this.computeShaderProfile(this.getText_3());
      if (var1 == null || !ShaderOptionMatcher.isShaderProfile(var1, this.shaderOptionArray, false)) {
         String var2 = computeProfileName(this.shaderProfileArray, this.shaderOptionArray);
         this.setValue(var2);
      }

   }

   public void resetValue() {
      ShaderProfile var2 = this.computeShaderProfile(this.getText_3());
      if (var2 != null) {
         String[] var3 = var2.getTextArray();

         for(int var4 = 0; var4 < var3.length; ++var4) {
            String var5 = var3[var4];
            ShaderOption var6 = this.computeShaderOption(var5);
            if (var6 != null) {
               String var7 = var2.getOptionValue(var5);
               var6.setValue(var7);
            }
         }
      }

   }

   public ShaderOption computeShaderOption(String var1) {
      for(int var3 = 0; var3 < this.shaderOptionArray.length; ++var3) {
         ShaderOption var4 = this.shaderOptionArray[var3];
         if (var4.getText().equals(var1)) {
            return var4;
         }
      }

      return null;
   }

   public ShaderProfile computeShaderProfile(String var1) {
      for(int var3 = 0; var3 < this.shaderProfileArray.length; ++var3) {
         ShaderProfile var4 = this.shaderProfileArray[var3];
         if (var4.getText().equals(var1)) {
            return var4;
         }
      }

      return null;
   }

   public String getDisplayName() {
      return LanguageFileLoader.translate("of.shaders.profile");
   }

   public String getValueText(String var1) {
      return var1.equals("<custom>") ? LanguageFileLoader.translateOrFallback("of.general.custom", "<custom>") : Shaders.translate("profile." + var1, var1);
   }

   public String getValueColor(String var1) {
      return var1.equals("<custom>") ? "§c" : "§a";
   }

   public String getDescriptionText() {
      String var2 = Shaders.translate("profile.comment", (String)null);
      if (var2 != null) {
         return var2;
      } else {
         StringBuffer var3 = new StringBuffer();

         for(int var4 = 0; var4 < this.shaderProfileArray.length; ++var4) {
            String var5 = this.shaderProfileArray[var4].getText();
            if (var5 != null) {
               String var6 = Shaders.translate("profile." + var5 + ".comment", (String)null);
               if (var6 != null) {
                  var3.append(var6);
                  if (!var6.endsWith(". ")) {
                     var3.append(". ");
                  }
               }
            }
         }

         return var3.toString();
      }
   }

   public static String computeProfileName(ShaderProfile[] var0, ShaderOption[] var1) {
      return computeProfileName(var0, var1, false);
   }

   public static String computeProfileName(ShaderProfile[] var0, ShaderOption[] var1, boolean var2) {
      ShaderProfile var3 = ShaderOptionMatcher.computeShaderProfile(var0, var1, var2);
      return var3 == null ? "<custom>" : var3.getText();
   }

   public static String[] computeTextArray(ShaderProfile[] var0) {
      ArrayList var2 = new ArrayList();

      for(int var3 = 0; var3 < var0.length; ++var3) {
         ShaderProfile var4 = var0[var3];
         var2.add(var4.getText());
      }

      var2.add("<custom>");
      String[] var5 = (String[])var2.toArray(new String[var2.size()]);
      return var5;
   }
}
