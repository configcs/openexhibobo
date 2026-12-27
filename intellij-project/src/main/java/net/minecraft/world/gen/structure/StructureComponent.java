package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDoor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public abstract class StructureComponent {
   public StructureBoundingBox boundingBox;
   public EnumFacing coordBaseMode;
   public int componentType;

   public StructureComponent() {
   }

   public StructureComponent(int var1) {
      this.componentType = var1;
   }

   public NBTTagCompound createStructureBaseNBT() {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setString("id", MapGenStructureIO.getStructureComponentName(this));
      var1.setTag("BB", this.boundingBox.toNBTTagIntArray());
      var1.setInteger("O", this.coordBaseMode == null ? -1 : this.coordBaseMode.getHorizontalIndex());
      var1.setInteger("GD", this.componentType);
      this.writeStructureToNBT(var1);
      return var1;
   }

   public abstract void writeStructureToNBT(NBTTagCompound var1);

   public void readStructureBaseNBT(World var1, NBTTagCompound var2) {
      if (var2.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(var2.getIntArray("BB"));
      }

      int var3 = var2.getInteger("O");
      this.coordBaseMode = var3 == -1 ? null : EnumFacing.getHorizontal(var3);
      this.componentType = var2.getInteger("GD");
      this.readStructureFromNBT(var2);
   }

   public abstract void readStructureFromNBT(NBTTagCompound var1);

   public void buildComponent(StructureComponent var1, List var2, Random var3) {
   }

   public abstract boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3);

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public int getComponentType() {
      return this.componentType;
   }

   public static StructureComponent findIntersecting(List var0, StructureBoundingBox var1) {
      for (StructureComponent var4 : client.util.DecompilerRuntime.<StructureComponent>asIterable(var0)) {
         if (var4.getBoundingBox() != null && var4.getBoundingBox().intersectsWith(var1)) {
            return var4;
         }
      }

      return null;
   }

   public BlockPos getBoundingBoxCenter() {
      return new BlockPos(this.boundingBox.getCenter());
   }

   public boolean isLiquidInStructureBoundingBox(World var1, StructureBoundingBox var2) {
      int var4 = Math.max(this.boundingBox.minX - 1, var2.minX);
      int var5 = Math.max(this.boundingBox.minY - 1, var2.minY);
      int var6 = Math.max(this.boundingBox.minZ - 1, var2.minZ);
      int var7 = Math.min(this.boundingBox.maxX + 1, var2.maxX);
      int var8 = Math.min(this.boundingBox.maxY + 1, var2.maxY);
      int var9 = Math.min(this.boundingBox.maxZ + 1, var2.maxZ);
      BlockPos$MutableBlockPos var10 = new BlockPos$MutableBlockPos();

      for (int var11 = var4; var11 <= var7; var11++) {
         for (int var12 = var6; var12 <= var9; var12++) {
            if (var1.getBlockState(var10.set(var11, var5, var12)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (var1.getBlockState(var10.set(var11, var8, var12)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int var13 = var4; var13 <= var7; var13++) {
         for (int var15 = var5; var15 <= var8; var15++) {
            if (var1.getBlockState(var10.set(var13, var15, var6)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (var1.getBlockState(var10.set(var13, var15, var9)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int var14 = var6; var14 <= var9; var14++) {
         for (int var16 = var5; var16 <= var8; var16++) {
            if (var1.getBlockState(var10.set(var4, var16, var14)).getBlock().getMaterial().isLiquid()) {
               return true;
            }

            if (var1.getBlockState(var10.set(var7, var16, var14)).getBlock().getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      return false;
   }

   public int J(int var1, int var2) {
      if (this.coordBaseMode == null) {
         return var1;
      }

      switch (StructureComponent$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
         case 1:
         case 2:
            return this.boundingBox.minX + var1;
         case 3:
            return this.boundingBox.maxX - var2;
         case 4:
            return this.boundingBox.minX + var2;
         default:
            return var1;
      }
   }

   public int getYWithOffset(int var1) {
      return this.coordBaseMode == null ? var1 : var1 + this.boundingBox.minY;
   }

   public int B(int var1, int var2) {
      if (this.coordBaseMode == null) {
         return var2;
      }

      switch (StructureComponent$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
         case 1:
            return this.boundingBox.maxZ - var2;
         case 2:
            return this.boundingBox.minZ + var2;
         case 3:
         case 4:
            return this.boundingBox.minZ + var1;
         default:
            return var2;
      }
   }

   public int getMetadataWithOffset(Block var1, int var2) {
      if (var1 == Blocks.rail) {
         if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.EAST) {
            if (var2 == 1) {
               return 0;
            }

            return 1;
         }
      } else if (var1 instanceof BlockDoor) {
         if (this.coordBaseMode == EnumFacing.SOUTH) {
            if (var2 == 0) {
               return 2;
            }

            if (var2 == 2) {
               return 0;
            }
         } else {
            if (this.coordBaseMode == EnumFacing.WEST) {
               return var2 + 1 & 3;
            }

            if (this.coordBaseMode == EnumFacing.EAST) {
               return var2 + 3 & 3;
            }
         }
      } else if (var1 != Blocks.stone_stairs
         && var1 != Blocks.oak_stairs
         && var1 != Blocks.nether_brick_stairs
         && var1 != Blocks.stone_brick_stairs
         && var1 != Blocks.sandstone_stairs) {
         if (var1 == Blocks.ladder) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (var2 == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }

               if (var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (var2 == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (var2 == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (var2 == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (var2 == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (var2 == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (var2 == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            }
         } else if (var1 == Blocks.stone_button) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (var2 == 3) {
                  return 4;
               }

               if (var2 == 4) {
                  return 3;
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (var2 == 3) {
                  return 1;
               }

               if (var2 == 4) {
                  return 2;
               }

               if (var2 == 2) {
                  return 3;
               }

               if (var2 == 1) {
                  return 4;
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (var2 == 3) {
                  return 2;
               }

               if (var2 == 4) {
                  return 1;
               }

               if (var2 == 2) {
                  return 3;
               }

               if (var2 == 1) {
                  return 4;
               }
            }
         } else if (var1 == Blocks.tripwire_hook || var1 instanceof BlockDirectional) {
            EnumFacing var4 = EnumFacing.getHorizontal(var2);
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (var4 == EnumFacing.SOUTH || var4 == EnumFacing.NORTH) {
                  return var4.getOpposite().getHorizontalIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (var4 == EnumFacing.NORTH) {
                  return EnumFacing.WEST.getHorizontalIndex();
               }

               if (var4 == EnumFacing.SOUTH) {
                  return EnumFacing.EAST.getHorizontalIndex();
               }

               if (var4 == EnumFacing.WEST) {
                  return EnumFacing.NORTH.getHorizontalIndex();
               }

               if (var4 == EnumFacing.EAST) {
                  return EnumFacing.SOUTH.getHorizontalIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (var4 == EnumFacing.NORTH) {
                  return EnumFacing.EAST.getHorizontalIndex();
               }

               if (var4 == EnumFacing.SOUTH) {
                  return EnumFacing.WEST.getHorizontalIndex();
               }

               if (var4 == EnumFacing.WEST) {
                  return EnumFacing.NORTH.getHorizontalIndex();
               }

               if (var4 == EnumFacing.EAST) {
                  return EnumFacing.SOUTH.getHorizontalIndex();
               }
            }
         } else if (var1 == Blocks.piston || var1 == Blocks.sticky_piston || var1 == Blocks.lever || var1 == Blocks.dispenser) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
               if (var2 == EnumFacing.NORTH.getIndex() || var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.a(var2).getOpposite().getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
               if (var2 == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (var2 == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (var2 == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
               if (var2 == EnumFacing.NORTH.getIndex()) {
                  return EnumFacing.EAST.getIndex();
               }

               if (var2 == EnumFacing.SOUTH.getIndex()) {
                  return EnumFacing.WEST.getIndex();
               }

               if (var2 == EnumFacing.WEST.getIndex()) {
                  return EnumFacing.NORTH.getIndex();
               }

               if (var2 == EnumFacing.EAST.getIndex()) {
                  return EnumFacing.SOUTH.getIndex();
               }
            }
         }
      } else if (this.coordBaseMode == EnumFacing.SOUTH) {
         if (var2 == 2) {
            return 3;
         }

         if (var2 == 3) {
            return 2;
         }
      } else if (this.coordBaseMode == EnumFacing.WEST) {
         if (var2 == 0) {
            return 2;
         }

         if (var2 == 1) {
            return 3;
         }

         if (var2 == 2) {
            return 0;
         }

         if (var2 == 3) {
            return 1;
         }
      } else if (this.coordBaseMode == EnumFacing.EAST) {
         if (var2 == 0) {
            return 2;
         }

         if (var2 == 1) {
            return 3;
         }

         if (var2 == 2) {
            return 1;
         }

         if (var2 == 3) {
            return 0;
         }
      }

      return var2;
   }

   public void setBlockState(World var1, IBlockState var2, int var3, int var4, int var5, StructureBoundingBox var6) {
      BlockPos var7 = new BlockPos(this.J(var3, var5), this.getYWithOffset(var4), this.B(var3, var5));
      if (var6.isVecInside(var7)) {
         var1.setBlockState(var7, var2, 2);
      }
   }

   public IBlockState getBlockStateFromPos(World var1, int var2, int var3, int var4, StructureBoundingBox var5) {
      int var6 = this.J(var2, var4);
      int var7 = this.getYWithOffset(var3);
      int var8 = this.B(var2, var4);
      BlockPos var9 = new BlockPos(var6, var7, var8);
      return !var5.isVecInside(var9) ? Blocks.air.getDefaultState() : var1.getBlockState(var9);
   }

   public void fillWithAir(World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      for (int var10 = var4; var10 <= var7; var10++) {
         for (int var11 = var3; var11 <= var6; var11++) {
            for (int var12 = var5; var12 <= var8; var12++) {
               this.setBlockState(var1, Blocks.air.getDefaultState(), var11, var10, var12, var2);
            }
         }
      }
   }

   public void fillWithBlocks(
      World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, IBlockState var9, IBlockState var10, boolean var11
   ) {
      for (int var13 = var4; var13 <= var7; var13++) {
         for (int var14 = var3; var14 <= var6; var14++) {
            for (int var15 = var5; var15 <= var8; var15++) {
               if (!var11 || this.getBlockStateFromPos(var1, var14, var13, var15, var2).getBlock().getMaterial() != Material.air) {
                  if (var13 != var4 && var13 != var7 && var14 != var3 && var14 != var6 && var15 != var5 && var15 != var8) {
                     this.setBlockState(var1, var10, var14, var13, var15, var2);
                  } else {
                     this.setBlockState(var1, var9, var14, var13, var15, var2);
                  }
               }
            }
         }
      }
   }

   public void fillWithRandomizedBlocks(
      World var1,
      StructureBoundingBox var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      boolean var9,
      Random var10,
      StructureComponent$BlockSelector var11
   ) {
      for (int var13 = var4; var13 <= var7; var13++) {
         for (int var14 = var3; var14 <= var6; var14++) {
            for (int var15 = var5; var15 <= var8; var15++) {
               if (!var9 || this.getBlockStateFromPos(var1, var14, var13, var15, var2).getBlock().getMaterial() != Material.air) {
                  var11.selectBlocks(
                     var10, var14, var13, var15, var13 == var4 || var13 == var7 || var14 == var3 || var14 == var6 || var15 == var5 || var15 == var8
                  );
                  this.setBlockState(var1, var11.getBlockState(), var14, var13, var15, var2);
               }
            }
         }
      }
   }

   public void h(
      World var1,
      StructureBoundingBox var2,
      Random var3,
      float var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      IBlockState var11,
      IBlockState var12,
      boolean var13
   ) {
      for (int var15 = var6; var15 <= var9; var15++) {
         for (int var16 = var5; var16 <= var8; var16++) {
            for (int var17 = var7; var17 <= var10; var17++) {
               if (var3.nextFloat() <= var4 && (!var13 || this.getBlockStateFromPos(var1, var16, var15, var17, var2).getBlock().getMaterial() != Material.air)) {
                  if (var15 != var6 && var15 != var9 && var16 != var5 && var16 != var8 && var17 != var7 && var17 != var10) {
                     this.setBlockState(var1, var12, var16, var15, var17, var2);
                  } else {
                     this.setBlockState(var1, var11, var16, var15, var17, var2);
                  }
               }
            }
         }
      }
   }

   public void randomlyPlaceBlock(World var1, StructureBoundingBox var2, Random var3, float var4, int var5, int var6, int var7, IBlockState var8) {
      if (var3.nextFloat() < var4) {
         this.setBlockState(var1, var8, var5, var6, var7, var2);
      }
   }

   public void randomlyRareFillWithBlocks(
      World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, IBlockState var9, boolean var10
   ) {
      float var12 = var6 - var3 + 1;
      float var13 = var7 - var4 + 1;
      float var14 = var8 - var5 + 1;
      float var15 = var3 + var12 / 2.0F;
      float var16 = var5 + var14 / 2.0F;

      for (int var17 = var4; var17 <= var7; var17++) {
         float var18 = (var17 - var4) / var13;

         for (int var19 = var3; var19 <= var6; var19++) {
            float var20 = (var19 - var15) / (var12 * 0.5F);

            for (int var21 = var5; var21 <= var8; var21++) {
               float var22 = (var21 - var16) / (var14 * 0.5F);
               if (!var10 || this.getBlockStateFromPos(var1, var19, var17, var21, var2).getBlock().getMaterial() != Material.air) {
                  float var23 = var20 * var20 + var18 * var18 + var22 * var22;
                  if (var23 <= 1.05F) {
                     this.setBlockState(var1, var9, var19, var17, var21, var2);
                  }
               }
            }
         }
      }
   }

   public void clearCurrentPositionBlocksUpwards(World var1, int var2, int var3, int var4, StructureBoundingBox var5) {
      BlockPos var7 = new BlockPos(this.J(var2, var4), this.getYWithOffset(var3), this.B(var2, var4));
      if (var5.isVecInside(var7)) {
         while (!var1.isAirBlock(var7) && var7.getY() < 255) {
            var1.setBlockState(var7, Blocks.air.getDefaultState(), 2);
            var7 = var7.up();
         }
      }
   }

   public void replaceAirAndLiquidDownwards(World var1, IBlockState var2, int var3, int var4, int var5, StructureBoundingBox var6) {
      int var8 = this.J(var3, var5);
      int var9 = this.getYWithOffset(var4);
      int var10 = this.B(var3, var5);
      if (var6.isVecInside(new BlockPos(var8, var9, var10))) {
         while (
            (var1.isAirBlock(new BlockPos(var8, var9, var10)) || var1.getBlockState(new BlockPos(var8, var9, var10)).getBlock().getMaterial().isLiquid())
               && var9 > 1
         ) {
            var1.setBlockState(new BlockPos(var8, var9, var10), var2, 2);
            var9--;
         }
      }
   }

   public boolean generateChestContents(World var1, StructureBoundingBox var2, Random var3, int var4, int var5, int var6, List var7, int var8) {
      BlockPos var9 = new BlockPos(this.J(var4, var6), this.getYWithOffset(var5), this.B(var4, var6));
      if (var2.isVecInside(var9) && var1.getBlockState(var9).getBlock() != Blocks.chest) {
         IBlockState var10 = Blocks.chest.getDefaultState();
         var1.setBlockState(var9, Blocks.chest.correctFacing(var1, var9, var10), 2);
         TileEntity var11 = var1.getTileEntity(var9);
         if (var11 instanceof TileEntityChest) {
            WeightedRandomChestContent.generateChestContents(var3, var7, (TileEntityChest)var11, var8);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean generateDispenserContents(World var1, StructureBoundingBox var2, Random var3, int var4, int var5, int var6, int var7, List var8, int var9) {
      BlockPos var10 = new BlockPos(this.J(var4, var6), this.getYWithOffset(var5), this.B(var4, var6));
      if (var2.isVecInside(var10) && var1.getBlockState(var10).getBlock() != Blocks.dispenser) {
         var1.setBlockState(var10, Blocks.dispenser.getStateFromMeta(this.getMetadataWithOffset(Blocks.dispenser, var7)), 2);
         TileEntity var11 = var1.getTileEntity(var10);
         if (var11 instanceof TileEntityDispenser) {
            WeightedRandomChestContent.generateDispenserContents(var3, var8, (TileEntityDispenser)var11, var9);
         }

         return true;
      } else {
         return false;
      }
   }

   public void placeDoorCurrentPosition(World var1, StructureBoundingBox var2, Random var3, int var4, int var5, int var6, EnumFacing var7) {
      BlockPos var8 = new BlockPos(this.J(var4, var6), this.getYWithOffset(var5), this.B(var4, var6));
      if (var2.isVecInside(var8)) {
         ItemDoor.placeDoor(var1, var8, var7.rotateYCCW(), Blocks.oak_door);
      }
   }

   public void h(int var1, int var2, int var3) {
      this.boundingBox.offset(var1, var2, var3);
   }
}
