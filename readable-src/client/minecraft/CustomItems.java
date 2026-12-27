package client.minecraft;

import client.util.BlendUtil;
import client.util.CustomItemModelLoader;
import client.util.ModelRuleComparator;
import client.util.ResourcePackUtil;
import client.util.StringPathUtils;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class CustomItems {
   public static CustomItemModelLoader[][] customItemModelLoaderMatrix;
   public static CustomItemModelLoader[][] customItemModelLoaderMatrix_2;
   public static Map potionDamageValues;
   public static final ItemModelGenerator itemModelGenerator;
   public static boolean useGlint;
   public static final boolean DEBUG = false;
   public static final int DAMAGE_SPLASH_BIT;
   public static final int DAMAGE_EFFECT_MASK;
   public static final int DAMAGE_WATER_BIT;
   public static final String TEXTURE_POTION_OVERLAY = "texture.potion_overlay";
   public static final String TEXTURE_POTION_BOTTLE_SPLASH = "texture.potion_bottle_splash";
   public static final String TEXTURE_POTION_BOTTLE_DRINKABLE = "texture.potion_bottle_drinkable";
   public static final String ITEM_POTION_OVERLAY = "items/potion_overlay";
   public static final String ITEM_POTION_BOTTLE_SPLASH = "items/potion_bottle_splash";
   public static final String ITEM_POTION_BOTTLE_DRINKABLE = "items/potion_bottle_drinkable";
   public static final int[][] valueMatrix;
   public static final String NORMAL = "normal";
   public static final String SPLASH = "splash";
   public static final String LINGER = "linger";

   public static void reloadCustomItems() {
      customItemModelLoaderMatrix = null;
      customItemModelLoaderMatrix_2 = null;
      useGlint = true;
      if (Config.isCustomItems()) {
         loadGlobalProperties("mcpatcher/cit.properties");
         IResourcePack[] var1 = Config.getResourcePacks();
         int var2 = var1.length - 1;
         if (var2 >= 0) {
            IResourcePack var3 = var1[var2];
            processIResourcePack(var3);
            --var2;
         }

         processIResourcePack(Config.getDefaultResourcePack());
         if (customItemModelLoaderMatrix.length <= 0) {
            customItemModelLoaderMatrix = null;
         }

         if (customItemModelLoaderMatrix_2.length <= 0) {
            customItemModelLoaderMatrix_2 = null;
         }
      }

   }

   public static void loadGlobalProperties(String var0) {
      try {
         ResourceLocation var1 = new ResourceLocation(var0);
         InputStream var2 = Config.getResourceStream(var1);
         if (var2 == null) {
            return;
         }

         Config.info("CustomItems: Loading " + var0);
         OrderedProperties var3 = new OrderedProperties();
         ((Properties)var3).load(var2);
         var2.close();
         useGlint = Config.parseBoolean(((Properties)var3).getProperty("useGlint"), true);
      } catch (FileNotFoundException var4) {
      } catch (IOException var5) {
         var5.printStackTrace();
      }

   }

   public static void processIResourcePack(IResourcePack var0) {
      String[] var2 = ResourcePackUtil.computeTextArray((IResourcePack)var0, (String)"mcpatcher/cit/", (String)".properties", (String[])null);
      Map var3 = getMapForIResourcePack(var0);
      if (var3.size() > 0) {
         Set var4 = var3.keySet();
         String[] var5 = (String[])var4.toArray(new String[var4.size()]);
         var2 = (String[])Config.concat((Object[])var2, (Object[])var5);
      }

      Arrays.sort(var2);
      List var14 = toModelList(customItemModelLoaderMatrix);
      List var15 = toModelList(customItemModelLoaderMatrix_2);

      for(int var6 = 0; var6 < var2.length; ++var6) {
         String var7 = var2[var6];
         Config.info("CustomItems: " + var7);

         try {
            CustomItemModelLoader var8 = null;
            if (var3.containsKey(var7)) {
               var8 = (CustomItemModelLoader)var3.get(var7);
            }

            if (var8 == null) {
               ResourceLocation var9 = new ResourceLocation(var7);
               InputStream var10 = var0.getInputStream(var9);
               if (var10 == null) {
                  Config.warn("CustomItems file not found: " + var7);
                  continue;
               }

               OrderedProperties var11 = new OrderedProperties();
               ((Properties)var11).load(var10);
               var10.close();
               var8 = new CustomItemModelLoader(var11, var7);
            }

            if (var8.isValid(var7)) {
               addModelForItemIds(var8, var14);
               addModelForDamages(var8, var15);
            }
         } catch (FileNotFoundException var12) {
            Config.warn("CustomItems file not found: " + var7);
         } catch (Exception var13) {
            var13.printStackTrace();
         }
      }

      customItemModelLoaderMatrix = getCustomItemModelLoaderMatrixForList(var14);
      customItemModelLoaderMatrix_2 = getCustomItemModelLoaderMatrixForList(var15);
      Comparator var16 = getComparator();

      for(int var17 = 0; var17 < customItemModelLoaderMatrix.length; ++var17) {
         CustomItemModelLoader[] var19 = customItemModelLoaderMatrix[var17];
         if (var19 != null) {
            Arrays.sort(var19, var16);
         }
      }

      for(int var18 = 0; var18 < customItemModelLoaderMatrix_2.length; ++var18) {
         CustomItemModelLoader[] var20 = customItemModelLoaderMatrix_2[var18];
         if (var20 != null) {
            Arrays.sort(var20, var16);
         }
      }

   }

   public static Comparator getComparator() {
      ModelRuleComparator var0 = new ModelRuleComparator();
      return var0;
   }

   public static void processTextureMap(TextureMap var0) {
      for(CustomItemModelLoader var3 : client.util.DecompilerRuntime.<CustomItemModelLoader>asIterable(getAllModels())) {
         var3.processTextureMap(var0);
      }

   }

   public static void processModelBakery(ModelBakery var0) {
      for(CustomItemModelLoader var3 : client.util.DecompilerRuntime.<CustomItemModelLoader>asIterable(getAllModels())) {
         var3.processModelBakery(var0);
      }

   }

   public static void updatePotionModels() {
      Iterator var1 = getAllModels().iterator();
      if (var1.hasNext()) {
         CustomItemModelLoader var2 = (CustomItemModelLoader)var1.next();
         if (var2.type == 1) {
            TextureMap var3 = Minecraft.getMinecraft().getTextureMapBlocks();
            var2.buildModels(var3, itemModelGenerator);
            var2.loadModels();
         }
      }

   }

   public static List getAllModels() {
      ArrayList var0 = new ArrayList();
      collectModels(customItemModelLoaderMatrix, var0);
      collectModels(customItemModelLoaderMatrix_2, var0);
      return var0;
   }

   public static void collectModels(CustomItemModelLoader[][] var0, List var1) {
      if (var0 != null) {
         for(int var3 = 0; var3 < var0.length; ++var3) {
            CustomItemModelLoader[] var4 = var0[var3];
            if (var4 != null) {
               for(int var5 = 0; var5 < var4.length; ++var5) {
                  CustomItemModelLoader var6 = var4[var5];
                  if (var6 != null) {
                     var1.add(var6);
                  }
               }
            }
         }
      }

   }

   public static Map getMapForIResourcePack(IResourcePack var0) {
      HashMap var1 = new HashMap();
      var1.putAll(parsePotionModels(var0, "normal", Item.getIdFromItem(Items.potionitem)));
      var1.putAll(parsePotionModels(var0, "splash", Item.getIdFromItem(Items.potionitem)));
      var1.putAll(parsePotionModels(var0, "linger", Item.getIdFromItem(Items.potionitem)));
      return var1;
   }

   public static Map parsePotionModels(IResourcePack var0, String var1, int var2) {
      HashMap var4 = new HashMap();
      String var5 = var1 + "/";
      String[] var6 = new String[]{"mcpatcher/cit/potion/" + var5, "mcpatcher/cit/Potion/" + var5};
      String[] var7 = new String[]{".png"};
      String[] var8 = ResourcePackUtil.computeTextArray(var0, var6, var7);
      int var9 = 0;
      if (var9 < var8.length) {
         String var10 = var8[var9];
         String var11 = StringPathUtils.stripPrefixesAndSuffixes(var10, var6, var7);
         Properties var12 = computeProperties(var11, var1, var2, var10);
         if (var12 != null) {
            String var10000 = StringPathUtils.removeSuffixes(var10, var7);
            String var13 = var10000 + ".properties";
            CustomItemModelLoader var14 = new CustomItemModelLoader(var12, var13);
            var4.put(var13, var14);
         }

         ++var9;
      }

      return var4;
   }

   public static Properties computeProperties(String var0, String var1, int var2, String var3) {
      if (StringPathUtils.endsWithAny(var0, new String[]{"_n", "_s"})) {
         return null;
      } else if (var0.equals("empty") && var1.equals("normal")) {
         var2 = Item.getIdFromItem(Items.glass_bottle);
         OrderedProperties var10 = new OrderedProperties();
         ((Properties)var10).put("type", "item");
         ((Properties)var10).put("items", "" + var2);
         return var10;
      } else {
         int[] var5 = (int[])getPotionDamageMap().get(var0);
         if (var5 == null) {
            Config.warn("Potion not found for image: " + var3);
            return null;
         } else {
            StringBuffer var6 = new StringBuffer();
            int var7 = 0;
            if (var7 < var5.length) {
               int var8 = var5[var7];
               if (var1.equals("splash")) {
                  var8 |= 16384;
               }

               if (var7 > 0) {
                  var6.append(" ");
               }

               var6.append(var8);
               ++var7;
            }

            var7 = 16447;
            if (var0.equals("water") || var0.equals("mundane")) {
               var7 |= 64;
            }

            OrderedProperties var13 = new OrderedProperties();
            ((Properties)var13).put("type", "item");
            ((Properties)var13).put("items", "" + var2);
            ((Properties)var13).put("damage", String.valueOf(var6));
            ((Properties)var13).put("damageMask", "" + var7);
            if (var1.equals("splash")) {
               ((Properties)var13).put("texture.potion_bottle_splash", var0);
            }

            ((Properties)var13).put("texture.potion_bottle_drinkable", var0);
            return var13;
         }
      }
   }

   public static Map getPotionDamageMap() {
      if (potionDamageValues == null) {
         potionDamageValues = new LinkedHashMap();
         potionDamageValues.put("water", computeValueArray(0, 0));
         potionDamageValues.put("awkward", computeValueArray(0, 1));
         potionDamageValues.put("thick", computeValueArray(0, 2));
         potionDamageValues.put("potent", computeValueArray(0, 3));
         potionDamageValues.put("regeneration", computeValueArray(1));
         potionDamageValues.put("movespeed", computeValueArray(2));
         potionDamageValues.put("fireresistance", computeValueArray(3));
         potionDamageValues.put("poison", computeValueArray(4));
         potionDamageValues.put("heal", computeValueArray(5));
         potionDamageValues.put("nightvision", computeValueArray(6));
         potionDamageValues.put("clear", computeValueArray(7, 0));
         potionDamageValues.put("bungling", computeValueArray(7, 1));
         potionDamageValues.put("charming", computeValueArray(7, 2));
         potionDamageValues.put("rank", computeValueArray(7, 3));
         potionDamageValues.put("weakness", computeValueArray(8));
         potionDamageValues.put("damageboost", computeValueArray(9));
         potionDamageValues.put("moveslowdown", computeValueArray(10));
         potionDamageValues.put("leaping", computeValueArray(11));
         potionDamageValues.put("harm", computeValueArray(12));
         potionDamageValues.put("waterbreathing", computeValueArray(13));
         potionDamageValues.put("invisibility", computeValueArray(14));
         potionDamageValues.put("thin", computeValueArray(15, 0));
         potionDamageValues.put("debonair", computeValueArray(15, 1));
         potionDamageValues.put("sparkling", computeValueArray(15, 2));
         potionDamageValues.put("stinky", computeValueArray(15, 3));
         potionDamageValues.put("mundane", computeValueArray(0, 4));
         potionDamageValues.put("speed", potionDamageValues.get("movespeed"));
         potionDamageValues.put("fire_resistance", potionDamageValues.get("fireresistance"));
         potionDamageValues.put("instant_health", potionDamageValues.get("heal"));
         potionDamageValues.put("night_vision", potionDamageValues.get("nightvision"));
         potionDamageValues.put("strength", potionDamageValues.get("damageboost"));
         potionDamageValues.put("slowness", potionDamageValues.get("moveslowdown"));
         potionDamageValues.put("instant_damage", potionDamageValues.get("harm"));
         potionDamageValues.put("water_breathing", potionDamageValues.get("waterbreathing"));
      }

      return potionDamageValues;
   }

   public static int[] computeValueArray(int var0) {
      return new int[]{var0, var0 + 16, var0 + 32, var0 + 48};
   }

   public static int[] computeValueArray(int var0, int var1) {
      return new int[]{var0 + var1 * 16};
   }

   public static int getPotionId(String var0) {
      String var2 = "potion." + var0;
      Potion[] var3 = Potion.potionTypes;

      for(int var4 = 0; var4 < var3.length; ++var4) {
         Potion var5 = var3[var4];
         if (var5 != null) {
            String var6 = var5.getName();
            if (var2.equals(var6)) {
               return var5.getId();
            }
         }
      }

      return -1;
   }

   public static List toModelList(CustomItemModelLoader[][] var0) {
      ArrayList var2 = new ArrayList();
      if (var0 != null) {
         int var3 = 0;
         if (var3 < var0.length) {
            CustomItemModelLoader[] var4 = var0[var3];
            ArrayList var5 = null;
            if (var4 != null) {
               var5 = new ArrayList(Arrays.asList(var4));
            }

            var2.add(var5);
            ++var3;
         }
      }

      return var2;
   }

   public static CustomItemModelLoader[][] getCustomItemModelLoaderMatrixForList(List var0) {
      CustomItemModelLoader[][] var2 = new CustomItemModelLoader[var0.size()][];
      int var3 = 0;
      if (var3 < var0.size()) {
         List var4 = (List)var0.get(var3);
         if (var4 != null) {
            CustomItemModelLoader[] var5 = (CustomItemModelLoader[])var4.toArray(new CustomItemModelLoader[var4.size()]);
            Arrays.sort(var5, new CustomItemComparator());
            var2[var3] = var5;
         }

         ++var3;
      }

      return var2;
   }

   public static void addModelForItemIds(CustomItemModelLoader var0, List var1) {
      if (var0.valueArray != null) {
         int var3 = 0;
         if (var3 < var0.valueArray.length) {
            int var4 = var0.valueArray[var3];
            if (var4 <= 0) {
               Config.warn("Invalid item ID: " + var4);
            }

            addModelAtIndex(var0, var1, var4);
            ++var3;
         }
      }

   }

   public static void addModelForDamages(CustomItemModelLoader var0, List var1) {
      if (var0.type == 2 && var0.intRangeList_3 != null) {
         for(int var3 = 0; var3 < 256; ++var3) {
            if (var0.intRangeList_3.matches(var3)) {
               addModelAtIndex(var0, var1, var3);
            }
         }
      }

   }

   public static void addModelAtIndex(CustomItemModelLoader var0, List var1, int var2) {
      if (var2 >= var1.size()) {
         var1.add((Object)null);
      }

      Object var4 = (List)var1.get(var2);
      if (var4 == null) {
         var4 = new ArrayList();
         ((List)var4).set(var2, var4);
      }

      ((List)var4).add(var0);
   }

   public static IBakedModel computeIBakedModel(ItemStack var0, IBakedModel var1, ResourceLocation var2, boolean var3) {
      if (!var3 && var1.W()) {
         return var1;
      } else if (customItemModelLoaderMatrix == null) {
         return var1;
      } else {
         CustomItemModelLoader var4 = computeCustomItemModelLoader(var0, 1);
         if (var4 == null) {
            return var1;
         } else {
            IBakedModel var5 = var4.computeIBakedModel(var2, var3);
            return var5 != null ? var5 : var1;
         }
      }
   }

   public static boolean isItemStack(ItemStack var0, int var1, String var2) {
      if (customItemModelLoaderMatrix == null) {
         return false;
      } else {
         ResourceLocation var3 = computeResourceLocation(var0, var1, var2);
         if (var3 == null) {
            return false;
         } else {
            Config.getTextureManager().bindTexture(var3);
            return true;
         }
      }
   }

   public static ResourceLocation computeResourceLocation(ItemStack var0, int var1, String var2) {
      CustomItemModelLoader var3 = computeCustomItemModelLoader(var0, 3);
      if (var3 == null) {
         return null;
      } else if (var3.textureLocations == null) {
         return var3.resource;
      } else {
         Item var4 = var0.getItem();
         if (!(var4 instanceof ItemArmor)) {
            return null;
         } else {
            ItemArmor var5 = (ItemArmor)var4;
            String var6 = var5.getArmorMaterial().getName();
            StringBuffer var7 = new StringBuffer();
            var7.append("texture.");
            var7.append(var6);
            var7.append("_layer_");
            var7.append(var1);
            if (var2 != null) {
               var7.append("_");
               var7.append(var2);
            }

            String var8 = var7.toString();
            ResourceLocation var9 = (ResourceLocation)var3.textureLocations.get(var8);
            return var9 == null ? var3.resource : var9;
         }
      }
   }

   public static CustomItemModelLoader computeCustomItemModelLoader(ItemStack var0, int var1) {
      if (customItemModelLoaderMatrix == null) {
         return null;
      } else if (var0 == null) {
         return null;
      } else {
         Item var3 = var0.getItem();
         int var4 = Item.getIdFromItem(var3);
         if (var4 >= 0 && var4 < customItemModelLoaderMatrix.length) {
            CustomItemModelLoader[] var5 = customItemModelLoaderMatrix[var4];
            if (var5 != null) {
               for(int var6 = 0; var6 < var5.length; ++var6) {
                  CustomItemModelLoader var7 = var5[var6];
                  if (var7.type == var1 && isCustomItemModelLoader(var7, var0, (int[][])null)) {
                     return var7;
                  }
               }
            }
         }

         return null;
      }
   }

   public static boolean isCustomItemModelLoader(CustomItemModelLoader var0, ItemStack var1, int[][] var2) {
      Item var4 = var1.getItem();
      if (var0.intRangeList != null) {
         int var5 = var1.getItemDamage();
         if (var0.damageMask != 0) {
            var5 &= var0.damageMask;
         }

         if (var0.isDamagePercent) {
            int var6 = var4.getMaxDamage();
            var5 = (int)((double)(var5 * 100) / (double)var6);
         }

         if (!var0.intRangeList.matches(var5)) {
            return false;
         }
      }

      if (var0.intRangeList_2 != null && !var0.intRangeList_2.matches(var1.stackSize)) {
         return false;
      } else {
         int[][] var9 = var2;
         if (var0.intRangeList_3 != null) {
            if (var2 == null) {
               var9 = getValueMatrixForItemStack(var1);
            }

            boolean var10 = false;

            for(int var7 = 0; var7 < var9.length; ++var7) {
               int var8 = var9[var7][0];
               if (var0.intRangeList_3.matches(var8)) {
                  var10 = true;
                  break;
               }
            }

            if (!var10) {
               return false;
            }
         }

         if (var0.intRangeList_4 != null) {
            if (var9 == null) {
               var9 = getValueMatrixForItemStack(var1);
            }

            boolean var11 = false;

            for(int var13 = 0; var13 < var9.length; ++var13) {
               int var15 = var9[var13][1];
               if (var0.intRangeList_4.matches(var15)) {
                  var11 = true;
                  break;
               }
            }

            if (!var11) {
               return false;
            }
         }

         if (var0.nbtTagValueArray != null) {
            NBTTagCompound var12 = var1.getTagCompound();

            for(int var14 = 0; var14 < var0.nbtTagValueArray.length; ++var14) {
               NbtTagValue var16 = var0.nbtTagValueArray[var14];
               if (!var16.isNBTTagCompound_2(var12)) {
                  return false;
               }
            }
         }

         if (var0.hand != 0) {
            if (var0.hand == 1) {
            }

            return var0.hand != 2;
         } else {
            return true;
         }
      }
   }

   public static int[][] getValueMatrixForItemStack(ItemStack var0) {
      Item var2 = var0.getItem();
      NBTTagList var3 = var2 == Items.enchanted_book ? Items.enchanted_book.getEnchantments(var0) : var0.getEnchantmentTagList();
      if (var3 != null && var3.tagCount() > 0) {
         int[][] var4 = new int[var3.tagCount()][2];
         int var5 = 0;
         if (var5 < var3.tagCount()) {
            NBTTagCompound var6 = var3.getCompoundTagAt(var5);
            short var7 = var6.getShort("id");
            short var8 = var6.getShort("lvl");
            var4[var5][0] = var7;
            var4[var5][1] = var8;
            ++var5;
         }

         return var4;
      } else {
         return valueMatrix;
      }
   }

   public static boolean isRenderItem(RenderItem var0, ItemStack var1, IBakedModel var2) {
      if (customItemModelLoaderMatrix_2 == null) {
         return false;
      } else if (var1 == null) {
         return false;
      } else {
         int[][] var4 = getValueMatrixForItemStack(var1);
         if (var4.length <= 0) {
            return false;
         } else {
            HashSet var5 = null;
            boolean var6 = false;
            TextureManager var7 = Config.getTextureManager();
            int var8 = 0;
            if (var8 < var4.length) {
               int var9 = var4[var8][0];
               if (var9 >= 0 && var9 < customItemModelLoaderMatrix_2.length) {
                  CustomItemModelLoader[] var10 = customItemModelLoaderMatrix_2[var9];
                  if (var10 != null) {
                     int var11 = 0;
                     if (var11 < var10.length) {
                        CustomItemModelLoader var12 = var10[var11];
                        if (var5 == null) {
                           var5 = new HashSet();
                        }

                        if (var5.add(var9) && isCustomItemModelLoader(var12, var1, var4) && var12.resource != null) {
                           var7.bindTexture(var12.resource);
                           float var13 = var12.getFloatForTextureManager(var7);
                           if (!var6) {
                              var6 = true;
                              GlStateManager.depthMask(false);
                              GlStateManager.depthFunc(514);
                              GlStateManager.disableLighting();
                              GlStateManager.matrixMode(5890);
                           }

                           BlendUtil.applyBlend(var12.blend, 1.0F);
                           GlStateManager.pushMatrix();
                           GlStateManager.scale(var13 / 2.0F, var13 / 2.0F, var13 / 2.0F);
                           float var14 = var12.speed * (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F / 8.0F;
                           GlStateManager.translate(var14, 0.0F, 0.0F);
                           GlStateManager.rotate(var12.rotation, 0.0F, 0.0F, 1.0F);
                           var0.renderModel(var2, -1);
                           GlStateManager.popMatrix();
                        }

                        ++var11;
                     }
                  }
               }

               ++var8;
            }

            if (var6) {
               GlStateManager.enableAlpha();
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.matrixMode(5888);
               GlStateManager.enableLighting();
               GlStateManager.depthFunc(515);
               GlStateManager.depthMask(true);
               var7.bindTexture(TextureMap.locationBlocksTexture);
            }

            return var6;
         }
      }
   }

   public static boolean isEntityLivingBase(EntityLivingBase var0, ItemStack var1, ModelBase var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      if (customItemModelLoaderMatrix_2 == null) {
         return false;
      } else if (Config.isShaders() && Shaders.isShadowPass) {
         return false;
      } else if (var1 == null) {
         return false;
      } else {
         int[][] var11 = getValueMatrixForItemStack(var1);
         if (var11.length <= 0) {
            return false;
         } else {
            HashSet var12 = null;
            boolean var13 = false;
            TextureManager var14 = Config.getTextureManager();
            int var15 = 0;
            if (var15 < var11.length) {
               int var16 = var11[var15][0];
               if (var16 >= 0 && var16 < customItemModelLoaderMatrix_2.length) {
                  CustomItemModelLoader[] var17 = customItemModelLoaderMatrix_2[var16];
                  if (var17 != null) {
                     int var18 = 0;
                     if (var18 < var17.length) {
                        CustomItemModelLoader var19 = var17[var18];
                        if (var12 == null) {
                           var12 = new HashSet();
                        }

                        if (var12.add(var16) && isCustomItemModelLoader(var19, var1, var11) && var19.resource != null) {
                           var14.bindTexture(var19.resource);
                           float var20 = var19.getFloatForTextureManager(var14);
                           if (!var13) {
                              var13 = true;
                              if (Config.isShaders()) {
                                 ShadersRender.beginArmorGlint();
                              }

                              GlStateManager.enableBlend();
                              GlStateManager.depthFunc(514);
                              GlStateManager.depthMask(false);
                           }

                           BlendUtil.applyBlend(var19.blend, 1.0F);
                           GlStateManager.disableLighting();
                           GlStateManager.matrixMode(5890);
                           GlStateManager.loadIdentity();
                           GlStateManager.rotate(var19.rotation, 0.0F, 0.0F, 1.0F);
                           float var21 = var20 / 8.0F;
                           GlStateManager.scale(var21, var21 / 2.0F, var21);
                           float var22 = var19.speed * (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F / 8.0F;
                           GlStateManager.translate(0.0F, var22, 0.0F);
                           GlStateManager.matrixMode(5888);
                           var2.render(var0, var3, var4, var6, var7, var8, var9);
                        }

                        ++var18;
                     }
                  }
               }

               ++var15;
            }

            if (var13) {
               GlStateManager.enableAlpha();
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.matrixMode(5890);
               GlStateManager.loadIdentity();
               GlStateManager.matrixMode(5888);
               GlStateManager.enableLighting();
               GlStateManager.depthMask(true);
               GlStateManager.depthFunc(515);
               GlStateManager.disableBlend();
               if (Config.isShaders()) {
                  ShadersRender.endArmorGlint();
               }
            }

            return var13;
         }
      }
   }

   public static boolean isUseGlint() {
      return useGlint;
   }

   static {
      long[] var8 = new long[]{-5921558616011177920L, -4514919112463335424L, 8425602507530567743L};
      DAMAGE_SPLASH_BIT = (int)var8[1];
      DAMAGE_EFFECT_MASK = (int)var8[2];
      DAMAGE_WATER_BIT = (int)var8[0];
      customItemModelLoaderMatrix = null;
      customItemModelLoaderMatrix_2 = null;
      potionDamageValues = null;
      itemModelGenerator = new ItemModelGenerator();
      useGlint = true;
      valueMatrix = new int[0][];
   }
}
