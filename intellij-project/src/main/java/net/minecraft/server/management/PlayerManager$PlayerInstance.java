package net.minecraft.server.management;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;

public class PlayerManager$PlayerInstance {
   public final List playersWatchingChunk;
   public final ChunkCoordIntPair chunkCoords;
   public short[] locationOfBlockChange;
   public int numBlocksToUpdate;
   public int flagsYAreasToUpdate;
   public long previousWorldTime;
   final PlayerManager this$0;
   public static final String a = "Failed to add player. {} already is in chunk {}, {}";

   public PlayerManager$PlayerInstance(final PlayerManager var1, int var2, int var3) {
      this.this$0 = var1;
      this.playersWatchingChunk = Lists.newArrayList();
      this.locationOfBlockChange = new short[64];
      this.chunkCoords = new ChunkCoordIntPair(var2, var3);
      var1.getWorldServer().theChunkProviderServer.originalLoadChunk(var2, var3);
   }

   public void addPlayer(EntityPlayerMP var1) {
      if (this.playersWatchingChunk.contains(var1)) {
         PlayerManager.pmLogger.debug("Failed to add player. {} already is in chunk {}, {}", new Object[]{var1, this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos});
      } else {
         if (this.playersWatchingChunk.isEmpty()) {
            this.previousWorldTime = this.this$0.theWorldServer.j();
         }

         this.playersWatchingChunk.add(var1);
         var1.loadedChunks.add(this.chunkCoords);
      }

   }

   public void removePlayer(EntityPlayerMP var1) {
      if (this.playersWatchingChunk.contains(var1)) {
         Chunk var2 = this.this$0.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
         if (var2.isPopulated()) {
            var1.playerNetServerHandler.sendPacket(new S21PacketChunkData(var2, true, 0));
         }

         this.playersWatchingChunk.remove(var1);
         var1.loadedChunks.remove(this.chunkCoords);
         if (this.playersWatchingChunk.isEmpty()) {
            long var3 = (long)this.chunkCoords.chunkXPos + 2147483647L | (long)this.chunkCoords.chunkZPos + 2147483647L << 32;
            this.increaseInhabitedTime(var2);
            this.this$0.playerInstances.remove(var3);
            this.this$0.playerInstanceList.remove(this);
            if (this.numBlocksToUpdate > 0) {
               this.this$0.playerInstancesToUpdate.remove(this);
            }

            this.this$0.getWorldServer().theChunkProviderServer.dropChunk(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
         }
      }

   }

   public void processChunk() {
      this.increaseInhabitedTime(this.this$0.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos));
   }

   public void increaseInhabitedTime(Chunk var1) {
      var1.setInhabitedTime(var1.getInhabitedTime() + this.this$0.theWorldServer.j() - this.previousWorldTime);
      this.previousWorldTime = this.this$0.theWorldServer.j();
   }

   public void flagChunkForUpdate(int var1, int var2, int var3) {
      if (this.numBlocksToUpdate == 0) {
         this.this$0.playerInstancesToUpdate.add(this);
      }

      this.flagsYAreasToUpdate |= 1 << (var2 >> 4);
      if (this.numBlocksToUpdate < 64) {
         short var5 = (short)(var1 << 12 | var3 << 8 | var2);

         for(int var6 = 0; var6 < this.numBlocksToUpdate; ++var6) {
            if (this.locationOfBlockChange[var6] == var5) {
               return;
            }
         }

         this.locationOfBlockChange[this.numBlocksToUpdate++] = var5;
      }

   }

   public void sendToAllPlayersWatchingChunk(Packet var1) {
      for(int var3 = 0; var3 < this.playersWatchingChunk.size(); ++var3) {
         EntityPlayerMP var4 = (EntityPlayerMP)this.playersWatchingChunk.get(var3);
         if (!var4.loadedChunks.contains(this.chunkCoords)) {
            var4.playerNetServerHandler.sendPacket(var1);
         }
      }

   }

   public void onUpdate() {
      if (this.numBlocksToUpdate != 0) {
         if (this.numBlocksToUpdate == 1) {
            int var9 = (this.locationOfBlockChange[0] >> 12 & 15) + this.chunkCoords.chunkXPos * 16;
            int var11 = this.locationOfBlockChange[0] & 255;
            int var13 = (this.locationOfBlockChange[0] >> 8 & 15) + this.chunkCoords.chunkZPos * 16;
            BlockPos var15 = new BlockPos(var9, var11, var13);
            this.sendToAllPlayersWatchingChunk(new S23PacketBlockChange(this.this$0.theWorldServer, var15));
            if (this.this$0.theWorldServer.getBlockState(var15).getBlock().F()) {
               this.sendTileToAllPlayersWatchingChunk(this.this$0.theWorldServer.getTileEntity(var15));
            }
         } else if (this.numBlocksToUpdate != 64) {
            this.sendToAllPlayersWatchingChunk(new S22PacketMultiBlockChange(this.numBlocksToUpdate, this.locationOfBlockChange, this.this$0.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos)));

            for(int var8 = 0; var8 < this.numBlocksToUpdate; ++var8) {
               int var10 = (this.locationOfBlockChange[var8] >> 12 & 15) + this.chunkCoords.chunkXPos * 16;
               int var12 = this.locationOfBlockChange[var8] & 255;
               int var14 = (this.locationOfBlockChange[var8] >> 8 & 15) + this.chunkCoords.chunkZPos * 16;
               BlockPos var16 = new BlockPos(var10, var12, var14);
               if (this.this$0.theWorldServer.getBlockState(var16).getBlock().F()) {
                  this.sendTileToAllPlayersWatchingChunk(this.this$0.theWorldServer.getTileEntity(var16));
               }
            }
         } else {
            int var2 = this.chunkCoords.chunkXPos * 16;
            int var3 = this.chunkCoords.chunkZPos * 16;
            this.sendToAllPlayersWatchingChunk(new S21PacketChunkData(this.this$0.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos), false, this.flagsYAreasToUpdate));

            for(int var4 = 0; var4 < 16; ++var4) {
               if ((this.flagsYAreasToUpdate & 1 << var4) != 0) {
                  int var5 = var4 << 4;
                  List var6 = this.this$0.theWorldServer.getTileEntitiesIn(var2, var5, var3, var2 + 16, var5 + 16, var3 + 16);

                  for(int var7 = 0; var7 < var6.size(); ++var7) {
                     this.sendTileToAllPlayersWatchingChunk((TileEntity)var6.get(var7));
                  }
               }
            }
         }

         this.numBlocksToUpdate = 0;
         this.flagsYAreasToUpdate = 0;
      }

   }

   public void sendTileToAllPlayersWatchingChunk(TileEntity var1) {
      if (var1 != null) {
         Packet var2 = var1.getDescriptionPacket();
         if (var2 != null) {
            this.sendToAllPlayersWatchingChunk(var2);
         }
      }

   }
}
