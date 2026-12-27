package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureStrongholdPieces$Library extends StructureStrongholdPieces$Stronghold {
   public static final List strongholdLibraryChestContents;
   public boolean isLargeRoom;

   public StructureStrongholdPieces$Library() {
   }

   public StructureStrongholdPieces$Library(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.x = this.getRandomDoor(var2);
      this.boundingBox = var3;
      this.isLargeRoom = var3.getYSize() > 6;
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setBoolean("Tall", this.isLargeRoom);
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.isLargeRoom = var1.getBoolean("Tall");
   }

   public static StructureStrongholdPieces$Library Y(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5, int var6) {
      StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -4, -1, 0, 14, 11, 15, var5);
      if (!canStrongholdGoDeeper(var7) || StructureComponent.findIntersecting(var0, var7) != null) {
         var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -4, -1, 0, 14, 6, 15, var5);
         if (!canStrongholdGoDeeper(var7) || StructureComponent.findIntersecting(var0, var7) != null) {
            return null;
         }
      }

      return new StructureStrongholdPieces$Library(var6, var1, var7, var5);
   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      } else {
         byte var5 = 11;
         if (!this.isLargeRoom) {
            var5 = 6;
         }

         this.fillWithRandomizedBlocks(var1, var3, 0, 0, 0, 13, var5 - 1, 14, true, var2, StructureStrongholdPieces.strongholdStones);
         this.placeDoor(var1, var2, var3, this.x, 4, 1, 0);
         this.h(var1, var3, var2, 0.07F, 2, 1, 1, 11, 4, 13, Blocks.web.getDefaultState(), Blocks.web.getDefaultState(), false);
         boolean var6 = true;
         boolean var7 = true;

         for(int var8 = 1; var8 <= 13; ++var8) {
            if ((var8 - 1) % 4 == 0) {
               this.fillWithBlocks(var1, var3, 1, 1, var8, 1, 4, var8, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.fillWithBlocks(var1, var3, 12, 1, var8, 12, 4, var8, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               this.setBlockState(var1, Blocks.torch.getDefaultState(), 2, 3, var8, var3);
               this.setBlockState(var1, Blocks.torch.getDefaultState(), 11, 3, var8, var3);
               if (this.isLargeRoom) {
                  this.fillWithBlocks(var1, var3, 1, 6, var8, 1, 9, var8, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                  this.fillWithBlocks(var1, var3, 12, 6, var8, 12, 9, var8, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
               }
            } else {
               this.fillWithBlocks(var1, var3, 1, 1, var8, 1, 4, var8, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
               this.fillWithBlocks(var1, var3, 12, 1, var8, 12, 4, var8, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
               if (this.isLargeRoom) {
                  this.fillWithBlocks(var1, var3, 1, 6, var8, 1, 9, var8, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                  this.fillWithBlocks(var1, var3, 12, 6, var8, 12, 9, var8, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
               }
            }
         }

         for(int var11 = 3; var11 < 12; var11 += 2) {
            this.fillWithBlocks(var1, var3, 3, 1, var11, 4, 3, var11, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 6, 1, var11, 7, 3, var11, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 9, 1, var11, 10, 3, var11, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
         }

         if (this.isLargeRoom) {
            this.fillWithBlocks(var1, var3, 1, 5, 1, 3, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 10, 5, 1, 12, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 4, 5, 1, 9, 5, 2, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 4, 5, 12, 9, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
            this.setBlockState(var1, Blocks.planks.getDefaultState(), 9, 5, 11, var3);
            this.setBlockState(var1, Blocks.planks.getDefaultState(), 8, 5, 11, var3);
            this.setBlockState(var1, Blocks.planks.getDefaultState(), 9, 5, 10, var3);
            this.fillWithBlocks(var1, var3, 3, 6, 2, 3, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 10, 6, 2, 10, 6, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 4, 6, 2, 9, 6, 2, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 4, 6, 12, 8, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 9, 6, 11, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 8, 6, 11, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), 9, 6, 10, var3);
            int var12 = this.getMetadataWithOffset(Blocks.ladder, 3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 1, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 2, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 3, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 4, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 5, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 6, 13, var3);
            this.setBlockState(var1, Blocks.ladder.getStateFromMeta(var12), 10, 7, 13, var3);
            byte var9 = 7;
            byte var10 = 7;
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 1, 9, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9, 9, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 1, 8, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9, 8, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 1, 7, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9, 7, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 2, 7, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 + 1, 7, var10, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 1, 7, var10 - 1, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9 - 1, 7, var10 + 1, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9, 7, var10 - 1, var3);
            this.setBlockState(var1, Blocks.oak_fence.getDefaultState(), var9, 7, var10 + 1, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9 - 2, 8, var10, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9 + 1, 8, var10, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9 - 1, 8, var10 - 1, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9 - 1, 8, var10 + 1, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9, 8, var10 - 1, var3);
            this.setBlockState(var1, Blocks.torch.getDefaultState(), var9, 8, var10 + 1, var3);
         }

         this.generateChestContents(var1, var3, var2, 3, 3, 5, WeightedRandomChestContent.j(strongholdLibraryChestContents, new WeightedRandomChestContent[]{Items.enchanted_book.getRandom(var2, 1, 5, 2)}), 1 + var2.nextInt(4));
         if (this.isLargeRoom) {
            this.setBlockState(var1, Blocks.air.getDefaultState(), 12, 9, 1, var3);
            this.generateChestContents(var1, var3, var2, 12, 8, 1, WeightedRandomChestContent.j(strongholdLibraryChestContents, new WeightedRandomChestContent[]{Items.enchanted_book.getRandom(var2, 1, 5, 2)}), 1 + var2.nextInt(4));
         }

         return true;
      }
   }

   static {
      strongholdLibraryChestContents = Lists.newArrayList(new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.book, 0, 1, 3, 20), new WeightedRandomChestContent(Items.paper, 0, 2, 7, 20), new WeightedRandomChestContent(Items.map, 0, 1, 1, 1), new WeightedRandomChestContent(Items.compass, 0, 1, 1, 1)});
   }
}
