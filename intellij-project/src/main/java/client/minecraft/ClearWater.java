package client.minecraft;

import net.minecraft.block.BlockAir;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;

public class ClearWater {
   public static void updateClearWater(GameSettings var0, World var1) {
      if (var0 != null) {
         byte var3 = 3;
         if (var0.clearWater) {
            var3 = 1;
         }

         BlockAir.Y(Blocks.water, var3);
         BlockAir.Y(Blocks.flowing_water, var3);
      }

      if (var1 != null) {
         IChunkProvider var26 = var1.getChunkProvider();
         if (var26 != null) {
            Entity var4 = Config.getMinecraft().getRenderViewEntity();
            if (var4 != null) {
               int var5 = (int)var4.posX / 16;
               int var6 = (int)var4.posZ / 16;
               int var7 = var5 - 512;
               int var8 = var5 + 512;
               int var9 = var6 - 512;
               int var10 = var6 + 512;
               int var11 = 0;

               for(int var12 = var7; var12 < var8; ++var12) {
                  for(int var13 = var9; var13 < var10; ++var13) {
                     if (var26.chunkExists(var12, var13)) {
                        Chunk var14 = var26.provideChunk(var12, var13);
                        if (var14 != null && !(var14 instanceof EmptyChunk)) {
                           int var15 = var12 << 4;
                           int var16 = var13 << 4;
                           int var17 = var15 + 16;
                           int var18 = var16 + 16;
                           CachedBlockPos var19 = new CachedBlockPos(0, 0, 0);
                           CachedBlockPos var20 = new CachedBlockPos(0, 0, 0);

                           for(int var21 = var15; var21 < var17; ++var21) {
                              for(int var22 = var16; var22 < var18; ++var22) {
                                 var19.setPosition(var21, 0, var22);
                                 BlockPos var23 = var1.getPrecipitationHeight(var19);

                                 for(int var24 = 0; var24 < var23.getY(); ++var24) {
                                    var20.setPosition(var21, var24, var22);
                                    IBlockState var25 = var1.getBlockState(var20);
                                    if (var25.getBlock().getMaterial() == Material.water) {
                                       var1.markBlocksDirtyVertical(var21, var22, var20.getY(), var23.getY());
                                       ++var11;
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var11 > 0) {
                  String var27 = "server";
                  if (Config.isMainThread()) {
                     var27 = "client";
                  }

                  Config.info("ClearWater (" + var27 + ") relighted " + var11 + " chunks");
               }
            }
         }
      }

   }
}
