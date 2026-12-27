package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import client.util.MathUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

public class ConnectedProperties {
   public String ctmName = null;
   public String basePath = null;
   public MatchBlock[] matchBlockArray = null;
   public int[] valueArray = null;
   public String[] textArray = null;
   public int method = 0;
   public String[] textArray_2 = null;
   public int connect = 0;
   public int faces = 63;
   public BiomeGenBase[] biomeGenBaseArray = null;
   public IntRangeList intRangeList = null;
   public int renderPass = 0;
   public boolean innerSeams = false;
   public int[] valueArray_2 = null;
   public int width = 0;
   public int height = 0;
   public int[] valueArray_3 = null;
   public int randomLoops = 0;
   public int symmetry = 1;
   public boolean linked = false;
   public NbtTagValue nbtTagValue = null;
   public int[] valueArray_4 = null;
   public int weightSum = 1;
   public TextureAtlasSprite[] textureAtlasSpriteArray = null;
   public TextureAtlasSprite[] textureAtlasSpriteArray_2 = null;
   public MatchBlock[] matchBlockArray_2 = null;
   public String[] textArray_3 = null;
   public TextureAtlasSprite[] textureAtlasSpriteArray_3 = null;
   public int tintIndex = -1;
   public IBlockState iBlockState;
   public EnumWorldBlockLayer enumWorldBlockLayer;
   public static final int METHOD_NONE = 0;
   public static final int METHOD_CTM = 1;
   public static final int METHOD_HORIZONTAL = 2;
   public static final int METHOD_TOP = 3;
   public static final int METHOD_RANDOM = 4;
   public static final int METHOD_REPEAT = 5;
   public static final int METHOD_VERTICAL = 6;
   public static final int METHOD_FIXED = 7;
   public static final int METHOD_HORIZONTAL_VERTICAL = 8;
   public static final int METHOD_VERTICAL_HORIZONTAL = 9;
   public static final int METHOD_CTM_COMPACT = 10;
   public static final int METHOD_OVERLAY = 11;
   public static final int METHOD_OVERLAY_FIXED = 12;
   public static final int METHOD_OVERLAY_RANDOM = 13;
   public static final int METHOD_OVERLAY_REPEAT = 14;
   public static final int METHOD_OVERLAY_CTM = 15;
   public static final int CONNECT_DEFAULT = 0;
   public static final int CONNECT_BLOCK = 1;
   public static final int CONNECT_TILE = 2;
   public static final int CONNECT_MATERIAL = 3;
   public static final int CONNECT_INVALID = 128;
   public static final int FACE_BOTTOM = 1;
   public static final int FACE_TOP = 2;
   public static final int FACE_NORTH = 4;
   public static final int FACE_SOUTH = 8;
   public static final int FACE_WEST = 16;
   public static final int FACE_EAST = 32;
   public static final int FACE_SIDES = 60;
   public static final int FACE_ALL = 63;
   public static final int FACE_INVALID = 128;
   public static final int SYMMETRY_NONE = 1;
   public static final int SYMMETRY_OPPOSITE = 2;
   public static final int SYMMETRY_ALL = 6;
   public static final int SYMMETRY_INVALID = 128;
   public static final String SKIP_TILE = "<skip>.png";
   public static final String DEFAULT_TILE = "<default>.png";
   public static final Integer[] intValArray = new Integer[]{7, 63, 11, 9, 15, 32, 128, 8, 3, 2, 60, 12, 5, null, 4, 6, 16, 10, 13, 14};

