package client.util;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;

public class FieldAccessor implements ReflectorFieldAccessor {
   public Field getField() {
      Class var1 = Minecraft.class;
      Field var2 = this.getField_2();
      if (var2 == null) {
         Config.logInfo("(Reflector) Field not present: " + var1.getName() + ".actionKeyF3 (field renderChunksMany not found)");
         return null;
      } else {
         Field var3 = ReflectionUtil.computeField(Minecraft.class, var2, Boolean.TYPE, 0);
         if (var3 == null) {
            Config.logInfo("(Reflector) Field not present: " + var1.getName() + ".actionKeyF3");
            return null;
         } else {
            return var3;
         }
      }
   }

   public Field getField_2() {
      Minecraft var1 = Minecraft.getMinecraft();
      boolean var2 = var1.renderChunksMany;
      Field[] var3 = Minecraft.class.getDeclaredFields();
      var1.renderChunksMany = true;
      Field[] var4 = ReflectionUtil.computeFieldArray(var1, var3, Boolean.TYPE, Boolean.TRUE);
      var1.renderChunksMany = false;
      Field[] var5 = ReflectionUtil.computeFieldArray(var1, var3, Boolean.TYPE, Boolean.FALSE);
      var1.renderChunksMany = var2;
      HashSet var6 = new HashSet(Arrays.asList(var4));
      HashSet var7 = new HashSet(Arrays.asList(var5));
      HashSet var8 = new HashSet(var6);
      var8.retainAll(var7);
      Field[] var9 = (Field[])var8.toArray(new Field[var8.size()]);
      return var9.length != 1 ? null : var9[0];
   }
}
