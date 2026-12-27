package client.minecraft;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class PlayerModelPart {
   public int partIndex = 0;
   public ModelRenderer modelRenderer = null;

   public PlayerModelPart(int var1, ModelRenderer var2) {
      this.partIndex = var1;
      this.modelRenderer = var2;
   }

   public ModelRenderer getModelRenderer() {
      return this.modelRenderer;
   }

   public void render(ModelBiped var1, float var2) {
      ModelRenderer var3 = PlayerItemModel.computeModelRenderer(var1, this.partIndex);
      if (var3 != null) {
         var3.postRender(var2);
      }

      this.modelRenderer.Y(var2);
   }
}
