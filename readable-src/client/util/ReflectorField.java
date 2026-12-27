package client.util;

import client.minecraft.IReflector;
import client.minecraft.Reflector;
import client.minecraft.ReflectorClass;
import java.lang.reflect.Field;

public class ReflectorField implements IReflector {
   public ReflectorFieldAccessor reflectorFieldAccessor;
   public boolean resolved;
   public Field resolvedField;

   public ReflectorField(ReflectorClass var1, String var2) {
      this((ReflectorFieldAccessor)(new ReflectionFieldResolver(var1, var2)));
   }

   public ReflectorField(ReflectorClass var1, Class var2) {
      this(var1, var2, 0);
   }

   public ReflectorField(ReflectorClass var1, Class var2, int var3) {
      this((ReflectorFieldAccessor)(new ReflectorFieldType(var1, var2, var3)));
   }

   public ReflectorField(Field var1) {
      this((ReflectorFieldAccessor)(new client.minecraft.ReflectorFieldLocator(var1)));
   }

   public ReflectorField(ReflectorFieldAccessor var1) {
      this.reflectorFieldAccessor = null;
      this.resolved = false;
      this.resolvedField = null;
      this.reflectorFieldAccessor = var1;
      ReflectionCleanupManager.processIReflector(this);
   }

   public Field getField() {
      if (this.resolved) {
         return this.resolvedField;
      } else {
         this.resolved = true;
         this.resolvedField = this.reflectorFieldAccessor.getField();
         if (this.resolvedField != null) {
            this.resolvedField.setAccessible(true);
         }

         return this.resolvedField;
      }
   }

   public Object getStaticValue() {
      return Reflector.getFieldValue((Object)null, this);
   }

   public void setStaticValue(Object var1) {
      Reflector.setFieldValue((Object)null, this, var1);
   }

   public void setValue(Object var1, Object var2) {
      Reflector.setFieldValue(var1, this, var2);
   }

   public boolean exists() {
      return this.getField() != null;
   }

   public void initialize() {
      Field var1 = this.getField();
   }
}
