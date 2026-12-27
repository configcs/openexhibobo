package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.SaveFormatOld;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilSaveConverter extends SaveFormatOld {
   public static final Logger logger = LogManager.getLogger();

   public AnvilSaveConverter(File var1) {
      super(var1);
   }

   public String getName() {
      return "Anvil";
   }

   public List getSaveList() throws AnvilConverterException {
      if (this.savesDirectory != null && this.savesDirectory.exists() && this.savesDirectory.isDirectory()) {
         ArrayList var2 = Lists.newArrayList();
         File[] var3 = this.savesDirectory.listFiles();

         for(File var7 : var3) {
            if (var7.isDirectory()) {
               String var8 = var7.getName();
               WorldInfo var9 = this.getWorldInfo(var8);
               if (var9 != null && (var9.O() == 19132 || var9.O() == 19133)) {
                  boolean var10 = var9.O() != this.getSaveVersion();
                  String var11 = var9.getWorldName();
                  if (StringUtils.isEmpty(var11)) {
                     var11 = var8;
                  }

                  long var12 = 0L;
                  var2.add(new SaveFormatComparator(var8, var11, var9.getLastTimePlayed(), var12, var9.getGameType(), var10, var9.isHardcoreModeEnabled(), var9.areCommandsAllowed()));
               }
            }
         }

         return var2;
      } else {
         throw new AnvilConverterException("Unable to read or access folder where game worlds are saved!");
      }
   }

   public int getSaveVersion() {
      return 19133;
   }

   public void flushCache() {
      RegionFileCache.clearRegionFileReferences();
   }

   public ISaveHandler getSaveLoader(String var1, boolean var2) {
      return new AnvilSaveHandler(this.savesDirectory, var1, var2);
   }

   public boolean isConvertible(String var1) {
      WorldInfo var2 = this.getWorldInfo(var1);
      return var2 != null && var2.O() == 19132;
   }

   public boolean isOldMapFormat(String var1) {
      WorldInfo var2 = this.getWorldInfo(var1);
      return var2 != null && var2.O() != this.getSaveVersion();
   }

   public boolean convertMapFormat(String var1, IProgressUpdate var2) {
      var2.setLoadingProgress(0);
      ArrayList var4 = Lists.newArrayList();
      ArrayList var5 = Lists.newArrayList();
      ArrayList var6 = Lists.newArrayList();
      File var7 = new File(this.savesDirectory, var1);
      File var8 = new File(var7, "DIM-1");
      File var9 = new File(var7, "DIM1");
      logger.info("Scanning folders...");
      this.addRegionFilesToCollection(var7, var4);
      if (var8.exists()) {
         this.addRegionFilesToCollection(var8, var5);
      }

      if (var9.exists()) {
         this.addRegionFilesToCollection(var9, var6);
      }

      int var10 = var4.size() + var5.size() + var6.size();
      logger.info("Total conversion count is " + var10);
      WorldInfo var11 = this.getWorldInfo(var1);
      Object var12 = null;
      if (var11.getTerrainType() == WorldType.FLAT) {
         var12 = new WorldChunkManagerHell(BiomeGenBase.plains, 0.5F);
      } else {
         var12 = new WorldChunkManager(var11.getSeed(), var11.getTerrainType(), var11.getGeneratorOptions());
      }

      this.convertFile(new File(var7, "region"), var4, (WorldChunkManager)var12, 0, var10, var2);
      this.convertFile(new File(var8, "region"), var5, new WorldChunkManagerHell(BiomeGenBase.hell, 0.0F), var4.size(), var10, var2);
      this.convertFile(new File(var9, "region"), var6, new WorldChunkManagerHell(BiomeGenBase.sky, 0.0F), var4.size() + var5.size(), var10, var2);
      var11.Y(19133);
      if (var11.getTerrainType() == WorldType.DEFAULT_1_1) {
         var11.setTerrainType(WorldType.DEFAULT);
      }

      this.createFile(var1);
      ISaveHandler var13 = this.getSaveLoader(var1, false);
      var13.saveWorldInfo(var11);
      return true;
   }

   public void createFile(String var1) {
      File var3 = new File(this.savesDirectory, var1);
      if (!var3.exists()) {
         logger.warn("Unable to create level.dat_mcr backup");
      } else {
         File var4 = new File(var3, "level.dat");
         if (!var4.exists()) {
            logger.warn("Unable to create level.dat_mcr backup");
         } else {
            File var5 = new File(var3, "level.dat_mcr");
            if (!var4.renameTo(var5)) {
               logger.warn("Unable to create level.dat_mcr backup");
            }
         }
      }

   }

   public void convertFile(File var1, Iterable var2, WorldChunkManager var3, int var4, int var5, IProgressUpdate var6) {
      for(File var9 : client.util.DecompilerRuntime.<File>asIterable(var2)) {
         this.convertChunks(var1, var9, var3, var4, var5, var6);
         ++var4;
         int var10 = (int)Math.round((double)100.0F * (double)var4 / (double)var5);
         var6.setLoadingProgress(var10);
      }

   }

   public void convertChunks(File var1, File var2, WorldChunkManager var3, int var4, int var5, IProgressUpdate var6) {
      try {
         String var8 = var2.getName();
         RegionFile var9 = new RegionFile(var2);
         String var10005 = var8.substring(0, var8.length() - ".mcr".length());
         RegionFile var10 = new RegionFile(new File(var1, var10005 + ".mca"));

         for(int var11 = 0; var11 < 32; ++var11) {
            for(int var12 = 0; var12 < 32; ++var12) {
               if (var9.isChunkSaved(var11, var12) && !var10.isChunkSaved(var11, var12)) {
                  DataInputStream var13 = var9.getChunkDataInputStream(var11, var12);
                  if (var13 == null) {
                     logger.warn("Failed to fetch input stream");
                  } else {
                     NBTTagCompound var14 = CompressedStreamTools.read(var13);
                     var13.close();
                     NBTTagCompound var15 = var14.getCompoundTag("Level");
                     ChunkLoader$AnvilConverterData var16 = ChunkLoader.load(var15);
                     NBTTagCompound var17 = new NBTTagCompound();
                     NBTTagCompound var18 = new NBTTagCompound();
                     var17.setTag("Level", var18);
                     ChunkLoader.convertToAnvilFormat(var16, var18, var3);
                     DataOutputStream var19 = var10.getChunkDataOutputStream(var11, var12);
                     CompressedStreamTools.write(var17, (DataOutput)var19);
                     var19.close();
                  }
               }
            }

            int var21 = (int)Math.round((double)100.0F * (double)(var4 * 1024) / (double)(var5 * 1024));
            int var22 = (int)Math.round((double)100.0F * (double)((var11 + 1) * 32 + var4 * 1024) / (double)(var5 * 1024));
            if (var22 > var21) {
               var6.setLoadingProgress(var22);
            }
         }

         var9.close();
         var10.close();
      } catch (IOException var20) {
         var20.printStackTrace();
      }

   }

   public void addRegionFilesToCollection(File var1, Collection var2) {
      File var3 = new File(var1, "region");
      File[] var4 = var3.listFiles(new AnvilSaveConverter$1(this));
      if (var4 != null) {
         Collections.addAll(var2, var4);
      }

   }
}
