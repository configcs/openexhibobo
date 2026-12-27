package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;

public class RenderItem$8 implements ItemMeshDefinition {
   RenderItem$8(RenderItem var1) {
   }

   public ModelResourceLocation getModelLocation(ItemStack var1) {
      return new ModelResourceLocation("enchanted_book", "inventory");
   }
}
