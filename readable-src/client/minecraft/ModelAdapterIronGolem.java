package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.monster.EntityIronGolem;

public class ModelAdapterIronGolem extends CustomEntityModel {
   public ModelAdapterIronGolem() {
      super(EntityIronGolem.class, "iron_golem", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelIronGolem();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelIronGolem var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.ironGolemHead : (var2.equals("body") ? var3.ironGolemBody : (var2.equals("left_arm") ? var3.ironGolemLeftArm : (var2.equals("right_arm") ? var3.ironGolemRightArm : (var2.equals("left_leg") ? var3.ironGolemLeftLeg : (var2.equals("right_leg") ? var3.ironGolemRightLeg : null)))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "body", "right_arm", "left_arm", "left_leg", "right_leg"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderIronGolem var4 = new RenderIronGolem(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
