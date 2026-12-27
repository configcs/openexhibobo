package net.minecraft.util;

import org.apache.commons.lang3.Validate;

public class ResourceLocation {
   public final String M;
   public final String resourcePath;
   public static final String a = "minecraft";

   public ResourceLocation(int var1, String[] var2) {
      this.M = org.apache.commons.lang3.StringUtils.isEmpty(var2[0]) ? "minecraft" : var2[0].toLowerCase();
      this.resourcePath = var2[1];
      Validate.notNull(this.resourcePath);
   }

   public ResourceLocation(String var1) {
      this(0, splitObjectName(var1));
   }

   public ResourceLocation(String var1, String var2) {
      this(0, new String[]{var1, var2});
   }

   public static String[] splitObjectName(String var0) {
      String[] var1 = new String[]{null, var0};
      int var2 = var0.indexOf(58);
      if (var2 >= 0) {
         var1[1] = var0.substring(var2 + 1, var0.length());
         if (var2 > 1) {
            var1[0] = var0.substring(0, var2);
         }
      }

      return var1;
   }

   public String getResourcePath() {
      return this.resourcePath;
   }

   public String C() {
      return this.M;
   }

   public String toString() {
      return this.M + ":" + this.resourcePath;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ResourceLocation)) {
         return false;
      } else {
         ResourceLocation var2 = (ResourceLocation)var1;
         return this.M.equals(var2.M) && this.resourcePath.equals(var2.resourcePath);
      }
   }

   public int hashCode() {
      return 31 * this.M.hashCode() + this.resourcePath.hashCode();
   }
}
