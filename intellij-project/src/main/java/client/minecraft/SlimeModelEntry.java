package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSlime;
import net.minecraft.entity.monster.EntitySlime;

public class SlimeModelEntry extends CustomEntityModel {
   public SlimeModelEntry() {
      super(EntitySlime.class, "slime", 0.25F);
   }

   public ModelBase getModelBase() {
      return new ModelSlime(16);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelSlime var3)) {
         return null;
      } else {
         return var2.equals("body") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_7, 0) : (var2.equals("left_eye") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_7, 1) : (var2.equals("right_eye") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_7, 2) : (var2.equals("mouth") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_7, 3) : null)));
      }
   }

   public String[] getTextArray() {
      return new String[]{"body", "left_eye", "right_eye", "mouth"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderSlime var4 = new RenderSlime(var3, var1, var2);
      return var4;
   }
}
