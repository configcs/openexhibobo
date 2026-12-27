package client.util;

import client.minecraft.EnchantmentLookup;
import client.minecraft.EnchantmentResolver;
import client.minecraft.IntRangeList;
import client.minecraft.NbtTagValue;
import client.minecraft.RangeInt;
import client.minecraft.Reflector;
import client.minecraft.optifine.CustomTextureManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.client.resources.model.SimpleBakedModel$Builder;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CustomItemModelLoader {
   public String name = null;
   public String basePath = null;
   public int type = 1;
   public int[] valueArray = null;
   public String texture = null;
   public Map textures = null;
   public String model = null;
   public Map models = null;
   public IntRangeList intRangeList = null;
   public boolean isDamagePercent = false;
   public int damageMask = 0;
   public IntRangeList intRangeList_2 = null;
   public IntRangeList intRangeList_3 = null;
   public IntRangeList intRangeList_4 = null;
   public NbtTagValue[] nbtTagValueArray = null;
   public int hand = 0;
   public int blend = 1;
   public float speed = 0.0F;
   public float rotation = 0.0F;
   public int layer = 0;
   public float duration = 1.0F;
   public int weight = 0;
   public ResourceLocation resource = null;
   public Map textureLocations = null;
   public TextureAtlasSprite textureAtlasSprite = null;
   public Map textureSprites = null;
   public IBakedModel iBakedModel = null;
   public Map generatedModels = null;
   public IBakedModel iBakedModel_2 = null;
   public Map customModels = null;
   public int textureWidth = 0;
   public int textureHeight = 0;
   public static final int TYPE_NONE = 0;
   public static final int TYPE_ITEM = 1;
   public static final int TYPE_ENCHANTMENT = 2;
   public static final int TYPE_ARMOR = 3;
   public static final int HAND_ANY = 0;
   public static final int HAND_MAIN = 1;
   public static final int HAND_OFF = 2;
   public static final String INVENTORY = "inventory";
   public static final Integer[] intValArray = new Integer[]{null, null, 3, null, null, null, 2};

   public CustomItemModelLoader(Properties var1, String var2) {
      this.name = extractName(var2);
      this.basePath = extractBasePath(var2);
      this.type = this.parseType(var1.getProperty("type"));
      this.valueArray = this.computeValueArray(var1.getProperty("items"), var1.getProperty("matchItems"));
      this.models = parseModelMap(var1, this.basePath);
      this.model = resolveModel(var1.getProperty("model"), var2, this.basePath, this.type, this.models);
      this.textures = parseTextureMap(var1, this.basePath);
      boolean var4 = this.models == null && this.model == null;
      this.texture = resolveTexture(var1.getProperty("texture"), var1.getProperty("tile"), var1.getProperty("source"), var2, this.basePath, this.type, this.textures, var4);
      String var5 = var1.getProperty("damage");
      if (var5 != null) {
         this.isDamagePercent = var5.contains("%");
         var5 = var5.replace("%", "");
         this.intRangeList = this.computeIntRangeList(var5);
         this.damageMask = this.parseInt(var1.getProperty("damageMask"), 0);
      }

      this.intRangeList_2 = this.computeIntRangeList(var1.getProperty("stackSize"));
      this.intRangeList_3 = this.computeIntRangeList(var1.getProperty("enchantmentIDs"), new EnchantmentResolver());
      this.intRangeList_4 = this.computeIntRangeList(var1.getProperty("enchantmentLevels"));
      this.nbtTagValueArray = this.getNbtTagValueArrayForProperties(var1);
      this.hand = this.parseHand(var1.getProperty("hand"));
      this.blend = BlendUtil.parseBlendMode(var1.getProperty("blend"));
      this.speed = this.parseFloat(var1.getProperty("speed"), 0.0F);
      this.rotation = this.parseFloat(var1.getProperty("rotation"), 0.0F);
      this.layer = this.parseInt(var1.getProperty("layer"), 0);
      this.weight = this.parseInt(var1.getProperty("weight"), 0);
      this.duration = this.parseFloat(var1.getProperty("duration"), 1.0F);
   }

   public static String extractName(String var0) {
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

   public static String extractBasePath(String var0) {
      int var1 = var0.lastIndexOf(47);
      return var1 < 0 ? "" : var0.substring(0, var1);
   }

   public int parseType(String var1) {
      if (var1 == null) {
         return 1;
      } else if (var1.equals("item")) {
         return 1;
      } else if (var1.equals("enchantment")) {
         return 2;
      } else if (var1.equals("armor")) {
         return 3;
      } else {
         Config.warn("Unknown method: " + var1);
         return 0;
      }
   }

   public int[] computeValueArray(String var1, String var2) {
      if (var1 == null) {
         var1 = var2;
      }

      if (var1 == null) {
         return null;
      } else {
         var1 = var1.trim();
         TreeSet var4 = new TreeSet();
         String[] var5 = Config.tokenize(var1, " ");
         int var6 = 0;
         if (var6 < var5.length) {
            String var7 = var5[var6];
            int var8 = Config.parseInt(var7, -1);
            if (var8 >= 0) {
               var4.add(new Integer(var8));
            }

            if (var7.contains("-")) {
               String[] var9 = Config.tokenize(var7, "-");
               if (var9.length == 2) {
                  int var10 = Config.parseInt(var9[0], -1);
                  int var11 = Config.parseInt(var9[1], -1);
                  if (var10 >= 0 && var11 >= 0) {
                     int var12 = Math.min(var10, var11);
                     int var13 = Math.max(var10, var11);
                     if (var12 > var13) {
                     }

                     var4.add(new Integer(var12));
                     int var14 = var12 + 1;
                  }
               }
            }

            Item var21 = Item.getByNameOrId(var7);
            if (var21 == null) {
               Config.warn("Item not found: " + var7);
            }

            int var22 = Item.getIdFromItem(var21);
            if (var22 <= 0) {
               Config.warn("Item not found: " + var7);
            }

            var4.add(new Integer(var22));
            ++var6;
         }

         Integer[] var17 = (Integer[])var4.toArray(new Integer[var4.size()]);
         int[] var18 = new int[var17.length];
         int var19 = 0;
         if (var19 < var18.length) {
            var18[var19] = var17[var19];
            ++var19;
         }

         return var18;
      }
   }

   public static String resolveTexture(String var0, String var1, String var2, String var3, String var4, int var5, Map var6, boolean var7) {
      if (var0 == null) {
         var0 = var1;
      }

      if (var0 == null) {
         var0 = var2;
      }

      if (var0 != null) {
         String var14 = ".png";
         if (var0.endsWith(var14)) {
            var0 = var0.substring(0, var0.length() - var14.length());
         }

         var0 = resolveTexturePath(var0, var4);
         return var0;
      } else if (var5 == 3) {
         return null;
      } else {
         if (var6 != null) {
            String var8 = (String)var6.get("texture.bow_standby");
            if (var8 != null) {
               return var8;
            }
         }

         if (!var7) {
            return null;
         } else {
            String var12 = var3;
            int var9 = var3.lastIndexOf(47);
            if (var9 >= 0) {
               var12 = var3.substring(var9 + 1);
            }

            int var10 = var12.lastIndexOf(46);
            if (var10 >= 0) {
               var12 = var12.substring(0, var10);
            }

            var12 = resolveTexturePath(var12, var4);
            return var12;
         }
      }
   }

   public static Map parseTextureMap(Properties var0, String var1) {
      String var3 = "texture.";
      Map var4 = getPropertiesWithPrefix(var0, var3);
      if (var4.size() <= 0) {
         return null;
      } else {
         Set var5 = var4.keySet();
         LinkedHashMap var6 = new LinkedHashMap();

         for(Object var8 : var5) {
            String var9 = (String)var8;
            String var10 = (String)var4.get(var9);
            var10 = resolveTexturePath(var10, var1);
            var6.put(var9, var10);
         }

         return var6;
      }
   }

   public static String resolveTexturePath(String var0, String var1) {
      var0 = CustomTextureManager.normalizeResourcePath(var0, var1);
      if (!var0.startsWith(var1) && !var0.startsWith("textures/") && !var0.startsWith("mcpatcher/")) {
         var0 = var1 + "/" + var0;
      }

      if (var0.endsWith(".png")) {
         var0 = var0.substring(0, var0.length() - 4);
      }

      if (var0.startsWith("/")) {
         var0 = var0.substring(1);
      }

      return var0;
   }

   public static String resolveModel(String var0, String var1, String var2, int var3, Map var4) {
      if (var0 != null) {
         String var7 = ".json";
         if (var0.endsWith(var7)) {
            var0 = var0.substring(0, var0.length() - var7.length());
         }

         var0 = resolveModelPath(var0, var2);
         return var0;
      } else if (var3 == 3) {
         return null;
      } else {
         if (var4 != null) {
            String var5 = (String)var4.get("model.bow_standby");
            if (var5 != null) {
               return var5;
            }
         }

         return var0;
      }
   }

   public static Map parseModelMap(Properties var0, String var1) {
      String var3 = "model.";
      Map var4 = getPropertiesWithPrefix(var0, var3);
      if (var4.size() <= 0) {
         return null;
      } else {
         Set var5 = var4.keySet();
         LinkedHashMap var6 = new LinkedHashMap();

         for(Object var8 : var5) {
            String var9 = (String)var8;
            String var10 = (String)var4.get(var9);
            var10 = resolveModelPath(var10, var1);
            var6.put(var9, var10);
         }

         return var6;
      }
   }

   public static String resolveModelPath(String var0, String var1) {
      var0 = CustomTextureManager.normalizeResourcePath(var0, var1);
      boolean var2 = var0.startsWith("block/") || var0.startsWith("item/");
      if (!var0.startsWith(var1) && !var2 && !var0.startsWith("mcpatcher/")) {
         var0 = var1 + "/" + var0;
      }

      String var3 = ".json";
      if (var0.endsWith(var3)) {
         var0 = var0.substring(0, var0.length() - var3.length());
      }

      if (var0.startsWith("/")) {
         var0 = var0.substring(1);
      }

      return var0;
   }

   public int parseInt(String var1, int var2) {
      if (var1 == null) {
         return var2;
      } else {
         var1 = var1.trim();
         int var3 = Config.parseInt(var1, Integer.MIN_VALUE);
         if (var3 == Integer.MIN_VALUE) {
            Config.warn("Invalid integer: " + var1);
            return var2;
         } else {
            return var3;
         }
      }
   }

   public float parseFloat(String var1, float var2) {
      if (var1 == null) {
         return var2;
      } else {
         var1 = var1.trim();
         float var3 = Config.parseFloat(var1, Float.MIN_VALUE);
         if (var3 == Float.MIN_VALUE) {
            Config.warn("Invalid float: " + var1);
            return var2;
         } else {
            return var3;
         }
      }
   }

   public IntRangeList computeIntRangeList(String var1) {
      return this.computeIntRangeList(var1, (EnchantmentLookup)null);
   }

   public IntRangeList computeIntRangeList(String var1, EnchantmentLookup var2) {
      if (var1 == null) {
         return null;
      } else {
         String[] var4 = Config.tokenize(var1, " ");
         IntRangeList var5 = new IntRangeList();

         for(int var6 = 0; var6 < var4.length; ++var6) {
            String var7 = var4[var6];
            if (var2 != null) {
               int var8 = var2.getEnchantmentId(var7, Integer.MIN_VALUE);
               if (var8 != Integer.MIN_VALUE) {
                  var5.processRangeInt(new RangeInt(var8, var8));
                  continue;
               }
            }

            RangeInt var9 = this.computeRangeInt(var7);
            if (var9 == null) {
               Config.warn("Invalid range list: " + var1);
               return null;
            }

            var5.processRangeInt(var9);
         }

         return var5;
      }
   }

   public RangeInt computeRangeInt(String var1) {
      if (var1 == null) {
         return null;
      } else {
         var1 = var1.trim();
         int var3 = var1.length() - var1.replace("-", "").length();
         if (var3 > 1) {
            Config.warn("Invalid range: " + var1);
            return null;
         } else {
            String[] var4 = Config.tokenize(var1, "- ");
            int[] var5 = new int[var4.length];
            int var6 = 0;
            if (var6 < var4.length) {
               String var7 = var4[var6];
               int var8 = Config.parseInt(var7, -1);
               if (var8 < 0) {
                  Config.warn("Invalid range: " + var1);
                  return null;
               }

               var5[var6] = var8;
               ++var6;
            }

            if (var5.length == 1) {
               var6 = var5[0];
               if (var1.startsWith("-")) {
                  return new RangeInt(0, var6);
               } else {
                  return var1.endsWith("-") ? new RangeInt(var6, 65535) : new RangeInt(var6, var6);
               }
            } else if (var5.length == 2) {
               var6 = Math.min(var5[0], var5[1]);
               int var13 = Math.max(var5[0], var5[1]);
               return new RangeInt(var6, var13);
            } else {
               Config.warn("Invalid range: " + var1);
               return null;
            }
         }
      }
   }

   public NbtTagValue[] getNbtTagValueArrayForProperties(Properties var1) {
      String var3 = "nbt.";
      Map var4 = getPropertiesWithPrefix(var1, var3);
      if (var4.size() <= 0) {
         return null;
      } else {
         ArrayList var5 = new ArrayList();
         Iterator var6 = var4.keySet().iterator();
         if (var6.hasNext()) {
            Object var7 = var6.next();
            String var8 = (String)var7;
            String var9 = (String)var4.get(var8);
            String var10 = var8.substring(var3.length());
            NbtTagValue var11 = new NbtTagValue(var10, var9);
            var5.add(var11);
         }

         NbtTagValue[] var12 = (NbtTagValue[])var5.toArray(new NbtTagValue[var5.size()]);
         return var12;
      }
   }

   public static Map getPropertiesWithPrefix(Properties var0, String var1) {
      LinkedHashMap var3 = new LinkedHashMap();
      Iterator var4 = var0.keySet().iterator();
      if (var4.hasNext()) {
         Object var5 = var4.next();
         String var6 = (String)var5;
         String var7 = var0.getProperty(var6);
         if (var6.startsWith(var1)) {
            var3.put(var6, var7);
         }
      }

      return var3;
   }

   public int parseHand(String var1) {
      if (var1 == null) {
         return 0;
      } else {
         var1 = var1.toLowerCase();
         if (var1.equals("any")) {
            return 0;
         } else if (var1.equals("main")) {
            return 1;
         } else if (var1.equals("off")) {
            return 2;
         } else {
            Config.warn("Invalid hand: " + var1);
            return 0;
         }
      }
   }

   public boolean isValid(String var1) {
      if (this.name != null && this.name.length() > 0) {
         if (this.basePath == null) {
            Config.warn("No base path found: " + var1);
            return false;
         } else if (this.type == 0) {
            Config.warn("No type defined: " + var1);
            return false;
         } else {
            if (this.type == 1 || this.type == 3) {
               if (this.valueArray == null) {
                  this.valueArray = this.getValueArray();
               }

               if (this.valueArray == null) {
                  Config.warn("No items defined: " + var1);
                  return false;
               }
            }

            if (this.texture == null && this.textures == null && this.model == null && this.models == null) {
               Config.warn("No texture or model specified: " + var1);
               return false;
            } else if (this.type == 2 && this.intRangeList_3 == null) {
               Config.warn("No enchantmentIDs specified: " + var1);
               return false;
            } else {
               return true;
            }
         }
      } else {
         Config.warn("No name found: " + var1);
         return false;
      }
   }

   public int[] getValueArray() {
      Item var1 = Item.getByNameOrId(this.name);
      if (var1 == null) {
         return null;
      } else {
         int var2 = Item.getIdFromItem(var1);
         return var2 <= 0 ? null : new int[]{var2};
      }
   }

   public void processTextureMap(TextureMap var1) {
      if (this.texture != null) {
         this.resource = this.computeResourceLocation(this.texture);
         if (this.type == 1) {
            ResourceLocation var3 = this.getResourceLocationForResourceLocation(this.resource);
            this.textureAtlasSprite = var1.registerSprite(var3);
         }
      }

      if (this.textures != null) {
         this.textureLocations = new HashMap();
         this.textureSprites = new HashMap();

         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this.textures.keySet())) {
            String var5 = (String)this.textures.get(var4);
            ResourceLocation var6 = this.computeResourceLocation(var5);
            this.textureLocations.put(var4, var6);
            if (this.type == 1) {
               ResourceLocation var7 = this.getResourceLocationForResourceLocation(var6);
               TextureAtlasSprite var8 = var1.registerSprite(var7);
               this.textureSprites.put(var4, var8);
            }
         }
      }

   }

   public ResourceLocation computeResourceLocation(String var1) {
      if (var1 == null) {
         return null;
      } else {
         ResourceLocation var2 = new ResourceLocation(var1);
         String var3 = var2.C();
         String var4 = var2.getResourcePath();
         if (!var4.contains("/")) {
            var4 = "textures/items/" + var4;
         }

         String var5 = var4 + ".png";
         ResourceLocation var6 = new ResourceLocation(var3, var5);
         boolean var7 = Config.hasResource(var6);
         if (!var7) {
            Config.warn("File not found: " + var5);
         }

         return var6;
      }
   }

   public ResourceLocation getResourceLocationForResourceLocation(ResourceLocation var1) {
      String var2 = var1.getResourcePath();
      var2 = StringPathUtils.removePrefix(var2, "textures/");
      var2 = StringPathUtils.removeSuffix(var2, ".png");
      ResourceLocation var3 = new ResourceLocation(var1.C(), var2);
      return var3;
   }

   public void buildModels(TextureMap var1, ItemModelGenerator var2) {
      if (this.texture != null || this.textures != null) {
         String[] var4 = this.getTextArray();
         boolean var5 = this.isTintEnabled();
         this.iBakedModel = computeIBakedModel(var1, var2, var4, var5);
         if (this.type == 1 && this.textures != null) {
            Iterator var6 = this.textures.keySet().iterator();
            if (var6.hasNext()) {
               String var7 = (String)var6.next();
               String var8 = (String)this.textures.get(var7);
               String var9 = StringPathUtils.removePrefix(var7, "texture.");
               if (var9.startsWith("bow") || var9.startsWith("fishing_rod") || var9.startsWith("shield")) {
                  String[] var10 = new String[]{var8};
                  IBakedModel var11 = computeIBakedModel(var1, var2, var10, var5);
                  if (this.generatedModels == null) {
                     this.generatedModels = new HashMap();
                  }

                  this.generatedModels.put(var9, var11);
               }
            }
         }
      }

   }

   public boolean isTintEnabled() {
      return true;
   }

   public static IBakedModel computeIBakedModel(TextureMap var0, ItemModelGenerator var1, String[] var2, boolean var3) {
      String[] var5 = new String[var2.length];
      int var6 = 0;
      if (var6 < var5.length) {
         String var7 = var2[var6];
         var5[var6] = StringPathUtils.removePrefix(var7, "textures/");
         ++var6;
      }

      ModelBlock var10 = computeModelBlock(var5);
      ModelBlock var11 = var1.makeItemModel(var0, var10);
      IBakedModel var8 = computeIBakedModel(var0, var11, var3);
      return var8;
   }

   public String[] getTextArray() {
      if (this.type == 1 && this.valueArray.length == 1) {
         Item var1 = Item.getItemById(this.valueArray[0]);
         if (var1 == Items.potionitem && this.intRangeList != null && this.intRangeList.size() > 0) {
            RangeInt var8 = this.intRangeList.computeRangeInt(0);
            int var9 = var8.getMin();
            boolean var10 = (var9 & 16384) != 0;
            String var11 = this.getOrDefault(this.textures, "texture.potion_overlay", "items/potion_overlay");
            String var12 = null;
            if (var10) {
               var12 = this.getOrDefault(this.textures, "texture.potion_bottle_splash", "items/potion_bottle_splash");
            } else {
               var12 = this.getOrDefault(this.textures, "texture.potion_bottle_drinkable", "items/potion_bottle_drinkable");
            }

            return new String[]{var11, var12};
         }

         if (var1 instanceof ItemArmor) {
            ItemArmor var2 = (ItemArmor)var1;
            if (var2.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER) {
               String var3 = "leather";
               String var4 = "helmet";
               if (var2.armorType == 0) {
                  var4 = "helmet";
               }

               if (var2.armorType == 1) {
                  var4 = "chestplate";
               }

               if (var2.armorType == 2) {
                  var4 = "leggings";
               }

               if (var2.armorType == 3) {
                  var4 = "boots";
               }

               String var5 = var3 + "_" + var4;
               String var6 = this.getOrDefault(this.textures, "texture." + var5, "items/" + var5);
               String var7 = this.getOrDefault(this.textures, "texture." + var5 + "_overlay", "items/" + var5 + "_overlay");
               return new String[]{var6, var7};
            }
         }
      }

      return new String[]{this.texture};
   }

   public String getOrDefault(Map var1, String var2, String var3) {
      if (var1 == null) {
         return var3;
      } else {
         String var4 = (String)var1.get(var2);
         return var4 == null ? var3 : var4;
      }
   }

   public static ModelBlock computeModelBlock(String[] var0) {
      StringBuffer var2 = new StringBuffer();
      var2.append("{\"parent\": \"builtin/generated\",\"textures\": {");
      int var3 = 0;
      if (var3 < var0.length) {
         String var4 = var0[var3];
         if (var3 > 0) {
            var2.append(", ");
         }

         var2.append("\"layer" + var3 + "\": \"" + var4 + "\"");
         ++var3;
      }

      var2.append("}}");
      String var6 = var2.toString();
      ModelBlock var7 = ModelBlock.deserialize(var6);
      return var7;
   }

   public static IBakedModel computeIBakedModel(TextureMap var0, ModelBlock var1, boolean var2) {
      ModelRotation var4 = ModelRotation.X0_Y0;
      boolean var5 = false;
      String var6 = var1.resolveTextureName("particle");
      TextureAtlasSprite var7 = var0.getAtlasSprite((new ResourceLocation(var6)).toString());
      SimpleBakedModel$Builder var8 = (new SimpleBakedModel$Builder(var1)).setTexture(var7);

      for(BlockPart var10 : client.util.DecompilerRuntime.<BlockPart>asIterable(var1.getElements())) {
         for(EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(var10.mapFaces.keySet())) {
            BlockPartFace var13 = (BlockPartFace)var10.mapFaces.get(var12);
            if (!var2) {
               var13 = new BlockPartFace(var13.cullFace, -1, var13.texture, var13.blockFaceUV);
            }

            String var14 = var1.resolveTextureName(var13.texture);
            TextureAtlasSprite var15 = var0.getAtlasSprite((new ResourceLocation(var14)).toString());
            BakedQuad var16 = computeBakedQuad(var10, var13, var15, var12, var4, var5);
            if (var13.cullFace == null) {
               var8.addGeneralQuad(var16);
            } else {
               var8.addFaceQuad(var4.rotateFace(var13.cullFace), var16);
            }
         }
      }

      return var8.makeBakedModel();
   }

   public static BakedQuad computeBakedQuad(BlockPart var0, BlockPartFace var1, TextureAtlasSprite var2, EnumFacing var3, ModelRotation var4, boolean var5) {
      FaceBakery var6 = new FaceBakery();
      return var6.makeBakedQuad(var0.H, var0.V, var1, var2, var3, var4, var0.partRotation, var5, var0.shade);
   }

   public String toString() {
      String var10000 = this.basePath;
      String var10001 = this.name;
      int var10002 = this.type;
      String var10003 = Config.join(this.valueArray);
      String var1 = this.texture;
      String var2 = var10003;
      int var3 = var10002;
      String var4 = var10001;
      return var10000 + "/" + var4 + ", type: " + var3 + ", items: [" + var2 + "], textture: " + var1;
   }

   public float getFloatForTextureManager(TextureManager var1) {
      if (this.textureWidth <= 0) {
         if (this.resource != null) {
            ITextureObject var2 = var1.getTexture(this.resource);
            int var3 = var2.getGlTextureId();
            int var4 = GlStateManager.getBoundTexture();
            GlStateManager.bindTexture(var3);
            this.textureWidth = GL11.glGetTexLevelParameteri(3553, 0, 4096);
            GlStateManager.bindTexture(var4);
         }

         if (this.textureWidth <= 0) {
            this.textureWidth = 16;
         }
      }

      return (float)this.textureWidth;
   }

   public float getFloatForTextureManager_2(TextureManager var1) {
      if (this.textureHeight <= 0) {
         if (this.resource != null) {
            ITextureObject var2 = var1.getTexture(this.resource);
            int var3 = var2.getGlTextureId();
            int var4 = GlStateManager.getBoundTexture();
            GlStateManager.bindTexture(var3);
            this.textureHeight = GL11.glGetTexLevelParameteri(3553, 0, 4097);
            GlStateManager.bindTexture(var4);
         }

         if (this.textureHeight <= 0) {
            this.textureHeight = 16;
         }
      }

      return (float)this.textureHeight;
   }

   public IBakedModel computeIBakedModel(ResourceLocation var1, boolean var2) {
      IBakedModel var4;
      Map var5;
      if (var2) {
         var4 = this.iBakedModel_2;
         var5 = this.customModels;
      } else {
         var4 = this.iBakedModel;
         var5 = this.generatedModels;
      }

      if (var1 != null && var5 != null) {
         String var6 = var1.getResourcePath();
         IBakedModel var7 = (IBakedModel)var5.get(var6);
         if (var7 != null) {
            return var7;
         }
      }

      return var4;
   }

   public void processModelBakery(ModelBakery var1) {
      if (this.model != null) {
         registerModel(var1, this.model);
      }

      if (this.type == 1 && this.models != null) {
         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(this.models.keySet())) {
            String var5 = (String)this.models.get(var4);
            String var6 = StringPathUtils.removePrefix(var4, "model.");
            if (var6.startsWith("bow") || var6.startsWith("fishing_rod") || var6.startsWith("shield")) {
               registerModel(var1, var5);
            }
         }
      }

   }

   public void loadModels() {
      ModelManager var2 = Config.getModelManager();
      IBakedModel var3 = var2.getMissingModel();
      if (this.model != null) {
         ResourceLocation var4 = computeResourceLocation_2(this.model);
         ModelResourceLocation var5 = new ModelResourceLocation(var4, "inventory");
         this.iBakedModel_2 = var2.getModel(var5);
         if (this.iBakedModel_2 == var3) {
            Config.warn("Custom Items: Model not found " + var5.getResourcePath());
            this.iBakedModel_2 = null;
         }
      }

      if (this.type == 1 && this.models != null) {
         for(String var12 : client.util.DecompilerRuntime.<String>asIterable(this.models.keySet())) {
            String var6 = (String)this.models.get(var12);
            String var7 = StringPathUtils.removePrefix(var12, "model.");
            if (var7.startsWith("bow") || var7.startsWith("fishing_rod") || var7.startsWith("shield")) {
               ResourceLocation var8 = computeResourceLocation_2(var6);
               ModelResourceLocation var9 = new ModelResourceLocation(var8, "inventory");
               IBakedModel var10 = var2.getModel(var9);
               if (var10 == var3) {
                  Config.warn("Custom Items: Model not found " + var9.getResourcePath());
               } else {
                  if (this.customModels == null) {
                     this.customModels = new HashMap();
                  }

                  this.customModels.put(var7, var10);
               }
            }
         }
      }

   }

   public static void registerModel(ModelBakery var0, String var1) {
      ResourceLocation var3 = computeResourceLocation_2(var1);
      ModelResourceLocation var4 = new ModelResourceLocation(var3, "inventory");
      if (Reflector.reflectorClass_42.exists()) {
         try {
            Object var5 = Reflector.reflectorField_20.getStaticValue();
            checkNotNull(var5, "vanillaLoader is null");
            Object var6 = Reflector.invokeObject(var5, Reflector.reflectorMethod_105, new Object[]{var4});
            checkNotNull(var6, "iModel is null");
            Map var7 = (Map)Reflector.getFieldValue(var0, Reflector.reflectorField_18);
            checkNotNull(var7, "stateModels is null");
            var7.put(var4, var6);
            Set var8 = (Set)Reflector.getFieldValue(var0, Reflector.reflectorField_19);
            checkNotNull(var8, "registryTextures is null");
            Collection var9 = (Collection)Reflector.invokeObject(var6, Reflector.reflectorMethod_94, new Object[0]);
            checkNotNull(var9, "modelTextures is null");
            var8.addAll(var9);
            return;
         } catch (Exception var13) {
            String var10000 = String.valueOf(var4);
            String var10001 = var13.getClass().getName();
            String var10 = var13.getMessage();
            String var11 = var10001;
            String var12 = var10000;
            Config.warn("Error registering model with ModelLoader: " + var12 + ", " + var11 + ": " + var10);
         }
      }

      var0.J(var3.toString(), var4, var3);
   }

   public static void checkNotNull(Object var0, String var1) throws NullPointerException {
      if (var0 == null) {
         throw new NullPointerException(var1);
      }
   }

   public static ResourceLocation computeResourceLocation_2(String var0) {
      return Reflector.reflectorClass_42.exists() && !var0.startsWith("mcpatcher/") && !var0.startsWith("optifine/") ? new ResourceLocation("models/" + var0) : new ResourceLocation(var0);
   }
}
