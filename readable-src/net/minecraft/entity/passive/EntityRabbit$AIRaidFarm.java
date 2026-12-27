package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCarrot;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIMoveToBlock;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityRabbit$AIRaidFarm extends EntityAIMoveToBlock {
   public final EntityRabbit rabbit;
   public boolean N;
   public boolean V = false;
   public static final String b = "mobGriefing";
   public static final long c = 3302565456732225546L;

   public EntityRabbit$AIRaidFarm(EntityRabbit var1) {
      super(var1, (double)0.7F, 16);
      this.rabbit = var1;
   }

   public boolean shouldExecute() {
      if (this.runDelay <= 0) {
         if (!this.rabbit.worldObj.getGameRules().getBoolean("mobGriefing")) {
            return false;
         }

         this.V = false;
         this.N = this.rabbit.isCarrotEaten();
      }

      return super.shouldExecute();
   }

   public boolean continueExecuting() {
      return this.V && super.continueExecuting();
   }

   public void startExecuting() {
      super.startExecuting();
   }

   public void resetTask() {
      super.resetTask();
   }

   public void updateTask() {
      super.updateTask();
      this.rabbit.getLookHelper().setLookPosition((double)this.destinationBlock.getX() + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)this.destinationBlock.getZ() + (double)0.5F, 10.0F, (float)this.rabbit.getVerticalFaceSpeed());
      if (this.getIsAboveDestination()) {
         World var1 = this.rabbit.worldObj;
         BlockPos var2 = this.destinationBlock.up();
         IBlockState var3 = var1.getBlockState(var2);
         Block var4 = var3.getBlock();
         if (this.V && var4 instanceof BlockCarrot && (Integer)var3.getValue(BlockCarrot.AGE) == 7) {
            var1.setBlockState(var2, Blocks.air.getDefaultState(), 2);
            var1.destroyBlock(var2, true);
            this.rabbit.createEatingParticles();
         }

         this.V = false;
         this.runDelay = (int)c;
      }

   }

   public boolean shouldMoveTo(World var1, BlockPos var2) {
      Block var3 = var1.getBlockState(var2).getBlock();
      if (var3 == Blocks.farmland) {
         var2 = var2.up();
         IBlockState var4 = var1.getBlockState(var2);
         var3 = var4.getBlock();
         if (var3 instanceof BlockCarrot && (Integer)var4.getValue(BlockCarrot.AGE) == 7 && this.N && !this.V) {
            this.V = true;
            return true;
         }
      }

      return false;
   }
}
