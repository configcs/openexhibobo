package client.misc;

import client.minecraft.ModelMinecart;
import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderTntMinecart;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.src.Config;

public class TntMinecartCustomModel extends ModelMinecart {
   public TntMinecartCustomModel() {
      super(EntityMinecartTNT.class, "tnt_minecart", 0.5F);
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderTntMinecart var4 = new RenderTntMinecart(var3);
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
