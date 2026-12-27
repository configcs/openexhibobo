package net.minecraft.client.resources;

import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements IReloadableResourceManager {
   public static final Logger logger = LogManager.getLogger();
   public static final Joiner joinerResourcePacks = Joiner.on(", ");
   public final Map domainResourceManagers = Maps.newHashMap();
   public final List reloadListeners = Lists.newArrayList();
   public final Set setResourceDomains = Sets.newLinkedHashSet();
   public final IMetadataSerializer rmMetadataSerializer;

   public SimpleReloadableResourceManager(IMetadataSerializer var1) {
      this.rmMetadataSerializer = var1;
   }

   public void reloadResourcePack(IResourcePack var1) {
      Iterator var3 = var1.getResourceDomains().iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();
         this.setResourceDomains.add(var4);
         FallbackResourceManager var5 = (FallbackResourceManager)this.domainResourceManagers.get(var4);
         if (var5 == null) {
            var5 = new FallbackResourceManager(this.rmMetadataSerializer);
            this.domainResourceManagers.put(var4, var5);
         }

         var5.addResourcePack(var1);
      }

   }

   public Set getResourceDomains() {
      return this.setResourceDomains;
   }

   public IResource getResource(ResourceLocation var1) throws IOException {
      IResourceManager var2 = (IResourceManager)this.domainResourceManagers.get(var1.C());
      if (var2 != null) {
         return var2.getResource(var1);
      } else {
         throw new FileNotFoundException(var1.toString());
      }
   }

   public List getAllResources(ResourceLocation var1) throws IOException {
      IResourceManager var2 = (IResourceManager)this.domainResourceManagers.get(var1.C());
      if (var2 != null) {
         return var2.getAllResources(var1);
      } else {
         throw new FileNotFoundException(var1.toString());
      }
   }

   public void clearResources() {
      this.domainResourceManagers.clear();
      this.setResourceDomains.clear();
   }

   public void reloadResources(List var1) {
      this.clearResources();
      logger.info("Reloading ResourceManager: " + joinerResourcePacks.join(Iterables.transform(var1, new SimpleReloadableResourceManager$1(this))));
      Iterator var3 = var1.iterator();
      if (var3.hasNext()) {
         IResourcePack var4 = (IResourcePack)var3.next();
         this.reloadResourcePack(var4);
      }

      this.notifyReloadListeners();
   }

   public void registerReloadListener(IResourceManagerReloadListener var1) {
      this.reloadListeners.add(var1);
      var1.onResourceManagerReload(this);
   }

   public void notifyReloadListeners() {
      Iterator var2 = this.reloadListeners.iterator();
      if (var2.hasNext()) {
         IResourceManagerReloadListener var3 = (IResourceManagerReloadListener)var2.next();
         var3.onResourceManagerReload(this);
      }

   }
}
