package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntityChest;

public class CustomChestModel extends CustomEntityModel {
   public CustomChestModel() {
      super(TileEntityChest.class, "chest", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelChest();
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

         if (!Reflector.reflectorField_66.exists()) {
            Config.warn("Field not found: TileEntityChestRenderer.simpleChest");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_66, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
