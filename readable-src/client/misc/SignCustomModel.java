package client.misc;

import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntitySign;

public class SignCustomModel extends CustomEntityModel {
   public SignCustomModel() {
      super(TileEntitySign.class, "sign", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelSign();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelSign var3)) {
         return null;
      } else {
         return var2.equals("board") ? var3.signBoard : (var2.equals("stick") ? var3.signStick : null);
      }
   }

   public String[] getTextArray() {
      return new String[]{"board", "stick"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      TileEntityRendererDispatcher var3 = TileEntityRendererDispatcher.instance;
      Object var4 = var3.getSpecialRendererByClass(TileEntitySign.class);
      if (!(var4 instanceof TileEntitySignRenderer)) {
         return null;
      } else {
         if (((TileEntitySpecialRenderer)var4).getEntityClass() == null) {
            var4 = new TileEntitySignRenderer();
            ((TileEntitySpecialRenderer)var4).setRendererDispatcher(var3);
         }

         if (!Reflector.reflectorField_72.exists()) {
            Config.warn("Field not found: TileEntitySignRenderer.model");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_72, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
