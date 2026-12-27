package client.management;

import client.minecraft.MultiTexID;
import client.util.TextureAnimation;
import java.io.IOException;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.resources.IResourceManager;

public class DiscordPresenceReloadListener implements ITickableTextureObject {
   public void tick() {
      TextureAnimation.updateAnimations();
   }

   public void loadTexture(IResourceManager var1) throws IOException {
   }

   public int getGlTextureId() {
      return 0;
   }

   public void setBlurMipmap(boolean var1, boolean var2) {
   }

   public void restoreLastBlurMipmap() {
   }

   public MultiTexID getMultiTexID() {
      return null;
   }
}
