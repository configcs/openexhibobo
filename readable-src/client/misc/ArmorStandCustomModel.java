package client.misc;

import client.minecraft.BipedModelDefinition;
import client.minecraft.ModelTextureBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelArmorStand;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.src.Config;

public class ArmorStandCustomModel extends BipedModelDefinition {
   public ArmorStandCustomModel() {
      super(EntityArmorStand.class, "armor_stand", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelArmorStand();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelArmorStand var3)) {
         return null;
      } else {
         return var2.equals("right") ? var3.standRightSide : (var2.equals("left") ? var3.standLeftSide : (var2.equals("waist") ? var3.standWaist : (var2.equals("base") ? var3.standBase : super.computeModelRenderer(var3, var2))));
      }
   }

   public String[] getTextArray() {
      String[] var1 = super.getTextArray();
      var1 = (String[])Config.concat((Object[])var1, (Object[])(new String[]{"right", "left", "waist", "base"}));
      return var1;
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      ArmorStandRenderer var4 = new ArmorStandRenderer(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
