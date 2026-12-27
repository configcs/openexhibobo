package client.minecraft;

import net.minecraft.block.state.BlockStateBase;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.biome.BiomeGenBase;

public class MatchUtils {
   public static boolean isBlockStateBase(BlockStateBase var0, MatchBlock[] var1) {
      if (var1 == null) {
         return true;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            MatchBlock var4 = var1[var3];
            if (var4.isBlockStateBase(var0)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean matches(int var0, int var1, MatchBlock[] var2) {
      if (var2 == null) {
         return true;
      } else {
         for(int var4 = 0; var4 < var2.length; ++var4) {
            MatchBlock var5 = var2[var4];
            if (var5.matches(var0, var1)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean matches(int var0, MatchBlock[] var1) {
      if (var1 == null) {
         return true;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            MatchBlock var4 = var1[var3];
            if (var4.getBlockId() == var0) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean matches(int var0, int[] var1) {
      if (var1 == null) {
         return true;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            if (var1[var3] == var0) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean isTextureAtlasSprite(TextureAtlasSprite var0, TextureAtlasSprite[] var1) {
      if (var1 == null) {
         return true;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            if (var1[var3] == var0) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean isBiomeGenBase(BiomeGenBase var0, BiomeGenBase[] var1) {
      if (var1 == null) {
         return true;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            if (var1[var3] == var0) {
               return true;
            }
         }

         return false;
      }
   }
}
