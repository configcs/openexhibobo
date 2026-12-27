package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureStrongholdPieces$PortalRoom extends StructureStrongholdPieces$Stronghold {
   public boolean hasSpawner;

   public StructureStrongholdPieces$PortalRoom() {
   }

   public StructureStrongholdPieces$PortalRoom(int var1, Random var2, StructureBoundingBox var3, EnumFacing var4) {
      super(var1);
      this.coordBaseMode = var4;
      this.boundingBox = var3;
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
      var1.setBoolean("Mob", this.hasSpawner);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
      this.hasSpawner = var1.getBoolean("Mob");
   }

   @Override
   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      if (var1 != null) {
         ((StructureStrongholdPieces$Stairs2)var1).strongholdPortalRoom = this;
      }
   }

   public static StructureStrongholdPieces$PortalRoom P(List var0, Random var1, int var2, int var3, int var4, EnumFacing var5, int var6) {
      StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(var2, var3, var4, -4, -1, 0, 11, 8, 16, var5);
      return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(var0, var7) == null
         ? new StructureStrongholdPieces$PortalRoom(var6, var1, var7, var5)
         : null;
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      this.fillWithRandomizedBlocks(var1, var3, 0, 0, 0, 10, 7, 15, false, var2, StructureStrongholdPieces.strongholdStones);
      this.placeDoor(var1, var2, var3, StructureStrongholdPieces$Stronghold$Door.GRATES, 4, 1, 0);
      int var5 = 6;
      this.fillWithRandomizedBlocks(var1, var3, 1, var5, 1, 1, var5, 14, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 9, var5, 1, 9, var5, 14, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 2, var5, 1, 8, var5, 2, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 2, var5, 14, 8, var5, 14, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 1, 1, 1, 2, 1, 4, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 8, 1, 1, 9, 1, 4, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithBlocks(var1, var3, 1, 1, 1, 1, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
      this.fillWithBlocks(var1, var3, 9, 1, 1, 9, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
      this.fillWithRandomizedBlocks(var1, var3, 3, 1, 8, 7, 1, 12, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithBlocks(var1, var3, 4, 1, 9, 6, 1, 11, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);

      for (byte var6 = 3; var6 < 14; var6 += 2) {
         this.fillWithBlocks(var1, var3, 0, 3, var6, 0, 4, var6, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
         this.fillWithBlocks(var1, var3, 10, 3, var6, 10, 4, var6, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
      }

      for (byte var14 = 2; var14 < 9; var14 += 2) {
         this.fillWithBlocks(var1, var3, var14, 3, 15, var14, 4, 15, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
      }

      int var15 = this.getMetadataWithOffset(Blocks.stone_brick_stairs, 3);
      this.fillWithRandomizedBlocks(var1, var3, 4, 1, 5, 6, 1, 7, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 4, 2, 6, 6, 2, 7, false, var2, StructureStrongholdPieces.strongholdStones);
      this.fillWithRandomizedBlocks(var1, var3, 4, 3, 7, 6, 3, 7, false, var2, StructureStrongholdPieces.strongholdStones);

      for (int var7 = 4; var7 <= 6; var7++) {
         this.setBlockState(var1, Blocks.stone_brick_stairs.getStateFromMeta(var15), var7, 1, 4, var3);
         this.setBlockState(var1, Blocks.stone_brick_stairs.getStateFromMeta(var15), var7, 2, 5, var3);
         this.setBlockState(var1, Blocks.stone_brick_stairs.getStateFromMeta(var15), var7, 3, 6, var3);
      }

      int var16 = EnumFacing.NORTH.getHorizontalIndex();
      int var8 = EnumFacing.SOUTH.getHorizontalIndex();
      int var9 = EnumFacing.EAST.getHorizontalIndex();
      int var10 = EnumFacing.WEST.getHorizontalIndex();
      if (this.coordBaseMode != null) {
         switch (StructureStrongholdPieces$3.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               var16 = EnumFacing.SOUTH.getHorizontalIndex();
               var8 = EnumFacing.NORTH.getHorizontalIndex();
               break;
            case 2:
               var16 = EnumFacing.WEST.getHorizontalIndex();
               var8 = EnumFacing.EAST.getHorizontalIndex();
               var9 = EnumFacing.SOUTH.getHorizontalIndex();
               var10 = EnumFacing.NORTH.getHorizontalIndex();
               break;
            case 3:
               var16 = EnumFacing.EAST.getHorizontalIndex();
               var8 = EnumFacing.WEST.getHorizontalIndex();
               var9 = EnumFacing.SOUTH.getHorizontalIndex();
               var10 = EnumFacing.NORTH.getHorizontalIndex();
         }
      }

      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var16).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 4, 3, 8, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var16).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 5, 3, 8, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var16).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 6, 3, 8, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var8).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 4, 3, 12, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var8).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 5, 3, 12, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var8).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 6, 3, 12, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var9).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 3, 3, 9, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var9).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 3, 3, 10, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var9).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 3, 3, 11, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var10).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 7, 3, 9, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var10).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 7, 3, 10, var3);
      this.setBlockState(var1, Blocks.end_portal_frame.getStateFromMeta(var10).withProperty(BlockEndPortalFrame.EYE, var2.nextFloat() > 0.9F), 7, 3, 11, var3);
      if (!this.hasSpawner) {
         var5 = this.getYWithOffset(3);
         BlockPos var11 = new BlockPos(this.J(5, 6), var5, this.B(5, 6));
         if (var3.isVecInside(var11)) {
            this.hasSpawner = true;
            var1.setBlockState(var11, Blocks.mob_spawner.getDefaultState(), 2);
            TileEntity var12 = var1.getTileEntity(var11);
            if (var12 instanceof TileEntityMobSpawner) {
               ((TileEntityMobSpawner)var12).getSpawnerBaseLogic().setEntityName("Silverfish");
            }
         }
      }

      return true;
   }
}
