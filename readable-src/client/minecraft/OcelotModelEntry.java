package client.minecraft;

import client.misc.CustomEntityModel;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.entity.passive.EntityOcelot;

public class OcelotModelEntry extends CustomEntityModel {
   public static Map partIndexMap;

   public OcelotModelEntry() {
      super(EntityOcelot.class, "ocelot", 0.4F);
   }

   public ModelBase getModelBase() {
      return new ModelOcelot();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelOcelot var3)) {
         return null;
      } else {
         Map var4 = getPartIndexMap();
         if (var4.containsKey(var2)) {
            int var5 = (Integer)var4.get(var2);
            return (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_5, var5);
         } else {
            return null;
         }
      }
   }

   public String[] getTextArray() {
      return new String[]{"back_left_leg", "back_right_leg", "front_left_leg", "front_right_leg", "tail", "tail2", "head", "body"};
   }

   public static Map getPartIndexMap() {
      if (partIndexMap != null) {
         return partIndexMap;
      } else {
         partIndexMap = new HashMap();
         partIndexMap.put("back_left_leg", 0);
         partIndexMap.put("back_right_leg", 1);
         partIndexMap.put("front_left_leg", 2);
         partIndexMap.put("front_right_leg", 3);
         partIndexMap.put("tail", 4);
         partIndexMap.put("tail2", 5);
         partIndexMap.put("head", 6);
         partIndexMap.put("body", 7);
         return partIndexMap;
      }
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderOcelot var4 = new RenderOcelot(var3, var1, var2);
      return var4;
   }
}
