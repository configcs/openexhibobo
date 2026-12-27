package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Rotations;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.commons.lang3.ObjectUtils;

public class DataWatcher {
   public final Entity owner;
   public boolean isBlank = true;
   public static final Map dataTypes = Maps.newHashMap();
   public final Map watchedObjects = Maps.newHashMap();
   public boolean objectChanged;
   public ReadWriteLock lock = new ReentrantReadWriteLock();
   public BiomeGenBase E;
   public BlockPos t;

   public DataWatcher(Entity var1) {
      this.E = BiomeGenBase.plains;
      this.t = BlockPos.ORIGIN;
      this.owner = var1;
   }

   public void addObject(int var1, Object var2) {
      Integer var3 = (Integer)dataTypes.get(var2.getClass());
      if (var3 == null) {
         throw new IllegalArgumentException("Unknown data type: " + String.valueOf(var2.getClass()));
      } else if (var1 > 31) {
         throw new IllegalArgumentException("Data value id is too big with " + var1 + "! (Max is 31)");
      } else if (this.watchedObjects.containsKey(var1)) {
         throw new IllegalArgumentException("Duplicate id value for " + var1 + "!");
      } else {
         DataWatcher$WatchableObject var4 = new DataWatcher$WatchableObject(var3, var1, var2);
         this.lock.writeLock().lock();
         this.watchedObjects.put(var1, var4);
         this.lock.writeLock().unlock();
         this.isBlank = false;
      }
   }

   public void addObjectByDataType(int var1, int var2) {
      DataWatcher$WatchableObject var3 = new DataWatcher$WatchableObject(var2, var1, (Object)null);
      this.lock.writeLock().lock();
      this.watchedObjects.put(var1, var3);
      this.lock.writeLock().unlock();
      this.isBlank = false;
   }

   public byte getWatchableObjectByte(int var1) {
      return (Byte)this.getWatchedObject(var1).getObject();
   }

   public short getWatchableObjectShort(int var1) {
      return (Short)this.getWatchedObject(var1).getObject();
   }

   public int getWatchableObjectInt(int var1) {
      return (Integer)this.getWatchedObject(var1).getObject();
   }

   public float getWatchableObjectFloat(int var1) {
      return (Float)this.getWatchedObject(var1).getObject();
   }

   public String getWatchableObjectString(int var1) {
      return (String)this.getWatchedObject(var1).getObject();
   }

   public ItemStack getWatchableObjectItemStack(int var1) {
      return (ItemStack)this.getWatchedObject(var1).getObject();
   }

   public DataWatcher$WatchableObject getWatchedObject(int var1) {
      this.lock.readLock().lock();

      DataWatcher$WatchableObject var2;
      try {
         var2 = (DataWatcher$WatchableObject)this.watchedObjects.get(var1);
      } catch (Throwable var6) {
         CrashReport var4 = CrashReport.makeCrashReport(var6, "Getting synched entity data");
         CrashReportCategory var5 = var4.makeCategory("Synched entity data");
         var5.addCrashSection("Data ID", var1);
         throw new ReportedException(var4);
      }

      this.lock.readLock().unlock();
      return var2;
   }

   public Rotations getWatchableObjectRotations(int var1) {
      return (Rotations)this.getWatchedObject(var1).getObject();
   }

   public void updateObject(int var1, Object var2) {
      DataWatcher$WatchableObject var3 = this.getWatchedObject(var1);
      if (ObjectUtils.notEqual(var2, var3.getObject())) {
         var3.setObject(var2);
         this.owner.onDataWatcherUpdate(var1);
         var3.setWatched(true);
         this.objectChanged = true;
      }

   }

   public void setObjectWatched(int var1) {
      this.getWatchedObject(var1).watched = true;
      this.objectChanged = true;
   }

   public boolean hasObjectChanged() {
      return this.objectChanged;
   }

   public static void writeWatchedListToPacketBuffer(List var0, PacketBuffer var1) throws IOException {
      if (var0 != null) {
         for(DataWatcher$WatchableObject var4 : client.util.DecompilerRuntime.<DataWatcher$WatchableObject>asIterable(var0)) {
            writeWatchableObjectToPacketBuffer(var1, var4);
         }
      }

      var1.writeByte(127);
   }

   public List getChanged() {
      ArrayList var2 = null;
      if (this.objectChanged) {
         this.lock.readLock().lock();

         for(DataWatcher$WatchableObject var4 : client.util.DecompilerRuntime.<DataWatcher$WatchableObject>asIterable(this.watchedObjects.values())) {
            if (var4.isWatched()) {
               var4.setWatched(false);
               if (var2 == null) {
                  var2 = Lists.newArrayList();
               }

               var2.add(var4);
            }
         }

         this.lock.readLock().unlock();
      }

      this.objectChanged = false;
      return var2;
   }

