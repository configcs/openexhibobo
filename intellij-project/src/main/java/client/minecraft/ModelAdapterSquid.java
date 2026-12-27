package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSquid;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.src.Config;

public class ModelAdapterSquid extends CustomEntityModel {
   public ModelAdapterSquid() {
      super(EntitySquid.class, "squid", 0.7F);
   }

   public ModelBase getModelBase() {
      return new ModelSquid();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelSquid var3)) {
         return null;
      } else if (var2.equals("body")) {
         return (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectorField_51);
      } else {
         String var4 = "tentacle";
         if (var2.startsWith(var4)) {
            ModelRenderer[] var5 = (ModelRenderer[])Reflector.getFieldValue(var3, Reflector.reflectorField_52);
            if (var5 == null) {
               return null;
            } else {
               String var6 = var2.substring(var4.length());
               int var7 = Config.parseInt(var6, -1);
               --var7;
               return var7 >= 0 && var7 < var5.length ? var5[var7] : null;
            }
         } else {
            return null;
         }
      }
   }

   public String[] getTextArray() {
      return new String[]{"body", "tentacle1", "tentacle2", "tentacle3", "tentacle4", "tentacle5", "tentacle6", "tentacle7", "tentacle8"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderSquid var4 = new RenderSquid(var3, var1, var2);
      return var4;
   }
}
