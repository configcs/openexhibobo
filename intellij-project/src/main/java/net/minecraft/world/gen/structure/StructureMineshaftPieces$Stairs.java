package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureMineshaftPieces$Stairs extends StructureComponent {
   public StructureMineshaftPieces$Stairs() {
   }

   public StructureMineshaftPieces$Stairs(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.boundingBox = var3;
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
   }

   public static StructureBoundingBox V(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5) {
      StructureBoundingBox var7 = new StructureBoundingBox(var2, var3 - 5, var4, var2, var3 + 2, var4);
      switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[var5.ordinal()]) {
         case 1:
            var7.maxX = var2 + 2;
            var7.minZ = var4 - 8;
            break;
         case 2:
            var7.maxX = var2 + 2;
            var7.maxZ = var4 + 8;
            break;
         case 3:
            var7.minX = var2 - 8;
            var7.maxZ = var4 + 2;
            break;
         case 4:
            var7.maxX = var2 + 8;
            var7.maxZ = var4 + 2;
      }

      return StructureComponent.findIntersecting(var0, var7) != null ? null : var7;
   }

   @Override
   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      int var5 = this.getComponentType();
      if (this.coordBaseMode != null) {
         switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5);
               break;
            case 2:
               StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5);
               break;
            case 3:
               StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.WEST, var5);
               break;
            case 4:
               StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.EAST, var5);
         }
      }
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      }

      this.fillWithBlocks(var1, var3, 0, 5, 0, 2, 7, 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 0, 0, 7, 2, 2, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);

      for (int var5 = 0; var5 < 5; var5++) {
         this.fillWithBlocks(
            var1, var3, 0, 5 - var5 - (var5 < 4 ? 1 : 0), 2 + var5, 2, 7 - var5, 2 + var5, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false
         );
      }

      return true;
   }
}
