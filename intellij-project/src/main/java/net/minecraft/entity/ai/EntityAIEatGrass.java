package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockTallGrass$EnumType;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIEatGrass extends EntityAIBase {
   public static final Predicate o;
   public EntityLiving grassEaterEntity;
   public World entityWorld;
   int eatingGrassTimer;
   public static final long c = -462588198485229528L;

   public EntityAIEatGrass(EntityLiving var1) {
      this.grassEaterEntity = var1;
      this.entityWorld = var1.worldObj;
      this.setMutexBits(7);
   }

   public boolean shouldExecute() {
      if (this.grassEaterEntity.getRNG().nextInt(this.grassEaterEntity.isChild() ? 50 : 1000) != 0) {
         return false;
      } else {
         BlockPos var1 = new BlockPos(this.grassEaterEntity.posX, this.grassEaterEntity.posY, this.grassEaterEntity.posZ);
         return o.apply(this.entityWorld.getBlockState(var1)) ? true : this.entityWorld.getBlockState(var1.down()).getBlock() == Blocks.grass;
      }
   }

   public void startExecuting() {
      this.eatingGrassTimer = (int)c;
      this.entityWorld.setEntityState(this.grassEaterEntity, (byte)10);
      this.grassEaterEntity.getNavigator().clearPathEntity();
   }

   public void resetTask() {
      this.eatingGrassTimer = 0;
   }

   public boolean continueExecuting() {
      return this.eatingGrassTimer > 0;
   }

   public int getEatingGrassTimer() {
      return this.eatingGrassTimer;
   }

   public void updateTask() {
      this.eatingGrassTimer = Math.max(0, this.eatingGrassTimer - 1);
      if (this.eatingGrassTimer == 4) {
         BlockPos var2 = new BlockPos(this.grassEaterEntity.posX, this.grassEaterEntity.posY, this.grassEaterEntity.posZ);
         if (o.apply(this.entityWorld.getBlockState(var2))) {
            if (this.entityWorld.getGameRules().getBoolean("mobGriefing")) {
               this.entityWorld.destroyBlock(var2, false);
            }

            this.grassEaterEntity.eatGrassBonus();
         } else {
            BlockPos var3 = var2.down();
            if (this.entityWorld.getBlockState(var3).getBlock() == Blocks.grass) {
               if (this.entityWorld.getGameRules().getBoolean("mobGriefing")) {
                  this.entityWorld.playAuxSFX(2001, var3, Block.getIdFromBlock(Blocks.grass));
                  this.entityWorld.setBlockState(var3, Blocks.dirt.getDefaultState(), 2);
               }

               this.grassEaterEntity.eatGrassBonus();
            }
         }
      }

   }

   static {
      o = BlockStateHelper.forBlock(Blocks.tallgrass).where(BlockTallGrass.TYPE, Predicates.equalTo(BlockTallGrass$EnumType.GRASS));
   }
}
