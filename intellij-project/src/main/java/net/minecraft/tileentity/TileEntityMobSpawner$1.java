package net.minecraft.tileentity;

import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class TileEntityMobSpawner$1 extends MobSpawnerBaseLogic {
   final TileEntityMobSpawner p;

   TileEntityMobSpawner$1(TileEntityMobSpawner var1) {
      this.p = var1;
   }

   public void T(int var1) {
      this.p.worldObj.addBlockEvent(this.p.pos, Blocks.mob_spawner, var1, 0);
   }

   public World getSpawnerWorld() {
      return this.p.worldObj;
   }

   public BlockPos getSpawnerPosition() {
      return this.p.pos;
   }

   public void setRandomEntity(MobSpawnerBaseLogic$WeightedRandomMinecart var1) {
      super.setRandomEntity(var1);
      if (this.getSpawnerWorld() != null) {
         this.getSpawnerWorld().markBlockForUpdate(this.p.pos);
      }

   }
}
