package net.minecraft.util;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Map;

public class EnumTypeAdapterFactory$1 extends TypeAdapter {
   final Map Q;
   final EnumTypeAdapterFactory H;

   EnumTypeAdapterFactory$1(EnumTypeAdapterFactory var1, Map var2) {
      this.H = var1;
      this.Q = var2;
   }

   public void write(JsonWriter var1, Object var2) throws IOException {
      if (var2 == null) {
         var1.nullValue();
      } else {
         var1.value(this.H.X(var2));
      }

   }

   public Object read(JsonReader var1) throws IOException {
      if (var1.peek() == JsonToken.NULL) {
         var1.nextNull();
         return null;
      } else {
         return this.Q.get(var1.nextString());
      }
   }
}
