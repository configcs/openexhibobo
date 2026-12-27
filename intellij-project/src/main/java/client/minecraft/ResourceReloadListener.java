package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;

public class ResourceReloadListener implements IResourceManagerReloadListener {
   public void onResourceManagerReload(IResourceManager var1) {
      CustomTextureManager.processIResourceManager(var1);
   }
}
