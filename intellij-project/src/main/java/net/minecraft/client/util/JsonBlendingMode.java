package net.minecraft.client.util;

import com.google.gson.JsonObject;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.JsonUtils;
import org.lwjgl.opengl.GL14;

public class JsonBlendingMode {
   public static JsonBlendingMode l;
   public final int q;
   public final int c;
   public final int e;
   public final int U;
   public final int z;
   public final boolean Q;
   public final boolean S;

   public JsonBlendingMode(boolean var1, boolean var2, int var3, int var4, int var5, int var6, int var7) {
      this.Q = var1;
      this.q = var3;
      this.e = var4;
      this.c = var5;
      this.U = var6;
      this.S = var2;
      this.z = var7;
   }

   public JsonBlendingMode() {
      this(false, true, 1, 0, 1, 0, 32774);
   }

   public JsonBlendingMode(int var1, int var2, int var3) {
      this(false, false, var1, var2, var1, var2, var3);
   }

   public JsonBlendingMode(int var1, int var2, int var3, int var4, int var5) {
      this(true, false, var1, var2, var3, var4, var5);
   }

   public void o() {
      if (!this.equals(l)) {
         if (l == null || this.S != l.o2()) {
            l = this;
            if (this.S) {
               GlStateManager.disableBlend();
               return;
            }

            GlStateManager.enableBlend();
         }

         GL14.glBlendEquation(this.z);
         if (this.Q) {
            GlStateManager.tryBlendFuncSeparate(this.q, this.e, this.c, this.U);
         } else {
            GlStateManager.blendFunc(this.q, this.e);
         }
      }

   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof JsonBlendingMode)) {
         return false;
      } else {
         JsonBlendingMode var2 = (JsonBlendingMode)var1;
         return this.z != var2.z ? false : (this.U != var2.U ? false : (this.e != var2.e ? false : (this.S != var2.S ? false : (this.Q != var2.Q ? false : (this.c != var2.c ? false : this.q == var2.q)))));
      }
   }

   public int hashCode() {
      int var2 = this.q;
      var2 = 31 * var2 + this.c;
      var2 = 31 * var2 + this.e;
      var2 = 31 * var2 + this.U;
      var2 = 31 * var2 + this.z;
      var2 = 31 * var2 + (this.Q ? 1 : 0);
      var2 = 31 * var2 + (this.S ? 1 : 0);
      return var2;
   }

   public boolean o2() {
      return this.S;
   }

   public static JsonBlendingMode f(JsonObject var0) {
      if (var0 == null) {
         return new JsonBlendingMode();
      } else {
         int var1 = 32774;
         int var2 = 1;
         int var3 = 0;
         int var4 = 1;
         int var5 = 0;
         boolean var6 = true;
         boolean var7 = false;
         if (JsonUtils.isString(var0, "func")) {
            var1 = s(var0.get("func").getAsString());
            if (var1 != 32774) {
               var6 = false;
            }
         }

         if (JsonUtils.isString(var0, "srcrgb")) {
            var2 = h(var0.get("srcrgb").getAsString());
            if (var2 != 1) {
               var6 = false;
            }
         }

         if (JsonUtils.isString(var0, "dstrgb")) {
            var3 = h(var0.get("dstrgb").getAsString());
            if (var3 != 0) {
               var6 = false;
            }
         }

         if (JsonUtils.isString(var0, "srcalpha")) {
            var4 = h(var0.get("srcalpha").getAsString());
            if (var4 != 1) {
               var6 = false;
            }

            var7 = true;
         }

         if (JsonUtils.isString(var0, "dstalpha")) {
            var5 = h(var0.get("dstalpha").getAsString());
            if (var5 != 0) {
               var6 = false;
            }

            var7 = true;
         }

         return var6 ? new JsonBlendingMode() : (var7 ? new JsonBlendingMode(var2, var3, var4, var5, var1) : new JsonBlendingMode(var2, var3, var1));
      }
   }

   public static int s(String var0) {
      String var1 = var0.trim().toLowerCase();
      return var1.equals("add") ? '耆' : (var1.equals("subtract") ? '耊' : (var1.equals("reversesubtract") ? '耋' : (var1.equals("reverse_subtract") ? '耋' : (var1.equals("min") ? '耇' : (var1.equals("max") ? '耈' : '耆')))));
   }

   public static int h(String var0) {
      String var1 = var0.trim().toLowerCase();
      var1 = var1.replaceAll("_", "");
      var1 = var1.replaceAll("one", "1");
      var1 = var1.replaceAll("zero", "0");
      var1 = var1.replaceAll("minus", "-");
      return var1.equals("0") ? 0 : (var1.equals("1") ? 1 : (var1.equals("srccolor") ? 768 : (var1.equals("1-srccolor") ? 769 : (var1.equals("dstcolor") ? 774 : (var1.equals("1-dstcolor") ? 775 : (var1.equals("srcalpha") ? 770 : (var1.equals("1-srcalpha") ? 771 : (var1.equals("dstalpha") ? 772 : (var1.equals("1-dstalpha") ? 773 : -1)))))))));
   }
}
