package client.minecraft.optifine;

import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.src.Config;

public class BoatModel extends CustomEntityModel {
   public BoatModel() {
      super(EntityBoat.class, "boat", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelBoat();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelBoat var3)) {
         return null;
      } else {
         return var2.equals("bottom") ? var3.boatSides[0] : (var2.equals("back") ? var3.boatSides[1] : (var2.equals("front") ? var3.boatSides[2] : (var2.equals("right") ? var3.boatSides[3] : (var2.equals("left") ? var3.boatSides[4] : null))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"bottom", "back", "front", "right", "left"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderBoat var4 = new RenderBoat(var3);
      if (!Reflector.reflectorField_60.exists()) {
         Config.warn("Field not found: RenderBoat.modelBoat");
         return null;
      } else {
         Reflector.setFieldValue(var4, Reflector.reflectorField_60, var1);
         var4.shadowSize = var2;
         return var4;
      }
   }
}
