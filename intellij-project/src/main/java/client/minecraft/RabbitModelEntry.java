package client.minecraft;

import client.misc.CustomEntityModel;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRabbit;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderRabbit;
import net.minecraft.entity.passive.EntityRabbit;

public class RabbitModelEntry extends CustomEntityModel {
   public static Map partIndexMap;

   public RabbitModelEntry() {
      super(EntityRabbit.class, "rabbit", 0.3F);
   }

   public ModelBase getModelBase() {
      return new ModelRabbit();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelRabbit var3)) {
         return null;
      } else {
         Map var4 = getPartIndexMap();
         if (var4.containsKey(var2)) {
            int var5 = (Integer)var4.get(var2);
            return (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_6, var5);
         } else {
            return null;
         }
      }
   }

   public String[] getTextArray() {
      return new String[]{"left_foot", "right_foot", "left_thigh", "right_thigh", "body", "left_arm", "right_arm", "head", "right_ear", "left_ear", "tail", "nose"};
   }

   public static Map getPartIndexMap() {
      if (partIndexMap != null) {
         return partIndexMap;
      } else {
         partIndexMap = new HashMap();
         partIndexMap.put("left_foot", 0);
         partIndexMap.put("right_foot", 1);
         partIndexMap.put("left_thigh", 2);
         partIndexMap.put("right_thigh", 3);
         partIndexMap.put("body", 4);
         partIndexMap.put("left_arm", 5);
         partIndexMap.put("right_arm", 6);
         partIndexMap.put("head", 7);
         partIndexMap.put("right_ear", 8);
         partIndexMap.put("left_ear", 9);
         partIndexMap.put("tail", 10);
         partIndexMap.put("nose", 11);
         return partIndexMap;
      }
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderRabbit var4 = new RenderRabbit(var3, var1, var2);
      return var4;
   }
}
