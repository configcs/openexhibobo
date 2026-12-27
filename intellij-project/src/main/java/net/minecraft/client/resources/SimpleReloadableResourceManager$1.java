package net.minecraft.client.resources;

import com.google.common.base.Function;

public class SimpleReloadableResourceManager$1 implements Function {
   SimpleReloadableResourceManager$1(SimpleReloadableResourceManager var1) {
   }

   public String apply(IResourcePack var1) {
      return var1.getPackName();
   }

   public Object apply(Object var1) {
      return this.apply((IResourcePack)var1);
   }
}
