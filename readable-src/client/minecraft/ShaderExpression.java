package client.minecraft;

import client.util.StringPathUtils;
import net.minecraft.src.Config;
import org.lwjgl.util.vector.Vector4f;

public class ShaderExpression {
   public int type;
   public String name;
   public String value;
   public String sourceLine;
   public static final int TYPE_UNIFORM = 1;
   public static final int TYPE_ATTRIBUTE = 2;
   public static final int TYPE_CONST_INT = 3;
   public static final int TYPE_CONST_FLOAT = 4;
   public static final int TYPE_CONST_BOOL = 5;
   public static final int TYPE_PROPERTY = 6;
   public static final int TYPE_EXTENSION = 7;
   public static final int TYPE_CONST_VEC4 = 8;

   public ShaderExpression(int var1, String var2, String var3, String var4) {
      this.type = var1;
      this.name = var2;
      this.value = var3;
      this.sourceLine = var4;
   }

   public int getType() {
      return this.type;
   }

   public String getText() {
      return this.name;
   }

   public String getText_2() {
      return this.value;
   }

   public boolean isUniform() {
      return this.type == 1;
   }

   public boolean isUniformNamed(String var1) {
      return this.isUniform() && var1.equals(this.name);
   }

   public boolean isAttribute() {
      return this.type == 2;
   }

   public boolean isAttributeNamed(String var1) {
      return this.isAttribute() && var1.equals(this.name);
   }

   public boolean isProperty() {
      return this.type == 6;
   }

   public boolean isConstInt() {
      return this.type == 3;
   }

   public boolean isConstFloat() {
      return this.type == 4;
   }

   public boolean isConstBool() {
      return this.type == 5;
   }

   public boolean isExtension() {
      return this.type == 7;
   }

   public boolean isConstVec4() {
      return this.type == 8;
   }

   public boolean isPropertyNamed(String var1) {
      return this.isProperty() && var1.equals(this.name);
   }

   public boolean isPropertyNamedValue(String var1, String var2) {
      return this.isPropertyNamed(var1) && var2.equals(this.value);
   }

   public boolean isConstIntNamed(String var1) {
      return this.isConstInt() && var1.equals(this.name);
   }

   public boolean isConstIntSuffix(String var1) {
      return this.isConstInt() && this.name.endsWith(var1);
   }

   public boolean isConstFloatNamed(String var1) {
      return this.isConstFloat() && var1.equals(this.name);
   }

   public boolean isConstBoolNamed(String var1) {
      return this.isConstBool() && var1.equals(this.name);
   }

   public boolean isExtensionNamed(String var1) {
      return this.isExtension() && var1.equals(this.name);
   }

   public boolean isConstBoolSuffix(String var1) {
      return this.isConstBool() && this.name.endsWith(var1);
   }

   public boolean isConstBoolSuffixValue(String var1, boolean var2) {
      return this.isConstBoolSuffix(var1) && this.parseBooleanValue() == var2;
   }

   public boolean isConstBoolNamedAny(String var1, String var2) {
      return this.isConstBoolNamed(var1) || this.isConstBoolNamed(var2);
   }

   public boolean isConstBoolNamedAny3(String var1, String var2, String var3) {
      return this.isConstBoolNamed(var1) || this.isConstBoolNamed(var2) || this.isConstBoolNamed(var3);
   }

   public boolean isConstBoolNamedValue(String var1, boolean var2) {
      return this.isConstBoolNamed(var1) && this.parseBooleanValue() == var2;
   }

   public boolean isConstBoolNamedAnyValue(String var1, String var2, boolean var3) {
      return this.isConstBoolNamedAny(var1, var2) && this.parseBooleanValue() == var3;
   }

   public boolean isConstBoolNamedAny3Value(String var1, String var2, String var3, boolean var4) {
      return this.isConstBoolNamedAny3(var1, var2, var3) && this.parseBooleanValue() == var4;
   }

   public boolean isConstVec4Suffix(String var1) {
      return this.isConstVec4() && this.name.endsWith(var1);
   }

   public int parseIntValue() {
      try {
         return Integer.parseInt(this.value);
      } catch (NumberFormatException var2) {
         throw new NumberFormatException("Invalid integer: " + this.value + ", line: " + this.sourceLine);
      }
   }

   public float parseFloatValue() {
      try {
         return Float.parseFloat(this.value);
      } catch (NumberFormatException var2) {
         throw new NumberFormatException("Invalid float: " + this.value + ", line: " + this.sourceLine);
      }
   }

   public Vector4f getVector4f() {
      if (this.value == null) {
         return null;
      } else {
         String var2 = this.value.trim();
         var2 = StringPathUtils.removePrefix(var2, "vec4");
         var2 = StringPathUtils.trimCharacters(var2, " ()");
         String[] var3 = Config.tokenize(var2, ", ");
         if (var3.length != 4) {
            return null;
         } else {
            float[] var4 = new float[4];

            for(int var5 = 0; var5 < var3.length; ++var5) {
               String var6 = var3[var5];
               var6 = StringPathUtils.removeSuffixes(var6, new String[]{"F", "f"});
               float var7 = Config.parseFloat(var6, Float.MAX_VALUE);
               if (var7 == Float.MAX_VALUE) {
                  return null;
               }

               var4[var5] = var7;
            }

            return new Vector4f(var4[0], var4[1], var4[2], var4[3]);
         }
      }
   }

   public boolean parseBooleanValue() {
      String var1 = this.value.toLowerCase();
      if (!var1.equals("true") && !var1.equals("false")) {
         throw new RuntimeException("Invalid boolean: " + this.value + ", line: " + this.sourceLine);
      } else {
         return Boolean.valueOf(this.value);
      }
   }
}
