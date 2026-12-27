package client.minecraft;

import client.misc.QuadrupedCustomModel;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSheep1;
import net.minecraft.client.model.ModelSheep2;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.layers.LayerSheepWool;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.src.Config;

public class ModelAdapterSheep extends QuadrupedCustomModel {
   public ModelAdapterSheep() {
      super(EntitySheep.class, "sheep_wool", 0.7F);
   }

   public ModelBase getModelBase() {
      return new ModelSheep1();
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var4 = Minecraft.getMinecraft().getRenderManager();
      Object var5 = (Render)var4.G().get(EntitySheep.class);
      if (!(var5 instanceof RenderSheep)) {
         Config.warn("Not a RenderSheep: " + String.valueOf(var5));
         return null;
      } else {
         if (((Render)var5).getEntityClass() == null) {
            var5 = new RenderSheep(var4, new ModelSheep2(), 0.7F);
         }

         RenderSheep var6 = (RenderSheep)var5;
         List var7 = var6.t();
         Iterator var8 = var7.iterator();
         if (var8.hasNext()) {
            LayerRenderer var9 = (LayerRenderer)var8.next();
            if (var9 instanceof LayerSheepWool) {
               var8.remove();
            }
         }

         LayerSheepWool var10 = new LayerSheepWool(var6);
         var10.sheepModel = (ModelSheep1)var1;
         var6.addLayer(var10);
         return var6;
      }
   }
}