   public void writeTo(PacketBuffer var1) throws IOException {
      this.lock.readLock().lock();

      for(DataWatcher$WatchableObject var4 : client.util.DecompilerRuntime.<DataWatcher$WatchableObject>asIterable(this.watchedObjects.values())) {
         writeWatchableObjectToPacketBuffer(var1, var4);
      }

      this.lock.readLock().unlock();
      var1.writeByte(127);
   }

   public List e() {
      ArrayList var2 = null;
      this.lock.readLock().lock();

      for(DataWatcher$WatchableObject var4 : client.util.DecompilerRuntime.<DataWatcher$WatchableObject>asIterable(this.watchedObjects.values())) {
         if (var2 == null) {
            var2 = Lists.newArrayList();
         }

         var2.add(var4);
      }

      this.lock.readLock().unlock();
      return var2;
   }

   public static void writeWatchableObjectToPacketBuffer(PacketBuffer var0, DataWatcher$WatchableObject var1) throws IOException {
      int var3 = (var1.M() << 5 | var1.j() & 31) & 255;
      var0.writeByte(var3);
      switch (var1.M()) {
         case 0:
            var0.writeByte((Byte)var1.getObject());
            break;
         case 1:
            var0.writeShort((Short)var1.getObject());
            break;
         case 2:
            var0.writeInt((Integer)var1.getObject());
            break;
         case 3:
            var0.writeFloat((Float)var1.getObject());
            break;
         case 4:
            var0.writeString((String)var1.getObject());
            break;
         case 5:
            ItemStack var4 = (ItemStack)var1.getObject();
            var0.writeItemStackToBuffer(var4);
            break;
         case 6:
            BlockPos var5 = (BlockPos)var1.getObject();
            var0.writeInt(var5.getX());
            var0.writeInt(var5.getY());
            var0.writeInt(var5.getZ());
            break;
         case 7:
            Rotations var6 = (Rotations)var1.getObject();
            var0.writeFloat(var6.getX());
            var0.writeFloat(var6.getY());
            var0.writeFloat(var6.getZ());
      }

   }

   public static List readWatchedListFromPacketBuffer(PacketBuffer var0) throws IOException {
      ArrayList var2 = null;

      for(byte var3 = var0.readByte(); var3 != 127; var3 = var0.readByte()) {
         if (var2 == null) {
            var2 = Lists.newArrayList();
         }

         int var4 = (var3 & 224) >> 5;
         int var5 = var3 & 31;
         DataWatcher$WatchableObject var6 = null;
         switch (var4) {
            case 0:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readByte());
               break;
            case 1:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readShort());
               break;
            case 2:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readInt());
               break;
            case 3:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readFloat());
               break;
            case 4:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readStringFromBuffer(32767));
               break;
            case 5:
               var6 = new DataWatcher$WatchableObject(var4, var5, var0.readItemStackFromBuffer());
               break;
            case 6:
               int var7 = var0.readInt();
               int var8 = var0.readInt();
               int var9 = var0.readInt();
               var6 = new DataWatcher$WatchableObject(var4, var5, new BlockPos(var7, var8, var9));
               break;
            case 7:
               float var10 = var0.readFloat();
               float var11 = var0.readFloat();
               float var12 = var0.readFloat();
               var6 = new DataWatcher$WatchableObject(var4, var5, new Rotations(var10, var11, var12));
         }

         var2.add(var6);
      }

      return var2;
   }

   public void updateWatchedObjectsFromList(List var1) {
      this.lock.writeLock().lock();

      for(DataWatcher$WatchableObject var4 : client.util.DecompilerRuntime.<DataWatcher$WatchableObject>asIterable(var1)) {
         DataWatcher$WatchableObject var5 = (DataWatcher$WatchableObject)this.watchedObjects.get(var4.j());
         if (var5 != null) {
            var5.setObject(var4.getObject());
            this.owner.onDataWatcherUpdate(var4.j());
         }
      }

      this.lock.writeLock().unlock();
      this.objectChanged = true;
   }

   public boolean getIsBlank() {
      return this.isBlank;
   }

   public void N() {
      this.objectChanged = false;
   }

   static {
      dataTypes.put(Byte.class, 0);
      dataTypes.put(Short.class, 1);
      dataTypes.put(Integer.class, 2);
      dataTypes.put(Float.class, 3);
      dataTypes.put(String.class, 4);
      dataTypes.put(ItemStack.class, 5);
      dataTypes.put(BlockPos.class, 6);
      dataTypes.put(Rotations.class, 7);
   }
}
