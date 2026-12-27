package net.minecraft.entity.ai;

import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityMinecartMobSpawner$1 extends MobSpawnerBaseLogic {
   final EntityMinecartMobSpawner h;

   EntityMinecartMobSpawner$1(EntityMinecartMobSpawner var1) {
      this.h = var1;
   }

   public void T(int var1) {
      this.h.worldObj.setEntityState(this.h, (byte)var1);
   }

   public World getSpawnerWorld() {
      return this.h.worldObj;
   }

   public BlockPos getSpawnerPosition() {
      return new BlockPos(this.h);
   }
}
