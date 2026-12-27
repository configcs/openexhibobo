package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class StructureVillagePieces$Field1 extends StructureVillagePieces$Village {
   public Block cropTypeA;
   public Block cropTypeB;
   public Block cropTypeC;
   public Block cropTypeD;

   public StructureVillagePieces$Field1() {
   }

   public StructureVillagePieces$Field1(StructureVillagePieces$Start var1, int var2, Random var3, StructureBoundingBox var4, EnumFacing var5) {
      super(var1, var2);
      this.coordBaseMode = var5;
      this.boundingBox = var4;
      this.cropTypeA = this.t(var3);
      this.cropTypeB = this.t(var3);
      this.cropTypeC = this.t(var3);
      this.cropTypeD = this.t(var3);
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setInteger("CA", Block.blockRegistry.getIDForObject(this.cropTypeA));
      var1.setInteger("CB", Block.blockRegistry.getIDForObject(this.cropTypeB));
      var1.setInteger("CC", Block.blockRegistry.getIDForObject(this.cropTypeC));
      var1.setInteger("CD", Block.blockRegistry.getIDForObject(this.cropTypeD));
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.cropTypeA = Block.getBlockById(var1.getInteger("CA"));
      this.cropTypeB = Block.getBlockById(var1.getInteger("CB"));
      this.cropTypeC = Block.getBlockById(var1.getInteger("CC"));
      this.cropTypeD = Block.getBlockById(var1.getInteger("CD"));
   }

   public Block t(Random var1) {
      switch (var1.nextInt(5)) {
         case 0 -> {
            return Blocks.carrots;
         }
         case 1 -> {
            return Blocks.potatoes;
         }
         default -> {
            return Blocks.wheat;
         }
      }
   }

   public static StructureVillagePieces$Field1 w(StructureVillagePieces$Start var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(var3, var4, var5, 0, 0, 0, 13, 4, 9, var6);
      return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(var1, var8) == null ? new StructureVillagePieces$Field1(var0, var7, var2, var8, var6) : null;
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.V < 0) {
         this.V = this.getAverageGroundLevel(var1, var3);
         if (this.V < 0) {
            return true;
         }

         this.boundingBox.offset(0, this.V - this.boundingBox.maxY + 4 - 1, 0);
      }

      this.fillWithBlocks(var1, var3, 0, 1, 0, 12, 4, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 1, 0, 1, 2, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 4, 0, 1, 5, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 7, 0, 1, 8, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 10, 0, 1, 11, 0, 7, Blocks.farmland.getDefaultState(), Blocks.farmland.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 0, 0, 0, 0, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 6, 0, 0, 6, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 12, 0, 0, 12, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 1, 0, 0, 11, 0, 0, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 1, 0, 8, 11, 0, 8, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 3, 0, 1, 3, 0, 7, Blocks.water.getDefaultState(), Blocks.water.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 9, 0, 1, 9, 0, 7, Blocks.water.getDefaultState(), Blocks.water.getDefaultState(), false);

      for(int var5 = 1; var5 <= 7; ++var5) {
         this.setBlockState(var1, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 1, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeA.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 2, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 4, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeB.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 5, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeC.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 7, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeC.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 8, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeD.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 10, 1, var5, var3);
         this.setBlockState(var1, this.cropTypeD.getStateFromMeta(MathHelper.getRandomIntegerInRange(var2, 2, 7)), 11, 1, var5, var3);
      }

      for(int var7 = 0; var7 < 9; ++var7) {
         for(int var6 = 0; var6 < 13; ++var6) {
            this.clearCurrentPositionBlocksUpwards(var1, var6, 4, var7, var3);
            this.replaceAirAndLiquidDownwards(var1, Blocks.dirt.getDefaultState(), var6, -1, var7, var3);
         }
      }

      return true;
   }
}
