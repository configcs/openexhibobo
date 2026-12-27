package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

public class FlatGeneratorInfo {
   public final List flatLayers = Lists.newArrayList();
   public final Map worldFeatures = Maps.newHashMap();
   public int biomeToUse;

   public int getBiome() {
      return this.biomeToUse;
   }

   public void setBiome(int var1) {
      this.biomeToUse = var1;
   }

   public Map getWorldFeatures() {
      return this.worldFeatures;
   }

   public List getFlatLayers() {
      return this.flatLayers;
   }

   public void t() {
      int var1 = 0;

      for(FlatLayerInfo var3 : client.util.DecompilerRuntime.<FlatLayerInfo>asIterable(this.flatLayers)) {
         var3.setMinY(var1);
         var1 += var3.getLayerCount();
      }

   }

   public String toString() {
      StringBuilder var1 = new StringBuilder();
      var1.append(3);
      var1.append(";");

      for(int var2 = 0; var2 < this.flatLayers.size(); ++var2) {
         if (var2 > 0) {
            var1.append(",");
         }

         var1.append(((FlatLayerInfo)this.flatLayers.get(var2)).toString());
      }

      var1.append(";");
      var1.append(this.biomeToUse);
      if (!this.worldFeatures.isEmpty()) {
         var1.append(";");
         int var9 = 0;

         for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.worldFeatures.entrySet())) {
            if (var9++ > 0) {
               var1.append(",");
            }

            var1.append(((String)var4.getKey()).toLowerCase());
            Map var5 = (Map)var4.getValue();
            if (!var5.isEmpty()) {
               var1.append("(");
               int var6 = 0;

               for(Map.Entry var8 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var5.entrySet())) {
                  if (var6++ > 0) {
                     var1.append(" ");
                  }

                  var1.append((String)var8.getKey());
                  var1.append("=");
                  var1.append((String)var8.getValue());
               }

               var1.append(")");
            }
         }
      } else {
         var1.append(";");
      }

      return var1.toString();
   }

   public static FlatLayerInfo k(int var0, String var1, int var2) {
      String[] var4 = var0 >= 3 ? var1.split("\\*", 2) : var1.split("x", 2);
      int var5 = 1;
      int var6 = 0;
      if (var4.length == 2) {
         try {
            var5 = Integer.parseInt(var4[0]);
            if (var2 + var5 >= 256) {
               var5 = 256 - var2;
            }

            if (var5 < 0) {
               var5 = 0;
            }
         } catch (Throwable var9) {
            return null;
         }
      }

      Block var7 = null;

      try {
         String var8 = var4[var4.length - 1];
         if (var0 < 3) {
            var4 = var8.split(":", 2);
            if (var4.length > 1) {
               var6 = Integer.parseInt(var4[1]);
            }

            var7 = Block.getBlockById(Integer.parseInt(var4[0]));
         } else {
            var4 = var8.split(":", 3);
            var7 = var4.length > 1 ? Block.getBlockFromName(var4[0] + ":" + var4[1]) : null;
            if (var7 != null) {
               var6 = var4.length > 2 ? Integer.parseInt(var4[2]) : 0;
            } else {
               var7 = Block.getBlockFromName(var4[0]);
               if (var7 != null) {
                  var6 = var4.length > 1 ? Integer.parseInt(var4[1]) : 0;
               }
            }

            if (var7 == null) {
               return null;
            }
         }

         if (var7 == Blocks.air) {
            var6 = 0;
         }

         if (var6 < 0 || var6 > 15) {
            var6 = 0;
         }
      } catch (Throwable var10) {
         return null;
      }

      FlatLayerInfo var14 = new FlatLayerInfo(var0, var5, var7, var6);
      var14.setMinY(var2);
      return var14;
   }

   public static List H(int var0, String var1) {
      if (var1 != null && var1.length() >= 1) {
         ArrayList var3 = Lists.newArrayList();
         String[] var4 = var1.split(",");
         int var5 = 0;

         for(String var9 : var4) {
            FlatLayerInfo var10 = k(var0, var9, var5);
            if (var10 == null) {
               return null;
            }

            var3.add(var10);
            var5 += var10.getLayerCount();
         }

         return var3;
      } else {
         return null;
      }
   }

   public static FlatGeneratorInfo createFlatGeneratorFromString(String var0) {
      if (var0 == null) {
         return getDefaultFlatGenerator();
      } else {
         String[] var2 = var0.split(";", -1);
         int var3 = var2.length == 1 ? 0 : MathHelper.parseIntWithDefault(var2[0], 0);
         if (var3 >= 0 && var3 <= 3) {
            FlatGeneratorInfo var4 = new FlatGeneratorInfo();
            int var5 = var2.length == 1 ? 0 : 1;
            List var6 = H(var3, var2[var5++]);
            if (var6 != null && !var6.isEmpty()) {
               var4.getFlatLayers().addAll(var6);
               var4.t();
               int var7 = BiomeGenBase.plains.biomeID;
               if (var3 > 0 && var2.length > var5) {
                  var7 = MathHelper.parseIntWithDefault(var2[var5++], var7);
               }

               var4.setBiome(var7);
               if (var3 > 0 && var2.length > var5) {
                  String[] var8 = var2[var5++].toLowerCase().split(",");

                  for(String var12 : var8) {
                     String[] var13 = var12.split("\\(", 2);
                     HashMap var14 = Maps.newHashMap();
                     if (var13[0].length() > 0) {
                        var4.getWorldFeatures().put(var13[0], var14);
                        if (var13.length > 1 && var13[1].endsWith(")") && var13[1].length() > 1) {
                           String[] var15 = var13[1].substring(0, var13[1].length() - 1).split(" ");

                           for(int var16 = 0; var16 < var15.length; ++var16) {
                              String[] var17 = var15[var16].split("=", 2);
                              if (var17.length == 2) {
                                 var14.put(var17[0], var17[1]);
                              }
                           }
                        }
                     }
                  }
               } else {
                  var4.getWorldFeatures().put("village", Maps.newHashMap());
               }

               return var4;
            } else {
               return getDefaultFlatGenerator();
            }
         } else {
            return getDefaultFlatGenerator();
         }
      }
   }

   public static FlatGeneratorInfo getDefaultFlatGenerator() {
      FlatGeneratorInfo var0 = new FlatGeneratorInfo();
      var0.setBiome(BiomeGenBase.plains.biomeID);
      var0.getFlatLayers().add(new FlatLayerInfo(1, Blocks.bedrock));
      var0.getFlatLayers().add(new FlatLayerInfo(2, Blocks.dirt));
      var0.getFlatLayers().add(new FlatLayerInfo(1, Blocks.grass));
      var0.t();
      var0.getWorldFeatures().put("village", Maps.newHashMap());
      return var0;
   }
}
