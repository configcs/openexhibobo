package net.minecraft.client.renderer;

import client.minecraft.CustomItems;
import client.minecraft.Reflector;
import client.util.CustomItemModelProvider;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class ItemModelMesher {
   public final Map simpleShapes = Maps.newHashMap();
   public final Map simpleShapesCache = Maps.newHashMap();
   public final Map shapers = Maps.newHashMap();
   public final ModelManager modelManager;

   public ItemModelMesher(ModelManager var1) {
      this.modelManager = var1;
   }

   public TextureAtlasSprite getParticleIcon(Item var1) {
      return this.getParticleIcon(var1, 0);
   }

   public TextureAtlasSprite getParticleIcon(Item var1, int var2) {
      return this.getItemModel(new ItemStack(var1, 1, var2)).getParticleTexture();
   }

   public IBakedModel getItemModel(ItemStack var1) {
      Item var2 = var1.getItem();
      IBakedModel var3 = this.getItemModel(var2, this.getMetadata(var1));
      if (var3 == null) {
         ItemMeshDefinition var4 = (ItemMeshDefinition)this.shapers.get(var2);
         if (var4 != null) {
            var3 = this.modelManager.getModel(var4.getModelLocation(var1));
         }
      }

      if (Reflector.reflectorClass_22.exists() && var3 instanceof CustomItemModelProvider) {
         var3 = ((CustomItemModelProvider)var3).getIBakedModelForItemStack(var1);
      }

      if (var3 == null) {
         var3 = this.modelManager.getMissingModel();
      }

      if (Config.isCustomItems()) {
         var3 = CustomItems.computeIBakedModel(var1, var3, (ResourceLocation)null, true);
      }

      return var3;
   }

   public int getMetadata(ItemStack var1) {
      return var1.isItemStackDamageable() ? 0 : var1.getMetadata();
   }

   public IBakedModel getItemModel(Item var1, int var2) {
      return (IBakedModel)this.simpleShapesCache.get(this.getIndex(var1, var2));
   }

   public int getIndex(Item var1, int var2) {
      return Item.getIdFromItem(var1) << 16 | var2;
   }

   public void register(Item var1, int var2, ModelResourceLocation var3) {
      this.simpleShapes.put(this.getIndex(var1, var2), var3);
      this.simpleShapesCache.put(this.getIndex(var1, var2), this.modelManager.getModel(var3));
   }

   public void register(Item var1, ItemMeshDefinition var2) {
      this.shapers.put(var1, var2);
   }

   public ModelManager getModelManager() {
      return this.modelManager;
   }

   public void rebuildCache() {
      this.simpleShapesCache.clear();

      for(Map.Entry var3 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.simpleShapes.entrySet())) {
         this.simpleShapesCache.put((Integer)var3.getKey(), this.modelManager.getModel((ModelResourceLocation)var3.getValue()));
      }

   }
}
