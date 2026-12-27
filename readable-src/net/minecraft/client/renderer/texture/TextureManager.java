package net.minecraft.client.renderer.texture;

import client.gui.CustomContainerGuiLoader;
import client.minecraft.EmissiveTextures;
import client.minecraft.RandomEntities;
import client.minecraft.TextureUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureManager implements ITickable, IResourceManagerReloadListener {
   public static final Logger logger = LogManager.getLogger();
   public final Map mapTextureObjects = Maps.newHashMap();
   public final List listTickables = Lists.newArrayList();
   public final Map mapTextureCounters = Maps.newHashMap();
   public IResourceManager theResourceManager;
   public ITextureObject C;
   public ResourceLocation z;

   public TextureManager(IResourceManager var1) {
      this.theResourceManager = var1;
   }

   public void bindTexture(ResourceLocation var1) {
      if (Config.isRandomEntities()) {
         var1 = RandomEntities.getResourceLocationForResourceLocation(var1);
      }

      if (Config.isCustomGuis()) {
         var1 = CustomContainerGuiLoader.getResourceLocationForResourceLocation(var1);
      }

      Object var3 = (ITextureObject)this.mapTextureObjects.get(var1);
      if (EmissiveTextures.isEnabled()) {
         var3 = EmissiveTextures.computeITextureObject((ITextureObject)var3, this.mapTextureObjects);
      }

      if (var3 == null) {
         var3 = new SimpleTexture(var1);
         this.loadTexture(var1, (ITextureObject)var3);
      }

      if (Config.isShaders()) {
         TextureUtils.processITextureObject((ITextureObject)var3);
      } else {
         TextureUtil.bindTexture(((ITextureObject)var3).getGlTextureId());
      }

      this.C = (ITextureObject)var3;
      this.z = var1;
   }

   public boolean loadTickableTexture(ResourceLocation var1, ITickableTextureObject var2) {
      if (this.loadTexture(var1, var2)) {
         this.listTickables.add(var2);
         return true;
      } else {
         return false;
      }
   }

   public boolean loadTexture(ResourceLocation var1, ITextureObject var2) {
      boolean var3 = true;

      try {
         ((ITextureObject)var2).loadTexture(this.theResourceManager);
      } catch (IOException var8) {
         logger.warn("Failed to load texture: " + String.valueOf(var1), var8);
         var2 = TextureUtil.missingTexture;
         this.mapTextureObjects.put(var1, var2);
         var3 = false;
      } catch (Throwable var9) {
         CrashReport var6 = CrashReport.makeCrashReport(var9, "Registering texture");
         CrashReportCategory var7 = var6.makeCategory("Resource location being registered");
         var7.addCrashSection("Resource location", var1);
         var7.addCrashSectionCallable("Texture object class", new TextureManager$1(this, (ITextureObject)var2));
         throw new ReportedException(var6);
      }

      this.mapTextureObjects.put(var1, var2);
      return var3;
   }

   public ITextureObject getTexture(ResourceLocation var1) {
      return (ITextureObject)this.mapTextureObjects.get(var1);
   }

   public ResourceLocation getDynamicTextureLocation(String var1, DynamicTexture var2) {
      if (var1.equals("logo")) {
         var2 = Config.loadTitleLogo(var2);
      }

      Integer var4 = (Integer)this.mapTextureCounters.get(var1);
      if (var4 == null) {
         var4 = 1;
      } else {
         ++var4;
      }

      this.mapTextureCounters.put(var1, var4);
      ResourceLocation var5 = new ResourceLocation(String.format("dynamic/%s_%d", var1, var4));
      this.loadTexture(var5, var2);
      return var5;
   }

   public void tick() {
      boolean var10000 = y();
      Iterator var2 = this.listTickables.iterator();
      boolean var1 = var10000;

      while(var2.hasNext()) {
         ITickable var3 = (ITickable)var2.next();
         var3.tick();
         if (!var1) {
            break;
         }
      }

   }

   public void deleteTexture(ResourceLocation var1) {
      ITextureObject var2 = this.getTexture(var1);
      if (var2 != null) {
         this.mapTextureObjects.remove(var1);
         TextureUtil.deleteTexture(var2.getGlTextureId());
      }

   }

   public void onResourceManagerReload(IResourceManager var1) {
      Config.info("*** Reloading textures ***");
      Config.logInfo("Resource packs: " + Config.getResourcePackNames());
      Iterator var3 = this.mapTextureObjects.keySet().iterator();

      while(var3.hasNext()) {
         ResourceLocation var4 = (ResourceLocation)var3.next();
         String var5 = var4.getResourcePath();
         if (var5.startsWith("mcpatcher/") || var5.startsWith("optifine/") || EmissiveTextures.isResourceLocation(var4)) {
            ITextureObject var6 = (ITextureObject)this.mapTextureObjects.get(var4);
            if (var6 instanceof AbstractTexture) {
               AbstractTexture var7 = (AbstractTexture)var6;
               var7.deleteGlTexture();
            }

            var3.remove();
         }
      }

      EmissiveTextures.reloadProperties();

      for(Object var9 : new HashSet(this.mapTextureObjects.entrySet())) {
         Map.Entry var10 = (Map.Entry)var9;
         this.loadTexture((ResourceLocation)var10.getKey(), (ITextureObject)var10.getValue());
      }

   }

   public void V() {
      boolean var10000 = y();
      Iterator var2 = (new HashSet(this.mapTextureObjects.entrySet())).iterator();
      boolean var1 = var10000;

      while(var2.hasNext()) {
         Object var3 = var2.next();
         Map.Entry var4 = (Map.Entry)var3;
         ResourceLocation var5 = (ResourceLocation)var4.getKey();
         ITextureObject var6 = (ITextureObject)var4.getValue();
         if (var6 instanceof LayeredColorMaskTexture) {
            this.loadTexture(var5, var6);
         }

         if (!var1) {
            break;
         }
      }

   }

   public ITextureObject k() {
      return this.C;
   }

   public ResourceLocation R() {
      return this.z;
   }

   public static boolean y() {
      return true;
   }
}
