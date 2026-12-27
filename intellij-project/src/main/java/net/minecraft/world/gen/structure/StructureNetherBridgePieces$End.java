package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureNetherBridgePieces$End extends StructureNetherBridgePieces$Piece {
   public int fillSeed;

   public StructureNetherBridgePieces$End() {
   }

   public StructureNetherBridgePieces$End(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.boundingBox = var3;
      this.fillSeed = var2.nextInt();
   }

   public static StructureNetherBridgePieces$End Y(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5, int var6) {
      StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -1, -3, 0, 5, 10, 8, var5);
      return isAboveGround(var7) && StructureComponent.findIntersecting(var0, var7) == null ? new StructureNetherBridgePieces$End(var6, var1, var7, var5) : null;
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.fillSeed = var1.getInteger("Seed");
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setInteger("Seed", this.fillSeed);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      Random var5 = new Random((long)this.fillSeed);

      for(int var6 = 0; var6 <= 4; ++var6) {
         for(int var7 = 3; var7 <= 4; ++var7) {
            int var8 = var5.nextInt(8);
            this.fillWithBlocks(var1, var3, var6, var7, 0, var6, var7, var8, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         }
      }

      int var9 = var5.nextInt(8);
      this.fillWithBlocks(var1, var3, 0, 5, 0, 0, 5, var9, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      var9 = var5.nextInt(8);
      this.fillWithBlocks(var1, var3, 4, 5, 0, 4, 5, var9, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);

      for(int var11 = 0; var11 <= 4; ++var11) {
         int var13 = var5.nextInt(5);
         this.fillWithBlocks(var1, var3, var11, 2, 0, var11, 2, var13, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
      }

      for(int var12 = 0; var12 <= 4; ++var12) {
         for(int var14 = 0; var14 <= 1; ++var14) {
            int var15 = var5.nextInt(3);
            this.fillWithBlocks(var1, var3, var12, var14, 0, var12, var14, var15, Blocks.nether_brick.getDefaultState(), Blocks.nether_brick.getDefaultState(), false);
         }
      }

      return true;
   }
}
