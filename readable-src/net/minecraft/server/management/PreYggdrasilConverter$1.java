package net.minecraft.server.management;

import com.google.common.base.Predicate;
import net.minecraft.util.StringUtils;

public class PreYggdrasilConverter$1 implements Predicate {
   public boolean apply(String var1) {
      return !StringUtils.isNullOrEmpty(var1);
   }

   public boolean apply(Object var1) {
      return this.apply((String)var1);
   }
}
