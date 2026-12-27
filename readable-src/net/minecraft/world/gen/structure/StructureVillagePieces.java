package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;

public class StructureVillagePieces {
   public static void registerVillagePieces() {
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$House1.class, "ViBH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Field1.class, "ViDF");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Field2.class, "ViF");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Torch.class, "ViL");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Hall.class, "ViPH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$House4Garden.class, "ViSH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$WoodHut.class, "ViSmH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Church.class, "ViST");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$House2.class, "ViS");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Start.class, "ViStart");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Path.class, "ViSR");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$House3.class, "ViTRH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces$Well.class, "ViW");
   }

   public static List getStructureVillageWeightedPieceList(Random var0, int var1) {
      ArrayList var3 = Lists.newArrayList();
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$House4Garden.class, 4, MathHelper.getRandomIntegerInRange(var0, 2 + var1, 4 + var1 * 2)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$Church.class, 20, MathHelper.getRandomIntegerInRange(var0, 0 + var1, 1 + var1)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$House1.class, 20, MathHelper.getRandomIntegerInRange(var0, 0 + var1, 2 + var1)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$WoodHut.class, 3, MathHelper.getRandomIntegerInRange(var0, 2 + var1, 5 + var1 * 3)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$Hall.class, 15, MathHelper.getRandomIntegerInRange(var0, 0 + var1, 2 + var1)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$Field1.class, 3, MathHelper.getRandomIntegerInRange(var0, 1 + var1, 4 + var1)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$Field2.class, 3, MathHelper.getRandomIntegerInRange(var0, 2 + var1, 4 + var1 * 2)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$House2.class, 15, MathHelper.getRandomIntegerInRange(var0, 0, 1 + var1)));
      var3.add(new StructureVillagePieces$PieceWeight(StructureVillagePieces$House3.class, 8, MathHelper.getRandomIntegerInRange(var0, 0 + var1, 3 + var1 * 2)));
      Iterator var4 = var3.iterator();

      while(var4.hasNext()) {
         if (((StructureVillagePieces$PieceWeight)var4.next()).villagePiecesLimit == 0) {
            var4.remove();
         }
      }

      return var3;
   }

   public static int s(List var0) {
      boolean var2 = false;
      int var3 = 0;

      for(StructureVillagePieces$PieceWeight var5 : client.util.DecompilerRuntime.<StructureVillagePieces$PieceWeight>asIterable(var0)) {
         if (var5.villagePiecesLimit > 0 && var5.villagePiecesSpawned < var5.villagePiecesLimit) {
            var2 = true;
         }

         var3 += var5.q;
      }

      return var2 ? var3 : -1;
   }

   public static StructureVillagePieces$Village L(StructureVillagePieces$Start var0, StructureVillagePieces$PieceWeight var1, List var2, Random var3, int var4, int var5, int var6, EnumFacing var7, int var8) {
      Class var9 = var1.villagePieceClass;
      Object var10 = null;
      if (var9 == StructureVillagePieces$House4Garden.class) {
         var10 = StructureVillagePieces$House4Garden.g(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$Church.class) {
         var10 = StructureVillagePieces$Church.Z(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$House1.class) {
         var10 = StructureVillagePieces$House1.N(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$WoodHut.class) {
         var10 = StructureVillagePieces$WoodHut.U(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$Hall.class) {
         var10 = StructureVillagePieces$Hall.L(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$Field1.class) {
         var10 = StructureVillagePieces$Field1.w(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$Field2.class) {
         var10 = StructureVillagePieces$Field2.E(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$House2.class) {
         var10 = StructureVillagePieces$House2.w(var0, var2, var3, var4, var5, var6, var7, var8);
      } else if (var9 == StructureVillagePieces$House3.class) {
         var10 = StructureVillagePieces$House3.F(var0, var2, var3, var4, var5, var6, var7, var8);
      }

      return (StructureVillagePieces$Village)var10;
   }

   public static StructureVillagePieces$Village z(StructureVillagePieces$Start var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      int var9 = s(var0.e);
      if (var9 <= 0) {
         return null;
      } else {
         int var10 = 0;

         while(var10 < 5) {
            ++var10;
            int var11 = var2.nextInt(var9);

            for(StructureVillagePieces$PieceWeight var13 : client.util.DecompilerRuntime.<StructureVillagePieces$PieceWeight>asIterable(var0.e)) {
               var11 -= var13.q;
               if (var11 < 0) {
                  if (!var13.canSpawnMoreVillagePiecesOfType(var7) || var13 == var0.structVillagePieceWeight && var0.e.size() > 1) {
                     break;
                  }

                  StructureVillagePieces$Village var14 = L(var0, var13, var1, var2, var3, var4, var5, var6, var7);
                  if (var14 != null) {
                     ++var13.villagePiecesSpawned;
                     var0.structVillagePieceWeight = var13;
                     if (!var13.canSpawnMoreVillagePieces()) {
                        var0.e.remove(var13);
                     }

                     return var14;
                  }
               }
            }
         }

         StructureBoundingBox var15 = StructureVillagePieces$Torch.O(var0, var1, var2, var3, var4, var5, var6);
         if (var15 != null) {
            return new StructureVillagePieces$Torch(var0, var7, var2, var15, var6);
         } else {
            return null;
         }
      }
   }

   public static StructureComponent n(StructureVillagePieces$Start var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      if (var7 > 50) {
         return null;
      } else if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
         StructureVillagePieces$Village var8 = z(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
         if (var8 != null) {
            int var9 = (var8.boundingBox.minX + var8.boundingBox.maxX) / 2;
            int var10 = (var8.boundingBox.minZ + var8.boundingBox.maxZ) / 2;
            int var11 = var8.boundingBox.maxX - var8.boundingBox.minX;
            int var12 = var8.boundingBox.maxZ - var8.boundingBox.minZ;
            int var13 = var11 > var12 ? var11 : var12;
            if (var0.getWorldChunkManager().areBiomesViable(var9, var10, var13 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               var1.add(var8);
               var0.W.add(var8);
               return var8;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static StructureComponent Y(StructureVillagePieces$Start var0, List var1, Random var2, int var3, int var4, int var5, EnumFacing var6, int var7) {
      if (var7 > 3 + var0.terrainType) {
         return null;
      } else if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
         StructureBoundingBox var8 = StructureVillagePieces$Path.Q(var0, var1, var2, var3, var4, var5, var6);
         if (var8 != null && var8.minY > 10) {
            StructureVillagePieces$Path var9 = new StructureVillagePieces$Path(var0, var7, var2, var8, var6);
            int var10 = (var9.boundingBox.minX + var9.boundingBox.maxX) / 2;
            int var11 = (var9.boundingBox.minZ + var9.boundingBox.maxZ) / 2;
            int var12 = var9.boundingBox.maxX - var9.boundingBox.minX;
            int var13 = var9.boundingBox.maxZ - var9.boundingBox.minZ;
            int var14 = var12 > var13 ? var12 : var13;
            if (var0.getWorldChunkManager().areBiomesViable(var10, var11, var14 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               var1.add(var9);
               var0.m.add(var9);
               return var9;
            }
         }

         return null;
      } else {
         return null;
      }
   }
}
