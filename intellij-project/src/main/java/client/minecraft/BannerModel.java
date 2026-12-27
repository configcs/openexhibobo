package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityBannerRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntityBanner;

public class BannerModel extends CustomEntityModel {
   public BannerModel() {
      super(TileEntityBanner.class, "banner", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelBanner();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelBanner var3)) {
         return null;
      } else {
         return var2.equals("slate") ? var3.bannerSlate : (var2.equals("stand") ? var3.bannerStand : (var2.equals("top") ? var3.bannerTop : null));
      }
   }

   public String[] getTextArray() {
      return new String[]{"slate", "stand", "top"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      TileEntityRendererDispatcher var3 = TileEntityRendererDispatcher.instance;
      Object var4 = var3.getSpecialRendererByClass(TileEntityBanner.class);
      if (!(var4 instanceof TileEntityBannerRenderer)) {
         return null;
      } else {
         if (((TileEntitySpecialRenderer)var4).getEntityClass() == null) {
            var4 = new TileEntityBannerRenderer();
            ((TileEntitySpecialRenderer)var4).setRendererDispatcher(var3);
         }

         if (!Reflector.reflectorField_63.exists()) {
            Config.warn("Field not found: TileEntityBannerRenderer.bannerModel");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_63, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
