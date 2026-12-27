package client.util;

public interface ReflectTypeDescriptor {
   String getTypeName();

   boolean isInstance(Object var1);

   Class getTargetClass();

   String format(Object var1);
}
