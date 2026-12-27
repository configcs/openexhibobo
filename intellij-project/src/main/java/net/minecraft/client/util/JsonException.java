package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

public class JsonException extends IOException {
   public final List O = Lists.newArrayList();
   public final String exceptionMessage;

   public JsonException(String var1) {
      this.O.add(new JsonException$Entry());
      this.exceptionMessage = var1;
   }

   public JsonException(String var1, Throwable var2) {
      super(var2);
      this.O.add(new JsonException$Entry());
      this.exceptionMessage = var1;
   }

   public void v(String var1) {
      ((JsonException$Entry)this.O.get(0)).n(var1);
   }

   public void P(String var1) {
      ((JsonException$Entry)this.O.get(0)).B = var1;
      this.O.add(0, new JsonException$Entry());
   }

   public String getMessage() {
      return "Invalid " + ((JsonException$Entry)this.O.get(this.O.size() - 1)).toString() + ": " + this.exceptionMessage;
   }

   public static JsonException J(Exception var0) {
      if (var0 instanceof JsonException) {
         return (JsonException)var0;
      } else {
         String var1 = var0.getMessage();
         if (var0 instanceof FileNotFoundException) {
            var1 = "File not found";
         }

         return new JsonException(var1, var0);
      }
   }
}
