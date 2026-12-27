package client.util;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class EntityLightCalculator {
   public static final int FACING_MASK = 63;
   public static final EnumFacing[][] facingMatrix = computeFacingMatrix(false);
   public static final EnumFacing[][] facingMatrix_2 = computeFacingMatrix(true);
   public static int scanStep = 0;
   public static int pendingMaxSection = -1;
   public static int lastMaxSection = 16;
   public static World world = null;
   public static int lastChunkX = Integer.MIN_VALUE;
   public static int lastChunkZ = Integer.MIN_VALUE;

   public static int getMaxOccupiedHeight(World var0, Entity var1, int var2) {
      int var4 = net.minecraft.util.MathHelper.floorDouble(var1.posX) >> 4;
      int var5 = net.minecraft.util.MathHelper.floorDouble(var1.posY) >> 4;
      int var6 = net.minecraft.util.MathHelper.floorDouble(var1.posZ) >> 4;
      Chunk var7 = var0.getChunkFromChunkCoords(var4, var6);
      int var8 = var4 - var2;
      int var9 = var4 + var2;
      int var10 = var6 - var2;
      int var11 = var6 + var2;
      if (var0 != world || var4 != lastChunkX || var6 != lastChunkZ) {
         scanStep = 0;
         lastMaxSection = 16;
         world = var0;
         lastChunkX = var4;
         lastChunkZ = var6;
      }

      if (scanStep == 0) {
         pendingMaxSection = -1;
      }

      int var12 = pendingMaxSection;
      switch (scanStep) {
         case 0:
         case 1:
            var11 = var6;
         case 2:
            var9 = var4;
         case 3:
            var8 = var4;
            var10 = var6;
      }

      if (var8 < var9) {
         if (var10 < var11) {
            Chunk var15 = var0.getChunkFromChunkCoords(var8, var10);
            if (!var15.isEmpty()) {
               ExtendedBlockStorage[] var16 = var15.getBlockStorageArray();
               int var17 = var16.length - 1;
               if (var17 > var12) {
                  label98: {
                     ExtendedBlockStorage var18 = var16[var17];
                     if (var18 != null && !var18.isEmpty()) {
                        if (var17 <= var12) {
                           break label98;
                        }

                        var12 = var17;
                     }

                     --var17;
                  }
               }

               try {
                  Map var23 = var15.getTileEntityMap();
                  if (!var23.isEmpty()) {
                     Iterator var25 = var23.keySet().iterator();
                     if (var25.hasNext()) {
                        BlockPos var19 = (BlockPos)var25.next();
                        int var20 = var19.getY() >> 4;
                        if (var20 > var12) {
                           var12 = var20;
                        }
                     }
                  }
               } catch (ConcurrentModificationException var21) {
               }

               ClassInheritanceMultiMap[] var24 = var15.getEntityLists();
               int var26 = var24.length - 1;
               if (var26 > var12) {
                  label65: {
                     ClassInheritanceMultiMap var28 = var24[var26];
                     if (!var28.isEmpty() && (var15 != var7 || var26 != var5 || var28.size() != 1)) {
                        if (var26 <= var12) {
                           break label65;
                        }

                        var12 = var26;
                     }

                     --var26;
                  }
               }
            }

            int var14 = var10 + 1;
         }

         int var13 = var8 + 1;
      }

      if (scanStep < 3) {
         pendingMaxSection = var12;
         var12 = lastMaxSection;
      }

      lastMaxSection = var12;
      pendingMaxSection = -1;
      scanStep = (scanStep + 1) % 4;
      return var12 << 4;
   }

   public static boolean isCycleStart() {
      return scanStep == 0;
   }

   public static EnumFacing[][] computeFacingMatrix(boolean var0) {
      byte var1 = 64;
      EnumFacing[][] var2 = new EnumFacing[var1][];

      for(int var3 = 0; var3 < var1; ++var3) {
         ArrayList var4 = new ArrayList();

         for(int var5 = 0; var5 < EnumFacing.VALUES.length; ++var5) {
            EnumFacing var6 = EnumFacing.VALUES[var5];
            EnumFacing var7 = var0 ? var6.getOpposite() : var6;
            int var8 = 1 << var7.ordinal();
            if ((var3 & var8) != 0) {
               var4.add(var6);
            }
         }

         EnumFacing[] var9 = (EnumFacing[])var4.toArray(new EnumFacing[var4.size()]);
         var2[var3] = var9;
      }

      return var2;
   }

   public static EnumFacing[] computeFacingArray(int var0) {
      int var1 = ~var0 & 63;
      return facingMatrix_2[var1];
   }

   public static void reset() {
      world = null;
   }
}
