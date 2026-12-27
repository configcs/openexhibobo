package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureOceanMonumentPieces$MonumentBuilding extends StructureOceanMonumentPieces$Piece {
   public StructureOceanMonumentPieces$RoomDefinition o;
   public StructureOceanMonumentPieces$RoomDefinition V;
   public List T = Lists.newArrayList();

   public StructureOceanMonumentPieces$MonumentBuilding() {
   }

   public StructureOceanMonumentPieces$MonumentBuilding(Random var1, int var2, int var3, EnumFacing var4) {
      super(0);
      this.coordBaseMode = var4;
      switch (StructureOceanMonumentPieces$1.Q[this.coordBaseMode.ordinal()]) {
         case 1:
         case 2:
            this.boundingBox = new StructureBoundingBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
            break;
         default:
            this.boundingBox = new StructureBoundingBox(var2, 39, var3, var2 + 58 - 1, 61, var3 + 58 - 1);
      }

      List var6 = this.P(var1);
      this.o.k = true;
      this.T.add(new StructureOceanMonumentPieces$EntryRoom(this.coordBaseMode, this.o));
      this.T.add(new StructureOceanMonumentPieces$MonumentCoreRoom(this.coordBaseMode, this.V, var1));
      ArrayList var7 = Lists.newArrayList();
      var7.add(new StructureOceanMonumentPieces$XYDoubleRoomFitHelper());
      var7.add(new StructureOceanMonumentPieces$YZDoubleRoomFitHelper());
      var7.add(new StructureOceanMonumentPieces$ZDoubleRoomFitHelper());
      var7.add(new StructureOceanMonumentPieces$XDoubleRoomFitHelper());
      var7.add(new StructureOceanMonumentPieces$YDoubleRoomFitHelper());
      var7.add(new StructureOceanMonumentPieces$FitSimpleRoomTopHelper());
      var7.add(new StructureOceanMonumentPieces$FitSimpleRoomHelper());

      for (StructureOceanMonumentPieces$RoomDefinition var9 : client.util.DecompilerRuntime.<StructureOceanMonumentPieces$RoomDefinition>asIterable(var6)) {
         if (!var9.k && !var9.d()) {
            for (StructureOceanMonumentPieces$MonumentRoomFitHelper var11 : client.util.DecompilerRuntime.<StructureOceanMonumentPieces$MonumentRoomFitHelper>asIterable(var7)) {
               if (var11.d(var9)) {
                  this.T.add(var11.x(this.coordBaseMode, var9, var1));
                  break;
               }
            }
         }
      }

      int var15 = this.boundingBox.minY;
      int var16 = this.J(9, 22);
      int var17 = this.B(9, 22);

      for (StructureOceanMonumentPieces$Piece var12 : client.util.DecompilerRuntime.<StructureOceanMonumentPieces$Piece>asIterable(this.T)) {
         var12.getBoundingBox().offset(var16, var15, var17);
      }

      StructureBoundingBox var19 = StructureBoundingBox.z(
         this.J(1, 1), this.getYWithOffset(1), this.B(1, 1), this.J(23, 21), this.getYWithOffset(8), this.B(23, 21)
      );
      StructureBoundingBox var20 = StructureBoundingBox.z(
         this.J(34, 1), this.getYWithOffset(1), this.B(34, 1), this.J(56, 21), this.getYWithOffset(8), this.B(56, 21)
      );
      StructureBoundingBox var13 = StructureBoundingBox.z(
         this.J(22, 22), this.getYWithOffset(13), this.B(22, 22), this.J(35, 35), this.getYWithOffset(17), this.B(35, 35)
      );
      int var14 = var1.nextInt();
      this.T.add(new StructureOceanMonumentPieces$WingRoom(this.coordBaseMode, var19, var14++));
      this.T.add(new StructureOceanMonumentPieces$WingRoom(this.coordBaseMode, var20, var14++));
      this.T.add(new StructureOceanMonumentPieces$Penthouse(this.coordBaseMode, var13));
   }

   public List P(Random var1) {
      StructureOceanMonumentPieces$RoomDefinition[] var3 = new StructureOceanMonumentPieces$RoomDefinition[75];

      for (int var4 = 0; var4 < 5; var4++) {
         for (int var5 = 0; var5 < 4; var5++) {
            byte var6 = 0;
            int var7 = D(var4, var6, var5);
            var3[var7] = new StructureOceanMonumentPieces$RoomDefinition(var7);
         }
      }

      for (int var16 = 0; var16 < 5; var16++) {
         for (int var20 = 0; var20 < 4; var20++) {
            byte var24 = 1;
            int var28 = D(var16, var24, var20);
            var3[var28] = new StructureOceanMonumentPieces$RoomDefinition(var28);
         }
      }

      for (int var17 = 1; var17 < 4; var17++) {
         for (int var21 = 0; var21 < 2; var21++) {
            byte var25 = 2;
            int var29 = D(var17, var25, var21);
            var3[var29] = new StructureOceanMonumentPieces$RoomDefinition(var29);
         }
      }

      this.o = var3[z];

      for (int var18 = 0; var18 < 5; var18++) {
         for (int var22 = 0; var22 < 5; var22++) {
            for (int var26 = 0; var26 < 3; var26++) {
               int var30 = D(var18, var26, var22);
               if (var3[var30] != null) {
                  for (EnumFacing var11 : EnumFacing.values()) {
                     int var12 = var18 + var11.G();
                     int var13 = var26 + var11.W();
                     int var14 = var22 + var11.m();
                     if (var12 >= 0 && var12 < 5 && var14 >= 0 && var14 < 5 && var13 >= 0 && var13 < 3) {
                        int var15 = D(var12, var13, var14);
                        if (var3[var15] != null) {
                           if (var14 != var22) {
                              var3[var30].N(var11.getOpposite(), var3[var15]);
                           } else {
                              var3[var30].N(var11, var3[var15]);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      StructureOceanMonumentPieces$RoomDefinition var19;
      var3[p].N(EnumFacing.UP, var19 = new StructureOceanMonumentPieces$RoomDefinition(1003));
      StructureOceanMonumentPieces$RoomDefinition var23;
      var3[G].N(EnumFacing.SOUTH, var23 = new StructureOceanMonumentPieces$RoomDefinition(1001));
      StructureOceanMonumentPieces$RoomDefinition var27;
      var3[A].N(EnumFacing.SOUTH, var27 = new StructureOceanMonumentPieces$RoomDefinition(1002));
      var19.k = true;
      var23.k = true;
      var27.k = true;
      this.o.U = true;
      this.V = var3[D(var1.nextInt(4), 0, 2)];
      this.V.k = true;
      this.V.A[EnumFacing.EAST.getIndex()].k = true;
      this.V.A[EnumFacing.NORTH.getIndex()].k = true;
      this.V.A[EnumFacing.EAST.getIndex()].A[EnumFacing.NORTH.getIndex()].k = true;
      this.V.A[EnumFacing.UP.getIndex()].k = true;
      this.V.A[EnumFacing.EAST.getIndex()].A[EnumFacing.UP.getIndex()].k = true;
      this.V.A[EnumFacing.NORTH.getIndex()].A[EnumFacing.UP.getIndex()].k = true;
      this.V.A[EnumFacing.EAST.getIndex()].A[EnumFacing.NORTH.getIndex()].A[EnumFacing.UP.getIndex()].k = true;
      ArrayList var31 = Lists.newArrayList();

      for (StructureOceanMonumentPieces$RoomDefinition var38 : var3) {
         if (var38 != null) {
            var38.Y();
            var31.add(var38);
         }
      }

      var19.Y();
      Collections.shuffle(var31, var1);
      int var33 = 1;

      for (StructureOceanMonumentPieces$RoomDefinition var37 : client.util.DecompilerRuntime.<StructureOceanMonumentPieces$RoomDefinition>asIterable(var31)) {
         int var39 = 0;
         int var40 = 0;

         while (var39 < 2 && var40 < 5) {
            var40++;
            int var41 = var1.nextInt(6);
            if (var37.V[var41]) {
               int var42 = EnumFacing.a(var41).getOpposite().getIndex();
               var37.V[var41] = false;
               var37.A[var41].V[var42] = false;
               if (var37.N(var33++) && var37.A[var41].N(var33++)) {
                  var39++;
               } else {
                  var37.V[var41] = true;
                  var37.A[var41].V[var42] = true;
               }
            }
         }
      }

      var31.add(var19);
      var31.add(var23);
      var31.add(var27);
      return var31;
   }

   @Override
   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      int var5 = Math.max(var1.a(), 64) - this.boundingBox.minY;
      this.L(var1, var3, 0, 0, 0, 58, var5, 58, false);
      this.F(false, 0, var1, var2, var3);
      this.F(true, 33, var1, var2, var3);
      this.R(var1, var2, var3);
      this.D(var1, var2, var3);
      this.S(var1, var2, var3);
      this.b(var1, var2, var3);
      this.A(var1, var2, var3);
      this.P(var1, var2, var3);

      for (int var6 = 0; var6 < 7; var6++) {
         int var7 = 0;

         while (var7 < 7) {
            if (var7 == 0 && var6 == 3) {
               var7 = 6;
            }

            int var8 = var6 * 9;
            int var9 = var7 * 9;

            for (int var10 = 0; var10 < 4; var10++) {
               for (int var11 = 0; var11 < 4; var11++) {
                  this.setBlockState(var1, P, var8 + var10, 0, var9 + var11, var3);
                  this.replaceAirAndLiquidDownwards(var1, P, var8 + var10, -1, var9 + var11, var3);
               }
            }

            if (var6 != 0 && var6 != 6) {
               var7 += 6;
            } else {
               var7++;
            }
         }
      }

      for (int var12 = 0; var12 < 5; var12++) {
         this.L(var1, var3, -1 - var12, 0 + var12 * 2, -1 - var12, -1 - var12, 23, 58 + var12, false);
         this.L(var1, var3, 58 + var12, 0 + var12 * 2, -1 - var12, 58 + var12, 23, 58 + var12, false);
         this.L(var1, var3, 0 - var12, 0 + var12 * 2, -1 - var12, 57 + var12, 23, -1 - var12, false);
         this.L(var1, var3, 0 - var12, 0 + var12 * 2, 58 + var12, 57 + var12, 23, 58 + var12, false);
      }

      for (StructureOceanMonumentPieces$Piece var14 : client.util.DecompilerRuntime.<StructureOceanMonumentPieces$Piece>asIterable(this.T)) {
         if (var14.getBoundingBox().intersectsWith(var3)) {
            var14.addComponentParts(var1, var2, var3);
         }
      }

      return true;
   }

   public void F(boolean var1, int var2, World var3, Random var4, StructureBoundingBox var5) {
      byte var7 = 24;
      if (this.r(var5, var2, 0, var2 + 23, 20)) {
         this.fillWithBlocks(var3, var5, var2 + 0, 0, 0, var2 + 24, 0, 20, c, c, false);
         this.L(var3, var5, var2 + 0, 1, 0, var2 + 24, 10, 20, false);

         for (int var8 = 0; var8 < 4; var8++) {
            this.fillWithBlocks(var3, var5, var2 + var8, var8 + 1, var8, var2 + var8, var8 + 1, 20, P, P, false);
            this.fillWithBlocks(var3, var5, var2 + var8 + 7, var8 + 5, var8 + 7, var2 + var8 + 7, var8 + 5, 20, P, P, false);
            this.fillWithBlocks(var3, var5, var2 + 17 - var8, var8 + 5, var8 + 7, var2 + 17 - var8, var8 + 5, 20, P, P, false);
            this.fillWithBlocks(var3, var5, var2 + 24 - var8, var8 + 1, var8, var2 + 24 - var8, var8 + 1, 20, P, P, false);
            this.fillWithBlocks(var3, var5, var2 + var8 + 1, var8 + 1, var8, var2 + 23 - var8, var8 + 1, var8, P, P, false);
            this.fillWithBlocks(var3, var5, var2 + var8 + 8, var8 + 5, var8 + 7, var2 + 16 - var8, var8 + 5, var8 + 7, P, P, false);
         }

         this.fillWithBlocks(var3, var5, var2 + 4, 4, 4, var2 + 6, 4, 20, c, c, false);
         this.fillWithBlocks(var3, var5, var2 + 7, 4, 4, var2 + 17, 4, 6, c, c, false);
         this.fillWithBlocks(var3, var5, var2 + 18, 4, 4, var2 + 20, 4, 20, c, c, false);
         this.fillWithBlocks(var3, var5, var2 + 11, 8, 11, var2 + 13, 8, 20, c, c, false);
         this.setBlockState(var3, X, var2 + 12, 9, 12, var5);
         this.setBlockState(var3, X, var2 + 12, 9, 15, var5);
         this.setBlockState(var3, X, var2 + 12, 9, 18, var5);
         int var12 = var1 ? var2 + 19 : var2 + 5;
         int var9 = var1 ? var2 + 5 : var2 + 19;

         for (byte var10 = 20; var10 >= 5; var10 -= 3) {
            this.setBlockState(var3, X, var12, 5, var10, var5);
         }

         for (byte var13 = 19; var13 >= 7; var13 -= 3) {
            this.setBlockState(var3, X, var9, 5, var13, var5);
         }

         for (int var14 = 0; var14 < 4; var14++) {
            int var11 = var1 ? var2 + (24 - (17 - var14 * 3)) : var2 + 17 - var14 * 3;
            this.setBlockState(var3, X, var11, 5, 5, var5);
         }

         this.setBlockState(var3, X, var9, 5, 5, var5);
         this.fillWithBlocks(var3, var5, var2 + 11, 1, 12, var2 + 13, 7, 12, c, c, false);
         this.fillWithBlocks(var3, var5, var2 + 12, 1, 11, var2 + 12, 7, 13, c, c, false);
      }
   }

   public void R(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 22, 5, 35, 17)) {
         this.L(var1, var3, 25, 0, 0, 32, 8, 20, false);

         for (int var5 = 0; var5 < 4; var5++) {
            this.fillWithBlocks(var1, var3, 24, 2, 5 + var5 * 4, 24, 4, 5 + var5 * 4, P, P, false);
            this.fillWithBlocks(var1, var3, 22, 4, 5 + var5 * 4, 23, 4, 5 + var5 * 4, P, P, false);
            this.setBlockState(var1, P, 25, 5, 5 + var5 * 4, var3);
            this.setBlockState(var1, P, 26, 6, 5 + var5 * 4, var3);
            this.setBlockState(var1, M, 26, 5, 5 + var5 * 4, var3);
            this.fillWithBlocks(var1, var3, 33, 2, 5 + var5 * 4, 33, 4, 5 + var5 * 4, P, P, false);
            this.fillWithBlocks(var1, var3, 34, 4, 5 + var5 * 4, 35, 4, 5 + var5 * 4, P, P, false);
            this.setBlockState(var1, P, 32, 5, 5 + var5 * 4, var3);
            this.setBlockState(var1, P, 31, 6, 5 + var5 * 4, var3);
            this.setBlockState(var1, M, 31, 5, 5 + var5 * 4, var3);
            this.fillWithBlocks(var1, var3, 27, 6, 5 + var5 * 4, 30, 6, 5 + var5 * 4, c, c, false);
         }
      }
   }

   public void D(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 15, 20, 42, 21)) {
         this.fillWithBlocks(var1, var3, 15, 0, 21, 42, 0, 21, c, c, false);
         this.L(var1, var3, 26, 1, 21, 31, 3, 21, false);
         this.fillWithBlocks(var1, var3, 21, 12, 21, 36, 12, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 17, 11, 21, 40, 11, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 16, 10, 21, 41, 10, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 15, 7, 21, 42, 9, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 16, 6, 21, 41, 6, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 17, 5, 21, 40, 5, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 21, 4, 21, 36, 4, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 22, 3, 21, 26, 3, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 31, 3, 21, 35, 3, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 23, 2, 21, 25, 2, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 32, 2, 21, 34, 2, 21, c, c, false);
         this.fillWithBlocks(var1, var3, 28, 4, 20, 29, 4, 21, P, P, false);
         this.setBlockState(var1, P, 27, 3, 21, var3);
         this.setBlockState(var1, P, 30, 3, 21, var3);
         this.setBlockState(var1, P, 26, 2, 21, var3);
         this.setBlockState(var1, P, 31, 2, 21, var3);
         this.setBlockState(var1, P, 25, 1, 21, var3);
         this.setBlockState(var1, P, 32, 1, 21, var3);

         for (int var5 = 0; var5 < 7; var5++) {
            this.setBlockState(var1, i, 28 - var5, 6 + var5, 21, var3);
            this.setBlockState(var1, i, 29 + var5, 6 + var5, 21, var3);
         }

         for (int var6 = 0; var6 < 4; var6++) {
            this.setBlockState(var1, i, 28 - var6, 9 + var6, 21, var3);
            this.setBlockState(var1, i, 29 + var6, 9 + var6, 21, var3);
         }

         this.setBlockState(var1, i, 28, 12, 21, var3);
         this.setBlockState(var1, i, 29, 12, 21, var3);

         for (int var7 = 0; var7 < 3; var7++) {
            this.setBlockState(var1, i, 22 - var7 * 2, 8, 21, var3);
            this.setBlockState(var1, i, 22 - var7 * 2, 9, 21, var3);
            this.setBlockState(var1, i, 35 + var7 * 2, 8, 21, var3);
            this.setBlockState(var1, i, 35 + var7 * 2, 9, 21, var3);
         }

         this.L(var1, var3, 15, 13, 21, 42, 15, 21, false);
         this.L(var1, var3, 15, 1, 21, 15, 6, 21, false);
         this.L(var1, var3, 16, 1, 21, 16, 5, 21, false);
         this.L(var1, var3, 17, 1, 21, 20, 4, 21, false);
         this.L(var1, var3, 21, 1, 21, 21, 3, 21, false);
         this.L(var1, var3, 22, 1, 21, 22, 2, 21, false);
         this.L(var1, var3, 23, 1, 21, 24, 1, 21, false);
         this.L(var1, var3, 42, 1, 21, 42, 6, 21, false);
         this.L(var1, var3, 41, 1, 21, 41, 5, 21, false);
         this.L(var1, var3, 37, 1, 21, 40, 4, 21, false);
         this.L(var1, var3, 36, 1, 21, 36, 3, 21, false);
         this.L(var1, var3, 33, 1, 21, 34, 1, 21, false);
         this.L(var1, var3, 35, 1, 21, 35, 2, 21, false);
      }
   }

   public void S(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 21, 21, 36, 36)) {
         this.fillWithBlocks(var1, var3, 21, 0, 22, 36, 0, 36, c, c, false);
         this.L(var1, var3, 21, 1, 22, 36, 23, 36, false);

         for (int var5 = 0; var5 < 4; var5++) {
            this.fillWithBlocks(var1, var3, 21 + var5, 13 + var5, 21 + var5, 36 - var5, 13 + var5, 21 + var5, P, P, false);
            this.fillWithBlocks(var1, var3, 21 + var5, 13 + var5, 36 - var5, 36 - var5, 13 + var5, 36 - var5, P, P, false);
            this.fillWithBlocks(var1, var3, 21 + var5, 13 + var5, 22 + var5, 21 + var5, 13 + var5, 35 - var5, P, P, false);
            this.fillWithBlocks(var1, var3, 36 - var5, 13 + var5, 22 + var5, 36 - var5, 13 + var5, 35 - var5, P, P, false);
         }

         this.fillWithBlocks(var1, var3, 25, 16, 25, 32, 16, 32, c, c, false);
         this.fillWithBlocks(var1, var3, 25, 17, 25, 25, 19, 25, P, P, false);
         this.fillWithBlocks(var1, var3, 32, 17, 25, 32, 19, 25, P, P, false);
         this.fillWithBlocks(var1, var3, 25, 17, 32, 25, 19, 32, P, P, false);
         this.fillWithBlocks(var1, var3, 32, 17, 32, 32, 19, 32, P, P, false);
         this.setBlockState(var1, P, 26, 20, 26, var3);
         this.setBlockState(var1, P, 27, 21, 27, var3);
         this.setBlockState(var1, M, 27, 20, 27, var3);
         this.setBlockState(var1, P, 26, 20, 31, var3);
         this.setBlockState(var1, P, 27, 21, 30, var3);
         this.setBlockState(var1, M, 27, 20, 30, var3);
         this.setBlockState(var1, P, 31, 20, 31, var3);
         this.setBlockState(var1, P, 30, 21, 30, var3);
         this.setBlockState(var1, M, 30, 20, 30, var3);
         this.setBlockState(var1, P, 31, 20, 26, var3);
         this.setBlockState(var1, P, 30, 21, 27, var3);
         this.setBlockState(var1, M, 30, 20, 27, var3);
         this.fillWithBlocks(var1, var3, 28, 21, 27, 29, 21, 27, c, c, false);
         this.fillWithBlocks(var1, var3, 27, 21, 28, 27, 21, 29, c, c, false);
         this.fillWithBlocks(var1, var3, 28, 21, 30, 29, 21, 30, c, c, false);
         this.fillWithBlocks(var1, var3, 30, 21, 28, 30, 21, 29, c, c, false);
      }
   }

   public void b(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 0, 21, 6, 58)) {
         this.fillWithBlocks(var1, var3, 0, 0, 21, 6, 0, 57, c, c, false);
         this.L(var1, var3, 0, 1, 21, 6, 7, 57, false);
         this.fillWithBlocks(var1, var3, 4, 4, 21, 6, 4, 53, c, c, false);

         for (int var5 = 0; var5 < 4; var5++) {
            this.fillWithBlocks(var1, var3, var5, var5 + 1, 21, var5, var5 + 1, 57 - var5, P, P, false);
         }

         for (byte var6 = 23; var6 < 53; var6 += 3) {
            this.setBlockState(var1, X, 5, 5, var6, var3);
         }

         this.setBlockState(var1, X, 5, 5, 52, var3);

         for (int var7 = 0; var7 < 4; var7++) {
            this.fillWithBlocks(var1, var3, var7, var7 + 1, 21, var7, var7 + 1, 57 - var7, P, P, false);
         }

         this.fillWithBlocks(var1, var3, 4, 1, 52, 6, 3, 52, c, c, false);
         this.fillWithBlocks(var1, var3, 5, 1, 51, 5, 3, 53, c, c, false);
      }

      if (this.r(var3, 51, 21, 58, 58)) {
         this.fillWithBlocks(var1, var3, 51, 0, 21, 57, 0, 57, c, c, false);
         this.L(var1, var3, 51, 1, 21, 57, 7, 57, false);
         this.fillWithBlocks(var1, var3, 51, 4, 21, 53, 4, 53, c, c, false);

         for (int var8 = 0; var8 < 4; var8++) {
            this.fillWithBlocks(var1, var3, 57 - var8, var8 + 1, 21, 57 - var8, var8 + 1, 57 - var8, P, P, false);
         }

         for (byte var9 = 23; var9 < 53; var9 += 3) {
            this.setBlockState(var1, X, 52, 5, var9, var3);
         }

         this.setBlockState(var1, X, 52, 5, 52, var3);
         this.fillWithBlocks(var1, var3, 51, 1, 52, 53, 3, 52, c, c, false);
         this.fillWithBlocks(var1, var3, 52, 1, 51, 52, 3, 53, c, c, false);
      }

      if (this.r(var3, 0, 51, 57, 57)) {
         this.fillWithBlocks(var1, var3, 7, 0, 51, 50, 0, 57, c, c, false);
         this.L(var1, var3, 7, 1, 51, 50, 10, 57, false);

         for (int var10 = 0; var10 < 4; var10++) {
            this.fillWithBlocks(var1, var3, var10 + 1, var10 + 1, 57 - var10, 56 - var10, var10 + 1, 57 - var10, P, P, false);
         }
      }
   }

   public void A(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 7, 21, 13, 50)) {
         this.fillWithBlocks(var1, var3, 7, 0, 21, 13, 0, 50, c, c, false);
         this.L(var1, var3, 7, 1, 21, 13, 10, 50, false);
         this.fillWithBlocks(var1, var3, 11, 8, 21, 13, 8, 53, c, c, false);

         for (int var5 = 0; var5 < 4; var5++) {
            this.fillWithBlocks(var1, var3, var5 + 7, var5 + 5, 21, var5 + 7, var5 + 5, 54, P, P, false);
         }

         for (byte var6 = 21; var6 <= 45; var6 += 3) {
            this.setBlockState(var1, X, 12, 9, var6, var3);
         }
      }

      if (this.r(var3, 44, 21, 50, 54)) {
         this.fillWithBlocks(var1, var3, 44, 0, 21, 50, 0, 50, c, c, false);
         this.L(var1, var3, 44, 1, 21, 50, 10, 50, false);
         this.fillWithBlocks(var1, var3, 44, 8, 21, 46, 8, 53, c, c, false);

         for (int var7 = 0; var7 < 4; var7++) {
            this.fillWithBlocks(var1, var3, 50 - var7, var7 + 5, 21, 50 - var7, var7 + 5, 54, P, P, false);
         }

         for (byte var8 = 21; var8 <= 45; var8 += 3) {
            this.setBlockState(var1, X, 45, 9, var8, var3);
         }
      }

      if (this.r(var3, 8, 44, 49, 54)) {
         this.fillWithBlocks(var1, var3, 14, 0, 44, 43, 0, 50, c, c, false);
         this.L(var1, var3, 14, 1, 44, 43, 10, 50, false);

         for (byte var9 = 12; var9 <= 45; var9 += 3) {
            this.setBlockState(var1, X, var9, 9, 45, var3);
            this.setBlockState(var1, X, var9, 9, 52, var3);
            if (var9 == 12 || var9 == 18 || var9 == 24 || var9 == 33 || var9 == 39 || var9 == 45) {
               this.setBlockState(var1, X, var9, 9, 47, var3);
               this.setBlockState(var1, X, var9, 9, 50, var3);
               this.setBlockState(var1, X, var9, 10, 45, var3);
               this.setBlockState(var1, X, var9, 10, 46, var3);
               this.setBlockState(var1, X, var9, 10, 51, var3);
               this.setBlockState(var1, X, var9, 10, 52, var3);
               this.setBlockState(var1, X, var9, 11, 47, var3);
               this.setBlockState(var1, X, var9, 11, 50, var3);
               this.setBlockState(var1, X, var9, 12, 48, var3);
               this.setBlockState(var1, X, var9, 12, 49, var3);
            }
         }

         for (int var10 = 0; var10 < 3; var10++) {
            this.fillWithBlocks(var1, var3, 8 + var10, 5 + var10, 54, 49 - var10, 5 + var10, 54, c, c, false);
         }

         this.fillWithBlocks(var1, var3, 11, 8, 54, 46, 8, 54, P, P, false);
         this.fillWithBlocks(var1, var3, 14, 8, 44, 43, 8, 53, c, c, false);
      }
   }

   public void P(World var1, Random var2, StructureBoundingBox var3) {
      if (this.r(var3, 14, 21, 20, 43)) {
         this.fillWithBlocks(var1, var3, 14, 0, 21, 20, 0, 43, c, c, false);
         this.L(var1, var3, 14, 1, 22, 20, 14, 43, false);
         this.fillWithBlocks(var1, var3, 18, 12, 22, 20, 12, 39, c, c, false);
         this.fillWithBlocks(var1, var3, 18, 12, 21, 20, 12, 21, P, P, false);

         for (int var5 = 0; var5 < 4; var5++) {
            this.fillWithBlocks(var1, var3, var5 + 14, var5 + 9, 21, var5 + 14, var5 + 9, 43 - var5, P, P, false);
         }

         for (byte var6 = 23; var6 <= 39; var6 += 3) {
            this.setBlockState(var1, X, 19, 13, var6, var3);
         }
      }

      if (this.r(var3, 37, 21, 43, 43)) {
         this.fillWithBlocks(var1, var3, 37, 0, 21, 43, 0, 43, c, c, false);
         this.L(var1, var3, 37, 1, 22, 43, 14, 43, false);
         this.fillWithBlocks(var1, var3, 37, 12, 22, 39, 12, 39, c, c, false);
         this.fillWithBlocks(var1, var3, 37, 12, 21, 39, 12, 21, P, P, false);

         for (int var7 = 0; var7 < 4; var7++) {
            this.fillWithBlocks(var1, var3, 43 - var7, var7 + 9, 21, 43 - var7, var7 + 9, 43 - var7, P, P, false);
         }

         for (byte var8 = 23; var8 <= 39; var8 += 3) {
            this.setBlockState(var1, X, 38, 13, var8, var3);
         }
      }

      if (this.r(var3, 15, 37, 42, 43)) {
         this.fillWithBlocks(var1, var3, 21, 0, 37, 36, 0, 43, c, c, false);
         this.L(var1, var3, 21, 1, 37, 36, 14, 43, false);
         this.fillWithBlocks(var1, var3, 21, 12, 37, 36, 12, 39, c, c, false);

         for (int var9 = 0; var9 < 4; var9++) {
            this.fillWithBlocks(var1, var3, 15 + var9, var9 + 9, 43 - var9, 42 - var9, var9 + 9, 43 - var9, P, P, false);
         }

         for (byte var10 = 21; var10 <= 36; var10 += 3) {
            this.setBlockState(var1, X, var10, 13, 38, var3);
         }
      }
   }
}
