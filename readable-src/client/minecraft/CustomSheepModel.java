package client.minecraft;

import client.misc.QuadrupedCustomModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSheep2;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.entity.passive.EntitySheep;

public class CustomSheepModel extends QuadrupedCustomModel {
   public static final String SHEEP = "sheep";

   public CustomSheepModel() {
      super(EntitySheep.class, "sheep", 0.7F);
   }

   public ModelBase getModelBase() {
      return new ModelSheep2();
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      return new RenderSheep(var3, var1, var2);
   }
}
