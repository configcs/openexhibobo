package client.minecraft;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.IResourceManager;

public class DummyTexture extends AbstractTexture {
   public DummyTexture() {
      this.loadTexture((IResourceManager)null);
   }

   public void loadTexture(IResourceManager var1) {
      int[] var2 = TextureUtils.computeValueArray(1, -1);
      TextureUtils.uploadMultiTex(this.getMultiTexID(), var2, 1, 1, false, false);
   }
}
