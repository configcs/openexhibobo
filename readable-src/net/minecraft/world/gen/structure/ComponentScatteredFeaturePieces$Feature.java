package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public abstract class ComponentScatteredFeaturePieces$Feature extends StructureComponent {
   public int scatteredFeatureSizeX;
   public int scatteredFeatureSizeY;
   public int scatteredFeatureSizeZ;
   public int k = -1;

   public ComponentScatteredFeaturePieces$Feature() {
   }

   public ComponentScatteredFeaturePieces$Feature(Random var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      super(0);
      this.scatteredFeatureSizeX = var5;
      this.scatteredFeatureSizeY = var6;
      this.scatteredFeatureSizeZ = var7;
      this.coordBaseMode = EnumFacing$Plane.HORIZONTAL.random(var1);
      switch (ComponentScatteredFeaturePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
         case 1:
         case 2:
            this.boundingBox = new StructureBoundingBox(var2, var3, var4, var2 + var5 - 1, var3 + var6 - 1, var4 + var7 - 1);
            break;
         default:
            this.boundingBox = new StructureBoundingBox(var2, var3, var4, var2 + var7 - 1, var3 + var6 - 1, var4 + var5 - 1);
      }
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      var1.setInteger("Width", this.scatteredFeatureSizeX);
      var1.setInteger("Height", this.scatteredFeatureSizeY);
      var1.setInteger("Depth", this.scatteredFeatureSizeZ);
      var1.setInteger("HPos", this.k);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      this.scatteredFeatureSizeX = var1.getInteger("Width");
      this.scatteredFeatureSizeY = var1.getInteger("Height");
      this.scatteredFeatureSizeZ = var1.getInteger("Depth");
      this.k = var1.getInteger("HPos");
   }

   public boolean S(World var1, StructureBoundingBox var2, int var3) {
      if (this.k >= 0) {
         return true;
      }

      int var5 = 0;
      int var6 = 0;
      BlockPos$MutableBlockPos var7 = new BlockPos$MutableBlockPos();

      for (int var8 = this.boundingBox.minZ; var8 <= this.boundingBox.maxZ; var8++) {
         for (int var9 = this.boundingBox.minX; var9 <= this.boundingBox.maxX; var9++) {
            var7.set(var9, 64, var8);
            if (var2.isVecInside(var7)) {
               var5 += Math.max(var1.getTopSolidOrLiquidBlock(var7).getY(), var1.provider.getAverageGroundLevel());
               var6++;
            }
         }
      }

      if (var6 == 0) {
         return false;
      }

      this.k = var5 / var6;
      this.boundingBox.offset(0, this.k - this.boundingBox.minY + var3, 0);
      return true;
   }
}
