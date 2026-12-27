package client.minecraft;

import client.util.ResourceLocationResolver;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public class ItemResolver implements ResourceLocationResolver {
   public Object getObjectForResourceLocation(ResourceLocation var1) {
      Item var2 = Item.getByNameOrId(var1.toString());
      return var2;
   }
}
