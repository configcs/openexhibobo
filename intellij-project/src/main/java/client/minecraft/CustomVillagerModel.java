package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;

public class CustomVillagerModel extends CustomEntityModel {
   public CustomVillagerModel() {
      super(EntityVillager.class, "villager", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelVillager(0.0F);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelVillager var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.villagerHead : (var2.equals("body") ? var3.villagerBody : (var2.equals("arms") ? var3.villagerArms : (var2.equals("left_leg") ? var3.leftVillagerLeg : (var2.equals("right_leg") ? var3.rightVillagerLeg : (var2.equals("nose") ? var3.U : null)))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "body", "arms", "right_leg", "left_leg", "nose"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderVillager var4 = new RenderVillager(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
