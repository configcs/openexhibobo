package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.RenderWitherSkull;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.src.Config;

public class ModelAdapterWitherSkull extends CustomEntityModel {
   public ModelAdapterWitherSkull() {
      super(EntityWitherSkull.class, "wither_skull", 0.0F);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelSkeletonHead();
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
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderWitherSkull var4 = new RenderWitherSkull(var3);
      if (!Reflector.reflectorField_62.exists()) {
         Config.warn("Field not found: RenderWitherSkull_model");
         return null;
      } else {
         Reflector.setFieldValue(var4, Reflector.reflectorField_62, var1);
         var4.shadowSize = var2;
         return var4;
      }
   }
}
