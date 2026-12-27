package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class JsonException$Entry {
   public String B = null;
   public final List X = Lists.newArrayList();

   public JsonException$Entry() {
   }

   public void n(String var1) {
      this.X.add(0, var1);
   }

   public String a() {
      return StringUtils.join(this.X, "->");
   }

   public String toString() {
      return this.B != null ? (!this.X.isEmpty() ? this.B + " " + this.a() : this.B) : (!this.X.isEmpty() ? "(Unknown file) " + this.a() : "(Unknown file)");
   }
}
