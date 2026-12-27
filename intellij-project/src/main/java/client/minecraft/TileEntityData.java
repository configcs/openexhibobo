package client.minecraft;

import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

public class TileEntityData implements IRandomEntity {
   public TileEntity tileEntity;

   public int getSeed() {
      return Config.getBlockHash(this.tileEntity.getPos(), this.tileEntity.getBlockMetadata());
   }

   public BlockPos getBlockPos() {
      return this.tileEntity.getPos();
   }

   public String getName() {
      String var1 = TileEntityNameHelper.getStringForTileEntity(this.tileEntity);
      return var1;
   }

   public BiomeGenBase getBiomeGenBase() {
      return this.tileEntity.getWorld().getBiomeGenForCoords(this.tileEntity.getPos());
   }

   public int getHealth() {
      return -1;
   }

   public int getMaxHealth() {
      return -1;
   }

   public TileEntity getTileEntity() {
      return this.tileEntity;
   }

   public void setTileEntity(TileEntity var1) {
      this.tileEntity = var1;
   }
}