   public ConnectedProperties(Properties var1, String var2) {
      this.iBlockState = Blocks.air.getDefaultState();
      this.enumWorldBlockLayer = null;
      ConnectedParser var4 = new ConnectedParser("ConnectedTextures");
      this.ctmName = var4.getBaseName(var2);
      this.basePath = var4.getDirectory(var2);
      this.matchBlockArray = var4.computeMatchBlockArray(var1.getProperty("matchBlocks"));
      this.valueArray = var4.computeValueArray_2(var1.getProperty("metadata"));
      this.textArray = this.computeTextArray(var1.getProperty("matchTiles"));
      this.method = parseMethod(var1.getProperty("method"));
      this.textArray_2 = this.computeTextArray_2(var1.getProperty("tiles"));
      this.connect = parseConnect(var1.getProperty("connect"));
      this.faces = parseFaces(var1.getProperty("faces"));
      this.biomeGenBaseArray = var4.computeBiomeGenBaseArray(var1.getProperty("biomes"));
      this.intRangeList = var4.computeIntRangeList(var1.getProperty("heights"));
      if (this.intRangeList == null) {
         int var5 = var4.parseInt(var1.getProperty("minHeight"), -1);
         int var6 = var4.parseInt(var1.getProperty("maxHeight"), 1024);
         if (var5 != -1 || var6 != 1024) {
            this.intRangeList = new IntRangeList(new RangeInt(var5, var6));
         }
      }

      this.renderPass = var4.parseInt(var1.getProperty("renderPass"), -1);
      this.innerSeams = var4.parseBoolean(var1.getProperty("innerSeams"), false);
      this.valueArray_2 = this.getValueArrayForProperties(var1);
      this.width = var4.parseInt(var1.getProperty("width"), -1);
      this.height = var4.parseInt(var1.getProperty("height"), -1);
      this.valueArray_3 = var4.computeValueArray_2(var1.getProperty("weights"));
      this.randomLoops = var4.parseInt(var1.getProperty("randomLoops"), 0);
      this.symmetry = parseSymmetry(var1.getProperty("symmetry"));
      this.linked = var4.parseBoolean(var1.getProperty("linked"), false);
      this.nbtTagValue = var4.computeNbtTagValue("name", var1.getProperty("name"));
      this.matchBlockArray_2 = var4.computeMatchBlockArray(var1.getProperty("connectBlocks"));
      this.textArray_3 = this.computeTextArray(var1.getProperty("connectTiles"));
      this.tintIndex = var4.parseInt(var1.getProperty("tintIndex"), -1);
      this.iBlockState = var4.computeIBlockState(var1.getProperty("tintBlock"), Blocks.air.getDefaultState());
      this.enumWorldBlockLayer = var4.computeEnumWorldBlockLayer(var1.getProperty("layer"), EnumWorldBlockLayer.CUTOUT_MIPPED);
   }

   public int[] getValueArrayForProperties(Properties var1) {
      if (this.textArray_2 == null) {
         return null;
      } else {
         HashMap var3 = new HashMap();
         Iterator var4 = var1.keySet().iterator();
         if (var4.hasNext()) {
            Object var5 = var4.next();
            if (var5 instanceof String) {
               String var6 = (String)var5;
               String var7 = "ctm.";
               if (var6.startsWith(var7)) {
                  String var8 = var6.substring(var7.length());
                  String var9 = var1.getProperty(var6);
                  if (var9 != null) {
                     var9 = var9.trim();
                     int var10 = Config.parseInt(var8, -1);
                     if (var10 >= 0 && var10 <= 46) {
                        int var11 = Config.parseInt(var9, -1);
                        if (var11 >= 0 && var11 < this.textArray_2.length) {
                           var3.put(var10, var11);
                        }

                        Config.warn("Invalid CTM tile index: " + var9);
                     }

                     Config.warn("Invalid CTM index: " + var8);
                  }
               }
            }
         }

         if (var3.isEmpty()) {
            return null;
         } else {
            int[] var12 = new int[47];
            int var13 = 0;
            if (var13 < var12.length) {
               var12[var13] = -1;
               if (var3.containsKey(var13)) {
                  var12[var13] = (Integer)var3.get(var13);
               }

               ++var13;
            }

            return var12;
         }
      }
   }

   public String[] computeTextArray(String var1) {
      if (var1 == null) {
         return null;
      } else {
         String[] var3 = Config.tokenize(var1, " ");

         for(int var4 = 0; var4 < var3.length; ++var4) {
            String var5 = var3[var4];
            if (var5.endsWith(".png")) {
               var5 = var5.substring(0, var5.length() - 4);
            }

            var5 = CustomTextureManager.normalizeResourcePath(var5, this.basePath);
            var3[var4] = var5;
         }

         return var3;
      }
   }

