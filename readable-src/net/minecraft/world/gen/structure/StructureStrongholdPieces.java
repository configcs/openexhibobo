package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;

public class StructureStrongholdPieces {
   public static final StructureStrongholdPieces$PieceWeight[] pieceWeightArray = new StructureStrongholdPieces$PieceWeight[]{new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$Straight.class, 40, 0), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$Prison.class, 5, 5), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$LeftTurn.class, 20, 0), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$RightTurn.class, 20, 0), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$RoomCrossing.class, 10, 6), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$StairsStraight.class, 5, 5), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$Stairs.class, 5, 5), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$Crossing.class, 5, 4), new StructureStrongholdPieces$PieceWeight(StructureStrongholdPieces$ChestCorridor.class, 5, 4), new StructureStrongholdPieces$1(StructureStrongholdPieces$Library.class, 10, 2), new StructureStrongholdPieces$2(StructureStrongholdPieces$PortalRoom.class, 20, 1)};
   public static List structurePieceList;
   public static Class strongComponentType;
   static int totalWeight;
   public static final StructureStrongholdPieces$Stones strongholdStones = new StructureStrongholdPieces$Stones();

   public static void registerStrongholdPieces() {
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$ChestCorridor.class, "SHCC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Corridor.class, "SHFC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Crossing.class, "SH5C");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$LeftTurn.class, "SHLT");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Library.class, "SHLi");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$PortalRoom.class, "SHPR");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Prison.class, "SHPH");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$RightTurn.class, "SHRT");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$RoomCrossing.class, "SHRC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Stairs.class, "SHSD");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Stairs2.class, "SHStart");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$Straight.class, "SHS");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces$StairsStraight.class, "SHSSD");
   }

   public static void prepareStructurePieces() {
      structurePieceList = Lists.newArrayList();

      for(StructureStrongholdPieces$PieceWeight var4 : pieceWeightArray) {
         var4.instancesSpawned = 0;
         structurePieceList.add(var4);
      }

      strongComponentType = null;
   }

   public static boolean canAddStructurePieces() {
      boolean var1 = false;
      totalWeight = 0;

      for(StructureStrongholdPieces$PieceWeight var3 : client.util.DecompilerRuntime.<StructureStrongholdPieces$PieceWeight>asIterable(structurePieceList)) {
         if (var3.instancesLimit > 0 && var3.instancesSpawned < var3.instancesLimit) {
            var1 = true;
         }

         totalWeight += var3.pieceWeight;
      }

      return var1;
   }

   public static StructureStrongholdPieces$Stronghold K(Class var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      Object var8 = null;
      if (var0 == StructureStrongholdPieces$Straight.class) {
         var8 = StructureStrongholdPieces$Straight.e(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$Prison.class) {
         var8 = StructureStrongholdPieces$Prison.G(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$LeftTurn.class) {
         var8 = StructureStrongholdPieces$LeftTurn.s(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$RightTurn.class) {
         var8 = StructureStrongholdPieces$RightTurn.s(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$RoomCrossing.class) {
         var8 = StructureStrongholdPieces$RoomCrossing.p(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$StairsStraight.class) {
         var8 = StructureStrongholdPieces$StairsStraight.e(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$Stairs.class) {
         var8 = StructureStrongholdPieces$Stairs.v(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$Crossing.class) {
         var8 = StructureStrongholdPieces$Crossing.p(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$ChestCorridor.class) {
         var8 = StructureStrongholdPieces$ChestCorridor.k(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$Library.class) {
         var8 = StructureStrongholdPieces$Library.Y(var1, var2, var3, var4, var5, var6, var7);
      } else if (var0 == StructureStrongholdPieces$PortalRoom.class) {
         var8 = StructureStrongholdPieces$PortalRoom.P(var1, var2, var3, var4, var5, var6, var7);
      }

      return (StructureStrongholdPieces$Stronghold)var8;
   }

   public static StructureStrongholdPieces$Stronghold c(StructureStrongholdPieces$Stairs2 var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      if (!canAddStructurePieces()) {
         return null;
      } else {
         if (strongComponentType != null) {
            StructureStrongholdPieces$Stronghold var9 = K(strongComponentType, var1, var2, var3, var4, var5, var6, var7);
            strongComponentType = null;
            if (var9 != null) {
               return var9;
            }
         }

         int var14 = 0;

         while(var14 < 5) {
            ++var14;
            int var10 = var2.nextInt(totalWeight);

            for(StructureStrongholdPieces$PieceWeight var12 : client.util.DecompilerRuntime.<StructureStrongholdPieces$PieceWeight>asIterable(structurePieceList)) {
               var10 -= var12.pieceWeight;
               if (var10 < 0) {
                  if (!var12.canSpawnMoreStructuresOfType(var7) || var12 == var0.strongholdPieceWeight) {
                     break;
                  }

                  StructureStrongholdPieces$Stronghold var13 = K(var12.pieceClass, var1, var2, var3, var4, var5, var6, var7);
                  if (var13 != null) {
                     ++var12.instancesSpawned;
                     var0.strongholdPieceWeight = var12;
                     if (!var12.canSpawnMoreStructures()) {
                        structurePieceList.remove(var12);
                     }

                     return var13;
                  }
               }
            }
         }

         StructureBoundingBox var15 = StructureStrongholdPieces$Corridor.H(var1, var2, var3, var4, var5, var6);
         if (var15 != null && var15.minY > 1) {
            return new StructureStrongholdPieces$Corridor(var7, var2, var15, var6);
         } else {
            return null;
         }
      }
   }

   public static StructureComponent g(StructureStrongholdPieces$Stairs2 var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      if (var7 > 50) {
         return null;
      } else if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
         StructureStrongholdPieces$Stronghold var8 = c(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
         if (var8 != null) {
            var1.add(var8);
            var0.y.add(var8);
         }

         return var8;
      } else {
         return null;
      }
   }
}
