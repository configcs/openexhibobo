package client.minecraft;

import client.misc.QuadrupedCustomModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPig;
import net.minecraft.entity.passive.EntityPig;

public class ModelPig extends QuadrupedCustomModel {
   public static final String PIG = "pig";

   public ModelPig() {
      super(EntityPig.class, "pig", 0.7F);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelPig();
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      return new RenderPig(var3, var1, var2);
   }
}
