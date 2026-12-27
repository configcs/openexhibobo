package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;

public abstract class StructureNetherBridgePieces$Piece extends StructureComponent {
   public static final List F = Lists.newArrayList(
      new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 5),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.golden_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.golden_chestplate, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.flint_and_steel, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.nether_wart, 0, 3, 7, 5),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
         new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 8),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 3),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.obsidian), 0, 2, 4, 2)
      }
   );

   public StructureNetherBridgePieces$Piece() {
   }

   public StructureNetherBridgePieces$Piece(int var1) {
      super(var1);
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound var1) {
   }

   @Override
   public void writeStructureToNBT(NBTTagCompound var1) {
   }

   public int getTotalWeight(List var1) {
      boolean var3 = false;
      int var4 = 0;

      for (StructureNetherBridgePieces$PieceWeight var6 : client.util.DecompilerRuntime.<StructureNetherBridgePieces$PieceWeight>asIterable(var1)) {
         if (var6.E > 0 && var6.h < var6.E) {
            var3 = true;
         }

         var4 += var6.J;
      }

      return var3 ? var4 : -1;
   }

   public StructureNetherBridgePieces$Piece H(
      StructureNetherBridgePieces$Start var1, List var2, List var3, Random var4, int var5, int var6, int var7, EnumFacing var8, int var9
   ) {
      int var11 = this.getTotalWeight(var2);
      boolean var12 = var11 > 0 && var9 <= 30;
      int var13 = 0;

      while (var13 < 5 && var12) {
         var13++;
         int var14 = var4.nextInt(var11);

         for (StructureNetherBridgePieces$PieceWeight var16 : client.util.DecompilerRuntime.<StructureNetherBridgePieces$PieceWeight>asIterable(var2)) {
            var14 -= var16.J;
            if (var14 < 0) {
               if (!var16.v(var9) || var16 == var1.theNetherBridgePieceWeight && !var16.x) {
                  break;
               }

               StructureNetherBridgePieces$Piece var17 = StructureNetherBridgePieces.a(var16, var3, var4, var5, var6, var7, var8, var9);
               if (var17 != null) {
                  var16.h++;
                  var1.theNetherBridgePieceWeight = var16;
                  if (!var16.I()) {
                     var2.remove(var16);
                  }

                  return var17;
               }
            }
         }
      }

      return StructureNetherBridgePieces$End.Y(var3, var4, var5, var6, var7, var8, var9);
   }

   public StructureComponent f(
      StructureNetherBridgePieces$Start var1, List var2, Random var3, int var4, int var5, int var6, EnumFacing var7, int var8, boolean var9
   ) {
      if (Math.abs(var4 - var1.getBoundingBox().minX) <= 112 && Math.abs(var6 - var1.getBoundingBox().minZ) <= 112) {
         List var10 = var1.primaryWeights;
         if (var9) {
            var10 = var1.secondaryWeights;
         }

         StructureNetherBridgePieces$Piece var11 = this.H(var1, var10, var2, var3, var4, var5, var6, var7, var8 + 1);
         if (var11 != null) {
            var2.add(var11);
            var1.p.add(var11);
         }

         return var11;
      } else {
         return StructureNetherBridgePieces$End.Y(var2, var3, var4, var5, var6, var7, var8);
      }
   }

   public StructureComponent a(StructureNetherBridgePieces$Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
      if (this.coordBaseMode != null) {
         switch (StructureNetherBridgePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var4,
                  this.boundingBox.minY + var5,
                  this.boundingBox.minZ - 1,
                  this.coordBaseMode,
                  this.getComponentType(),
                  var6
               );
            case 2:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var4,
                  this.boundingBox.minY + var5,
                  this.boundingBox.maxZ + 1,
                  this.coordBaseMode,
                  this.getComponentType(),
                  var6
               );
            case 3:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + var5,
                  this.boundingBox.minZ + var4,
                  this.coordBaseMode,
                  this.getComponentType(),
                  var6
               );
            case 4:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + var5,
                  this.boundingBox.minZ + var4,
                  this.coordBaseMode,
                  this.getComponentType(),
                  var6
               );
         }
      }

      return null;
   }

   public StructureComponent getNextComponentX(StructureNetherBridgePieces$Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
      if (this.coordBaseMode != null) {
         switch (StructureNetherBridgePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.WEST,
                  this.getComponentType(),
                  var6
               );
            case 2:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.WEST,
                  this.getComponentType(),
                  var6
               );
            case 3:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType(),
                  var6
               );
            case 4:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ - 1,
                  EnumFacing.NORTH,
                  this.getComponentType(),
                  var6
               );
         }
      }

      return null;
   }

   public StructureComponent getNextComponentZ(StructureNetherBridgePieces$Start var1, List var2, Random var3, int var4, int var5, boolean var6) {
      if (this.coordBaseMode != null) {
         switch (StructureNetherBridgePieces$1.$SwitchMap$net$minecraft$util$EnumFacing[this.coordBaseMode.ordinal()]) {
            case 1:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.EAST,
                  this.getComponentType(),
                  var6
               );
            case 2:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + var4,
                  this.boundingBox.minZ + var5,
                  EnumFacing.EAST,
                  this.getComponentType(),
                  var6
               );
            case 3:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType(),
                  var6
               );
            case 4:
               return this.f(
                  var1,
                  var2,
                  var3,
                  this.boundingBox.minX + var5,
                  this.boundingBox.minY + var4,
                  this.boundingBox.maxZ + 1,
                  EnumFacing.SOUTH,
                  this.getComponentType(),
                  var6
               );
         }
      }

      return null;
   }

   public static boolean isAboveGround(StructureBoundingBox var0) {
      return var0 != null && var0.minY > 10;
   }
}
