package client.minecraft.optifine;

import client.minecraft.PlayerConfigurations;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.src.Config;

public class PlayerItemsLayer implements LayerRenderer {
   public RenderPlayer renderPlayer = null;
   public static final String NOT_REGISTERED_MESSAGE = "PlayerItemsLayer not registered";

   public PlayerItemsLayer(RenderPlayer var1) {
      this.renderPlayer = var1;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.renderPlayerItems(var1, var8, var4);
   }

   public void renderPlayerItems(EntityLivingBase var1, float var2, float var3) {
      if (Config.isShowCapes() && !var1.isInvisible() && var1 instanceof AbstractClientPlayer var4) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableRescaleNormal();
         GlStateManager.enableCull();
         ModelPlayer var5 = this.renderPlayer.getMainModel();
         PlayerConfigurations.renderPlayerLayers(var5, var4, var2, var3);
         GlStateManager.disableCull();
      }

   }

   public boolean shouldCombineTextures() {
      return false;
   }

   public static void registerLayers(Map var0) {
      Set var2 = var0.keySet();
      boolean var3 = false;

      for(Object var5 : var2) {
         Object var6 = var0.get(var5);
         if (var6 instanceof RenderPlayer var7) {
            var7.addLayer(new PlayerItemsLayer(var7));
            var3 = true;
         }
      }

      if (!var3) {
         Config.warn("PlayerItemsLayer not registered");
      }

   }
}
