package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntityCreeper;

public class CustomCreeperModel extends CustomEntityModel {
   public CustomCreeperModel() {
      super(EntityCreeper.class, "creeper", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelCreeper();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelCreeper var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.head : (var2.equals("armor") ? var3.E : (var2.equals("body") ? var3.body : (var2.equals("leg1") ? var3.leg1 : (var2.equals("leg2") ? var3.leg2 : (var2.equals("leg3") ? var3.leg3 : (var2.equals("leg4") ? var3.leg4 : null))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "armor", "body", "leg1", "leg2", "leg3", "leg4"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderCreeper var4 = new RenderCreeper(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
