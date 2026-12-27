package client.util;

import client.minecraft.BlockModelRenderer;
import client.minecraft.optifine.CustomTextureManager;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;

public class NaturalTextures {
   public static NaturalProperties[] naturalPropertiesArray = new NaturalProperties[0];

   public static void loadConfig() {
      naturalPropertiesArray = new NaturalProperties[0];
      if (Config.isNaturalTextures()) {
         String var1 = "optifine/natural.properties";

         try {
            ResourceLocation var2 = new ResourceLocation(var1);
            if (!Config.hasResource(var2)) {
               Config.info("NaturalTextures: configuration \"" + var1 + "\" not found");
               return;
            }

            boolean var3 = Config.isResourceFromDefaultPack(var2);
            InputStream var4 = Config.getResourceStream(var2);
            ArrayList var5 = new ArrayList(256);
            String var6 = Config.readText(var4);
            var4.close();
            String[] var7 = Config.tokenize(var6, "\n\r");
            if (var3) {
               Config.info("Natural Textures: Parsing default configuration \"" + var1 + "\"");
               Config.info("Natural Textures: Valid only for textures from default resource pack");
            } else {
               Config.info("Natural Textures: Parsing configuration \"" + var1 + "\"");
            }

            TextureMap var8 = CustomTextureManager.getTextureMap();

            for(int var9 = 0; var9 < var7.length; ++var9) {
               String var10 = var7[var9].trim();
               if (!var10.startsWith("#")) {
                  String[] var11 = Config.tokenize(var10, "=");
                  if (var11.length != 2) {
                     Config.warn("Natural Textures: Invalid \"" + var1 + "\" line: " + var10);
                  } else {
                     String var12 = var11[0].trim();
                     String var13 = var11[1].trim();
                     TextureAtlasSprite var14 = var8.getRegisteredSprite("minecraft:blocks/" + var12);
                     if (var14 == null) {
                        Config.warn("Natural Textures: Texture not found: \"" + var1 + "\" line: " + var10);
                     } else {
                        int var15 = var14.getIndexInMap();
                        if (var15 < 0) {
                           Config.warn("Natural Textures: Invalid \"" + var1 + "\" line: " + var10);
                        } else {
                           if (var3 && !Config.isResourceFromDefaultPack(new ResourceLocation("textures/blocks/" + var12 + ".png"))) {
                              return;
                           }

                           NaturalProperties var16 = new NaturalProperties(var13);
                           if (var16.isActive()) {
                              while(var5.size() <= var15) {
                                 var5.add((Object)null);
                              }

                              var5.set(var15, var16);
                              Config.info("NaturalTextures: " + var12 + " = " + var13);
                           }
                        }
                     }
                  }
               }
            }

            naturalPropertiesArray = (NaturalProperties[])var5.toArray(new NaturalProperties[var5.size()]);
         } catch (FileNotFoundException var17) {
            Config.warn("NaturalTextures: configuration \"" + var1 + "\" not found");
         } catch (Exception var18) {
            var18.printStackTrace();
         }
      }

   }

   public static BakedQuad computeBakedQuad(BlockPos var0, BakedQuad var1) {
      TextureAtlasSprite var2 = var1.e();
      if (var2 == null) {
         return var1;
      } else {
         NaturalProperties var3 = computeNaturalProperties(var2);
         if (var3 == null) {
            return var1;
         } else {
            int var4 = BlockModelRenderer.getIntForEnumFacing(var1.v());
            int var5 = Config.getBlockHash(var0, var4);
            int var6 = 0;
            boolean var7 = false;
            if (var3.rotation > 1) {
               var6 = var5 & 3;
            }

            if (var3.rotation == 2) {
               var6 = var6 / 2 * 2;
            }

            if (var3.flip) {
               var7 = (var5 & 4) != 0;
            }

            return var3.computeBakedQuad(var1, var6, var7);
         }
      }
   }

   public static NaturalProperties computeNaturalProperties(TextureAtlasSprite var0) {
      if (!(var0 instanceof TextureAtlasSprite)) {
         return null;
      } else {
         int var1 = var0.getIndexInMap();
         if (var1 >= 0 && var1 < naturalPropertiesArray.length) {
            NaturalProperties var2 = naturalPropertiesArray[var1];
            return var2;
         } else {
            return null;
         }
      }
   }
}
