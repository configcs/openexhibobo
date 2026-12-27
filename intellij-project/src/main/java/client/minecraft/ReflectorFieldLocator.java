package client.minecraft;

import client.util.ReflectorFieldAccessor;
import java.lang.reflect.Field;

public class ReflectorFieldLocator implements ReflectorFieldAccessor {
   public final Field targetField;

   public ReflectorFieldLocator(Field var1) {
      this.targetField = var1;
   }

   public Field getField() {
      return this.targetField;
   }
}
