package client.minecraft;

import client.minecraft.optifine.WeatherType;
import client.network.via.EnumNameConverter;
import client.network.via.ItemAttributeConverter;
import client.util.ObjectFormatter;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

public class ConnectedParser {
   public String logPrefix = null;
   public static final MetadataMatcher[] metadataMatcherArray = new MetadataMatcher[0];
   public static final EnumDyeColor[] enumDyeColorArray = new EnumDyeColor[0];
   public static final ObjectFormatter objectFormatter = new EnumNameConverter();
   public static final ObjectFormatter objectFormatter_2 = new ItemAttributeConverter();
   public static final long HEX_INT_MASK = 3655659966603198463L;
   public static final long HEX_LONG_MASK = -1L;

   public ConnectedParser(String var1) {
      this.logPrefix = var1;
   }

   public String getBaseName(String var1) {
      String var2 = var1;
      int var3 = var1.lastIndexOf(47);
      if (var3 >= 0) {
         var2 = var1.substring(var3 + 1);
      }

      int var4 = var2.lastIndexOf(46);
      if (var4 >= 0) {
         var2 = var2.substring(0, var4);
      }

      return var2;
   }

   public String getDirectory(String var1) {
      int var2 = var1.lastIndexOf(47);
      return var2 < 0 ? "" : var1.substring(0, var2);
   }

   public MatchBlock[] computeMatchBlockArray(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();
         String[] var4 = Config.tokenize(var1, " ");

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            MatchBlock[] var7 = this.computeMatchBlockArray_2(var6);
            if (var7 != null) {
               var3.addAll(Arrays.asList(var7));
            }
         }

