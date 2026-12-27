package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSilverfish;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.src.Config;

public class ModelSilverfish extends CustomEntityModel {
   public ModelSilverfish() {
      super(EntitySilverfish.class, "silverfish", 0.3F);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelSilverfish();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof net.minecraft.client.model.ModelSilverfish var3)) {
         return null;
      } else {
         String var4 = "body";
         if (var2.startsWith(var4)) {
            ModelRenderer[] var9 = (ModelRenderer[])Reflector.getFieldValue(var3, Reflector.reflectorField_49);
            if (var9 == null) {
               return null;
            } else {
               String var10 = var2.substring(var4.length());
               int var11 = Config.parseInt(var10, -1);
               --var11;
               return var11 >= 0 && var11 < var9.length ? var9[var11] : null;
            }
         } else {
            String var5 = "wing";
            if (var2.startsWith(var5)) {
               ModelRenderer[] var6 = (ModelRenderer[])Reflector.getFieldValue(var3, Reflector.reflectorField_50);
               if (var6 == null) {
                  return null;
               } else {
                  String var7 = var2.substring(var5.length());
                  int var8 = Config.parseInt(var7, -1);
                  --var8;
                  return var8 >= 0 && var8 < var6.length ? var6[var8] : null;
               }
            } else {
               return null;
            }
         }
      }
   }

   public String[] getTextArray() {
      return new String[]{"body1", "body2", "body3", "body4", "body5", "body6", "body7", "wing1", "wing2", "wing3"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderSilverfish var4 = new RenderSilverfish(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
