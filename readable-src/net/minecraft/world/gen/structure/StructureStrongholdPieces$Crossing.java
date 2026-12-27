package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureStrongholdPieces$Crossing extends StructureStrongholdPieces$Stronghold {
   public boolean C;
   public boolean s;
   public boolean t;
   public boolean S;

   public StructureStrongholdPieces$Crossing() {
   }

   public StructureStrongholdPieces$Crossing(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.x = this.getRandomDoor(var2);
      this.boundingBox = var3;
      this.C = var2.nextBoolean();
      this.s = var2.nextBoolean();
      this.t = var2.nextBoolean();
      this.S = var2.nextInt(3) > 0;
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setBoolean("leftLow", this.C);
      var1.setBoolean("leftHigh", this.s);
      var1.setBoolean("rightLow", this.t);
      var1.setBoolean("rightHigh", this.S);
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.C = var1.getBoolean("leftLow");
      this.s = var1.getBoolean("leftHigh");
      this.t = var1.getBoolean("rightLow");
      this.S = var1.getBoolean("rightHigh");
   }

   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      int var4 = 3;
      int var5 = 5;
      if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.NORTH) {
         var4 = 8 - var4;
         var5 = 8 - var5;
      }

      this.E((StructureStrongholdPieces$Stairs2)var1, var2, var3, 5, 1);
      if (this.C) {
         this.V((StructureStrongholdPieces$Stairs2)var1, var2, var3, var4, 1);
      }

      if (this.s) {
         this.V((StructureStrongholdPieces$Stairs2)var1, var2, var3, var5, 7);
      }

      if (this.t) {
         this.l((StructureStrongholdPieces$Stairs2)var1, var2, var3, var4, 1);
      }

      if (this.S) {
         this.l((StructureStrongholdPieces$Stairs2)var1, var2, var3, var5, 7);
      }

   }

   public static StructureStrongholdPieces$Crossing p(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5, int var6) {
      StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -4, -3, 0, 10, 9, 11, var5);
      return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(var0, var7) == null ? new StructureStrongholdPieces$Crossing(var6, var1, var7, var5) : null;
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      } else {
         this.fillWithRandomizedBlocks(var1, var3, 0, 0, 0, 9, 8, 10, true, var2, StructureStrongholdPieces.strongholdStones);
         this.placeDoor(var1, var2, var3, this.x, 4, 3, 0);
         if (this.C) {
            this.fillWithBlocks(var1, var3, 0, 3, 1, 0, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         if (this.t) {
            this.fillWithBlocks(var1, var3, 9, 3, 1, 9, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         if (this.s) {
            this.fillWithBlocks(var1, var3, 0, 5, 7, 0, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         if (this.S) {
            this.fillWithBlocks(var1, var3, 9, 5, 7, 9, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         this.fillWithBlocks(var1, var3, 5, 1, 10, 7, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithRandomizedBlocks(var1, var3, 1, 2, 1, 8, 2, 6, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(var1, var3, 4, 1, 5, 4, 4, 9, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(var1, var3, 8, 1, 5, 8, 4, 9, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(var1, var3, 1, 4, 7, 3, 4, 9, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(var1, var3, 1, 3, 5, 3, 3, 6, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithBlocks(var1, var3, 1, 3, 4, 3, 3, 4, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 1, 4, 6, 3, 4, 6, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithRandomizedBlocks(var1, var3, 5, 1, 7, 7, 1, 8, false, var2, StructureStrongholdPieces.strongholdStones);
         this.fillWithBlocks(var1, var3, 5, 1, 9, 7, 1, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 5, 2, 7, 7, 2, 7, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 4, 5, 7, 4, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 8, 5, 7, 8, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 5, 5, 7, 7, 5, 9, Blocks.double_stone_slab.getDefaultState(), Blocks.double_stone_slab.getDefaultState(), false);
         this.setBlockState(var1, Blocks.torch.getDefaultState(), 6, 5, 6, var3);
         return true;
      }
   }
}
