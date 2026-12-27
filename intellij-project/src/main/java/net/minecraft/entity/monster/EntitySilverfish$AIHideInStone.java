package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockSilverfish$EnumType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntitySilverfish$AIHideInStone extends EntityAIWander {
   public final EntitySilverfish silverfish;
   public EnumFacing facing;
   public boolean q;

   public EntitySilverfish$AIHideInStone(EntitySilverfish var1) {
      super(var1, (double)1.0F, 10);
      this.silverfish = var1;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (this.silverfish.getAttackTarget() != null) {
         return false;
      } else if (!this.silverfish.getNavigator().noPath()) {
         return false;
      } else {
         Random var1 = this.silverfish.getRNG();
         if (var1.nextInt(10) == 0) {
            this.facing = EnumFacing.random(var1);
            BlockPos var2 = (new BlockPos(this.silverfish.posX, this.silverfish.posY + (double)0.5F, this.silverfish.posZ)).offset(this.facing);
            IBlockState var3 = this.silverfish.worldObj.getBlockState(var2);
            if (BlockSilverfish.canContainSilverfish(var3)) {
               this.q = true;
               return true;
            }
         }

         this.q = false;
         return super.shouldExecute();
      }
   }

   public boolean continueExecuting() {
      return this.q ? false : super.continueExecuting();
   }

   public void startExecuting() {
      if (!this.q) {
         super.startExecuting();
      } else {
         World var2 = this.silverfish.worldObj;
         BlockPos var3 = (new BlockPos(this.silverfish.posX, this.silverfish.posY + (double)0.5F, this.silverfish.posZ)).offset(this.facing);
         IBlockState var4 = var2.getBlockState(var3);
         if (BlockSilverfish.canContainSilverfish(var4)) {
            var2.setBlockState(var3, Blocks.monster_egg.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish$EnumType.forModelBlock(var4)), 3);
            this.silverfish.spawnExplosionParticle();
            this.silverfish.setDead();
         }
      }

   }
}
