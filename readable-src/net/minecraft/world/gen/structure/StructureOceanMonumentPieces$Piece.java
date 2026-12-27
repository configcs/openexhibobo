package net.minecraft.world.gen.structure;

import net.minecraft.block.BlockPrismarine;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class StructureOceanMonumentPieces$Piece extends StructureComponent {
   public static final IBlockState c = Blocks.prismarine.getStateFromMeta(BlockPrismarine.ROUGH_META);
   public static final IBlockState P = Blocks.prismarine.getStateFromMeta(BlockPrismarine.BRICKS_META);
   public static final IBlockState i = Blocks.prismarine.getStateFromMeta(BlockPrismarine.DARK_META);
   public static final IBlockState X = P;
   public static final IBlockState M = Blocks.sea_lantern.getDefaultState();
   public static final IBlockState W = Blocks.water.getDefaultState();
   public static final int z = D(2, 0, 0);
   public static final int p = D(2, 2, 0);
   public static final int G = D(0, 1, 0);
   public static final int A = D(4, 1, 0);
   public StructureOceanMonumentPieces$RoomDefinition R;

   public static final int D(int var0, int var1, int var2) {
      return var1 * 25 + var2 * 5 + var0;
   }

   public StructureOceanMonumentPieces$Piece() {
      super(0);
   }

   public StructureOceanMonumentPieces$Piece(int var1) {
      super(var1);
   }

   public StructureOceanMonumentPieces$Piece(EnumFacing var1, StructureBoundingBox var2) {
      super(1);
      this.coordBaseMode = var1;
      this.boundingBox = var2;
   }

   public StructureOceanMonumentPieces$Piece(int var1, EnumFacing var2, StructureOceanMonumentPieces$RoomDefinition var3, int var4, int var5, int var6) {
      super(var1);
      this.coordBaseMode = var2;
      this.R = var3;
      int var8 = var3.j;
      int var9 = var8 % 5;
      int var10 = var8 / 5 % 5;
      int var11 = var8 / 25;
      if (var2 != EnumFacing.NORTH && var2 != EnumFacing.SOUTH) {
         this.boundingBox = new StructureBoundingBox(0, 0, 0, var6 * 8 - 1, var5 * 4 - 1, var4 * 8 - 1);
      } else {
         this.boundingBox = new StructureBoundingBox(0, 0, 0, var4 * 8 - 1, var5 * 4 - 1, var6 * 8 - 1);
      }

      switch (StructureOceanMonumentPieces$1.Q[var2.ordinal()]) {
         case 1:
            this.boundingBox.offset(var9 * 8, var11 * 4, -(var10 + var6) * 8 + 1);
            break;
         case 2:
            this.boundingBox.offset(var9 * 8, var11 * 4, var10 * 8);
            break;
         case 3:
            this.boundingBox.offset(-(var10 + var6) * 8 + 1, var11 * 4, var9 * 8);
            break;
         default:
            this.boundingBox.offset(var10 * 8, var11 * 4, var9 * 8);
      }
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
   }

   public void L(World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9) {
      for (int var11 = var4; var11 <= var7; var11++) {
         for (int var12 = var3; var12 <= var6; var12++) {
            for (int var13 = var5; var13 <= var8; var13++) {
               if (!var9 || this.getBlockStateFromPos(var1, var12, var11, var13, var2).getBlock().getMaterial() != Material.air) {
                  if (this.getYWithOffset(var11) >= var1.a()) {
                     this.setBlockState(var1, Blocks.air.getDefaultState(), var12, var11, var13, var2);
                  } else {
                     this.setBlockState(var1, W, var12, var11, var13, var2);
                  }
               }
            }
         }
      }
   }

   public void L(World var1, StructureBoundingBox var2, int var3, int var4, boolean var5) {
      if (var5) {
         this.fillWithBlocks(var1, var2, var3 + 0, 0, var4 + 0, var3 + 2, 0, var4 + 8 - 1, c, c, false);
         this.fillWithBlocks(var1, var2, var3 + 5, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, c, c, false);
         this.fillWithBlocks(var1, var2, var3 + 3, 0, var4 + 0, var3 + 4, 0, var4 + 2, c, c, false);
         this.fillWithBlocks(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 8 - 1, c, c, false);
         this.fillWithBlocks(var1, var2, var3 + 3, 0, var4 + 2, var3 + 4, 0, var4 + 2, P, P, false);
         this.fillWithBlocks(var1, var2, var3 + 3, 0, var4 + 5, var3 + 4, 0, var4 + 5, P, P, false);
         this.fillWithBlocks(var1, var2, var3 + 2, 0, var4 + 3, var3 + 2, 0, var4 + 4, P, P, false);
         this.fillWithBlocks(var1, var2, var3 + 5, 0, var4 + 3, var3 + 5, 0, var4 + 4, P, P, false);
      } else {
         this.fillWithBlocks(var1, var2, var3 + 0, 0, var4 + 0, var3 + 8 - 1, 0, var4 + 8 - 1, c, c, false);
      }
   }

   public void b(World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, IBlockState var9) {
      for (int var11 = var4; var11 <= var7; var11++) {
         for (int var12 = var3; var12 <= var6; var12++) {
            for (int var13 = var5; var13 <= var8; var13++) {
               if (this.getBlockStateFromPos(var1, var12, var11, var13, var2) == W) {
                  this.setBlockState(var1, var9, var12, var11, var13, var2);
               }
            }
         }
      }
   }

   public boolean r(StructureBoundingBox var1, int var2, int var3, int var4, int var5) {
      int var6 = this.J(var2, var3);
      int var7 = this.B(var2, var3);
      int var8 = this.J(var4, var5);
      int var9 = this.B(var4, var5);
      return var1.intersectsWith(Math.min(var6, var8), Math.min(var7, var9), Math.max(var6, var8), Math.max(var7, var9));
   }

   public boolean u(World var1, StructureBoundingBox var2, int var3, int var4, int var5) {
      int var6 = this.J(var3, var5);
      int var7 = this.getYWithOffset(var4);
      int var8 = this.B(var3, var5);
      if (var2.isVecInside(new BlockPos(var6, var7, var8))) {
         EntityGuardian var9 = new EntityGuardian(var1);
         var9.setElder(true);
         var9.heal(var9.getMaxHealth());
         var9.setLocationAndAngles(var6 + 0.5, var7, var8 + 0.5, 0.0F, 0.0F);
         var9.onInitialSpawn(var1.getDifficultyForLocation(new BlockPos(var9)), (IEntityLivingData)null);
         var1.spawnEntityInWorld(var9);
         return true;
      } else {
         return false;
      }
   }
}
