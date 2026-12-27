package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class StructureVillagePieces$Path extends StructureVillagePieces$Road {
   public int length;

   public StructureVillagePieces$Path() {
   }

   public StructureVillagePieces$Path(StructureVillagePieces$Start var1, int var2, Random var3, StructureBoundingBox var4, EnumFacing var5) {
      super(var1, var2);
      this.coordBaseMode = var5;
      this.boundingBox = var4;
      this.length = Math.max(var4.getXSize(), var4.getZSize());
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setInteger("Length", this.length);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.length = var1.getInteger("Length");
   }

   @Override
   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      boolean var5 = false;

      for (int var6 = var3.nextInt(5); var6 < this.length - 8; var6 += 2 + var3.nextInt(5)) {
         StructureComponent var7 = this.Z((StructureVillagePieces$Start)var1, var2, var3, 0, var6);
         if (var7 != null) {
            var6 += Math.max(var7.boundingBox.getXSize(), var7.boundingBox.getZSize());
            var5 = true;
         }
      }

      for (int var8 = var3.nextInt(5); var8 < this.length - 8; var8 += 2 + var3.nextInt(5)) {
         StructureComponent var9 = this.C((StructureVillagePieces$Start)var1, var2, var3, 0, var8);
         if (var9 != null) {
            var8 += Math.max(var9.boundingBox.getXSize(), var9.boundingBox.getZSize());
            var5 = true;
         }
      }

      if (var5 && var3.nextInt(3) > 0 && this.coordBaseMode != null) {
         switch (StructureVillagePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  EnumFacing.WEST,
                  this.getComponentType()
               );
               break;
            case 2:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY,
                  this.boundingBox.maxZ - 2,
                  EnumFacing.WEST,
                  this.getComponentType()
               );
               break;
            case 3:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType()
               );
               break;
            case 4:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.maxX - 2,
                  this.boundingBox.minY,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType()
               );
         }
      }

      if (var5 && var3.nextInt(3) > 0 && this.coordBaseMode != null) {
         switch (StructureVillagePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  EnumFacing.EAST,
                  this.getComponentType()
               );
               break;
            case 2:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.maxZ - 2,
                  EnumFacing.EAST,
                  this.getComponentType()
               );
               break;
            case 3:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType()
               );
               break;
            case 4:
               StructureVillagePieces.Y(
                  (StructureVillagePieces$Start)var1,
                  var2,
                  var3,
                  this.boundingBox.maxX - 2,
                  this.boundingBox.minY,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType()
               );
         }
      }
   }

   public static StructureBoundingBox Q(StructureVillagePieces$Start var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6) {
      for (int var8 = 7 * MathHelper.getRandomIntegerInRange(var2, 3, 5); var8 >= 7; var8 -= 7) {
         StructureBoundingBox var9 = StructureBoundingBox.getComponentToAddBoundingBox(var3, var4, var5, 0, 0, 0, 3, 3, var8, var6);
         if (StructureComponent.findIntersecting(var1, var9) == null) {
            return var9;
         }
      }

      return null;
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      IBlockState var5 = this.W(Blocks.gravel.getDefaultState());
      IBlockState var6 = this.W(Blocks.cobblestone.getDefaultState());

      for (int var7 = this.boundingBox.minX; var7 <= this.boundingBox.maxX; var7++) {
         for (int var8 = this.boundingBox.minZ; var8 <= this.boundingBox.maxZ; var8++) {
            BlockPos var9 = new BlockPos(var7, 64, var8);
            if (var3.isVecInside(var9)) {
               var9 = var1.getTopSolidOrLiquidBlock(var9).down();
               var1.setBlockState(var9, var5, 2);
               var1.setBlockState(var9.down(), var6, 2);
            }
         }
      }

      return true;
   }
}
