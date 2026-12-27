package client.minecraft;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.src.Config;

public class PlayerLayerRenderer {
   public PlayerItemModel[] playerItemModelArray = new PlayerItemModel[0];
   public boolean isEnabled = false;

   public void render(ModelBiped var1, AbstractClientPlayer var2, float var3, float var4) {
      if (this.isEnabled) {
         for(int var6 = 0; var6 < this.playerItemModelArray.length; ++var6) {
            PlayerItemModel var7 = this.playerItemModelArray[var6];
            var7.render(var1, var2, var3, var4);
         }
      }

   }

   public boolean isEnabled() {
      return this.isEnabled;
   }

   public void setEnabled(boolean var1) {
      this.isEnabled = var1;
   }

   public PlayerItemModel[] getPlayerItemModelArray() {
      return this.playerItemModelArray;
   }

   public void processPlayerItemModel(PlayerItemModel var1) {
      this.playerItemModelArray = (PlayerItemModel[])Config.append(this.playerItemModelArray, var1);
   }
}
