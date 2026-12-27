package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockSandStone$EnumType;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class StructureVillagePieces$Village extends StructureComponent {
   public int V = -1;
   public int villagersSpawned;
   public boolean isDesertVillage;

   public StructureVillagePieces$Village() {
   }

   public StructureVillagePieces$Village(StructureVillagePieces$Start var1, int var2) {
      super(var2);
      if (var1 != null) {
         this.isDesertVillage = var1.inDesert;
      }
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      var1.setInteger("HPos", this.V);
      var1.setInteger("VCount", this.villagersSpawned);
      var1.setBoolean("Desert", this.isDesertVillage);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      this.V = var1.getInteger("HPos");
      this.villagersSpawned = var1.getInteger("VCount");
      this.isDesertVillage = var1.getBoolean("Desert");
   }

   public StructureComponent Z(StructureVillagePieces$Start var1, List var2, Random var3, int var4, int var5) {
      if (this.coordBaseMode != null) {
         switch (StructureVillagePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.WEST,
                  this.getComponentType()
               );
            case 2:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.WEST,
                  this.getComponentType()
               );
            case 3:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType()
               );
            case 4:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType()
               );
         }
      }

      return null;
   }

   public StructureComponent C(StructureVillagePieces$Start var1, List var2, Random var3, int var4, int var5) {
      if (this.coordBaseMode != null) {
         switch (StructureVillagePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.EAST,
                  this.getComponentType()
               );
            case 2:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.EAST,
                  this.getComponentType()
               );
            case 3:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType()
               );
            case 4:
               return StructureVillagePieces.n(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType()
               );
         }
      }

      return null;
   }

   public int getAverageGroundLevel(World var1, StructureBoundingBox var2) {
      int var4 = 0;
      int var5 = 0;
      BlockPos$MutableBlockPos var6 = new BlockPos$MutableBlockPos();

      for (int var7 = this.boundingBox.minZ; var7 <= this.boundingBox.maxZ; var7++) {
         for (int var8 = this.boundingBox.minX; var8 <= this.boundingBox.maxX; var8++) {
            var6.set(var8, 64, var7);
            if (var2.isVecInside(var6)) {
               var4 += Math.max(var1.getTopSolidOrLiquidBlock(var6).getY(), var1.provider.getAverageGroundLevel());
               var5++;
            }
         }
      }

      return var5 == 0 ? -1 : var4 / var5;
   }

   public static boolean canVillageGoDeeper(StructureBoundingBox var0) {
      return var0 != null && var0.minY > 10;
   }

   public void spawnVillagers(World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6) {
      if (this.villagersSpawned < var6) {
         for (int var8 = this.villagersSpawned; var8 < var6; var8++) {
            int var9 = this.J(var3 + var8, var5);
            int var10 = this.getYWithOffset(var4);
            int var11 = this.B(var3 + var8, var5);
            if (!var2.isVecInside(new BlockPos(var9, var10, var11))) {
               break;
            }

            this.villagersSpawned++;
            EntityVillager var12 = new EntityVillager(var1);
            var12.setLocationAndAngles(var9 + 0.5, var10, var11 + 0.5, 0.0F, 0.0F);
            var12.onInitialSpawn(var1.getDifficultyForLocation(new BlockPos(var12)), (IEntityLivingData)null);
            var12.setProfession(this.A(var8, var12.getProfession()));
            var1.spawnEntityInWorld(var12);
         }
      }
   }

   public int A(int var1, int var2) {
      return var2;
   }

   public IBlockState W(IBlockState var1) {
      if (this.isDesertVillage) {
         if (var1.getBlock() == Blocks.log || var1.getBlock() == Blocks.log2) {
            return Blocks.sandstone.getDefaultState();
         }

         if (var1.getBlock() == Blocks.cobblestone) {
            return Blocks.sandstone.getStateFromMeta(BlockSandStone$EnumType.DEFAULT.getMetadata());
         }

         if (var1.getBlock() == Blocks.planks) {
            return Blocks.sandstone.getStateFromMeta(BlockSandStone$EnumType.SMOOTH.getMetadata());
         }

         if (var1.getBlock() == Blocks.oak_stairs) {
            return Blocks.sandstone_stairs.getDefaultState().withProperty(BlockStairs.FACING, (EnumFacing)var1.getValue(BlockStairs.FACING));
         }

         if (var1.getBlock() == Blocks.stone_stairs) {
            return Blocks.sandstone_stairs.getDefaultState().withProperty(BlockStairs.FACING, (EnumFacing)var1.getValue(BlockStairs.FACING));
         }

         if (var1.getBlock() == Blocks.gravel) {
            return Blocks.sandstone.getDefaultState();
         }
      }

      return var1;
   }

   @Override
   public void setBlockState(World var1, IBlockState var2, int var3, int var4, int var5, StructureBoundingBox var6) {
      IBlockState var7 = this.W(var2);
      super.setBlockState(var1, var7, var3, var4, var5, var6);
   }

   @Override
   public void fillWithBlocks(
      World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, IBlockState var9, IBlockState var10, boolean var11
   ) {
      IBlockState var12 = this.W(var9);
      IBlockState var13 = this.W(var10);
      super.fillWithBlocks(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var11);
   }

   @Override
   public void replaceAirAndLiquidDownwards(World var1, IBlockState var2, int var3, int var4, int var5, StructureBoundingBox var6) {
      IBlockState var7 = this.W(var2);
      super.replaceAirAndLiquidDownwards(var1, var7, var3, var4, var5, var6);
   }

   public void t(boolean var1) {
      this.isDesertVillage = var1;
   }
}
