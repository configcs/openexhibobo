package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockFlowerPot$EnumFlowerType;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class ComponentScatteredFeaturePieces$SwampHut extends ComponentScatteredFeaturePieces$Feature {
   public boolean hasWitch;

   public ComponentScatteredFeaturePieces$SwampHut() {
   }

   public ComponentScatteredFeaturePieces$SwampHut(Random var1, int var2, int var3) {
      super(var1, var2, 64, var3, 7, 7, 9);
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setBoolean("Witch", this.hasWitch);
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.hasWitch = var1.getBoolean("Witch");
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (!this.S(var1, var3, 0)) {
         return false;
      } else {
         this.fillWithBlocks(var1, var3, 1, 1, 1, 5, 1, 7, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 1, 4, 2, 5, 4, 7, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 2, 1, 0, 4, 1, 0, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 2, 2, 2, 3, 3, 2, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 1, 2, 3, 1, 3, 6, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 5, 2, 3, 5, 3, 6, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 2, 2, 7, 4, 3, 7, Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), Blocks.planks.getStateFromMeta(BlockPlanks$EnumType.SPRUCE.getMetadata()), false);
         this.fillWithBlocks(var1, var3, 1, 0, 2, 1, 3, 2, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 5, 0, 2, 5, 3, 2, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 1, 0, 7, 1, 3, 7, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 5, 0, 7, 5, 3, 7, Blocks.log.getDefaultState(), Blocks.log.getDefaultState(), false);
         this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 2, 3, 2, var3);
         this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 3, 3, 7, var3);
         this.setBlockState(var1, Blocks.air.getDefaultState(), 1, 3, 4, var3);
         this.setBlockState(var1, Blocks.air.getDefaultState(), 5, 3, 4, var3);
         this.setBlockState(var1, Blocks.air.getDefaultState(), 5, 3, 5, var3);
         this.setBlockState(var1, Blocks.flower_pot.getDefaultState().withProperty(BlockFlowerPot.CONTENTS, BlockFlowerPot$EnumFlowerType.MUSHROOM_RED), 1, 3, 5, var3);
         this.setBlockState(var1, Blocks.crafting_table.getDefaultState(), 3, 2, 6, var3);
         this.setBlockState(var1, Blocks.cauldron.getDefaultState(), 4, 2, 6, var3);
         this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 1, 2, 1, var3);
         this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 5, 2, 1, var3);
         int var5 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int var6 = this.getMetadataWithOffset(Blocks.oak_stairs, 1);
         int var7 = this.getMetadataWithOffset(Blocks.oak_stairs, 0);
         int var8 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);
         this.fillWithBlocks(var1, var3, 0, 4, 1, 6, 4, 1, Blocks.spruce_stairs.getStateFromMeta(var5), Blocks.spruce_stairs.getStateFromMeta(var5), false);
         this.fillWithBlocks(var1, var3, 0, 4, 2, 0, 4, 7, Blocks.spruce_stairs.getStateFromMeta(var7), Blocks.spruce_stairs.getStateFromMeta(var7), false);
         this.fillWithBlocks(var1, var3, 6, 4, 2, 6, 4, 7, Blocks.spruce_stairs.getStateFromMeta(var6), Blocks.spruce_stairs.getStateFromMeta(var6), false);
         this.fillWithBlocks(var1, var3, 0, 4, 8, 6, 4, 8, Blocks.spruce_stairs.getStateFromMeta(var8), Blocks.spruce_stairs.getStateFromMeta(var8), false);

         for(int var9 = 2; var9 <= 7; var9 += 5) {
            for(int var10 = 1; var10 <= 5; var10 += 4) {
               this.replaceAirAndLiquidDownwards(var1, Blocks.log.getDefaultState(), var10, -1, var9, var3);
            }
         }

         if (!this.hasWitch) {
            int var13 = this.J(2, 5);
            int var14 = this.getYWithOffset(2);
            int var11 = this.B(2, 5);
            if (var3.isVecInside(new BlockPos(var13, var14, var11))) {
               this.hasWitch = true;
               EntityWitch var12 = new EntityWitch(var1);
               var12.setLocationAndAngles((double)var13 + (double)0.5F, (double)var14, (double)var11 + (double)0.5F, 0.0F, 0.0F);
               var12.onInitialSpawn(var1.getDifficultyForLocation(new BlockPos(var13, var14, var11)), (IEntityLivingData)null);
               var1.spawnEntityInWorld(var12);
            }
         }

         return true;
      }
   }
}
