package client.util;

import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.item.ItemStack;

public interface CustomItemModelProvider extends IBakedModel {
   IBakedModel getIBakedModelForItemStack(ItemStack var1);
}
