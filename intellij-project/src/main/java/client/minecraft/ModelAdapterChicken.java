package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.EntityChicken;

public class ModelAdapterChicken extends CustomEntityModel {
   public ModelAdapterChicken() {
      super(EntityChicken.class, "chicken", 0.3F);
   }

   public ModelBase getModelBase() {
      return new ModelChicken();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelChicken var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.C : (var2.equals("body") ? var3.h : (var2.equals("right_leg") ? var3.m : (var2.equals("left_leg") ? var3.r : (var2.equals("right_wing") ? var3.Z : (var2.equals("left_wing") ? var3.T : (var2.equals("bill") ? var3.f : (var2.equals("chin") ? var3.J : null)))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "body", "right_leg", "left_leg", "right_wing", "left_wing", "bill", "chin"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderChicken var4 = new RenderChicken(var3, var1, var2);
      return var4;
   }
}
