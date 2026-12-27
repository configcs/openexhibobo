package client.minecraft;

import client.util.ResourceLocationResolver;
import net.minecraft.util.ResourceLocation;

public class EntityClassResolver implements ResourceLocationResolver {
   public Object getObjectForResourceLocation(ResourceLocation var1) {
      Class var2 = EntityRegistryMap.computeClass(var1.getResourcePath());
      return var2;
   }
}
