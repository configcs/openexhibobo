package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEnderman$AITakeBlock extends EntityAIBase {
   public EntityEnderman enderman;
   public static final String a = "mobGriefing";

   public EntityEnderman$AITakeBlock(EntityEnderman var1) {
      this.enderman = var1;
   }

   public boolean shouldExecute() {
      return !this.enderman.worldObj.getGameRules().getBoolean("mobGriefing") ? false : (this.enderman.getHeldBlockState().getBlock().getMaterial() != Material.air ? false : this.enderman.getRNG().nextInt(20) == 0);
   }

   public void updateTask() {
      Random var1 = this.enderman.getRNG();
      World var2 = this.enderman.worldObj;
      int var3 = MathHelper.floorDouble(this.enderman.posX - (double)2.0F + var1.nextDouble() * (double)4.0F);
      int var4 = MathHelper.floorDouble(this.enderman.posY + var1.nextDouble() * (double)3.0F);
      int var5 = MathHelper.floorDouble(this.enderman.posZ - (double)2.0F + var1.nextDouble() * (double)4.0F);
      BlockPos var6 = new BlockPos(var3, var4, var5);
      IBlockState var7 = var2.getBlockState(var6);
      Block var8 = var7.getBlock();
      if (EntityEnderman.carriableBlocks.contains(var8)) {
         this.enderman.setHeldBlockState(var7);
         var2.setBlockState(var6, Blocks.air.getDefaultState());
      }

   }
}
