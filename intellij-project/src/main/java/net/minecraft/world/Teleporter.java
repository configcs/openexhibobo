package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern$PatternHelper;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$AxisDirection;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;

public class Teleporter {
   public final WorldServer worldServerInstance;
   public final Random random;
   public final LongHashMap destinationCoordinateCache = new LongHashMap();
   public final List destinationCoordinateKeys = Lists.newArrayList();

   public Teleporter(WorldServer var1) {
      this.worldServerInstance = var1;
      this.random = new Random(var1.getTotalWorldTime());
   }

   public void placeInPortal(Entity var1, float var2) {
      if (this.worldServerInstance.provider.getDimensionId() != 1) {
         if (this.placeInExistingPortal(var1, var2)) {
            return;
         }

         this.makePortal(var1);
         this.placeInExistingPortal(var1, var2);
      }

      int var4 = MathHelper.floorDouble(var1.posX);
      int var5 = MathHelper.floorDouble(var1.posY) - 1;
      int var6 = MathHelper.floorDouble(var1.posZ);
      byte var7 = 1;
      byte var8 = 0;
      int var9 = -2;
      if (var9 <= 2) {
         int var10 = -2;
         if (var10 <= 2) {
            int var11 = -1;
            if (var11 < 3) {
               int var12 = var4 + var10 * var7 + var9 * var8;
               int var13 = var5 + var11;
               int var14 = var6 + var10 * var8 - var9 * var7;
               boolean var15 = var11 < 0;
               this.worldServerInstance.setBlockState(new BlockPos(var12, var13, var14), var15 ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
               ++var11;
            }

            ++var10;
         }

         ++var9;
      }

      var1.setLocationAndAngles((double)var4, (double)var5, (double)var6, var1.rotationYaw, 0.0F);
      var1.motionX = var1.motionY = var1.motionZ = (double)0.0F;
   }

   public boolean placeInExistingPortal(Entity var1, float var2) {
      boolean var4 = true;
      double var5 = (double)-1.0F;
      int var7 = MathHelper.floorDouble(var1.posX);
      int var8 = MathHelper.floorDouble(var1.posZ);
      boolean var9 = true;
      Object var10 = BlockPos.ORIGIN;
      long var11 = ChunkCoordIntPair.chunkXZ2Int(var7, var8);
      if (this.destinationCoordinateCache.containsItem(var11)) {
         Teleporter$PortalPosition var13 = (Teleporter$PortalPosition)this.destinationCoordinateCache.getValueByKey(var11);
         var5 = (double)0.0F;
         var10 = var13;
         var13.lastUpdateTime = this.worldServerInstance.j();
         var9 = false;
      }

      BlockPos var31 = new BlockPos(var1);
      int var14 = -128;
      if (var14 <= 128) {
         int var16 = -128;
         if (var16 <= 128) {
            BlockPos var17 = var31.add(var14, this.worldServerInstance.s() - 1 - var31.getY(), var16);
            if (var17.getY() >= 0) {
               BlockPos var15 = var17.down();
               if (this.worldServerInstance.getBlockState(var17).getBlock() == Blocks.portal) {
                  if (this.worldServerInstance.getBlockState(var15 = var17.down()).getBlock() == Blocks.portal) {
                     var17 = var15;
                  }

                  double var18 = var17.distanceSq(var31);
                  if (var5 < (double)0.0F || var18 < var5) {
                     var5 = var18;
                     var10 = var17;
                  }
               }
            }

            ++var16;
         }

         ++var14;
      }

      if (var5 >= (double)0.0F) {
         if (var9) {
            this.destinationCoordinateCache.add(var11, new Teleporter$PortalPosition(this, (BlockPos)var10, this.worldServerInstance.j()));
            this.destinationCoordinateKeys.add(var11);
         }

         double var32 = (double)((BlockPos)var10).getX() + (double)0.5F;
         double var36 = (double)((BlockPos)var10).getY() + (double)0.5F;
         double var39 = (double)((BlockPos)var10).getZ() + (double)0.5F;
         BlockPattern$PatternHelper var19 = Blocks.portal.e(this.worldServerInstance, (BlockPos)var10);
         boolean var20 = var19.e().rotateY().getAxisDirection() == EnumFacing$AxisDirection.NEGATIVE;
         double var21 = var19.e().getAxis() == EnumFacing$Axis.X ? (double)var19.getPos().getZ() : (double)var19.getPos().getX();
         var36 = (double)(var19.getPos().getY() + 1) - var1.getLastPortalVec().yCoord * (double)var19.Q();
         if (var20) {
            ++var21;
         }

         if (var19.e().getAxis() == EnumFacing$Axis.X) {
            var39 = var21 + ((double)1.0F - var1.getLastPortalVec().xCoord) * (double)var19.i() * (double)var19.e().rotateY().getAxisDirection().getOffset();
         }

         var32 = var21 + ((double)1.0F - var1.getLastPortalVec().xCoord) * (double)var19.i() * (double)var19.e().rotateY().getAxisDirection().getOffset();
         float var23 = 0.0F;
         float var24 = 0.0F;
         float var25 = 0.0F;
         float var26 = 0.0F;
         if (var19.e().getOpposite() == var1.getTeleportDirection()) {
            var23 = 1.0F;
            var24 = 1.0F;
         }

         if (var19.e().getOpposite() == var1.getTeleportDirection().getOpposite()) {
            var23 = -1.0F;
            var24 = -1.0F;
         }

         if (var19.e().getOpposite() == var1.getTeleportDirection().rotateY()) {
            var25 = 1.0F;
            var26 = -1.0F;
         }

         var25 = -1.0F;
         var26 = 1.0F;
         double var27 = var1.motionX;
         double var29 = var1.motionZ;
         var1.motionX = var27 * (double)var23 + var29 * (double)var26;
         var1.motionZ = var27 * (double)var25 + var29 * (double)var24;
         var1.rotationYaw = var2 - (float)(var1.getTeleportDirection().getOpposite().getHorizontalIndex() * 90) + (float)(var19.e().getHorizontalIndex() * 90);
         var1.setLocationAndAngles(var32, var36, var39, var1.rotationYaw, var1.rotationPitch);
         return true;
      } else {
         return false;
      }
   }

   public boolean makePortal(Entity var1) {
      byte var3 = 16;
      double var4 = (double)-1.0F;
      int var6 = MathHelper.floorDouble(var1.posX);
      int var7 = MathHelper.floorDouble(var1.posY);
      int var8 = MathHelper.floorDouble(var1.posZ);
      int var9 = var6;
      int var10 = var7;
      int var11 = var8;
      int var12 = 0;
      int var13 = this.random.nextInt(4);
      BlockPos$MutableBlockPos var14 = new BlockPos$MutableBlockPos();

      for(int var15 = var6 - var3; var15 <= var6 + var3; ++var15) {
         double var16 = (double)var15 + (double)0.5F - var1.posX;

         for(int var18 = var8 - var3; var18 <= var8 + var3; ++var18) {
            double var19 = (double)var18 + (double)0.5F - var1.posZ;

            label294:
            for(int var21 = this.worldServerInstance.s() - 1; var21 >= 0; --var21) {
               if (this.worldServerInstance.isAirBlock(var14.set(var15, var21, var18))) {
                  while(var21 > 0 && this.worldServerInstance.isAirBlock(var14.set(var15, var21 - 1, var18))) {
                     --var21;
                  }

                  for(int var22 = var13; var22 < var13 + 4; ++var22) {
                     int var23 = var22 % 2;
                     int var24 = 1 - var23;
                     if (var22 % 4 >= 2) {
                        var23 = -var23;
                        var24 = -var24;
                     }

                     for(int var25 = 0; var25 < 3; ++var25) {
                        for(int var26 = 0; var26 < 4; ++var26) {
                           for(int var27 = -1; var27 < 4; ++var27) {
                              int var28 = var15 + (var26 - 1) * var23 + var25 * var24;
                              int var29 = var21 + var27;
                              int var30 = var18 + (var26 - 1) * var24 - var25 * var23;
                              var14.set(var28, var29, var30);
                              if (var27 < 0 && !this.worldServerInstance.getBlockState(var14).getBlock().getMaterial().isSolid() || var27 >= 0 && !this.worldServerInstance.isAirBlock(var14)) {
                                 continue label294;
                              }
                           }
                        }
                     }

                     double var56 = (double)var21 + (double)0.5F - var1.posY;
                     double var66 = var16 * var16 + var56 * var56 + var19 * var19;
                     if (var4 < (double)0.0F || var66 < var4) {
                        var4 = var66;
                        var9 = var15;
                        var10 = var21;
                        var11 = var18;
                        var12 = var22 % 4;
                     }
                  }
               }
            }
         }
      }

      if (var4 < (double)0.0F) {
         for(int var32 = var6 - var3; var32 <= var6 + var3; ++var32) {
            double var34 = (double)var32 + (double)0.5F - var1.posX;

            for(int var36 = var8 - var3; var36 <= var8 + var3; ++var36) {
               double var38 = (double)var36 + (double)0.5F - var1.posZ;

               label231:
               for(int var41 = this.worldServerInstance.s() - 1; var41 >= 0; --var41) {
                  if (this.worldServerInstance.isAirBlock(var14.set(var32, var41, var36))) {
                     while(var41 > 0 && this.worldServerInstance.isAirBlock(var14.set(var32, var41 - 1, var36))) {
                        --var41;
                     }

                     for(int var44 = var13; var44 < var13 + 2; ++var44) {
                        int var48 = var44 % 2;
                        int var52 = 1 - var48;

                        for(int var57 = 0; var57 < 4; ++var57) {
                           for(int var62 = -1; var62 < 4; ++var62) {
                              int var67 = var32 + (var57 - 1) * var48;
                              int var71 = var41 + var62;
                              int var72 = var36 + (var57 - 1) * var52;
                              var14.set(var67, var71, var72);
                              if (var62 < 0 && !this.worldServerInstance.getBlockState(var14).getBlock().getMaterial().isSolid() || var62 >= 0 && !this.worldServerInstance.isAirBlock(var14)) {
                                 continue label231;
                              }
                           }
                        }

                        double var58 = (double)var41 + (double)0.5F - var1.posY;
                        double var68 = var34 * var34 + var58 * var58 + var38 * var38;
                        if (var4 < (double)0.0F || var68 < var4) {
                           var4 = var68;
                           var9 = var32;
                           var10 = var41;
                           var11 = var36;
                           var12 = var44 % 2;
                        }
                     }
                  }
               }
            }
         }
      }

      int var33 = var9;
      int var35 = var10;
      int var17 = var11;
      int var37 = var12 % 2;
      int var39 = 1 - var37;
      if (var12 % 4 >= 2) {
         var37 = -var37;
         var39 = -var39;
      }

      if (var4 < (double)0.0F) {
         var10 = MathHelper.clamp_int(var10, 70, this.worldServerInstance.s() - 10);
         var35 = var10;

         for(int var20 = -1; var20 <= 1; ++var20) {
            for(int var42 = 1; var42 < 3; ++var42) {
               for(int var45 = -1; var45 < 3; ++var45) {
                  int var49 = var33 + (var42 - 1) * var37 + var20 * var39;
                  int var53 = var35 + var45;
                  int var59 = var17 + (var42 - 1) * var39 - var20 * var37;
                  boolean var63 = var45 < 0;
                  this.worldServerInstance.setBlockState(new BlockPos(var49, var53, var59), var63 ? Blocks.obsidian.getDefaultState() : Blocks.air.getDefaultState());
               }
            }
         }
      }

      IBlockState var40 = Blocks.portal.getDefaultState().withProperty(BlockPortal.AXIS, var37 != 0 ? EnumFacing$Axis.X : EnumFacing$Axis.Z);

      for(int var43 = 0; var43 < 4; ++var43) {
         for(int var46 = 0; var46 < 4; ++var46) {
            for(int var50 = -1; var50 < 4; ++var50) {
               int var54 = var33 + (var46 - 1) * var37;
               int var60 = var35 + var50;
               int var64 = var17 + (var46 - 1) * var39;
               boolean var69 = var46 == 0 || var46 == 3 || var50 == -1 || var50 == 3;
               this.worldServerInstance.setBlockState(new BlockPos(var54, var60, var64), var69 ? Blocks.obsidian.getDefaultState() : var40, 2);
            }
         }

         for(int var47 = 0; var47 < 4; ++var47) {
            for(int var51 = -1; var51 < 4; ++var51) {
               int var55 = var33 + (var47 - 1) * var37;
               int var61 = var35 + var51;
               int var65 = var17 + (var47 - 1) * var39;
               BlockPos var70 = new BlockPos(var55, var61, var65);
               this.worldServerInstance.notifyNeighborsOfStateChange(var70, this.worldServerInstance.getBlockState(var70).getBlock());
            }
         }
      }

      return true;
   }

   public void removeStalePortalLocations(long var1) {
      if (var1 % 100L == 0L) {
         Iterator var4 = this.destinationCoordinateKeys.iterator();
         long var5 = var1 - 300L;

         while(var4.hasNext()) {
            Long var7 = (Long)var4.next();
            Teleporter$PortalPosition var8 = (Teleporter$PortalPosition)this.destinationCoordinateCache.getValueByKey(var7);
            if (var8 == null || var8.lastUpdateTime < var5) {
               var4.remove();
               this.destinationCoordinateCache.remove(var7);
            }
         }
      }

   }
}
