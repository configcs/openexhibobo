package net.minecraft.client.stream;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import java.util.Map;

public class Metadata {
   public static final Gson O = new Gson();
   public final String Y;
   public String t;
   public Map payload;

   public Metadata(String var1, String var2) {
      this.Y = var1;
      this.t = var2;
   }

   public Metadata(String var1) {
      this(var1, (String)null);
   }

   public void H(String var1) {
      this.t = var1;
   }

   public String m() {
      return this.t == null ? this.Y : this.t;
   }

   public void S(String var1, String var2) {
      if (this.payload == null) {
         this.payload = Maps.newHashMap();
      }

      if (this.payload.size() > 50) {
         throw new IllegalArgumentException("Metadata payload is full, cannot add more to it!");
      } else if (var1 == null) {
         throw new IllegalArgumentException("Metadata payload key cannot be null!");
      } else if (var1.length() > 255) {
         throw new IllegalArgumentException("Metadata payload key is too long!");
      } else if (var2 == null) {
         throw new IllegalArgumentException("Metadata payload value cannot be null!");
      } else if (var2.length() > 255) {
         throw new IllegalArgumentException("Metadata payload value is too long!");
      } else {
         this.payload.put(var1, var2);
      }
   }

   public String x() {
      return this.payload != null && !this.payload.isEmpty() ? O.toJson(this.payload) : null;
   }

   public String I() {
      return this.Y;
   }

   public String toString() {
      return Objects.toStringHelper(this).add("name", this.Y).add("description", this.t).add("data", this.x()).toString();
   }
}
