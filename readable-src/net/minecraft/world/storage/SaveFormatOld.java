package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveFormatOld implements ISaveFormat {
   public static final Logger logger = LogManager.getLogger();
   public final File savesDirectory;
   public static final long c = 500L;

   public SaveFormatOld(File var1) {
      if (!var1.exists()) {
         var1.mkdirs();
      }

      this.savesDirectory = var1;
   }

   public String getName() {
      return "Old Format";
   }

   public List getSaveList() throws AnvilConverterException {
      ArrayList var2 = Lists.newArrayList();

      for(int var3 = 0; var3 < 5; ++var3) {
         String var4 = "World" + (var3 + 1);
         WorldInfo var5 = this.getWorldInfo(var4);
         if (var5 != null) {
            var2.add(new SaveFormatComparator(var4, "", var5.getLastTimePlayed(), var5.getSizeOnDisk(), var5.getGameType(), false, var5.isHardcoreModeEnabled(), var5.areCommandsAllowed()));
         }
      }

      return var2;
   }

   public void flushCache() {
   }

   public WorldInfo getWorldInfo(String var1) {
      File var2 = new File(this.savesDirectory, var1);
      if (!var2.exists()) {
         return null;
      } else {
         File var3 = new File(var2, "level.dat");
         if (var3.exists()) {
            try {
               NBTTagCompound var9 = CompressedStreamTools.readCompressed(new FileInputStream(var3));
               NBTTagCompound var10 = var9.getCompoundTag("Data");
               return new WorldInfo(var10);
            } catch (Exception var7) {
               logger.error("Exception reading " + String.valueOf(var3), var7);
            }
         }

         var3 = new File(var2, "level.dat_old");
         if (var3.exists()) {
            try {
               NBTTagCompound var4 = CompressedStreamTools.readCompressed(new FileInputStream(var3));
               NBTTagCompound var5 = var4.getCompoundTag("Data");
               return new WorldInfo(var5);
            } catch (Exception var6) {
               logger.error("Exception reading " + String.valueOf(var3), var6);
            }
         }

         return null;
      }
   }

   public void renameWorld(String var1, String var2) {
      File var3 = new File(this.savesDirectory, var1);
      if (var3.exists()) {
         File var4 = new File(var3, "level.dat");
         if (var4.exists()) {
            try {
               NBTTagCompound var5 = CompressedStreamTools.readCompressed(new FileInputStream(var4));
               NBTTagCompound var6 = var5.getCompoundTag("Data");
               var6.setString("LevelName", var2);
               CompressedStreamTools.writeCompressed(var5, new FileOutputStream(var4));
            } catch (Exception var7) {
               var7.printStackTrace();
            }
         }
      }

   }

   public boolean isNewLevelIdAcceptable(String var1) {
      File var2 = new File(this.savesDirectory, var1);
      if (var2.exists()) {
         return false;
      } else {
         try {
            var2.mkdir();
            var2.delete();
            return true;
         } catch (Throwable var4) {
            logger.warn("Couldn't make new level", var4);
            return false;
         }
      }
   }

   public boolean deleteWorldDirectory(String var1) {
      File var3 = new File(this.savesDirectory, var1);
      if (!var3.exists()) {
         return true;
      } else {
         logger.info("Deleting level " + var1);
         int var4 = 1;
         if (var4 <= 5) {
            logger.info("Attempt " + var4 + "...");
            if (deleteFiles(var3.listFiles())) {
            }

            logger.warn("Unsuccessful in deleting contents.");
            if (var4 < 5) {
               try {
                  Thread.sleep(c);
               } catch (InterruptedException var6) {
               }
            }

            ++var4;
         }

         return var3.delete();
      }
   }

   public static boolean deleteFiles(File[] var0) {
      for(int var2 = 0; var2 < var0.length; ++var2) {
         File var3 = var0[var2];
         logger.debug("Deleting " + String.valueOf(var3));
         if (var3.isDirectory() && !deleteFiles(var3.listFiles())) {
            logger.warn("Couldn't delete directory " + String.valueOf(var3));
            return false;
         }

         if (!var3.delete()) {
            logger.warn("Couldn't delete file " + String.valueOf(var3));
            return false;
         }
      }

      return true;
   }

   public ISaveHandler getSaveLoader(String var1, boolean var2) {
      return new SaveHandler(this.savesDirectory, var1, var2);
   }

   public boolean isConvertible(String var1) {
      return false;
   }

   public boolean isOldMapFormat(String var1) {
      return false;
   }

   public boolean convertMapFormat(String var1, IProgressUpdate var2) {
      return false;
   }

   public boolean canLoadWorld(String var1) {
      File var2 = new File(this.savesDirectory, var1);
      return var2.isDirectory();
   }
}
