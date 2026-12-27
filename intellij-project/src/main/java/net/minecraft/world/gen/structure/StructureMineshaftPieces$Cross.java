package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureMineshaftPieces$Cross extends StructureComponent {
   public EnumFacing corridorDirection;
   public boolean isMultipleFloors;

   public StructureMineshaftPieces$Cross() {
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      var1.setBoolean("tf", this.isMultipleFloors);
      var1.setInteger("D", this.corridorDirection.getHorizontalIndex());
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      this.isMultipleFloors = var1.getBoolean("tf");
      this.corridorDirection = EnumFacing.getHorizontal(var1.getInteger("D"));
   }

   public StructureMineshaftPieces$Cross(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.corridorDirection = var4;
      this.boundingBox = var3;
      this.isMultipleFloors = var3.getYSize() > 3;
   }

   public static StructureBoundingBox o(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5) {
      StructureBoundingBox var7 = new StructureBoundingBox(var2, var3, var4, var2, var3 + 2, var4);
      if (var1.nextInt(4) == 0) {
         var7.maxY += 4;
      }

      switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[var5.ordinal()]) {
         case 1:
            var7.minX = var2 - 1;
            var7.maxX = var2 + 3;
            var7.minZ = var4 - 4;
            break;
         case 2:
            var7.minX = var2 - 1;
            var7.maxX = var2 + 3;
            var7.maxZ = var4 + 4;
            break;
         case 3:
            var7.minX = var2 - 4;
            var7.minZ = var4 - 1;
            var7.maxZ = var4 + 3;
            break;
         case 4:
            var7.maxX = var2 + 4;
            var7.minZ = var4 - 1;
            var7.maxZ = var4 + 3;
      }

      return StructureComponent.findIntersecting(var0, var7) != null ? null : var7;
   }

   @Override
   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      int var5 = this.getComponentType();
      switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.corridorDirection.ordinal()]) {
         case 1:
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, var5);
            break;
         case 2:
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, var5);
            break;
         case 3:
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, var5);
            break;
         case 4:
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5);
            StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, var5);
      }

      if (this.isMultipleFloors) {
         if (var3.nextBoolean()) {
            StructureMineshaftPieces.W(
               var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5
            );
         }

         if (var3.nextBoolean()) {
            StructureMineshaftPieces.W(
               var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.WEST, var5
            );
         }

         if (var3.nextBoolean()) {
            StructureMineshaftPieces.W(
               var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.EAST, var5
            );
         }

         if (var3.nextBoolean()) {
            StructureMineshaftPieces.W(
               var1, var2, var3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5
            );
         }
      }
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      }

      if (this.isMultipleFloors) {
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.minZ,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY + 3 - 1,
            this.boundingBox.maxZ,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX,
            this.boundingBox.minY + 3 - 1,
            this.boundingBox.maxZ - 1,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY - 2,
            this.boundingBox.minZ,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.maxY - 2,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY + 3,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX - 1,
            this.boundingBox.minY + 3,
            this.boundingBox.maxZ - 1,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
      } else {
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX + 1,
            this.boundingBox.minY,
            this.boundingBox.minZ,
            this.boundingBox.maxX - 1,
            this.boundingBox.maxY,
            this.boundingBox.maxZ,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
         this.fillWithBlocks(
            var1,
            var3,
            this.boundingBox.minX,
            this.boundingBox.minY,
            this.boundingBox.minZ + 1,
            this.boundingBox.maxX,
            this.boundingBox.maxY,
            this.boundingBox.maxZ - 1,
            Blocks.air.getDefaultState(),
            Blocks.air.getDefaultState(),
            false
         );
      }

      this.fillWithBlocks(
         var1,
         var3,
         this.boundingBox.minX + 1,
         this.boundingBox.minY,
         this.boundingBox.minZ + 1,
         this.boundingBox.minX + 1,
         this.boundingBox.maxY,
         this.boundingBox.minZ + 1,
         Blocks.planks.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );
      this.fillWithBlocks(
         var1,
         var3,
         this.boundingBox.minX + 1,
         this.boundingBox.minY,
         this.boundingBox.maxZ - 1,
         this.boundingBox.minX + 1,
         this.boundingBox.maxY,
         this.boundingBox.maxZ - 1,
         Blocks.planks.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );
      this.fillWithBlocks(
         var1,
         var3,
         this.boundingBox.maxX - 1,
         this.boundingBox.minY,
         this.boundingBox.minZ + 1,
         this.boundingBox.maxX - 1,
         this.boundingBox.maxY,
         this.boundingBox.minZ + 1,
         Blocks.planks.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );
      this.fillWithBlocks(
         var1,
         var3,
         this.boundingBox.maxX - 1,
         this.boundingBox.minY,
         this.boundingBox.maxZ - 1,
         this.boundingBox.maxX - 1,
         this.boundingBox.maxY,
         this.boundingBox.maxZ - 1,
         Blocks.planks.getDefaultState(),
         Blocks.air.getDefaultState(),
         false
      );

      for (int var5 = this.boundingBox.minX; var5 <= this.boundingBox.maxX; var5++) {
         for (int var6 = this.boundingBox.minZ; var6 <= this.boundingBox.maxZ; var6++) {
            if (this.getBlockStateFromPos(var1, var5, this.boundingBox.minY - 1, var6, var3).getBlock().getMaterial() == Material.air) {
               this.setBlockState(var1, Blocks.planks.getDefaultState(), var5, this.boundingBox.minY - 1, var6, var3);
            }
         }
      }

      return true;
   }
}
