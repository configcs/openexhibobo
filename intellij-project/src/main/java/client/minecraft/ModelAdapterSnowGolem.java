package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowMan;
import net.minecraft.entity.monster.EntitySnowman;

public class ModelAdapterSnowGolem extends CustomEntityModel {
   public ModelAdapterSnowGolem() {
      super(EntitySnowman.class, "snow_golem", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelSnowMan();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelSnowMan var3)) {
         return null;
      } else {
         return var2.equals("body") ? var3.body : (var2.equals("body_bottom") ? var3.bottomBody : (var2.equals("head") ? var3.head : (var2.equals("left_hand") ? var3.leftHand : (var2.equals("right_hand") ? var3.rightHand : null))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"body", "body_bottom", "head", "right_hand", "left_hand"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderSnowMan var4 = new RenderSnowMan(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
