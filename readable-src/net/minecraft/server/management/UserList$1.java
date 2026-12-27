package net.minecraft.server.management;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class UserList$1 implements ParameterizedType {
   public Type[] getActualTypeArguments() {
      return new Type[]{UserListEntry.class};
   }

   public Type getRawType() {
      return List.class;
   }

   public Type getOwnerType() {
      return null;
   }
}
