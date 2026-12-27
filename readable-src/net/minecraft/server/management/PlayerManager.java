package net.minecraft.server.management;

import client.util.BlockSearchComparator;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerManager {
   public static final Logger pmLogger = LogManager.getLogger();
   public final WorldServer theWorldServer;
   public final List players = Lists.newArrayList();
   public final LongHashMap playerInstances = new LongHashMap();
   public final List playerInstancesToUpdate = Lists.newArrayList();
   public final List playerInstanceList = Lists.newArrayList();
   public int playerViewRadius;
   public long previousTotalWorldTime;
   public final int[][] xzDirectionsConst = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
   public final Map r = new HashMap();

   public PlayerManager(WorldServer var1) {
      this.theWorldServer = var1;
      this.setPlayerViewRadius(var1.getMinecraftServer().getConfigurationManager().getViewDistance());
   }

   public WorldServer getWorldServer() {
      return this.theWorldServer;
   }

   public void updatePlayerInstances() {
      Set var2 = this.r.entrySet();
      Iterator var3 = var2.iterator();

      while(var3.hasNext()) {
         Map.Entry var4 = (Map.Entry)var3.next();
         Set var5 = (Set)var4.getValue();
         if (!var5.isEmpty()) {
            EntityPlayerMP var6 = (EntityPlayerMP)var4.getKey();
            if (var6.worldObj != this.theWorldServer) {
               var3.remove();
            } else {
               int var7 = this.playerViewRadius / 3 + 1;
               if (!Config.isLazyChunkLoading()) {
                  var7 = this.playerViewRadius * 2 + 1;
               }

               for(ChunkCoordIntPair var9 : client.util.DecompilerRuntime.<ChunkCoordIntPair>asIterable(this.v(var5, var6, var7))) {
                  PlayerManager$PlayerInstance var10 = this.getPlayerInstance(var9.chunkXPos, var9.chunkZPos, true);
                  var10.addPlayer(var6);
                  var5.remove(var9);
               }
            }
         }
      }

      long var11 = this.theWorldServer.j();
      if (var11 - this.previousTotalWorldTime > 8000L) {
         this.previousTotalWorldTime = var11;

         for(int var12 = 0; var12 < this.playerInstanceList.size(); ++var12) {
            PlayerManager$PlayerInstance var15 = (PlayerManager$PlayerInstance)this.playerInstanceList.get(var12);
            var15.onUpdate();
            var15.processChunk();
         }
      } else {
         for(int var13 = 0; var13 < this.playerInstancesToUpdate.size(); ++var13) {
            PlayerManager$PlayerInstance var16 = (PlayerManager$PlayerInstance)this.playerInstancesToUpdate.get(var13);
            var16.onUpdate();
         }
      }

      this.playerInstancesToUpdate.clear();
      if (this.players.isEmpty()) {
         WorldProvider var14 = this.theWorldServer.provider;
         if (!var14.J()) {
            this.theWorldServer.theChunkProviderServer.unloadAllChunks();
         }
      }

   }

   public boolean hasPlayerInstance(int var1, int var2) {
      long var3 = (long)var1 + 2147483647L | (long)var2 + 2147483647L << 32;
      return this.playerInstances.getValueByKey(var3) != null;
   }

   public PlayerManager$PlayerInstance getPlayerInstance(int var1, int var2, boolean var3) {
      long var4 = (long)var1 + 2147483647L | (long)var2 + 2147483647L << 32;
      PlayerManager$PlayerInstance var6 = (PlayerManager$PlayerInstance)this.playerInstances.getValueByKey(var4);
      if (var6 == null && var3) {
         var6 = new PlayerManager$PlayerInstance(this, var1, var2);
         this.playerInstances.add(var4, var6);
         this.playerInstanceList.add(var6);
      }

      return var6;
   }

   public void markBlockForUpdate(BlockPos var1) {
      int var2 = var1.getX() >> 4;
      int var3 = var1.getZ() >> 4;
      PlayerManager$PlayerInstance var4 = this.getPlayerInstance(var2, var3, false);
      if (var4 != null) {
         var4.flagChunkForUpdate(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
      }

   }

   public void addPlayer(EntityPlayerMP var1) {
      int var3 = (int)var1.posX >> 4;
      int var4 = (int)var1.posZ >> 4;
      var1.managedPosX = var1.posX;
      var1.managedPosZ = var1.posZ;
      int var5 = Math.min(this.playerViewRadius, 8);
      int var6 = var3 - var5;
      int var7 = var3 + var5;
      int var8 = var4 - var5;
      int var9 = var4 + var5;
      Set var10 = this.K(var1);

      for(int var11 = var3 - this.playerViewRadius; var11 <= var3 + this.playerViewRadius; ++var11) {
         for(int var12 = var4 - this.playerViewRadius; var12 <= var4 + this.playerViewRadius; ++var12) {
            if (var11 >= var6 && var11 <= var7 && var12 >= var8 && var12 <= var9) {
               this.getPlayerInstance(var11, var12, true).addPlayer(var1);
            } else {
               var10.add(new ChunkCoordIntPair(var11, var12));
            }
         }
      }

      this.players.add(var1);
      this.filterChunkLoadQueue(var1);
   }

   public void filterChunkLoadQueue(EntityPlayerMP var1) {
      ArrayList var3 = Lists.newArrayList(var1.loadedChunks);
      int var4 = 0;
      int var5 = this.playerViewRadius;
      int var6 = (int)var1.posX >> 4;
      int var7 = (int)var1.posZ >> 4;
      int var8 = 0;
      int var9 = 0;
      ChunkCoordIntPair var10 = this.getPlayerInstance(var6, var7, true).chunkCoords;
      var1.loadedChunks.clear();
      if (var3.contains(var10)) {
         var1.loadedChunks.add(var10);
      }

      for(int var11 = 1; var11 <= var5 * 2; ++var11) {
         for(int var12 = 0; var12 < 2; ++var12) {
            int[] var13 = this.xzDirectionsConst[var4++ % 4];

            for(int var14 = 0; var14 < var11; ++var14) {
               var8 += var13[0];
               var9 += var13[1];
               var10 = this.getPlayerInstance(var6 + var8, var7 + var9, true).chunkCoords;
               if (var3.contains(var10)) {
                  var1.loadedChunks.add(var10);
               }
            }
         }
      }

      var4 %= 4;

      for(int var18 = 0; var18 < var5 * 2; ++var18) {
         var8 += this.xzDirectionsConst[var4][0];
         var9 += this.xzDirectionsConst[var4][1];
         var10 = this.getPlayerInstance(var6 + var8, var7 + var9, true).chunkCoords;
         if (var3.contains(var10)) {
            var1.loadedChunks.add(var10);
         }
      }

   }

   public void removePlayer(EntityPlayerMP var1) {
      this.r.remove(var1);
      int var3 = (int)var1.managedPosX >> 4;
      int var4 = (int)var1.managedPosZ >> 4;

      for(int var5 = var3 - this.playerViewRadius; var5 <= var3 + this.playerViewRadius; ++var5) {
         for(int var6 = var4 - this.playerViewRadius; var6 <= var4 + this.playerViewRadius; ++var6) {
            PlayerManager$PlayerInstance var7 = this.getPlayerInstance(var5, var6, false);
            if (var7 != null) {
               var7.removePlayer(var1);
            }
         }
      }

      this.players.remove(var1);
   }

   public boolean overlaps(int var1, int var2, int var3, int var4, int var5) {
      int var6 = var1 - var3;
      int var7 = var2 - var4;
      return var6 >= -var5 && var6 <= var5 ? var7 >= -var5 && var7 <= var5 : false;
   }

   public void updateMountedMovingPlayer(EntityPlayerMP var1) {
      int var3 = (int)var1.posX >> 4;
      int var4 = (int)var1.posZ >> 4;
      double var5 = var1.managedPosX - var1.posX;
      double var7 = var1.managedPosZ - var1.posZ;
      double var9 = var5 * var5 + var7 * var7;
      if (var9 >= (double)64.0F) {
         int var11 = (int)var1.managedPosX >> 4;
         int var12 = (int)var1.managedPosZ >> 4;
         int var13 = this.playerViewRadius;
         int var14 = var3 - var11;
         int var15 = var4 - var12;
         if (var14 != 0 || var15 != 0) {
            Set var16 = this.K(var1);

            for(int var17 = var3 - var13; var17 <= var3 + var13; ++var17) {
               for(int var18 = var4 - var13; var18 <= var4 + var13; ++var18) {
                  if (!this.overlaps(var17, var18, var11, var12, var13)) {
                     if (Config.isLazyChunkLoading()) {
                        var16.add(new ChunkCoordIntPair(var17, var18));
                     } else {
                        this.getPlayerInstance(var17, var18, true).addPlayer(var1);
                     }
                  }

                  if (!this.overlaps(var17 - var14, var18 - var15, var3, var4, var13)) {
                     var16.remove(new ChunkCoordIntPair(var17 - var14, var18 - var15));
                     PlayerManager$PlayerInstance var19 = this.getPlayerInstance(var17 - var14, var18 - var15, false);
                     if (var19 != null) {
                        var19.removePlayer(var1);
                     }
                  }
               }
            }

            this.filterChunkLoadQueue(var1);
            var1.managedPosX = var1.posX;
            var1.managedPosZ = var1.posZ;
         }
      }

   }

   public boolean isPlayerWatchingChunk(EntityPlayerMP var1, int var2, int var3) {
      PlayerManager$PlayerInstance var4 = this.getPlayerInstance(var2, var3, false);
      return var4 != null && var4.playersWatchingChunk.contains(var1) && !var1.loadedChunks.contains(var4.chunkCoords);
   }

   public void setPlayerViewRadius(int var1) {
      var1 = MathHelper.clamp_int(var1, 3, 64);
      if (var1 != this.playerViewRadius) {
         int var3 = var1 - this.playerViewRadius;

         for(EntityPlayerMP var5 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(Lists.newArrayList(this.players))) {
            int var6 = (int)var5.posX >> 4;
            int var7 = (int)var5.posZ >> 4;
            Set var8 = this.K(var5);
            if (var3 > 0) {
               for(int var13 = var6 - var1; var13 <= var6 + var1; ++var13) {
                  for(int var14 = var7 - var1; var14 <= var7 + var1; ++var14) {
                     if (Config.isLazyChunkLoading()) {
                        var8.add(new ChunkCoordIntPair(var13, var14));
                     } else {
                        PlayerManager$PlayerInstance var15 = this.getPlayerInstance(var13, var14, true);
                        if (!var15.playersWatchingChunk.contains(var5)) {
                           var15.addPlayer(var5);
                        }
                     }
                  }
               }
            } else {
               for(int var9 = var6 - this.playerViewRadius; var9 <= var6 + this.playerViewRadius; ++var9) {
                  for(int var10 = var7 - this.playerViewRadius; var10 <= var7 + this.playerViewRadius; ++var10) {
                     if (!this.overlaps(var9, var10, var6, var7, var1)) {
                        var8.remove(new ChunkCoordIntPair(var9, var10));
                        PlayerManager$PlayerInstance var11 = this.getPlayerInstance(var9, var10, true);
                        if (var11 != null) {
                           var11.removePlayer(var5);
                        }
                     }
                  }
               }
            }
         }

         this.playerViewRadius = var1;
      }

   }

   public static int getFurthestViewableBlock(int var0) {
      return var0 * 16 - 16;
   }

   public PriorityQueue v(Set var1, EntityPlayerMP var2, int var3) {
      float var5;
      for(var5 = var2.rotationYaw + 90.0F; var5 <= -180.0F; var5 += 360.0F) {
      }

      while(var5 > 180.0F) {
         var5 -= 360.0F;
      }

      double var6 = (double)var5 * (Math.PI / 180D);
      double var8 = (double)var2.rotationPitch;
      double var10 = var8 * (Math.PI / 180D);
      BlockSearchComparator var12 = new BlockSearchComparator(var2.chunkCoordX, var2.chunkCoordZ, var6, var10);
      Comparator var13 = Collections.reverseOrder(var12);
      PriorityQueue var14 = new PriorityQueue(var3, var13);

      for(ChunkCoordIntPair var16 : client.util.DecompilerRuntime.<ChunkCoordIntPair>asIterable(var1)) {
         if (var14.size() < var3) {
            var14.add(var16);
         } else {
            ChunkCoordIntPair var17 = (ChunkCoordIntPair)var14.peek();
            if (var12.compareChunks(var16, var17) < 0) {
               var14.remove();
               var14.add(var16);
            }
         }
      }

      return var14;
   }

   public Set K(EntityPlayerMP var1) {
      Set var2 = (Set)this.r.get(var1);
      if (var2 != null) {
         return var2;
      } else {
         int var3 = Math.min(this.playerViewRadius, 8);
         int var4 = this.playerViewRadius * 2 + 1;
         int var5 = var3 * 2 + 1;
         int var6 = var4 * var4 - var5 * var5;
         var6 = Math.max(var6, 16);
         HashSet var7 = new HashSet(var6);
         this.r.put(var1, var7);
         return var7;
      }
   }
}
