package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureStrongholdPieces$Corridor extends StructureStrongholdPieces$Stronghold {
   public int T;

   public StructureStrongholdPieces$Corridor() {
   }

   public StructureStrongholdPieces$Corridor(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.boundingBox = var3;
      this.T = var4 != EnumFacing.NORTH && var4 != EnumFacing.SOUTH ? var3.getXSize() : var3.getZSize();
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setInteger("Steps", this.T);
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.T = var1.getInteger("Steps");
   }

   public static StructureBoundingBox H(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5) {
      boolean var7 = true;
      StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -1, -1, 0, 5, 5, 4, var5);
      StructureComponent var9 = StructureComponent.findIntersecting(var0, var8);
      if (var9 == null) {
         return null;
      } else {
         if (var9.getBoundingBox().minY == var8.minY) {
            for(int var10 = 3; var10 >= 1; --var10) {
               var8 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -1, -1, 0, 5, 5, var10 - 1, var5);
               if (!var9.getBoundingBox().intersectsWith(var8)) {
                  return StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -1, -1, 0, 5, 5, var10, var5);
               }
            }
         }

         return null;
      }
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      } else {
         for(int var5 = 0; var5 < this.T; ++var5) {
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 0, 0, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 1, 0, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 2, 0, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 3, 0, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 4, 0, var5, var3);

            for(int var6 = 1; var6 <= 3; ++var6) {
               this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 0, var6, var5, var3);
               this.setBlockState(var1, Blocks.air.getDefaultState(), 1, var6, var5, var3);
               this.setBlockState(var1, Blocks.air.getDefaultState(), 2, var6, var5, var3);
               this.setBlockState(var1, Blocks.air.getDefaultState(), 3, var6, var5, var3);
               this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 4, var6, var5, var3);
            }

            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 0, 4, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 1, 4, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 2, 4, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 3, 4, var5, var3);
            this.setBlockState(var1, Blocks.stonebrick.getDefaultState(), 4, 4, var5, var3);
         }

         return true;
      }
   }
}