   public static String getBaseName(String var0) {
      String var1 = var0;
      int var2 = var0.lastIndexOf(47);
      if (var2 >= 0) {
         var1 = var0.substring(var2 + 1);
      }

      int var3 = var1.lastIndexOf(46);
      if (var3 >= 0) {
         var1 = var1.substring(0, var3);
      }

      return var1;
   }

   public static String getDirectory(String var0) {
      int var1 = var0.lastIndexOf(47);
      return var1 < 0 ? "" : var0.substring(0, var1);
   }

   public String[] computeTextArray_2(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();
         String[] var4 = Config.tokenize(var1, " ,");

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            if (var6.contains("-")) {
               String[] var7 = Config.tokenize(var6, "-");
               if (var7.length == 2) {
                  int var8 = Config.parseInt(var7[0], -1);
                  int var9 = Config.parseInt(var7[1], -1);
                  if (var8 >= 0 && var9 >= 0) {
                     if (var8 > var9) {
                        Config.warn("Invalid interval: " + var6 + ", when parsing: " + var1);
                        continue;
                     }

                     for(int var10 = var8; var10 <= var9; ++var10) {
                        var3.add(String.valueOf(var10));
                     }
                     continue;
                  }
               }
            }

            var3.add(var6);
         }

         String[] var11 = (String[])var3.toArray(new String[var3.size()]);

         for(int var12 = 0; var12 < var11.length; ++var12) {
            String var13 = var11[var12];
            var13 = CustomTextureManager.normalizeResourcePath(var13, this.basePath);
            if (!var13.startsWith(this.basePath) && !var13.startsWith("textures/") && !var13.startsWith("mcpatcher/")) {
               var13 = this.basePath + "/" + var13;
            }

            if (var13.endsWith(".png")) {
               var13 = var13.substring(0, var13.length() - 4);
            }

            if (var13.startsWith("/")) {
               var13 = var13.substring(1);
            }

            var11[var12] = var13;
         }

