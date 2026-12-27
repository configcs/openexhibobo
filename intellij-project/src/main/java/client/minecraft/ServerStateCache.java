package client.minecraft;

import client.module.player.ViaVersionFix;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import lombok.Generated;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.BlockPos;

public class ServerStateCache implements AutoCloseable {
   public final Long2ObjectOpenHashMap long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
   public int sequence;
   public boolean active;

   public void retainKnownServerState(BlockPos var1, IBlockState var2, EntityPlayerSP var3) {
      this.long2ObjectOpenHashMap.compute(var1.toLong(), (java.lang.Object p0, java.lang.Object p1) -> this.lambda$retainKnownServerState$0((net.minecraft.block.state.IBlockState)null, (net.minecraft.client.entity.EntityPlayerSP)null, ((java.lang.Long) p0), ((client.minecraft.BlockStateEntry) p1)));
   }

   public boolean isBlockPos(BlockPos var1, IBlockState var2) {
      this.long2ObjectOpenHashMap.remove(var1.toLong());
      return false;
   }

   public void acknowledgeBlockChanges(int var1, WorldClient var2) {
      ObjectIterator var4 = this.long2ObjectOpenHashMap.long2ObjectEntrySet().iterator();
      if (var4.hasNext()) {
         Long2ObjectMap.Entry var5 = (Long2ObjectMap.Entry)var4.next();
         BlockStateEntry var6 = (BlockStateEntry)var5.getValue();
         if (var6.updateVersion <= var1) {
            BlockPos var7 = BlockPos.fromLong(var5.getLongKey());
            var4.remove();
            var2.Y(var7, var6.iBlockState, var6.vec3);
         }
      }

   }

   public boolean isTracking() {
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_19)) {
         return false;
      } else {
         return !this.isPredictionEnabled() ? false : this.active;
      }
   }

   public boolean isPredictionEnabled() {
      return (Boolean)ViaVersionFix.INSTANCE.prediction.getValue();
   }

   public ServerStateCache getServerStateCache() {
      ++this.sequence;
      this.active = true;
      return this;
   }

   public void close() {
      this.active = false;
   }

   public void reset() {
      this.long2ObjectOpenHashMap.clear();
      this.sequence = 0;
      this.active = false;
   }

   @Generated
   public Long2ObjectOpenHashMap getLong2ObjectOpenHashMap() {
      return this.long2ObjectOpenHashMap;
   }

   @Generated
   public int getSequence() {
      return this.sequence;
   }

   @Generated
   public void setSequence(int var1) {
      this.sequence = var1;
   }

   @Generated
   public void setActive(boolean var1) {
      this.active = var1;
   }

   public BlockStateEntry lambda$retainKnownServerState$0(IBlockState var1, EntityPlayerSP var2, Long var3, BlockStateEntry var4) {
      return var4 != null ? var4.computeBlockStateEntry(this.sequence) : new BlockStateEntry(this.sequence, var1, var2.getPositionVector());
   }
}