         MatchBlock[] var8 = (MatchBlock[])var3.toArray(new MatchBlock[var3.size()]);
         return var8;
      }
   }

   public IBlockState computeIBlockState(String var1, IBlockState var2) {
      MatchBlock[] var3 = this.computeMatchBlockArray_2(var1);
      if (var3 == null) {
         return var2;
      } else if (var3.length != 1) {
         return var2;
      } else {
         MatchBlock var4 = var3[0];
         int var5 = var4.getBlockId();
         Block var6 = Block.getBlockById(var5);
         return var6.getDefaultState();
      }
   }

   public MatchBlock[] computeMatchBlockArray_2(String var1) {
      if (var1 == null) {
         return null;
      } else {
         var1 = var1.trim();
         if (var1.length() <= 0) {
            return null;
         } else {
            String[] var3 = Config.tokenize(var1, ":");
            String var4 = "minecraft";
            byte var5 = 0;
            if (var3.length > 1 && this.matches(var3)) {
               var4 = var3[0];
               var5 = 1;
            } else {
               var4 = "minecraft";
               var5 = 0;
            }

            String var6 = var3[var5];
            String[] var7 = (String[])Arrays.copyOfRange(var3, var5 + 1, var3.length);
            Block[] var8 = this.computeBlockArray(var4, var6);
            if (var8 == null) {
               return null;
            } else {
               MatchBlock[] var9 = new MatchBlock[var8.length];

               for(int var10 = 0; var10 < var8.length; ++var10) {
                  Block var11 = var8[var10];
                  int var12 = Block.getIdFromBlock(var11);
                  int[] var13 = null;
                  if (var7.length > 0) {
                     var13 = this.computeValueArray(var11, var7);
                     if (var13 == null) {
                        return null;
                     }
                  }

                  MatchBlock var14 = new MatchBlock(var12, var13);
                  var9[var10] = var14;
               }

               return var9;
            }
         }
      }
   }

   public boolean matches(String[] var1) {
      if (var1.length < 2) {
         return false;
      } else {
         String var2 = var1[1];
         return var2.length() >= 1 && !this.isNumeric(var2) && !var2.contains("=");
      }
   }

   public boolean isNumeric(String var1) {
      if (var1 == null) {
         return false;
      } else if (var1.length() < 1) {
         return false;
      } else {
         char var2 = var1.charAt(0);
         return Character.isDigit(var2);
      }
   }

   public Block[] computeBlockArray(String var1, String var2) {
      if (this.isNumeric(var2)) {
         int[] var9 = this.computeValueArray_2(var2);
         if (var9 == null) {
            return null;
         } else {
            Block[] var10 = new Block[var9.length];

            for(int var11 = 0; var11 < var9.length; ++var11) {
               int var7 = var9[var11];
               Block var8 = Block.getBlockById(var7);
               if (var8 == null) {
                  this.logError("Block not found for id: " + var7);
                  return null;
               }

               var10[var11] = var8;
            }

            return var10;
         }
      } else {
         String var4 = var1 + ":" + var2;
         Block var5 = Block.getBlockFromName(var4);
         if (var5 == null) {
            this.logError("Block not found for name: " + var4);
            return null;
         } else {
            Block[] var6 = new Block[]{var5};
            return var6;
         }
      }
   }

   public int[] computeValueArray(Block var1, String[] var2) {
      if (var2.length <= 0) {
         return null;
      } else {
         String var4 = var2[0];
         if (this.isNumeric(var4)) {
            int[] var23 = this.computeValueArray_2(var4);
            return var23;
         } else {
            IBlockState var5 = var1.getDefaultState();
            Collection var6 = var5.getPropertyNames();
            HashMap var7 = new HashMap();

            for(int var8 = 0; var8 < var2.length; ++var8) {
               String var9 = var2[var8];
               if (var9.length() > 0) {
                  String[] var10 = Config.tokenize(var9, "=");
                  if (var10.length != 2) {
                     this.logError("Invalid block property: " + var9);
                     return null;
                  }

                  String var11 = var10[0];
                  String var12 = var10[1];
                  IProperty var13 = ConnectedProperties.computeIProperty(var11, var6);
                  if (var13 == null) {
                     this.logError("Property not found: " + var11 + ", block: " + String.valueOf(var1));
                     return null;
                  }

                  Object var14 = (List)var7.get(var11);
                  if (var14 == null) {
                     var14 = new ArrayList();
                     var7.put(var13, var14);
                  }

                  String[] var15 = Config.tokenize(var12, ",");

                  for(int var16 = 0; var16 < var15.length; ++var16) {
                     String var17 = var15[var16];
                     Comparable var18 = computeComparable(var13, var17);
                     if (var18 == null) {
                        String var19 = String.valueOf(var1);
                        this.logError("Property value not found: " + var17 + ", property: " + var11 + ", block: " + var19);
                        return null;
                     }

                     ((List)var14).add(var18);
                  }
               }
            }

            if (var7.isEmpty()) {
               return null;
            } else {
               ArrayList var24 = new ArrayList();

               for(int var25 = 0; var25 < 16; ++var25) {
                  int var27 = var25;

                  try {
                     IBlockState var29 = this.computeIBlockState(var1, var27);
                     if (this.isIBlockState(var29, var7)) {
                        var24.add(var27);
                     }
                  } catch (IllegalArgumentException var22) {
                  }
               }

               if (var24.size() == 16) {
                  return null;
               } else {
                  int[] var26 = new int[var24.size()];

                  for(int var28 = 0; var28 < var26.length; ++var28) {
                     var26[var28] = (Integer)var24.get(var28);
                  }

                  return var26;
               }
            }
         }
      }
   }

   public IBlockState computeIBlockState(Block var1, int var2) {
      try {
         IBlockState var3 = var1.getStateFromMeta(var2);
         if (var1 == Blocks.double_plant && var2 > 7) {
            IBlockState var4 = var1.getStateFromMeta(var2 & 7);
            var3 = var3.withProperty(BlockDoublePlant.VARIANT, (BlockDoublePlant$EnumPlantType)var4.getValue(BlockDoublePlant.VARIANT));
         }

         return var3;
      } catch (IllegalArgumentException var5) {
         return var1.getDefaultState();
      }
   }

   public static Comparable computeComparable(IProperty var0, String var1) {
      Class var2 = var0.getValueClass();
      Comparable var3 = computeComparable(var1, var2);
      if (var3 == null) {
         Collection var4 = var0.getAllowedValues();
         var3 = computeComparable(var1, var4);
      }

      return var3;
   }

   public static Comparable computeComparable(String var0, Collection var1) {
      for(Object var4 : var1) {
         Comparable var5 = (Comparable)var4;
         if (getObjectForComparable(var5).equals(var0)) {
            return var5;
         }
      }

      return null;
   }

   public static Object getObjectForComparable(Comparable var0) {
      if (var0 instanceof IStringSerializable var1) {
         return var1.getName();
      } else {
         return var0.toString();
      }
   }

   public static Comparable computeComparable(String var0, Class var1) {
      if (var1 == String.class) {
         return var0;
      } else if (var1 == Boolean.class) {
         return Boolean.valueOf(var0);
      } else if (var1 == Float.class) {
         return Float.valueOf(var0);
      } else if (var1 == Double.class) {
         return Double.valueOf(var0);
      } else if (var1 == Integer.class) {
         return Integer.valueOf(var0);
      } else {
         return var1 == Long.class ? Long.valueOf(var0) : null;
      }
   }

   public boolean isIBlockState(IBlockState var1, Map var2) {
      for(IProperty var5 : client.util.DecompilerRuntime.<IProperty>asIterable(var2.keySet())) {
         List var6 = (List)var2.get(var5);
         Comparable var7 = var1.getValue(var5);
         if (var7 == null) {
            return false;
         }

         if (!var6.contains(var7)) {
            return false;
         }
      }

      return true;
   }

   public BiomeGenBase[] computeBiomeGenBaseArray(String var1) {
      if (var1 == null) {
         return null;
      } else {
         var1 = var1.trim();
         boolean var3 = false;
         if (var1.startsWith("!")) {
            var3 = true;
            var1 = var1.substring(1);
         }

         String[] var4 = Config.tokenize(var1, " ");
         ArrayList var5 = new ArrayList();

         for(int var6 = 0; var6 < var4.length; ++var6) {
            String var7 = var4[var6];
            BiomeGenBase var8 = this.computeBiomeGenBase(var7);
            if (var8 == null) {
               this.logError("Biome not found: " + var7);
            } else {
               var5.add(var8);
            }
         }

         if (var3) {
            ArrayList var10 = new ArrayList(Arrays.asList(BiomeGenBase.getBiomeGenArray()));
            var10.removeAll(var5);
            var5 = var10;
         }

         BiomeGenBase[] var11 = (BiomeGenBase[])var5.toArray(new BiomeGenBase[var5.size()]);
         return var11;
      }
   }

   public BiomeGenBase computeBiomeGenBase(String var1) {
      var1 = var1.toLowerCase();
      if (var1.equals("nether")) {
         return BiomeGenBase.hell;
      } else {
         BiomeGenBase[] var3 = BiomeGenBase.getBiomeGenArray();

         for(int var4 = 0; var4 < var3.length; ++var4) {
            BiomeGenBase var5 = var3[var4];
            if (var5 != null) {
               String var6 = var5.biomeName.replace(" ", "").toLowerCase();
               if (var6.equals(var1)) {
                  return var5;
               }
            }
         }

         return null;
      }
   }

   public int parseInt(String var1, int var2) {
      if (var1 == null) {
         return var2;
      } else {
         var1 = var1.trim();
         int var3 = Config.parseInt(var1, -1);
         if (var3 < 0) {
            this.logError("Invalid number: " + var1);
            return var2;
         } else {
            return var3;
         }
      }
   }

   public int[] computeValueArray_2(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();
         String[] var4 = Config.tokenize(var1, " ,");

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            if (var6.contains("-")) {
               String[] var13 = Config.tokenize(var6, "-");
               if (var13.length != 2) {
                  this.logError("Invalid interval: " + var6 + ", when parsing: " + var1);
               } else {
                  int var8 = Config.parseInt(var13[0], -1);
                  int var9 = Config.parseInt(var13[1], -1);
                  if (var8 >= 0 && var9 >= 0 && var8 <= var9) {
                     for(int var10 = var8; var10 <= var9; ++var10) {
                        var3.add(var10);
                     }
                  } else {
                     this.logError("Invalid interval: " + var6 + ", when parsing: " + var1);
                  }
               }
            } else {
               int var7 = Config.parseInt(var6, -1);
               if (var7 < 0) {
                  this.logError("Invalid number: " + var6 + ", when parsing: " + var1);
               } else {
                  var3.add(var7);
               }
            }
         }

         int[] var11 = new int[var3.size()];

         for(int var12 = 0; var12 < var11.length; ++var12) {
            var11[var12] = (Integer)var3.get(var12);
         }

         return var11;
      }
   }

   public boolean[] computeFlagArray(String var1, boolean[] var2) {
      if (var1 == null) {
         return var2;
      } else {
         EnumSet var4 = EnumSet.allOf(EnumFacing.class);
         String[] var5 = Config.tokenize(var1, " ,");

         for(int var6 = 0; var6 < var5.length; ++var6) {
            String var7 = var5[var6];
            if (var7.equals("sides")) {
               var4.add(EnumFacing.NORTH);
               var4.add(EnumFacing.SOUTH);
               var4.add(EnumFacing.WEST);
               var4.add(EnumFacing.EAST);
            } else if (var7.equals("all")) {
               var4.addAll(Arrays.asList(EnumFacing.VALUES));
            } else {
               EnumFacing var8 = this.computeEnumFacing(var7);
               if (var8 != null) {
                  var4.add(var8);
               }
            }
         }

         boolean[] var9 = new boolean[EnumFacing.VALUES.length];

         for(int var10 = 0; var10 < var9.length; ++var10) {
            var9[var10] = var4.contains(EnumFacing.VALUES[var10]);
         }

         return var9;
      }
   }

   public EnumFacing computeEnumFacing(String var1) {
      var1 = var1.toLowerCase();
      if (!var1.equals("bottom") && !var1.equals("down")) {
         if (!var1.equals("top") && !var1.equals("up")) {
            if (var1.equals("north")) {
               return EnumFacing.NORTH;
            } else if (var1.equals("south")) {
               return EnumFacing.SOUTH;
            } else if (var1.equals("east")) {
               return EnumFacing.EAST;
            } else if (var1.equals("west")) {
               return EnumFacing.WEST;
            } else {
               Config.warn("Unknown face: " + var1);
               return null;
            }
         } else {
            return EnumFacing.UP;
         }
      } else {
         return EnumFacing.DOWN;
      }
   }

   public void logInfo(String var1) {
      Config.info(this.logPrefix + ": " + var1);
   }

   public void logError(String var1) {
      Config.warn(this.logPrefix + ": " + var1);
   }

   public IntRangeList computeIntRangeList(String var1) {
      if (var1 == null) {
         return null;
      } else {
         IntRangeList var3 = new IntRangeList();
         String[] var4 = Config.tokenize(var1, " ,");

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            RangeInt var7 = this.computeRangeInt(var6);
            if (var7 == null) {
               return null;
            }

            var3.processRangeInt(var7);
         }

         return var3;
      }
   }

   public RangeInt computeRangeInt(String var1) {
      if (var1 == null) {
         return null;
      } else if (var1.indexOf(45) >= 0) {
         String[] var5 = Config.tokenize(var1, "-");
         if (var5.length != 2) {
            this.logError("Invalid range: " + var1);
            return null;
         } else {
            int var3 = Config.parseInt(var5[0], -1);
            int var4 = Config.parseInt(var5[1], -1);
            if (var3 >= 0 && var4 >= 0) {
               return new RangeInt(var3, var4);
            } else {
               this.logError("Invalid range: " + var1);
               return null;
            }
         }
      } else {
         int var2 = Config.parseInt(var1, -1);
         if (var2 < 0) {
            this.logError("Invalid integer: " + var1);
            return null;
         } else {
            return new RangeInt(var2, var2);
         }
      }
   }

   public boolean parseBoolean(String var1, boolean var2) {
      if (var1 == null) {
         return var2;
      } else {
         String var3 = var1.toLowerCase().trim();
         if (var3.equals("true")) {
            return true;
         } else if (var3.equals("false")) {
            return false;
         } else {
            this.logError("Invalid boolean: " + var1);
            return var2;
         }
      }
   }

   public Boolean parseBooleanObject(String var1) {
      if (var1 == null) {
         return null;
      } else {
         String var2 = var1.toLowerCase().trim();
         if (var2.equals("true")) {
            return Boolean.TRUE;
         } else if (var2.equals("false")) {
            return Boolean.FALSE;
         } else {
            this.logError("Invalid boolean: " + var1);
            return null;
         }
      }
   }

   public static int parseHexInt(String var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         var0 = var0.trim();

         try {
            int var2 = Integer.parseInt(var0, 16) & (int)HEX_INT_MASK;
            return var2;
         } catch (NumberFormatException var3) {
            return var1;
         }
      }
   }

   public static int parseHexLong(String var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         var0 = var0.trim();

         try {
            int var2 = (int)(Long.parseLong(var0, 16) & HEX_LONG_MASK);
            return var2;
         } catch (NumberFormatException var3) {
            return var1;
         }
      }
   }

   public EnumWorldBlockLayer computeEnumWorldBlockLayer(String var1, EnumWorldBlockLayer var2) {
      if (var1 == null) {
         return var2;
      } else {
         var1 = var1.toLowerCase().trim();
         EnumWorldBlockLayer[] var4 = EnumWorldBlockLayer.values();

         for(int var5 = 0; var5 < var4.length; ++var5) {
            EnumWorldBlockLayer var6 = var4[var5];
            if (var1.equals(var6.name().toLowerCase())) {
               return var6;
            }
         }

         return var2;
      }
   }

   public Object parseObject(String var1, Object[] var2, ObjectFormatter var3, String var4) {
      if (var1 == null) {
         return null;
      } else {
         String var6 = var1.toLowerCase().trim();

         for(int var7 = 0; var7 < var2.length; ++var7) {
            Object var8 = var2[var7];
            String var9 = var3.format(var8);
            if (var9 != null && var9.toLowerCase().equals(var6)) {
               return var8;
            }
         }

         this.logError("Invalid " + var4 + ": " + var1);
         return null;
      }
   }

   public Object[] computeObjArray(String var1, Object[] var2, ObjectFormatter var3, String var4, Object[] var5) {
      if (var1 == null) {
         return null;
      } else {
         var1 = var1.toLowerCase().trim();
         String[] var7 = Config.tokenize(var1, " ");
         Object[] var8 = (Object[])Array.newInstance(var2.getClass().getComponentType(), var7.length);
         for(int var9 = 0; var9 < var7.length; ++var9) {
            String var10 = var7[var9];
            Object var11 = this.parseObject(var10, var2, var3, var4);
            if (var11 == null) {
               return var5;
            }

            var8[var9] = var11;
         }

         return var8;
      }
   }

   public Enum computeEnum(String var1, Enum[] var2, String var3) {
      return (Enum)this.parseObject(var1, var2, objectFormatter, var3);
   }

   public Enum[] computeEnumValueArray(String var1, Enum[] var2, String var3, Enum[] var4) {
      return (Enum[])this.computeObjArray(var1, var2, objectFormatter, var3, var4);
   }

   public EnumDyeColor[] computeEnumDyeColorArray(String var1, String var2, EnumDyeColor[] var3) {
      return (EnumDyeColor[])this.computeObjArray(var1, EnumDyeColor.values(), objectFormatter_2, var2, var3);
   }

   public WeatherType[] computeWeatherTypeArray(String var1, String var2, WeatherType[] var3) {
      return (WeatherType[])this.computeObjArray(var1, WeatherType.values(), objectFormatter, var2, var3);
   }

   public NbtTagValue computeNbtTagValue(String var1, String var2) {
      return var1 != null && var2 != null ? new NbtTagValue(var1, var2) : null;
   }

   public MetadataMatcher[] computeMetadataMatcherArray(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();
         String[] var4 = Config.tokenize(var1, " ");

         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            MetadataMatcher var7 = this.computeMetadataMatcher(var6);
            if (var7 == null) {
               this.logError("Invalid profession: " + var6);
               return metadataMatcherArray;
            }

            var3.add(var7);
         }

         if (var3.isEmpty()) {
            return null;
         } else {
            MetadataMatcher[] var8 = (MetadataMatcher[])var3.toArray(new MetadataMatcher[var3.size()]);
            return var8;
         }
      }
   }

   public MetadataMatcher computeMetadataMatcher(String var1) {
      var1 = var1.toLowerCase();
      String[] var2 = Config.tokenize(var1, ":");
      if (var2.length > 2) {
         return null;
      } else {
         String var3 = var2[0];
         String var4 = null;
         if (var2.length > 1) {
            var4 = var2[1];
         }

         int var5 = parseProfessionId(var3);
         if (var5 < 0) {
            return null;
         } else {
            int[] var6 = null;
            if (var4 != null) {
               var6 = computeValueArray(var5, var4);
               if (var6 == null) {
                  return null;
               }
            }

            return new MetadataMatcher(var5, var6);
         }
      }
   }

   public static int parseProfessionId(String var0) {
      int var1 = Config.parseInt(var0, -1);
      return var1 >= 0 ? var1 : (var0.equals("farmer") ? 0 : (var0.equals("librarian") ? 1 : (var0.equals("priest") ? 2 : (var0.equals("blacksmith") ? 3 : (var0.equals("butcher") ? 4 : (var0.equals("nitwit") ? 5 : -1))))));
   }

   public static int[] computeValueArray(int var0, String var1) {
      HashSet var3 = new HashSet();
      String[] var4 = Config.tokenize(var1, ",");

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         int var7 = getCareerId(var0, var6);
         if (var7 < 0) {
            return null;
         }

         var3.add(var7);
      }

      Integer[] var8 = (Integer[])var3.toArray(new Integer[var3.size()]);
      int[] var9 = new int[var8.length];

      for(int var10 = 0; var10 < var9.length; ++var10) {
         var9[var10] = var8[var10];
      }

      return var9;
   }

   public static int getCareerId(int var0, String var1) {
      int var2 = Config.parseInt(var1, -1);
      if (var2 >= 0) {
         return var2;
      } else {
         if (var0 == 0) {
            if (var1.equals("farmer")) {
               return 1;
            }

            if (var1.equals("fisherman")) {
               return 2;
            }

            if (var1.equals("shepherd")) {
               return 3;
            }

            if (var1.equals("fletcher")) {
               return 4;
            }
         }

         if (var0 == 1) {
            if (var1.equals("librarian")) {
               return 1;
            }

            if (var1.equals("cartographer")) {
               return 2;
            }
         }

         if (var0 == 2 && var1.equals("cleric")) {
            return 1;
         } else {
            if (var0 == 3) {
               if (var1.equals("armor")) {
                  return 1;
               }

               if (var1.equals("weapon")) {
                  return 2;
               }

               if (var1.equals("tool")) {
                  return 3;
               }
            }

            if (var0 == 4) {
               if (var1.equals("butcher")) {
                  return 1;
               }

               if (var1.equals("leather")) {
                  return 2;
               }
            }

            return var0 == 5 && var1.equals("nitwit") ? 1 : -1;
         }
      }
   }

   public int[] computeValueArray_3(String var1) {
      var1 = var1.trim();
      TreeSet var3 = new TreeSet();
      String[] var4 = Config.tokenize(var1, " ");

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         ResourceLocation var7 = new ResourceLocation(var6);
         Item var8 = (Item)Item.itemRegistry.getObject(var7);
         if (var8 == null) {
            this.logError("Item not found: " + var6);
         } else {
            int var9 = Item.getIdFromItem(var8);
            if (var9 < 0) {
               this.logError("Item has no ID: " + String.valueOf(var8) + ", name: " + var6);
            } else {
               var3.add(new Integer(var9));
            }
         }
      }

      Integer[] var11 = (Integer[])var3.toArray(new Integer[var3.size()]);
      int[] var12 = Config.toIntArray(var11);
      return var12;
   }

   public int[] computeValueArray(String var1) {
      var1 = var1.trim();
      TreeSet var3 = new TreeSet();
      String[] var4 = Config.tokenize(var1, " ");

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         int var7 = EntityRegistryMap.getIdForName(var6);
         if (var7 < 0) {
            this.logError("Entity not found: " + var6);
         } else {
            var3.add(new Integer(var7));
         }
      }

      Integer[] var9 = (Integer[])var3.toArray(new Integer[var3.size()]);
      int[] var10 = Config.toIntArray(var9);
      return var10;
   }
}
