package client.minecraft.optifine;

import client.minecraft.BipedModelDefinition;
import client.minecraft.ModelTextureBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPigZombie;
import net.minecraft.entity.monster.EntityPigZombie;

public class ZombiePigmanModel extends BipedModelDefinition {
   public static final String ZOMBIE_PIGMAN = "zombie_pigman";

   public ZombiePigmanModel() {
      super(EntityPigZombie.class, "zombie_pigman", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelZombie();
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderPigZombie var4 = new RenderPigZombie(var3);
      Render.K(var4, (ModelBiped)var1);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
