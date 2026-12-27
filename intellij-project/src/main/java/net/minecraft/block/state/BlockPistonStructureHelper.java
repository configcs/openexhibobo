package net.minecraft.block.state;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockPistonStructureHelper {
   public final World world;
   public final BlockPos x;
   public final BlockPos blockToMove;
   public final EnumFacing moveDirection;
   public final List toMove = Lists.newArrayList();
   public final List toDestroy = Lists.newArrayList();

   public BlockPistonStructureHelper(World var1, BlockPos var2, EnumFacing var3, boolean var4) {
      this.world = var1;
      this.x = var2;
      if (var4) {
         this.moveDirection = var3;
         this.blockToMove = var2.offset(var3);
      } else {
         this.moveDirection = var3.getOpposite();
         this.blockToMove = var2.offset(var3, 2);
      }
   }

   public boolean canMove() {
      this.toMove.clear();
      this.toDestroy.clear();
      Block var2 = this.world.getBlockState(this.blockToMove).getBlock();
      if (!BlockPistonBase.canPush(var2, this.world, this.blockToMove, this.moveDirection, false)) {
         if (var2.getMobilityFlag() != 1) {
            return false;
         } else {
            this.toDestroy.add(this.blockToMove);
            return true;
         }
      } else if (!this.c(this.blockToMove)) {
         return false;
      } else {
         int var3 = 0;
         if (var3 < this.toMove.size()) {
            BlockPos var4 = (BlockPos)this.toMove.get(var3);
            if (this.world.getBlockState(var4).getBlock() == Blocks.slime_block && !this.f(var4)) {
               return false;
            }

            ++var3;
         }

         return true;
      }
   }

   public boolean c(BlockPos var1) {
      Block var3 = this.world.getBlockState(var1).getBlock();
      if (var3.getMaterial() == Material.air) {
         return true;
      } else if (!BlockPistonBase.canPush(var3, this.world, var1, this.moveDirection, false)) {
         return true;
      } else if (var1.equals(this.x)) {
         return true;
      } else if (this.toMove.contains(var1)) {
         return true;
      } else {
         int var4 = 1;
         if (var4 + this.toMove.size() > 12) {
            return false;
         } else {
            while(var3 == Blocks.slime_block) {
               BlockPos var5 = var1.offset(this.moveDirection.getOpposite(), var4);
               var3 = this.world.getBlockState(var5).getBlock();
               if (var3.getMaterial() == Material.air || !BlockPistonBase.canPush(var3, this.world, var5, this.moveDirection, false) || var5.equals(this.x)) {
                  break;
               }

               ++var4;
               if (var4 + this.toMove.size() > 12) {
                  return false;
               }
            }

            int var12 = 0;

            for(int var6 = var4 - 1; var6 >= 0; --var6) {
               this.toMove.add(var1.offset(this.moveDirection.getOpposite(), var6));
               ++var12;
            }

            int var13 = 1;

            while(true) {
               BlockPos var7 = var1.offset(this.moveDirection, var13);
               int var8 = this.toMove.indexOf(var7);
               if (var8 > -1) {
                  this.d(var12, var8);

                  for(int var9 = 0; var9 <= var8 + var12; ++var9) {
                     BlockPos var10 = (BlockPos)this.toMove.get(var9);
                     if (this.world.getBlockState(var10).getBlock() == Blocks.slime_block && !this.f(var10)) {
                        return false;
                     }
                  }

                  return true;
               }

               var3 = this.world.getBlockState(var7).getBlock();
               if (var3.getMaterial() == Material.air) {
                  return true;
               }

               if (!BlockPistonBase.canPush(var3, this.world, var7, this.moveDirection, true) || var7.equals(this.x)) {
                  return false;
               }

               if (var3.getMobilityFlag() == 1) {
                  this.toDestroy.add(var7);
                  return true;
               }

               if (this.toMove.size() >= 12) {
                  return false;
               }

               this.toMove.add(var7);
               ++var12;
               ++var13;
            }
         }
      }
   }

   public void d(int var1, int var2) {
      ArrayList var3 = Lists.newArrayList();
      ArrayList var4 = Lists.newArrayList();
      ArrayList var5 = Lists.newArrayList();
      var3.addAll(this.toMove.subList(0, var2));
      var4.addAll(this.toMove.subList(this.toMove.size() - var1, this.toMove.size()));
      var5.addAll(this.toMove.subList(var2, this.toMove.size() - var1));
      this.toMove.clear();
      this.toMove.addAll(var3);
      this.toMove.addAll(var4);
      this.toMove.addAll(var5);
   }

   public boolean f(BlockPos var1) {
      for(EnumFacing var6 : EnumFacing.values()) {
         if (var6.getAxis() != this.moveDirection.getAxis() && !this.c(var1.offset(var6))) {
            return false;
         }
      }

      return true;
   }

   public List getBlocksToMove() {
      return this.toMove;
   }

   public List getBlocksToDestroy() {
      return this.toDestroy;
   }
}
