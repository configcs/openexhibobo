package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntitySkull;

public class ModelSkeletonHead extends CustomEntityModel {
   public ModelSkeletonHead() {
      super(TileEntitySkull.class, "head_skeleton", 0.0F);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelSkeletonHead(0, 0, 64, 32);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof net.minecraft.client.model.ModelSkeletonHead var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.skeletonHead : null;
      }
   }

   public String[] getTextArray() {
      return new String[]{"head"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      TileEntityRendererDispatcher var3 = TileEntityRendererDispatcher.instance;
      Object var4 = var3.getSpecialRendererByClass(TileEntitySkull.class);
      if (!(var4 instanceof TileEntitySkullRenderer)) {
         return null;
      } else {
         if (((TileEntitySpecialRenderer)var4).getEntityClass() == null) {
            var4 = new TileEntitySkullRenderer();
            ((TileEntitySpecialRenderer)var4).setRendererDispatcher(var3);
         }

         if (!Reflector.reflectorField_74.exists()) {
            Config.warn("Field not found: TileEntitySkullRenderer.humanoidHead");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_74, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
