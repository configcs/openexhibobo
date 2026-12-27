package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.src.Config;

public class ModelMinecart extends CustomEntityModel {
   public ModelMinecart() {
      super(EntityMinecart.class, "minecart", 0.5F);
   }

   public ModelMinecart(Class var1, String var2, float var3) {
      super(var1, var2, var3);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelMinecart();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof net.minecraft.client.model.ModelMinecart var3)) {
         return null;
      } else {
         return var2.equals("bottom") ? var3.sideModels[0] : (var2.equals("back") ? var3.sideModels[1] : (var2.equals("front") ? var3.sideModels[2] : (var2.equals("right") ? var3.sideModels[3] : (var2.equals("left") ? var3.sideModels[4] : (var2.equals("dirt") ? var3.sideModels[5] : null)))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"bottom", "back", "front", "right", "left", "dirt"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderMinecart var4 = new RenderMinecart(var3);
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
