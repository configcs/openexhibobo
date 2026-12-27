package net.minecraft.client.resources;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenWorking;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.HttpUtil;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.comparator.LastModifiedFileComparator;
import org.apache.commons.io.filefilter.IOFileFilter;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePackRepository {
   public static final Logger logger = LogManager.getLogger();
   public static final FileFilter resourcePackFilter = new ResourcePackRepository$1();
   public final File dirResourcepacks;
   public final IResourcePack rprDefaultResourcePack;
   public final File dirServerResourcepacks;
   public final IMetadataSerializer rprMetadataSerializer;
   public IResourcePack resourcePackInstance;
   public final ReentrantLock lock = new ReentrantLock();
   public ListenableFuture downloadingPacks;
   public List repositoryEntriesAll = Lists.newArrayList();
   public List repositoryEntries = Lists.newArrayList();
   public static final long b = -8457619487215058944L;

   public ResourcePackRepository(File var1, File var2, IResourcePack var3, IMetadataSerializer var4, GameSettings var5) {
      this.dirResourcepacks = var1;
      this.dirServerResourcepacks = var2;
      this.rprDefaultResourcePack = var3;
      this.rprMetadataSerializer = var4;
      this.fixDirResourcepacks();
      this.updateRepositoryEntriesAll();
      Iterator var7 = var5.resourcePacks.iterator();
      if (var7.hasNext()) {
         String var8 = (String)var7.next();
         Iterator var9 = this.repositoryEntriesAll.iterator();
         if (var9.hasNext()) {
            ResourcePackRepository$Entry var10 = (ResourcePackRepository$Entry)var9.next();
            if (var10.getResourcePackName().equals(var8)) {
               if (var10.w() == 1 || var5.incompatibleResourcePacks.contains(var10.getResourcePackName())) {
                  this.repositoryEntries.add(var10);
               }

               var7.remove();
               logger.warn("Removed selected resource pack {} because it's no longer compatible", new Object[]{var10.getResourcePackName()});
            }
         }
      }

   }

   public void fixDirResourcepacks() {
      if (this.dirResourcepacks.exists()) {
         if (this.dirResourcepacks.isDirectory() || this.dirResourcepacks.delete() && this.dirResourcepacks.mkdirs()) {
            return;
         }

         logger.warn("Unable to recreate resourcepack folder, it exists but is not a directory: " + String.valueOf(this.dirResourcepacks));
      }

      if (!this.dirResourcepacks.mkdirs()) {
         logger.warn("Unable to create resourcepack folder: " + String.valueOf(this.dirResourcepacks));
      }

   }

   public List getResourcePackFiles() {
      return this.dirResourcepacks.isDirectory() ? Arrays.asList(this.dirResourcepacks.listFiles(resourcePackFilter)) : Collections.emptyList();
   }

   public void updateRepositoryEntriesAll() {
      ArrayList var2 = Lists.newArrayList();
      Iterator var3 = this.getResourcePackFiles().iterator();
      if (var3.hasNext()) {
         label25: {
            File var4 = (File)var3.next();
            ResourcePackRepository$Entry var5 = new ResourcePackRepository$Entry(this, var4);
            if (!this.repositoryEntriesAll.contains(var5)) {
               try {
                  var5.updateResourcePack();
                  var2.add(var5);
                  break label25;
               } catch (Exception var7) {
                  var2.remove(var5);
               }
            }

            int var6 = this.repositoryEntriesAll.indexOf(var5);
            if (var6 > -1 && var6 < this.repositoryEntriesAll.size()) {
               var2.add((ResourcePackRepository$Entry)this.repositoryEntriesAll.get(var6));
            }
         }
      }

      this.repositoryEntriesAll.removeAll(var2);
      var3 = this.repositoryEntriesAll.iterator();
      if (var3.hasNext()) {
         ResourcePackRepository$Entry var9 = (ResourcePackRepository$Entry)var3.next();
         var9.closeResourcePack();
      }

      this.repositoryEntriesAll = var2;
   }

   public List getRepositoryEntriesAll() {
      return ImmutableList.copyOf(this.repositoryEntriesAll);
   }

   public List getRepositoryEntries() {
      return ImmutableList.copyOf(this.repositoryEntries);
   }

   public void setRepositories(List var1) {
      this.repositoryEntries.clear();
      this.repositoryEntries.addAll(var1);
   }

   public File getDirResourcepacks() {
      return this.dirResourcepacks;
   }

   public ListenableFuture downloadResourcePack(String var1, String var2) {
      if (var2.matches("^[a-f0-9]{40}$")) {
         ;
      }

      String var4 = "legacy";
      File var5 = new File(this.dirServerResourcepacks, var4);
      this.lock.lock();

      try {
         this.clearResourcePack();
         if (var5.exists() && var2.length() == 40) {
            try {
               String var6 = Hashing.sha1().hashBytes(Files.toByteArray(var5)).toString();
               if (var6.equals(var2)) {
                  ListenableFuture var22 = this.setResourcePackInstance(var5);
                  ListenableFuture var23 = var22;
                  return var23;
               }

               Logger var10000 = logger;
               String var16 = String.valueOf(var5);
               var10000.warn("File " + var16 + " had wrong hash (expected " + var2 + ", found " + var6 + "). Deleting it.");
               FileUtils.deleteQuietly(var5);
            } catch (IOException var19) {
               logger.warn("File " + String.valueOf(var5) + " couldn't be hashed. Deleting it.", var19);
               FileUtils.deleteQuietly(var5);
            }
         }

         this.deleteOldServerResourcesPacks();
         GuiScreenWorking var21 = new GuiScreenWorking();
         Map var7 = Minecraft.getSessionInfo();
         Minecraft var8 = Minecraft.getMinecraft();
         Futures.getUnchecked(var8.addScheduledTask((Runnable)(new ResourcePackRepository$2(this, var8, var21))));
         SettableFuture var9 = SettableFuture.create();
         this.downloadingPacks = HttpUtil.downloadResourcePack(var5, var1, var7, (int)b, var21, var8.getProxy());
         Futures.addCallback(this.downloadingPacks, new ResourcePackRepository$3(this, var5, var9));
         ListenableFuture var10 = this.downloadingPacks;
         ListenableFuture var12 = var10;
         return var12;
      } finally {
         this.lock.unlock();
      }
   }

   public void deleteOldServerResourcesPacks() {
      ArrayList var2 = Lists.newArrayList(FileUtils.listFiles(this.dirServerResourcepacks, TrueFileFilter.TRUE, (IOFileFilter)null));
      Collections.sort(var2, LastModifiedFileComparator.LASTMODIFIED_REVERSE);
      int var3 = 0;
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         File var5 = (File)var4.next();
         if (var3++ >= 10) {
            logger.info("Deleting old server resource pack " + var5.getName());
            FileUtils.deleteQuietly(var5);
         }
      }

   }

   public ListenableFuture setResourcePackInstance(File var1) {
      this.resourcePackInstance = new FileResourcePack(var1);
      return Minecraft.getMinecraft().scheduleResourcesRefresh();
   }

   public IResourcePack getResourcePackInstance() {
      return this.resourcePackInstance;
   }

   public void clearResourcePack() {
      this.lock.lock();

      try {
         if (this.downloadingPacks != null) {
            this.downloadingPacks.cancel(true);
         }

         this.downloadingPacks = null;
         if (this.resourcePackInstance != null) {
            this.resourcePackInstance = null;
            Minecraft.getMinecraft().scheduleResourcesRefresh();
         }
      } finally {
         this.lock.unlock();
      }

   }
}
