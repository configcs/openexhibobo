package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.world.WorldSavedData;

public class MapStorage {
   public ISaveHandler saveHandler;
   public Map loadedDataMap = Maps.newHashMap();
   public List loadedDataList = Lists.newArrayList();
   public Map idCounts = Maps.newHashMap();

   public MapStorage(ISaveHandler var1) {
      this.saveHandler = var1;
      this.loadIdCounts();
   }

   public WorldSavedData loadData(Class var1, String var2) {
      WorldSavedData var3 = (WorldSavedData)this.loadedDataMap.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         if (this.saveHandler != null) {
            try {
               File var4 = this.saveHandler.getMapFileFromName(var2);
               if (var4 != null && var4.exists()) {
                  try {
                     var3 = (WorldSavedData)var1.getConstructor(String.class).newInstance(var2);
                  } catch (Exception var7) {
                     throw new RuntimeException("Failed to instantiate " + var1.toString(), var7);
                  }

                  FileInputStream var5 = new FileInputStream(var4);
                  NBTTagCompound var6 = CompressedStreamTools.readCompressed(var5);
                  var5.close();
                  var3.readFromNBT(var6.getCompoundTag("data"));
               }
            } catch (Exception var8) {
               var8.printStackTrace();
            }
         }

         if (var3 != null) {
            this.loadedDataMap.put(var2, var3);
            this.loadedDataList.add(var3);
         }

         return var3;
      }
   }

   public void setData(String var1, WorldSavedData var2) {
      if (this.loadedDataMap.containsKey(var1)) {
         this.loadedDataList.remove(this.loadedDataMap.remove(var1));
      }

      this.loadedDataMap.put(var1, var2);
      this.loadedDataList.add(var2);
   }

   public void saveAllData() {
      for(int var2 = 0; var2 < this.loadedDataList.size(); ++var2) {
         WorldSavedData var3 = (WorldSavedData)this.loadedDataList.get(var2);
         if (var3.isDirty()) {
            this.saveData(var3);
            var3.setDirty(false);
         }
      }

   }

   public void saveData(WorldSavedData var1) {
      if (this.saveHandler != null) {
         try {
            File var2 = this.saveHandler.getMapFileFromName(var1.mapName);
            if (var2 != null) {
               NBTTagCompound var3 = new NBTTagCompound();
               var1.writeToNBT(var3);
               NBTTagCompound var4 = new NBTTagCompound();
               var4.setTag("data", var3);
               FileOutputStream var5 = new FileOutputStream(var2);
               CompressedStreamTools.writeCompressed(var4, var5);
               var5.close();
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      }

   }

   public void loadIdCounts() {
      try {
         this.idCounts.clear();
         if (this.saveHandler == null) {
            return;
         }

         File var2 = this.saveHandler.getMapFileFromName("idcounts");
         if (var2 != null && var2.exists()) {
            DataInputStream var3 = new DataInputStream(new FileInputStream(var2));
            NBTTagCompound var4 = CompressedStreamTools.read(var3);
            var3.close();

            for(String var6 : client.util.DecompilerRuntime.<String>asIterable(var4.getKeySet())) {
               NBTBase var7 = var4.getTag(var6);
               if (var7 instanceof NBTTagShort) {
                  NBTTagShort var8 = (NBTTagShort)var7;
                  short var9 = var8.getShort();
                  this.idCounts.put(var6, var9);
               }
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
      }

   }

   public int getUniqueDataId(String var1) {
      Short var3 = (Short)this.idCounts.get(var1);
      if (var3 == null) {
         var3 = 0;
      } else {
         var3 = (short)(var3 + 1);
      }

      this.idCounts.put(var1, var3);
      if (this.saveHandler == null) {
         return var3;
      } else {
         try {
            File var4 = this.saveHandler.getMapFileFromName("idcounts");
            if (var4 != null) {
               NBTTagCompound var5 = new NBTTagCompound();

               for(String var7 : client.util.DecompilerRuntime.<String>asIterable(this.idCounts.keySet())) {
                  short var8 = (Short)this.idCounts.get(var7);
                  var5.setShort(var7, var8);
               }

               DataOutputStream var11 = new DataOutputStream(new FileOutputStream(var4));
               CompressedStreamTools.write(var5, (DataOutput)var11);
               var11.close();
            }
         } catch (Exception var9) {
            var9.printStackTrace();
         }

         return var3;
      }
   }
}
