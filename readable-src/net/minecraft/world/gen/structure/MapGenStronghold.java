package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenStronghold extends MapGenStructure {
   public List p;
   public boolean ranBiomeCheck;
   public ChunkCoordIntPair[] structureCoords;
   public double o;
   public int P;
   public static final long c = 1420692464741646339L;

   public MapGenStronghold() {
      this.structureCoords = new ChunkCoordIntPair[3];
      this.o = (double)32.0F;
      this.P = (int)c;
      this.p = Lists.newArrayList();

      for(BiomeGenBase var5 : BiomeGenBase.getBiomeGenArray()) {
         if (var5 != null && var5.minHeight > 0.0F) {
            this.p.add(var5);
         }
      }

   }

   public MapGenStronghold(Map var1) {
      this();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (((String)var4.getKey()).equals("distance")) {
            this.o = MathHelper.parseDoubleWithDefaultAndMax((String)var4.getValue(), this.o, (double)1.0F);
         } else if (((String)var4.getKey()).equals("count")) {
            this.structureCoords = new ChunkCoordIntPair[MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.structureCoords.length, 1)];
         } else if (((String)var4.getKey()).equals("spread")) {
            this.P = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.P, 1);
         }
      }

   }

   public String getStructureName() {
      return "Stronghold";
   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      if (!this.ranBiomeCheck) {
         Random var4 = new Random();
         var4.setSeed(this.worldObj.getTotalWorldTime());
         double var5 = var4.nextDouble() * Math.PI * (double)2.0F;
         int var7 = 1;

         for(int var8 = 0; var8 < this.structureCoords.length; ++var8) {
            double var9 = ((double)1.25F * (double)var7 + var4.nextDouble()) * this.o * (double)var7;
            int var11 = (int)Math.round(Math.cos(var5) * var9);
            int var12 = (int)Math.round(Math.sin(var5) * var9);
            BlockPos var13 = this.worldObj.getWorldChunkManager().findBiomePosition((var11 << 4) + 8, (var12 << 4) + 8, 112, this.p, var4);
            if (var13 != null) {
               var11 = var13.getX() >> 4;
               var12 = var13.getZ() >> 4;
            }

            this.structureCoords[var8] = new ChunkCoordIntPair(var11, var12);
            var5 += (Math.PI * 2D) * (double)var7 / (double)this.P;
            if (var8 == this.P) {
               var7 += 2 + var4.nextInt(5);
               this.P += 1 + var4.nextInt(2);
            }
         }

         this.ranBiomeCheck = true;
      }

      for(ChunkCoordIntPair var16 : this.structureCoords) {
         if (var1 == var16.chunkXPos && var2 == var16.chunkZPos) {
            return true;
         }
      }

      return false;
   }

   public List getCoordList() {
      ArrayList var2 = Lists.newArrayList();

      for(ChunkCoordIntPair var6 : this.structureCoords) {
         if (var6 != null) {
            var2.add(var6.getCenterBlock(64));
         }
      }

      return var2;
   }

   public StructureStart getStructureStart(int var1, int var2) {
      MapGenStronghold$Start var4;
      for(var4 = new MapGenStronghold$Start(this.worldObj, this.rand, var1, var2); var4.getComponents().isEmpty() || ((StructureStrongholdPieces$Stairs2)var4.getComponents().get(0)).strongholdPortalRoom == null; var4 = new MapGenStronghold$Start(this.worldObj, this.rand, var1, var2)) {
      }

      return var4;
   }
}
