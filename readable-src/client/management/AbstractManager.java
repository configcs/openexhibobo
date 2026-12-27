package client.management;

import java.lang.reflect.Array;
import java.util.Arrays;
import org.apache.commons.lang3.ArrayUtils;

public abstract class AbstractManager {
   public final Class clazz;
   public Object[] objArray;

   public AbstractManager(Class var1, int var2) {
      this.clazz = var1;
      this.allocateArray(var2);
   }

   public abstract void initialize();

   public void setObject(Object var1, int var2) {
      this.objArray[var2] = var1;
   }

   public Object getObject(int var1) {
      return this.objArray[var1];
   }

   public Object getObjectForClass(Class var1) {
      Object[] var3 = this.objArray;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         Object var6 = var3[var5];
         if (var6.getClass().equals(var1)) {
            return var1.cast(var6);
         }

         ++var5;
      }

      return null;
   }

   public void addObject(Object var1) {
      this.objArray = Arrays.copyOf(this.objArray, this.objArray.length + 1);
      this.objArray[this.objArray.length - 1] = var1;
   }

   public void removeObject(Object var1) {
      this.objArray = ArrayUtils.removeElement(this.objArray, var1);
   }

   public void allocateArray(int var1) {
      this.objArray = (Object[]) Array.newInstance(this.clazz, var1);
   }

   public Object[] getObjArray() {
      return this.objArray;
   }
}
