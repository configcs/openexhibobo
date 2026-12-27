package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureNetherBridgePieces {
   public static final StructureNetherBridgePieces$PieceWeight[] A = new StructureNetherBridgePieces$PieceWeight[]{new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Straight.class, 30, 0, true), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Crossing3.class, 10, 4), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Crossing.class, 10, 4), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Stairs.class, 10, 3), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Throne.class, 5, 2), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Entrance.class, 5, 1)};
   public static final StructureNetherBridgePieces$PieceWeight[] h = new StructureNetherBridgePieces$PieceWeight[]{new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Corridor5.class, 25, 0, true), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Crossing2.class, 15, 5), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Corridor2.class, 5, 10), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Corridor.class, 5, 10), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Corridor3.class, 10, 3, true), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$Corridor4.class, 7, 2), new StructureNetherBridgePieces$PieceWeight(StructureNetherBridgePieces$NetherStalkRoom.class, 5, 2)};

   public static void registerNetherFortressPieces() {
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Crossing3.class, "NeBCr");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$End.class, "NeBEF");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Straight.class, "NeBS");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Corridor3.class, "NeCCS");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Corridor4.class, "NeCTB");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Entrance.class, "NeCE");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Crossing2.class, "NeSCSC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Corridor.class, "NeSCLT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Corridor5.class, "NeSC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Corridor2.class, "NeSCRT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$NetherStalkRoom.class, "NeCSR");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Throne.class, "NeMT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Crossing.class, "NeRC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Stairs.class, "NeSR");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces$Start.class, "NeStart");
   }

   public static StructureNetherBridgePieces$Piece a(StructureNetherBridgePieces$PieceWeight var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      Class var8 = var0.weightClass;
      Object var9 = null;
      if (var8 == StructureNetherBridgePieces$Straight.class) {
         var9 = StructureNetherBridgePieces$Straight.S(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Crossing3.class) {
         var9 = StructureNetherBridgePieces$Crossing3.v(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Crossing.class) {
         var9 = StructureNetherBridgePieces$Crossing.o(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Stairs.class) {
         var9 = StructureNetherBridgePieces$Stairs.o(var1, var2, var3, var4, var5, var7, var6);
      } else if (var8 == StructureNetherBridgePieces$Throne.class) {
         var9 = StructureNetherBridgePieces$Throne.h(var1, var2, var3, var4, var5, var7, var6);
      } else if (var8 == StructureNetherBridgePieces$Entrance.class) {
         var9 = StructureNetherBridgePieces$Entrance.c(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Corridor5.class) {
         var9 = StructureNetherBridgePieces$Corridor5.W(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Corridor2.class) {
         var9 = StructureNetherBridgePieces$Corridor2.u(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Corridor.class) {
         var9 = StructureNetherBridgePieces$Corridor.B(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Corridor3.class) {
         var9 = StructureNetherBridgePieces$Corridor3.M(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Corridor4.class) {
         var9 = StructureNetherBridgePieces$Corridor4.d(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$Crossing2.class) {
         var9 = StructureNetherBridgePieces$Crossing2.Z(var1, var2, var3, var4, var5, var6, var7);
      } else if (var8 == StructureNetherBridgePieces$NetherStalkRoom.class) {
         var9 = StructureNetherBridgePieces$NetherStalkRoom.g(var1, var2, var3, var4, var5, var6, var7);
      }

      return (StructureNetherBridgePieces$Piece)var9;
   }
}
