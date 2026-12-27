package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

public class SkinManager {
   public static final ExecutorService THREAD_POOL;
   public final TextureManager textureManager;
   public final File skinCacheDir;
   public final MinecraftSessionService sessionService;
   public final LoadingCache skinCacheLoader;
   public static final long b = 15L;

   public SkinManager(TextureManager var1, File var2, MinecraftSessionService var3) {
      this.textureManager = var1;
      this.skinCacheDir = var2;
      this.sessionService = var3;
      this.skinCacheLoader = CacheBuilder.newBuilder().expireAfterAccess(b, TimeUnit.SECONDS).build(new SkinManager$1(this));
   }

   public ResourceLocation loadSkin(MinecraftProfileTexture var1, MinecraftProfileTexture.Type var2) {
      return this.loadSkin(var1, var2, (SkinManager$SkinAvailableCallback)null);
   }

   public ResourceLocation loadSkin(MinecraftProfileTexture var1, MinecraftProfileTexture.Type var2, SkinManager$SkinAvailableCallback var3) {
      ResourceLocation var5 = new ResourceLocation("skins/" + var1.getHash());
      ITextureObject var6 = this.textureManager.getTexture(var5);
      if (var6 != null) {
         if (var3 == null) {
            return var5;
         }

         var3.skinAvailable(var2, var5, var1);
      }

      File var7 = new File(this.skinCacheDir, var1.getHash().length() > 2 ? var1.getHash().substring(0, 2) : "xx");
      File var8 = new File(var7, var1.getHash());
      ImageBufferDownload var9 = var2 == Type.SKIN ? new ImageBufferDownload() : null;
      ThreadDownloadImageData var10 = new ThreadDownloadImageData(var8, var1.getUrl(), DefaultPlayerSkin.getDefaultSkinLegacy(), new SkinManager$2(this, var9, var3, var2, var5, var1));
      this.textureManager.loadTexture(var5, var10);
      return var5;
   }

   public void loadProfileTextures(GameProfile var1, SkinManager$SkinAvailableCallback var2, boolean var3) {
      THREAD_POOL.submit(new SkinManager$3(this, var1, var3, var2));
   }

   public Map loadSkinFromCache(GameProfile var1) {
      return (Map)this.skinCacheLoader.getUnchecked(var1);
   }

   static {
      THREAD_POOL = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue());
   }
}
