package net.minecraft.util;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import java.util.HashMap;
import java.util.Locale;

public class EnumTypeAdapterFactory implements TypeAdapterFactory {
   public TypeAdapter create(Gson var1, TypeToken var2) {
      Class var4 = var2.getRawType();
      if (!var4.isEnum()) {
         return null;
      } else {
         HashMap var5 = Maps.newHashMap();

         for(Object var9 : var4.getEnumConstants()) {
            var5.put(this.X(var9), var9);
         }

         return new EnumTypeAdapterFactory$1(this, var5);
      }
   }

   public String X(Object var1) {
      return var1 instanceof Enum ? ((Enum)var1).name().toLowerCase(Locale.US) : var1.toString().toLowerCase(Locale.US);
   }
}
