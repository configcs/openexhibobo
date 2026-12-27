package client.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockWall;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;

public class AStarPathFinder {
   public ArrayList arrayList = new ArrayList();
   public ArrayList arrayList_2 = new ArrayList();
   ArrayList arrayList_3 = new ArrayList();
   HashMap hashMap = new HashMap();
   HashMap hashMap_2 = new HashMap();
   public static Minecraft mc = Minecraft.getMinecraft();
   long elapsedTimeNanos = 0L;
   int iterations = 0;

   public ArrayList getArrayListForPathNode(PathNode var1) {
      ArrayList var3 = new ArrayList();
      BlockPos var4 = var1.getBlockPos();

      for(BlockPos var6 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBox(var4.add(1, 1, 1), var4.add(-1, -1, -1)))) {
         if (!var6.equals(var4) && (var6.getX() <= var4.getX() || var6.getZ() <= var4.getZ()) && (var6.getX() >= var4.getX() || var6.getZ() >= var4.getZ()) && (var6.getX() >= var4.getX() || var6.getZ() <= var4.getZ()) && (var6.getX() <= var4.getX() || var6.getZ() >= var4.getZ()) && (var6.getY() >= var4.getY() || isBlock(Pathfinder.getBlockForBlockPos(var6.up(2)))) && (var6.getY() <= var4.getY() || isBlock(Pathfinder.getBlockForBlockPos(var4.up(2))))) {
            PathNode var7 = this.getPathNodeForBlockPos(var6);
            if (var7 != null) {
               var3.add(var7);
            }
         }
      }

      return var3;
   }

   public void processPathNode_2(PathNode var1) {
      this.arrayList_3.remove(var1);
      this.hashMap.remove(var1.posHash);
      this.hashMap_2.put(var1.posHash, var1);
   }

   public void processPathNode(PathNode var1) {
      this.hashMap.put(var1.posHash, var1);
      this.arrayList_3.add(var1);
   }

   public void findPath(BlockPos var1, BlockPos var2) {
      this.elapsedTimeNanos = 0L;
      this.hashMap.clear();
      this.hashMap_2.clear();
      this.arrayList_3.clear();
      PathNode var4 = this.getPathNodeForBlockPos(var1);
      PathNode var5 = this.getPathNodeForBlockPos(var2);
      this.processPathNode(var4);
      long var6 = System.nanoTime();
      int var8 = 0;
      if (this.hashMap.values().size() > 0) {
         PathNode var9 = (PathNode)this.arrayList_3.get(0);
         if (var8 > 21000) {
            this.arrayList = null;
            return;
         }

         double var10 = var9.totalCost;
         int var12 = 1;
         if (var12 < this.arrayList_3.size()) {
            PathNode var13 = (PathNode)this.arrayList_3.get(var12);
            double var14 = var13.totalCost;
            if (var14 < var10 || var14 == var9.totalCost && var13.heuristicCost < var9.heuristicCost) {
               var9 = var13;
            }

            ++var12;
         }

         this.processPathNode_2(var9);
         this.arrayList_2.add(var9);
         if (var9.getBlockPos().equals(var5.getBlockPos())) {
            var5.pathNode = var9;
            this.reconstructPath(var4, var5);
            return;
         }

         for(PathNode var20 : client.util.DecompilerRuntime.<PathNode>asIterable(this.getArrayListForPathNode(var9))) {
            if (var20.isWalkable() || var20.isOpen() || var20.isClosed()) {
               if (this.isPathNode_2(var20)) {
               }

               double var21 = var9.pathCost + PathNode.distance(var9.getBlockPos(), var5.getBlockPos());
               boolean var16 = this.isPathNode(var20);
               if (var21 < var20.pathCost || !var16) {
                  var20.pathCost = var21;
                  var20.heuristicCost = PathNode.distance(var20.getBlockPos(), var5.getBlockPos());
                  var20.pathNode = var9;
                  if (!var16) {
                     this.processPathNode(var20);
                  }
               }
               break;
            }
         }

         ++var8;
      }

   }

   public boolean isPathNode(PathNode var1) {
      boolean var2 = this.hashMap.get(var1.posHash) != null;
      return var2;
   }

   public boolean isPathNode_2(PathNode var1) {
      boolean var2 = this.hashMap_2.get(var1.posHash) != null;
      return var2;
   }

   public void reconstructPath(PathNode var1, PathNode var2) {
      ArrayList var4 = new ArrayList();

      for(PathNode var5 = var2; !var5.equals(var1); var5 = var5.pathNode) {
         var4.add(var5);
      }

      var4.add(var1);
      Collections.reverse(var4);
      this.arrayList = var4;
   }

   public PathNode getPathNodeForBlockPos(BlockPos var1) {
      PathNode var2 = (new PathNode(!isBlock_3(Pathfinder.getBlockForBlockPos(var1.down())) && isBlock(Pathfinder.getBlockForBlockPos(var1)) && isBlock(Pathfinder.getBlockForBlockPos(var1.up())), var1)).computePathNode(var1.hashCode());
      var2.setClosed(false);
      var2.setOpen(false);
      return var2;
   }

   public static boolean isBlock(Block var0) {
      return var0.getMaterial() == Material.air || var0.getMaterial() == Material.plants && !(var0 instanceof BlockLilyPad) || var0.getMaterial() == Material.vine || var0.getMaterial() == Material.water || var0.getMaterial() == Material.circuits || var0 instanceof BlockSign || var0 instanceof BlockWallSign || var0 instanceof BlockLadder;
   }

   public static boolean isBlock_2(Block var0) {
      return var0.getMaterial() != Material.air && (var0 instanceof BlockLilyPad || var0.getMaterial() == Material.vine || var0 instanceof BlockLadder || var0.a());
   }

   public static boolean isBlock_3(Block var0) {
      return var0 instanceof BlockFence || var0 instanceof BlockFenceGate || var0 instanceof BlockWall;
   }

   public static boolean isPathNode_3(PathNode var0) {
      if (!var0.isWalkable()) {
         return false;
      } else {
         BlockPos var2 = var0.getBlockPos();
         if (isBlock(Pathfinder.getBlockForBlockPos(var2.down()))) {
            return false;
         } else {
            for(int var3 = 1; var3 < 9; ++var3) {
               BlockPos var4 = new BlockPos(var2.getX(), var2.getY() - var3, var2.getZ());
               if (isBlock(Pathfinder.getBlockForBlockPos(var4)) && var3 < 8 && isBlock(Pathfinder.getBlockForBlockPos(var4.up()))) {
                  var0.setBlockPos_2(var4);
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static boolean isPathNode_4(PathNode var0) {
      if (!var0.isWalkable()) {
         return false;
      } else {
         BlockPos var2 = var0.getBlockPos();
         if (isBlock(Pathfinder.getBlockForBlockPos(var2.up()))) {
            return false;
         } else {
            for(int var3 = 1; var3 < 9; ++var3) {
               BlockPos var4 = new BlockPos(var2.getX(), var2.getY() + var3, var2.getZ());
               if (isBlock(Pathfinder.getBlockForBlockPos(var4)) && var3 < 8 && isBlock(Pathfinder.getBlockForBlockPos(var4.up()))) {
                  var0.setBlockPos_3(var4);
                  return true;
               }
            }

            return false;
         }
      }
   }
}
