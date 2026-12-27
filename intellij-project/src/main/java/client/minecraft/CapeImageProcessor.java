package client.minecraft;

import client.util.CapeUtils;
import java.awt.image.BufferedImage;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.util.ResourceLocation;

public class CapeImageProcessor extends ImageBufferDownload {
   public AbstractClientPlayer abstractClientPlayer;
   public final ResourceLocation resource;
   public boolean capeFound;

   public CapeImageProcessor(AbstractClientPlayer var1, ResourceLocation var2) {
      this.abstractClientPlayer = var1;
      this.resource = var2;
   }

   public BufferedImage parseUserSkin(BufferedImage var1) {
      BufferedImage var2 = CapeUtils.getBufferedImageForBufferedImage(var1);
      this.capeFound = CapeUtils.isBufferedImage(var1, var2);
      return var2;
   }

   public void skinAvailable() {
      if (this.abstractClientPlayer != null) {
         this.abstractClientPlayer.e(this.resource);
         this.abstractClientPlayer.W(this.capeFound);
      }

      this.clearPlayer();
   }

   public void clearPlayer() {
      this.abstractClientPlayer = null;
   }

   public boolean isCapeFound() {
      return this.capeFound;
   }
}
