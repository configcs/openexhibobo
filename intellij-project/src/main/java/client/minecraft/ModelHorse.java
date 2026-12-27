package client.minecraft;

import client.misc.CustomEntityModel;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderHorse;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.EntityHorse;

public class ModelHorse extends CustomEntityModel {
   public static Map partIndexMap;

   public ModelHorse() {
      super(EntityHorse.class, "horse", 0.75F);
   }

   public ModelHorse(Class var1, String var2, float var3) {
      super(var1, var2, var3);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelHorse();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof net.minecraft.client.model.ModelHorse var3)) {
         return null;
      } else {
         Map var4 = getPartIndexMap();
         if (var4.containsKey(var2)) {
            int var5 = (Integer)var4.get(var2);
            return (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_4, var5);
         } else {
            return null;
         }
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "upper_mouth", "lower_mouth", "horse_left_ear", "horse_right_ear", "mule_left_ear", "mule_right_ear", "neck", "horse_face_ropes", "mane", "body", "tail_base", "tail_middle", "tail_tip", "back_left_leg", "back_left_shin", "back_left_hoof", "back_right_leg", "back_right_shin", "back_right_hoof", "front_left_leg", "front_left_shin", "front_left_hoof", "front_right_leg", "front_right_shin", "front_right_hoof", "mule_left_chest", "mule_right_chest", "horse_saddle_bottom", "horse_saddle_front", "horse_saddle_back", "horse_left_saddle_rope", "horse_left_saddle_metal", "horse_right_saddle_rope", "horse_right_saddle_metal", "horse_left_face_metal", "horse_right_face_metal", "horse_left_rein", "horse_right_rein"};
   }

   public static Map getPartIndexMap() {
      if (partIndexMap != null) {
         return partIndexMap;
      } else {
         partIndexMap = new HashMap();
         partIndexMap.put("head", 0);
         partIndexMap.put("upper_mouth", 1);
         partIndexMap.put("lower_mouth", 2);
         partIndexMap.put("horse_left_ear", 3);
         partIndexMap.put("horse_right_ear", 4);
         partIndexMap.put("mule_left_ear", 5);
         partIndexMap.put("mule_right_ear", 6);
         partIndexMap.put("neck", 7);
         partIndexMap.put("horse_face_ropes", 8);
         partIndexMap.put("mane", 9);
         partIndexMap.put("body", 10);
         partIndexMap.put("tail_base", 11);
         partIndexMap.put("tail_middle", 12);
         partIndexMap.put("tail_tip", 13);
         partIndexMap.put("back_left_leg", 14);
         partIndexMap.put("back_left_shin", 15);
         partIndexMap.put("back_left_hoof", 16);
         partIndexMap.put("back_right_leg", 17);
         partIndexMap.put("back_right_shin", 18);
         partIndexMap.put("back_right_hoof", 19);
         partIndexMap.put("front_left_leg", 20);
         partIndexMap.put("front_left_shin", 21);
         partIndexMap.put("front_left_hoof", 22);
         partIndexMap.put("front_right_leg", 23);
         partIndexMap.put("front_right_shin", 24);
         partIndexMap.put("front_right_hoof", 25);
         partIndexMap.put("mule_left_chest", 26);
         partIndexMap.put("mule_right_chest", 27);
         partIndexMap.put("horse_saddle_bottom", 28);
         partIndexMap.put("horse_saddle_front", 29);
         partIndexMap.put("horse_saddle_back", 30);
         partIndexMap.put("horse_left_saddle_rope", 31);
         partIndexMap.put("horse_left_saddle_metal", 32);
         partIndexMap.put("horse_right_saddle_rope", 33);
         partIndexMap.put("horse_right_saddle_metal", 34);
         partIndexMap.put("horse_left_face_metal", 35);
         partIndexMap.put("horse_right_face_metal", 36);
         partIndexMap.put("horse_left_rein", 37);
         partIndexMap.put("horse_right_rein", 38);
         return partIndexMap;
      }
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderHorse var4 = new RenderHorse(var3, (net.minecraft.client.model.ModelHorse)var1, var2);
      return var4;
   }
}
