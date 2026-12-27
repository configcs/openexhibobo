package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.entity.monster.EntitySpider;

public class CustomSpiderModel extends CustomEntityModel {
   public CustomSpiderModel() {
      super(EntitySpider.class, "spider", 1.0F);
   }

   public CustomSpiderModel(Class var1, String var2, float var3) {
      super(var1, var2, var3);
   }

   public ModelBase getModelBase() {
      return new ModelSpider();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelSpider var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.Y : (var2.equals("neck") ? var3.K : (var2.equals("body") ? var3.q : (var2.equals("leg1") ? var3.d : (var2.equals("leg2") ? var3.r : (var2.equals("leg3") ? var3.s : (var2.equals("leg4") ? var3.Z : (var2.equals("leg5") ? var3.J : (var2.equals("leg6") ? var3.N : (var2.equals("leg7") ? var3.o : (var2.equals("leg8") ? var3.E : null))))))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "neck", "body", "leg1", "leg2", "leg3", "leg4", "leg5", "leg6", "leg7", "leg8"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderSpider var4 = new RenderSpider(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
