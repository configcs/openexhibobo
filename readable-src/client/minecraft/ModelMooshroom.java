package client.minecraft;

import client.misc.QuadrupedCustomModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.entity.passive.EntityMooshroom;

public class ModelMooshroom extends QuadrupedCustomModel {
   public static final String MOOSHROOM = "mooshroom";

   public ModelMooshroom() {
      super(EntityMooshroom.class, "mooshroom", 0.7F);
   }

   public ModelBase getModelBase() {
      return new ModelCow();
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderMooshroom var4 = new RenderMooshroom(var3, var1, var2);
      return var4;
   }
}
