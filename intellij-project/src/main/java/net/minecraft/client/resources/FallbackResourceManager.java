package net.minecraft.client.resources;

import com.google.common.collect.Lists;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FallbackResourceManager implements IResourceManager {
   public static final Logger logger = LogManager.getLogger();
   public final List resourcePacks = Lists.newArrayList();
   public final IMetadataSerializer frmMetadataSerializer;
   public static final String a = ".mcmeta";

   public FallbackResourceManager(IMetadataSerializer var1) {
      this.frmMetadataSerializer = var1;
   }

   public void addResourcePack(IResourcePack var1) {
      this.resourcePacks.add(var1);
   }

   public Set getResourceDomains() {
      return null;
   }

   public IResource getResource(ResourceLocation var1) throws IOException {
      IResourcePack var3 = null;
      ResourceLocation var4 = getLocationMcmeta(var1);
      int var5 = this.resourcePacks.size() - 1;
      if (var5 >= 0) {
         IResourcePack var6 = (IResourcePack)this.resourcePacks.get(var5);
         if (var3 == null && var6.resourceExists(var4)) {
            var3 = var6;
         }

         if (var6.resourceExists(var1)) {
            InputStream var7 = null;
            if (var3 != null) {
               var7 = this.getInputStream(var4, var3);
            }

            return new SimpleResource(var6.getPackName(), var1, this.getInputStream(var1, var6), var7, this.frmMetadataSerializer);
         }

         --var5;
      }

      throw new FileNotFoundException(var1.toString());
   }

   public InputStream getInputStream(ResourceLocation var1, IResourcePack var2) throws IOException {
      InputStream var3 = var2.getInputStream(var1);
      return (InputStream)(logger.isDebugEnabled() ? new FallbackResourceManager$InputStreamLeakedResourceLogger(var3, var1, var2.getPackName()) : var3);
   }

   public List getAllResources(ResourceLocation var1) throws IOException {
      ArrayList var3 = Lists.newArrayList();
      ResourceLocation var4 = getLocationMcmeta(var1);
      Iterator var5 = this.resourcePacks.iterator();
      if (var5.hasNext()) {
         IResourcePack var6 = (IResourcePack)var5.next();
         if (var6.resourceExists(var1)) {
            InputStream var7 = var6.resourceExists(var4) ? this.getInputStream(var4, var6) : null;
            var3.add(new SimpleResource(var6.getPackName(), var1, this.getInputStream(var1, var6), var7, this.frmMetadataSerializer));
         }
      }

      if (var3.isEmpty()) {
         throw new FileNotFoundException(var1.toString());
      } else {
         return var3;
      }
   }

   static ResourceLocation getLocationMcmeta(ResourceLocation var0) {
      String var10002 = var0.C();
      String var10003 = var0.getResourcePath();
      return new ResourceLocation(var10002, var10003 + ".mcmeta");
   }
}
