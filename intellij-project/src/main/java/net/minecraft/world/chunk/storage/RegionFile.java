package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.server.MinecraftServer;

public class RegionFile {
   public static final byte[] emptySector = new byte[4096];
   public final File fileName;
   public RandomAccessFile dataFile;
   public final int[] offsets = new int[1024];
   public final int[] chunkTimestamps = new int[1024];
   public List sectorFree;
   public int sizeDelta;
   public long lastModified;
   public static final String a = "rw";

   public RegionFile(File var1) {
      this.fileName = var1;
      this.sizeDelta = 0;

      try {
         if (var1.exists()) {
            this.lastModified = var1.lastModified();
         }

         this.dataFile = new RandomAccessFile(var1, "rw");
         if (this.dataFile.length() < 4096L) {
            for(int var3 = 0; var3 < 1024; ++var3) {
               this.dataFile.writeInt(0);
            }

            for(int var8 = 0; var8 < 1024; ++var8) {
               this.dataFile.writeInt(0);
            }

            this.sizeDelta += 8192;
         }

         if ((this.dataFile.length() & 4095L) != 0L) {
            for(int var9 = 0; (long)var9 < (this.dataFile.length() & 4095L); ++var9) {
               this.dataFile.write(0);
            }
         }

         int var10 = (int)this.dataFile.length() / 4096;
         this.sectorFree = Lists.newArrayListWithCapacity(var10);

         for(int var4 = 0; var4 < var10; ++var4) {
            this.sectorFree.add(true);
         }

         this.sectorFree.set(0, false);
         this.sectorFree.set(1, false);
         this.dataFile.seek(0L);

         for(int var11 = 0; var11 < 1024; ++var11) {
            int var5 = this.dataFile.readInt();
            this.offsets[var11] = var5;
            if (var5 != 0 && (var5 >> 8) + (var5 & 255) <= this.sectorFree.size()) {
               for(int var6 = 0; var6 < (var5 & 255); ++var6) {
                  this.sectorFree.set((var5 >> 8) + var6, false);
               }
            }
         }

         for(int var12 = 0; var12 < 1024; ++var12) {
            int var13 = this.dataFile.readInt();
            this.chunkTimestamps[var12] = var13;
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }

   }

   public synchronized DataInputStream getChunkDataInputStream(int var1, int var2) {
      if (this.outOfBounds(var1, var2)) {
         return null;
      } else {
         try {
            int var3 = this.getOffset(var1, var2);
            if (var3 == 0) {
               return null;
            } else {
               int var4 = var3 >> 8;
               int var5 = var3 & 255;
               if (var4 + var5 > this.sectorFree.size()) {
                  return null;
               } else {
                  this.dataFile.seek((long)(var4 * 4096));
                  int var6 = this.dataFile.readInt();
                  if (var6 > 4096 * var5) {
                     return null;
                  } else if (var6 <= 0) {
                     return null;
                  } else {
                     byte var7 = this.dataFile.readByte();
                     if (var7 == 1) {
                        byte[] var10 = new byte[var6 - 1];
                        this.dataFile.read(var10);
                        return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var10))));
                     } else if (var7 == 2) {
                        byte[] var8 = new byte[var6 - 1];
                        this.dataFile.read(var8);
                        return new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(var8))));
                     } else {
                        return null;
                     }
                  }
               }
            }
         } catch (IOException var9) {
            return null;
         }
      }
   }

   public DataOutputStream getChunkDataOutputStream(int var1, int var2) {
      return this.outOfBounds(var1, var2) ? null : new DataOutputStream(new DeflaterOutputStream(new RegionFile$ChunkBuffer(this, var1, var2)));
   }

   public synchronized void write(int var1, int var2, byte[] var3, int var4) {
      try {
         int var6 = this.getOffset(var1, var2);
         int var7 = var6 >> 8;
         int var8 = var6 & 255;
         int var9 = (var4 + 5) / 4096 + 1;
         if (var9 >= 256) {
            return;
         }

         if (var7 != 0 && var8 == var9) {
            this.write(var7, var3, var4);
         } else {
            for(int var10 = 0; var10 < var8; ++var10) {
               this.sectorFree.set(var7 + var10, true);
            }

            int var16 = this.sectorFree.indexOf(true);
            int var11 = 0;
            if (var16 != -1) {
               for(int var12 = var16; var12 < this.sectorFree.size(); ++var12) {
                  if (var11 != 0) {
                     if ((Boolean)this.sectorFree.get(var12)) {
                        ++var11;
                     } else {
                        var11 = 0;
                     }
                  } else if ((Boolean)this.sectorFree.get(var12)) {
                     var16 = var12;
                     var11 = 1;
                  }

                  if (var11 >= var9) {
                     break;
                  }
               }
            }

            if (var11 >= var9) {
               var7 = var16;
               this.setOffset(var1, var2, var16 << 8 | var9);

               for(int var18 = 0; var18 < var9; ++var18) {
                  this.sectorFree.set(var7 + var18, false);
               }

               this.write(var7, var3, var4);
            } else {
               this.dataFile.seek(this.dataFile.length());
               var7 = this.sectorFree.size();

               for(int var17 = 0; var17 < var9; ++var17) {
                  this.dataFile.write(emptySector);
                  this.sectorFree.add(false);
               }

               this.sizeDelta += 4096 * var9;
               this.write(var7, var3, var4);
               this.setOffset(var1, var2, var7 << 8 | var9);
            }
         }

         this.setChunkTimestamp(var1, var2, (int)(MinecraftServer.getCurrentTimeMillis() / 1000L));
      } catch (IOException var13) {
         var13.printStackTrace();
      }

   }

   public void write(int var1, byte[] var2, int var3) throws IOException {
      this.dataFile.seek((long)(var1 * 4096));
      this.dataFile.writeInt(var3 + 1);
      this.dataFile.writeByte(2);
      this.dataFile.write(var2, 0, var3);
   }

   public boolean outOfBounds(int var1, int var2) {
      return var1 < 0 || var1 >= 32 || var2 < 0 || var2 >= 32;
   }

   public int getOffset(int var1, int var2) {
      return this.offsets[var1 + var2 * 32];
   }

   public boolean isChunkSaved(int var1, int var2) {
      return this.getOffset(var1, var2) != 0;
   }

   public void setOffset(int var1, int var2, int var3) throws IOException {
      this.offsets[var1 + var2 * 32] = var3;
      this.dataFile.seek((long)((var1 + var2 * 32) * 4));
      this.dataFile.writeInt(var3);
   }

   public void setChunkTimestamp(int var1, int var2, int var3) throws IOException {
      this.chunkTimestamps[var1 + var2 * 32] = var3;
      this.dataFile.seek((long)(4096 + (var1 + var2 * 32) * 4));
      this.dataFile.writeInt(var3);
   }

   public void close() throws IOException {
      if (this.dataFile != null) {
         this.dataFile.close();
      }

   }
}
