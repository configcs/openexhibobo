package client.util;

import client.minecraft.ReflectorClass;

public class ReflectionFieldGroup {
   public final ReflectorClass reflectorClass;
   public final Class clazz;
   public int unusedValue;
   public ReflectorField[] reflectorFieldArray;

   public ReflectionFieldGroup(ReflectorClass var1, Class var2, int var3) {
      this.reflectorClass = var1;
      this.clazz = var2;
      if (var1.exists() && var2 != null) {
         this.reflectorFieldArray = new ReflectorField[var3];

         for(int var4 = 0; var4 < this.reflectorFieldArray.length; ++var4) {
            this.reflectorFieldArray[var4] = new ReflectorField(var1, var2, var4);
         }
      }

   }

   public ReflectorClass getReflectorClass() {
      return this.reflectorClass;
   }

   public Class getClazz() {
      return this.clazz;
   }

   public int getUnusedValue() {
      return this.unusedValue;
   }

   public ReflectorField computeReflectorField(int var1) {
      return var1 >= 0 && var1 < this.reflectorFieldArray.length ? this.reflectorFieldArray[var1] : null;
   }
}
