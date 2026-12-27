package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureMineshaftPieces$Corridor extends StructureComponent {
   public boolean hasRails;
   public boolean hasSpiders;
   public boolean spawnerPlaced;
   public int sectionCount;

   public StructureMineshaftPieces$Corridor() {
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      var1.setBoolean("hr", this.hasRails);
      var1.setBoolean("sc", this.hasSpiders);
      var1.setBoolean("hps", this.spawnerPlaced);
      var1.setInteger("Num", this.sectionCount);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      this.hasRails = var1.getBoolean("hr");
      this.hasSpiders = var1.getBoolean("sc");
      this.spawnerPlaced = var1.getBoolean("hps");
      this.sectionCount = var1.getInteger("Num");
   }

   public StructureMineshaftPieces$Corridor(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.boundingBox = var3;
      this.hasRails = var2.nextInt(3) == 0;
      this.hasSpiders = !this.hasRails && var2.nextInt(23) == 0;
      if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.SOUTH) {
         this.sectionCount = var3.getXSize() / 5;
      } else {
         this.sectionCount = var3.getZSize() / 5;
      }
   }

   public static StructureBoundingBox c(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5) {
      StructureBoundingBox var7 = new StructureBoundingBox(var2, var3, var4, var2, var3 + 2, var4);

      int var8;
      for (var8 = var1.nextInt(3) + 2; var8 > 0; var8--) {
         int var9 = var8 * 5;
         switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[var5.ordinal()]) {
            case 1:
               var7.maxX = var2 + 2;
               var7.minZ = var4 - (var9 - 1);
               break;
            case 2:
               var7.maxX = var2 + 2;
               var7.maxZ = var4 + (var9 - 1);
               break;
            case 3:
               var7.minX = var2 - (var9 - 1);
               var7.maxZ = var4 + 2;
               break;
            case 4:
               var7.maxX = var2 + (var9 - 1);
               var7.maxZ = var4 + 2;
         }

         if (StructureComponent.findIntersecting(var0, var7) == null) {
            break;
         }
      }

      return var8 > 0 ? var7 : null;
   }

   @Override
   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      int var5 = this.getComponentType();
      int var6 = var3.nextInt(4);
      if (this.coordBaseMode != null) {
         switch (StructureMineshaftPieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               if (var6 <= 1) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, this.coordBaseMode, var5
                  );
               } else if (var6 == 2) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, EnumFacing.WEST, var5
                  );
               } else {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, EnumFacing.EAST, var5
                  );
               }
               break;
            case 2:
               if (var6 <= 1) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, this.coordBaseMode, var5
                  );
               } else if (var6 == 2) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ - 3, EnumFacing.WEST, var5
                  );
               } else {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ - 3, EnumFacing.EAST, var5
                  );
               }
               break;
            case 3:
               if (var6 <= 1) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, var5
                  );
               } else if (var6 == 2) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ - 1, EnumFacing.NORTH, var5
                  );
               } else {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.minX, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5
                  );
               }
               break;
            case 4:
               if (var6 <= 1) {
                  StructureMineshaftPieces.W(
                     var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + var3.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, var5
                  );
               } else if (var6 == 2) {
                  StructureMineshaftPieces.W(
                     var1,
                     var2,
                     var3,
                     this.boundingBox.maxX - 3,
                     this.boundingBox.minY - 1 + var3.nextInt(3),
                     this.boundingBox.minZ - 1,
                     EnumFacing.NORTH,
                     var5
                  );
               } else {
                  StructureMineshaftPieces.W(
                     var1,
                     var2,
                     var3,
                     this.boundingBox.maxX - 3,
                     this.boundingBox.minY - 1 + var3.nextInt(3),
                     this.boundingBox.maxZ + 1,
                     EnumFacing.SOUTH,
                     var5
                  );
               }
         }
      }

      if (var5 < 8) {
         if (this.coordBaseMode != EnumFacing.NORTH && this.coordBaseMode != EnumFacing.SOUTH) {
            for (int var9 = this.boundingBox.minX + 3; var9 + 3 <= this.boundingBox.maxX; var9 += 5) {
               int var10 = var3.nextInt(5);
               if (var10 == 0) {
                  StructureMineshaftPieces.W(var1, var2, var3, var9, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5 + 1);
               } else if (var10 == 1) {
                  StructureMineshaftPieces.W(var1, var2, var3, var9, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5 + 1);
               }
            }
         } else {
            for (int var7 = this.boundingBox.minZ + 3; var7 + 3 <= this.boundingBox.maxZ; var7 += 5) {
               int var8 = var3.nextInt(5);
               if (var8 == 0) {
                  StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY, var7, EnumFacing.WEST, var5 + 1);
               } else if (var8 == 1) {
                  StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY, var7, EnumFacing.EAST, var5 + 1);
               }
            }
         }
      }
   }

   @Override
   public boolean generateChestContents(World var1, StructureBoundingBox var2, Random var3, int var4, int var5, int var6, List var7, int var8) {
      BlockPos var9 = new BlockPos(this.J(var4, var6), this.getYWithOffset(var5), this.B(var4, var6));
      if (var2.isVecInside(var9) && var1.getBlockState(var9).getBlock().getMaterial() == Material.air) {
         int var10 = var3.nextBoolean() ? 1 : 0;
         var1.setBlockState(var9, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, var10)), 2);
         EntityMinecartChest var11 = new EntityMinecartChest(var1, var9.getX() + 0.5F, var9.getY() + 0.5F, var9.getZ() + 0.5F);
         WeightedRandomChestContent.generateChestContents(var3, var7, var11, var8);
         var1.spawnEntityInWorld(var11);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      }

      boolean var5 = false;
      byte var6 = 2;
      boolean var7 = false;
      byte var8 = 2;
      int var9 = this.sectionCount * 5 - 1;
      this.fillWithBlocks(var1, var3, 0, 0, 0, 2, 1, var9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      this.h(var1, var3, var2, 0.8F, 0, 2, 0, 2, 2, var9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
      if (this.hasSpiders) {
         this.h(var1, var3, var2, 0.6F, 0, 0, 0, 2, 1, var9, Blocks.web.getDefaultState(), Blocks.air.getDefaultState(), false);
      }

      for (int var10 = 0; var10 < this.sectionCount; var10++) {
         int var11 = 2 + var10 * 5;
         this.fillWithBlocks(var1, var3, 0, 0, var11, 0, 1, var11, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 2, 0, var11, 2, 1, var11, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
         if (var2.nextInt(4) == 0) {
            this.fillWithBlocks(var1, var3, 0, 2, var11, 0, 2, var11, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(var1, var3, 2, 2, var11, 2, 2, var11, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
         } else {
            this.fillWithBlocks(var1, var3, 0, 2, var11, 2, 2, var11, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         this.randomlyPlaceBlock(var1, var3, var2, 0.1F, 0, 2, var11 - 1, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.1F, 2, 2, var11 - 1, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.1F, 0, 2, var11 + 1, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.1F, 2, 2, var11 + 1, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 0, 2, var11 - 2, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 2, 2, var11 - 2, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 0, 2, var11 + 2, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 2, 2, var11 + 2, Blocks.web.getDefaultState());
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 1, 2, var11 - 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
         this.randomlyPlaceBlock(var1, var3, var2, 0.05F, 1, 2, var11 + 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
         if (var2.nextInt(100) == 0) {
            this.generateChestContents(
               var1,
               var3,
               var2,
               2,
               0,
               var11 - 1,
               WeightedRandomChestContent.j(
                  StructureMineshaftPieces.CHEST_CONTENT_WEIGHT_LIST, new WeightedRandomChestContent[]{Items.enchanted_book.getRandom(var2)}
               ),
               3 + var2.nextInt(4)
            );
         }

         if (var2.nextInt(100) == 0) {
            this.generateChestContents(
               var1,
               var3,
               var2,
               0,
               0,
               var11 + 1,
               WeightedRandomChestContent.j(
                  StructureMineshaftPieces.CHEST_CONTENT_WEIGHT_LIST, new WeightedRandomChestContent[]{Items.enchanted_book.getRandom(var2)}
               ),
               3 + var2.nextInt(4)
            );
         }

         if (this.hasSpiders && !this.spawnerPlaced) {
            int var12 = this.getYWithOffset(0);
            int var13 = var11 - 1 + var2.nextInt(3);
            int var14 = this.J(1, var13);
            var13 = this.B(1, var13);
            BlockPos var15 = new BlockPos(var14, var12, var13);
            if (var3.isVecInside(var15)) {
               this.spawnerPlaced = true;
               var1.setBlockState(var15, Blocks.mob_spawner.getDefaultState(), 2);
               TileEntity var16 = var1.getTileEntity(var15);
               if (var16 instanceof TileEntityMobSpawner) {
                  ((TileEntityMobSpawner)var16).getSpawnerBaseLogic().setEntityName("CaveSpider");
               }
            }
         }
      }

      for (int var17 = 0; var17 <= 2; var17++) {
         for (int var19 = 0; var19 <= var9; var19++) {
            byte var21 = -1;
            IBlockState var23 = this.getBlockStateFromPos(var1, var17, var21, var19, var3);
            if (var23.getBlock().getMaterial() == Material.air) {
               byte var24 = -1;
               this.setBlockState(var1, Blocks.planks.getDefaultState(), var17, var24, var19, var3);
            }
         }
      }

      if (this.hasRails) {
         for (int var18 = 0; var18 <= var9; var18++) {
            IBlockState var20 = this.getBlockStateFromPos(var1, 1, -1, var18, var3);
            if (var20.getBlock().getMaterial() != Material.air && var20.getBlock().a()) {
               this.randomlyPlaceBlock(var1, var3, var2, 0.7F, 1, 0, var18, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, 0)));
            }
         }
      }

      return true;
   }
}
