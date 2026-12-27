package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntityChest;

public class ChestModel extends CustomEntityModel {
   public ChestModel() {
      super(TileEntityChest.class, "chest_large", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelLargeChest();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelChest var3)) {
         return null;
      } else {
         return var2.equals("lid") ? var3.chestLid : (var2.equals("base") ? var3.chestBelow : (var2.equals("knob") ? var3.chestKnob : null));
      }
   }

   public String[] getTextArray() {
      return new String[]{"lid", "base", "knob"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      TileEntityRendererDispatcher var3 = TileEntityRendererDispatcher.instance;
      Object var4 = var3.getSpecialRendererByClass(TileEntityChest.class);
      if (!(var4 instanceof TileEntityChestRenderer)) {
         return null;
      } else {
         if (((TileEntitySpecialRenderer)var4).getEntityClass() == null) {
            var4 = new TileEntityChestRenderer();
            ((TileEntitySpecialRenderer)var4).setRendererDispatcher(var3);
         }

         if (!Reflector.reflectorField_67.exists()) {
            Config.warn("Field not found: TileEntityChestRenderer.largeChest");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_67, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
