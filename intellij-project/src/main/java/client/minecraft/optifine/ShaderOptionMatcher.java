package client.minecraft.optifine;

import client.minecraft.ShaderOption;
import client.minecraft.ShaderProfile;
import net.minecraft.src.Config;

public class ShaderOptionMatcher {
   public static ShaderOption computeShaderOption(String var0, ShaderOption[] var1) {
      if (var1 == null) {
         return null;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            ShaderOption var4 = var1[var3];
            if (var4.getText().equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }

   public static ShaderProfile computeShaderProfile(ShaderProfile[] var0, ShaderOption[] var1, boolean var2) {
      if (var0 == null) {
         return null;
      } else {
         for(int var4 = 0; var4 < var0.length; ++var4) {
            ShaderProfile var5 = var0[var4];
            if (isShaderProfile(var5, var1, var2)) {
               return var5;
            }
         }

         return null;
      }
   }

   public static boolean isShaderProfile(ShaderProfile var0, ShaderOption[] var1, boolean var2) {
      if (var0 == null) {
         return false;
      } else if (var1 == null) {
         return false;
      } else {
         String[] var4 = var0.getTextArray();

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            ShaderOption var7 = computeShaderOption(var6, var1);
            if (var7 != null) {
               String var8 = var2 ? var7.getText_4() : var7.getText_3();
               String var9 = var0.getOptionValue(var6);
               if (!Config.equals(var8, var9)) {
                  return false;
               }
            }
         }

         return true;
      }
   }
}