         return var11;
      }
   }

   public static int parseSymmetry(String var0) {
      if (var0 == null) {
         return 1;
      } else {
         var0 = var0.trim();
         if (var0.equals("opposite")) {
            return 2;
         } else if (var0.equals("all")) {
            return 6;
         } else {
            Config.warn("Unknown symmetry: " + var0);
            return 1;
         }
      }
   }

   public static int parseFaces(String var0) {
      if (var0 == null) {
         return 63;
      } else {
         String[] var2 = Config.tokenize(var0, " ,");
         int var3 = 0;

         for(int var4 = 0; var4 < var2.length; ++var4) {
            String var5 = var2[var4];
            int var6 = parseFace(var5);
            var3 |= var6;
         }

         return var3;
      }
   }

   public static int parseFace(String var0) {
      var0 = var0.toLowerCase();
      if (!var0.equals("bottom") && !var0.equals("down")) {
         if (!var0.equals("top") && !var0.equals("up")) {
            if (var0.equals("north")) {
               return 4;
            } else if (var0.equals("south")) {
               return 8;
            } else if (var0.equals("east")) {
               return 32;
            } else if (var0.equals("west")) {
               return 16;
            } else if (var0.equals("sides")) {
               return 60;
            } else if (var0.equals("all")) {
               return 63;
            } else {
               Config.warn("Unknown face: " + var0);
               return 128;
            }
         } else {
            return 2;
         }
      } else {
         return 1;
      }
   }

   public static int parseConnect(String var0) {
      if (var0 == null) {
         return 0;
      } else {
         var0 = var0.trim();
         if (var0.equals("block")) {
            return 1;
         } else if (var0.equals("tile")) {
            return 2;
         } else if (var0.equals("material")) {
            return 3;
         } else {
            Config.warn("Unknown connect: " + var0);
            return 128;
         }
      }
   }

   public static IProperty computeIProperty(String var0, Collection var1) {
      for(Object var4 : var1) {
         IProperty var5 = (IProperty)var4;
         if (var0.equals(var5.getName())) {
            return var5;
         }
      }

      return null;
   }

   public static int parseMethod(String var0) {
      if (var0 == null) {
         return 1;
      } else {
         var0 = var0.trim();
         if (!var0.equals("ctm") && !var0.equals("glass")) {
            if (var0.equals("ctm_compact")) {
               return 10;
            } else if (!var0.equals("horizontal") && !var0.equals("bookshelf")) {
               if (var0.equals("vertical")) {
                  return 6;
               } else if (var0.equals("top")) {
                  return 3;
               } else if (var0.equals("random")) {
                  return 4;
               } else if (var0.equals("repeat")) {
                  return 5;
               } else if (var0.equals("fixed")) {
                  return 7;
               } else if (!var0.equals("horizontal+vertical") && !var0.equals("h+v")) {
                  if (!var0.equals("vertical+horizontal") && !var0.equals("v+h")) {
                     if (var0.equals("overlay")) {
                        return 11;
                     } else if (var0.equals("overlay_fixed")) {
                        return 12;
                     } else if (var0.equals("overlay_random")) {
                        return 13;
                     } else if (var0.equals("overlay_repeat")) {
                        return 14;
                     } else if (var0.equals("overlay_ctm")) {
                        return 15;
                     } else {
                        Config.warn("Unknown method: " + var0);
                        return 0;
                     }
                  } else {
                     return 9;
                  }
               } else {
                  return 8;
               }
            } else {
               return 2;
            }
         } else {
            return 1;
         }
      }
   }

   public boolean isValid(String var1) {
      if (this.ctmName != null && this.ctmName.length() > 0) {
         if (this.basePath == null) {
            Config.warn("No base path found: " + var1);
            return false;
         } else {
            if (this.matchBlockArray == null) {
               this.matchBlockArray = this.getMatchBlockArray();
            }

            if (this.textArray == null && this.matchBlockArray == null) {
               this.textArray = this.getTextArray();
            }

            if (this.matchBlockArray == null && this.textArray == null) {
               Config.warn("No matchBlocks or matchTiles specified: " + var1);
               return false;
            } else if (this.method == 0) {
               Config.warn("No method: " + var1);
               return false;
            } else if (this.textArray_2 != null && this.textArray_2.length > 0) {
               if (this.connect == 0) {
                  this.connect = this.getDefaultConnect();
               }

               if (this.connect == 128) {
                  Config.warn("Invalid connect in: " + var1);
                  return false;
               } else if (this.renderPass > 0) {
                  Config.warn("Render pass not supported: " + this.renderPass);
                  return false;
               } else if ((this.faces & 128) != 0) {
                  Config.warn("Invalid faces in: " + var1);
                  return false;
               } else if ((this.symmetry & 128) != 0) {
                  Config.warn("Invalid symmetry in: " + var1);
                  return false;
               } else {
                  switch (this.method) {
                     case 1:
                        return this.validateCtm(var1);
                     case 2:
                        return this.validateHorizontal(var1);
                     case 3:
                        return this.validateTop(var1);
                     case 4:
                        return this.validateRandom(var1);
                     case 5:
                        return this.validateRepeat(var1);
                     case 6:
                        return this.validateVertical(var1);
                     case 7:
                        return this.validateFixed(var1);
                     case 8:
                        return this.validateHorizontalVertical(var1);
                     case 9:
                        return this.validateVerticalHorizontal(var1);
                     case 10:
                        return this.validateCtmCompact(var1);
                     case 11:
                        return this.validateOverlay(var1);
                     case 12:
                        return this.validateOverlayFixed(var1);
                     case 13:
                        return this.validateOverlayRandom(var1);
                     case 14:
                        return this.validateOverlayRepeat(var1);
                     case 15:
                        return this.validateOverlayCtm(var1);
                     default:
                        Config.warn("Unknown method: " + var1);
                        return false;
                  }
               }
            } else {
               Config.warn("No tiles specified: " + var1);
               return false;
            }
         }
      } else {
         Config.warn("No name found: " + var1);
         return false;
      }
   }

   public int getDefaultConnect() {
      return this.matchBlockArray != null ? 1 : (this.textArray != null ? 2 : 128);
   }

   public MatchBlock[] getMatchBlockArray() {
      int[] var2 = this.getValueArray();
      if (var2 == null) {
         return null;
      } else {
         MatchBlock[] var3 = new MatchBlock[var2.length];

         for(int var4 = 0; var4 < var3.length; ++var4) {
            var3[var4] = new MatchBlock(var2[var4]);
         }

         return var3;
      }
   }

   public int[] getValueArray() {
      if (!this.ctmName.startsWith("block")) {
         return null;
      } else {
         int var2 = "block".length();
         int var3 = var2;
         if (var2 < this.ctmName.length()) {
            char var4 = this.ctmName.charAt(var2);
            if (var4 >= '0') {
               if (var4 > '9') {
               }

               var3 = var2 + 1;
            }
         }

         if (var3 == var2) {
            return null;
         } else {
            String var6 = this.ctmName.substring(var2, var3);
            int var5 = Config.parseInt(var6, -1);
            return var5 < 0 ? null : new int[]{var5};
         }
      }
   }

   public String[] getTextArray() {
      TextureAtlasSprite var1 = computeTextureAtlasSprite(this.ctmName);
      return var1 == null ? null : new String[]{this.ctmName};
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(String var0) {
      TextureMap var1 = Minecraft.getMinecraft().getTextureMapBlocks();
      TextureAtlasSprite var2 = var1.getRegisteredSprite(var0);
      if (var2 != null) {
         return var2;
      } else {
         var2 = var1.getRegisteredSprite("blocks/" + var0);
         return var2;
      }
   }

   public boolean validateCtm(String var1) {
      if (this.textArray_2 == null) {
         this.textArray_2 = this.computeTextArray_2("0-11 16-27 32-43 48-58");
      }

      if (this.textArray_2.length < 47) {
         Config.warn("Invalid tiles, must be at least 47: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateCtmCompact(String var1) {
      if (this.textArray_2 == null) {
         this.textArray_2 = this.computeTextArray_2("0-4");
      }

      if (this.textArray_2.length < 5) {
         Config.warn("Invalid tiles, must be at least 5: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateOverlay(String var1) {
      if (this.textArray_2 == null) {
         this.textArray_2 = this.computeTextArray_2("0-16");
      }

      if (this.textArray_2.length < 17) {
         Config.warn("Invalid tiles, must be at least 17: " + var1);
         return false;
      } else if (this.enumWorldBlockLayer != null && this.enumWorldBlockLayer != EnumWorldBlockLayer.SOLID) {
         return true;
      } else {
         Config.warn("Invalid overlay layer: " + String.valueOf(this.enumWorldBlockLayer));
         return false;
      }
   }

   public boolean validateOverlayFixed(String var1) {
      if (!this.validateFixed(var1)) {
         return false;
      } else if (this.enumWorldBlockLayer != null && this.enumWorldBlockLayer != EnumWorldBlockLayer.SOLID) {
         return true;
      } else {
         Config.warn("Invalid overlay layer: " + String.valueOf(this.enumWorldBlockLayer));
         return false;
      }
   }

   public boolean validateOverlayRandom(String var1) {
      if (!this.validateRandom(var1)) {
         return false;
      } else if (this.enumWorldBlockLayer != null && this.enumWorldBlockLayer != EnumWorldBlockLayer.SOLID) {
         return true;
      } else {
         Config.warn("Invalid overlay layer: " + String.valueOf(this.enumWorldBlockLayer));
         return false;
      }
   }

   public boolean validateOverlayRepeat(String var1) {
      if (!this.validateRepeat(var1)) {
         return false;
      } else if (this.enumWorldBlockLayer != null && this.enumWorldBlockLayer != EnumWorldBlockLayer.SOLID) {
         return true;
      } else {
         Config.warn("Invalid overlay layer: " + String.valueOf(this.enumWorldBlockLayer));
         return false;
      }
   }

   public boolean validateOverlayCtm(String var1) {
      if (!this.validateCtm(var1)) {
         return false;
      } else if (this.enumWorldBlockLayer != null && this.enumWorldBlockLayer != EnumWorldBlockLayer.SOLID) {
         return true;
      } else {
         Config.warn("Invalid overlay layer: " + String.valueOf(this.enumWorldBlockLayer));
         return false;
      }
   }

   public boolean validateHorizontal(String var1) {
      if (this.textArray_2 == null) {
         this.textArray_2 = this.computeTextArray_2("12-15");
      }

      if (this.textArray_2.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateVertical(String var1) {
      if (this.textArray_2 == null) {
         Config.warn("No tiles defined for vertical: " + var1);
         return false;
      } else if (this.textArray_2.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateHorizontalVertical(String var1) {
      if (this.textArray_2 == null) {
         Config.warn("No tiles defined for horizontal+vertical: " + var1);
         return false;
      } else if (this.textArray_2.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateVerticalHorizontal(String var1) {
      if (this.textArray_2 == null) {
         Config.warn("No tiles defined for vertical+horizontal: " + var1);
         return false;
      } else if (this.textArray_2.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateRandom(String var1) {
      if (this.textArray_2 != null && this.textArray_2.length > 0) {
         if (this.valueArray_3 != null) {
            if (this.valueArray_3.length > this.textArray_2.length) {
               Config.warn("More weights defined than tiles, trimming weights: " + var1);
               int[] var3 = new int[this.textArray_2.length];
               System.arraycopy(this.valueArray_3, 0, var3, 0, var3.length);
               this.valueArray_3 = var3;
            }

            if (this.valueArray_3.length < this.textArray_2.length) {
               Config.warn("Less weights defined than tiles, expanding weights: " + var1);
               int[] var6 = new int[this.textArray_2.length];
               System.arraycopy(this.valueArray_3, 0, var6, 0, this.valueArray_3.length);
               int var4 = MathUtils.average(this.valueArray_3);
               int var5 = this.valueArray_3.length;
               if (var5 < var6.length) {
                  var6[var5] = var4;
                  ++var5;
               }

               this.valueArray_3 = var6;
            }

            this.valueArray_4 = new int[this.valueArray_3.length];
            int var7 = 0;
            int var8 = 0;
            if (var8 < this.valueArray_3.length) {
               var7 += this.valueArray_3[var8];
               this.valueArray_4[var8] = var7;
               ++var8;
            }

            this.weightSum = var7;
            if (this.weightSum <= 0) {
               Config.warn("Invalid sum of all weights: " + var7);
               this.weightSum = 1;
            }
         }

         if (this.randomLoops >= 0 && this.randomLoops <= 9) {
            return true;
         } else {
            Config.warn("Invalid randomLoops: " + this.randomLoops);
            return false;
         }
      } else {
         Config.warn("Tiles not defined: " + var1);
         return false;
      }
   }

   public boolean validateRepeat(String var1) {
      if (this.textArray_2 == null) {
         Config.warn("Tiles not defined: " + var1);
         return false;
      } else if (this.width <= 0) {
         Config.warn("Invalid width: " + var1);
         return false;
      } else if (this.height <= 0) {
         Config.warn("Invalid height: " + var1);
         return false;
      } else if (this.textArray_2.length != this.width * this.height) {
         Config.warn("Number of tiles does not equal width x height: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public boolean validateFixed(String var1) {
      if (this.textArray_2 == null) {
         Config.warn("Tiles not defined: " + var1);
         return false;
      } else if (this.textArray_2.length != 1) {
         Config.warn("Number of tiles should be 1 for method: fixed.");
         return false;
      } else {
         return true;
      }
   }

   public boolean validateTop(String var1) {
      if (this.textArray_2 == null) {
         this.textArray_2 = this.computeTextArray_2("66");
      }

      if (this.textArray_2.length != 1) {
         Config.warn("Invalid tiles, must be exactly 1: " + var1);
         return false;
      } else {
         return true;
      }
   }

   public void processTextureMap(TextureMap var1) {
      if (this.textArray != null) {
         this.textureAtlasSpriteArray = computeTextureAtlasSpriteArray(this.textArray, var1, false, false);
      }

      if (this.textArray_3 != null) {
         this.textureAtlasSpriteArray_3 = computeTextureAtlasSpriteArray(this.textArray_3, var1, false, false);
      }

      if (this.textArray_2 != null) {
         this.textureAtlasSpriteArray_2 = computeTextureAtlasSpriteArray(this.textArray_2, var1, true, !matches_2(this.method));
      }

   }

   public static boolean matches_2(int var0) {
      switch (var0) {
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
            return true;
         default:
            return false;
      }
   }

   public static TextureAtlasSprite[] computeTextureAtlasSpriteArray(String[] var0, TextureMap var1, boolean var2, boolean var3) {
      if (var0 == null) {
         return null;
      } else {
         ArrayList var5 = new ArrayList();
         int var6 = 0;
         if (var6 < var0.length) {
            String var7 = var0[var6];
            ResourceLocation var8 = new ResourceLocation(var7);
            String var9 = var8.C();
            String var10 = var8.getResourcePath();
            if (!var10.contains("/")) {
               var10 = "textures/blocks/" + var10;
            }

            String var11 = var10 + ".png";
            if (var2 && var11.endsWith("<skip>.png")) {
               var5.add((Object)null);
            }

            if (var3 && var11.endsWith("<default>.png")) {
               var5.add(BlockModelRenderer.textureAtlasSprite_2);
            }

            ResourceLocation var12 = new ResourceLocation(var9, var11);
            boolean var13 = Config.hasResource(var12);
            if (!var13) {
               Config.warn("File not found: " + var11);
            }

            String var14 = "textures/";
            String var15 = var10;
            if (var10.startsWith(var14)) {
               var15 = var10.substring(var14.length());
            }

            ResourceLocation var16 = new ResourceLocation(var9, var15);
            TextureAtlasSprite var17 = var1.registerSprite(var16);
            var5.add(var17);
            ++var6;
         }

         TextureAtlasSprite[] var19 = (TextureAtlasSprite[])var5.toArray(new TextureAtlasSprite[var5.size()]);
         return var19;
      }
   }

   public boolean matches(int var1) {
      return MatchUtils.matches(var1, this.matchBlockArray);
   }

   public boolean matches(int var1, int var2) {
      return MatchUtils.matches(var1, var2, this.matchBlockArray) && MatchUtils.matches(var2, this.valueArray);
   }

   public boolean isTextureAtlasSprite(TextureAtlasSprite var1) {
      return MatchUtils.isTextureAtlasSprite(var1, this.textureAtlasSpriteArray);
   }

   public String toString() {
      String var10000 = this.ctmName;
      String var10001 = this.basePath;
      String var10002 = Config.join((Object[])this.matchBlockArray);
      String var1 = Config.join((Object[])this.textArray);
      String var2 = var10002;
      String var3 = var10001;
      String var4 = var10000;
      return "CTM name: " + var4 + ", basePath: " + var3 + ", matchBlocks: " + var2 + ", matchTiles: " + var1;
   }

   public boolean isBiomeGenBase(BiomeGenBase var1) {
      return MatchUtils.isBiomeGenBase(var1, this.biomeGenBaseArray);
   }

   public int getMaxMetadata() {
      int var2 = -1;
      var2 = this.getMaxValue(this.valueArray, var2);
      if (this.matchBlockArray != null) {
         for(int var3 = 0; var3 < this.matchBlockArray.length; ++var3) {
            MatchBlock var4 = this.matchBlockArray[var3];
            var2 = this.getMaxValue(var4.getValueArray(), var2);
         }
      }

      return var2;
   }

   public int getMaxValue(int[] var1, int var2) {
      if (var1 == null) {
         return var2;
      } else {
         int var4 = 0;
         if (var4 < var1.length) {
            int var5 = var1[var4];
            if (var5 > var2) {
               var2 = var5;
            }

            ++var4;
         }

         return var2;
      }
   }
}
