package client.minecraft.optifine;

import client.minecraft.ModelMinecart;
import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecartMobSpawner;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.src.Config;

public class SpawnerMinecartModel extends ModelMinecart {
   public SpawnerMinecartModel() {
      super(EntityMinecartMobSpawner.class, "spawner_minecart", 0.5F);
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderMinecartMobSpawner var4 = new RenderMinecartMobSpawner(var3);
      if (!Reflector.reflectorField_61.exists()) {
         Config.warn("Field not found: RenderMinecart.modelMinecart");
         return null;
      } else {
         Reflector.setFieldValue(var4, Reflector.reflectorField_61, var1);
         var4.shadowSize = var2;
         return var4;
      }
   }
}
