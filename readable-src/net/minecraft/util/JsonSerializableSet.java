package net.minecraft.util;

import com.google.common.collect.ForwardingSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.Set;

public class JsonSerializableSet extends ForwardingSet implements IJsonSerializable {
   public final Set underlyingSet = Sets.newHashSet();

   public void fromJson(JsonElement var1) {
      if (var1.isJsonArray()) {
         for(JsonElement var4 : var1.getAsJsonArray()) {
            this.add(var4.getAsString());
         }
      }

   }

   public JsonElement getSerializableElement() {
      JsonArray var2 = new JsonArray();

      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this)) {
         var2.add(new JsonPrimitive(var4));
      }

      return var2;
   }

   public Set delegate() {
      return this.underlyingSet;
   }

   public Collection delegate2() {
      return this.delegate();
   }

   public Object delegate3() {
      return this.delegate();
   }
}
