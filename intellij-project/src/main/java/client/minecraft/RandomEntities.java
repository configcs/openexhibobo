package client.minecraft;

import client.util.ReflectionUtil;
import client.util.ResourcePackUtil;
import client.util.StringPathUtils;
import client.util.WorldUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class RandomEntities {
   public static final Map propertiesMap = new HashMap();
   public static boolean isActive = false;
   public static RenderGlobal renderGlobal;
   public static final EntityDataProvider entityDataProvider;
   public static TileEntityRendererDispatcher tileEntityRendererDispatcher;
   public static final TileEntityData tileEntityData;
   public static boolean isResolving = false;
   public static final String EXT_PNG = ".png";
   public static final String EXT_PROPERTIES = ".properties";
   public static final String PREFIX_TEXTURES_ENTITY = "textures/entity/";
   public static final String PREFIX_TEXTURES_PAINTING = "textures/painting/";
   public static final String PREFIX_TEXTURES = "textures/";
   public static final String PREFIX_OPTIFINE_RANDOM = "optifine/random/";
   public static final String PREFIX_MCPATCHER_MOB = "mcpatcher/mob/";
   public static String[] textArray = new String[]{"_armor", "_eyes", "_exploding", "_shooting", "_fur", "_eyes", "_invulnerable", "_angry", "_tame", "_collar"};
   public static final String PREFIX_HORSE = "horse/";
   public static String[] textArray_2 = new String[]{"textures/entity/horse/horse_white.png", "textures/entity/horse/horse_creamy.png", "textures/entity/horse/horse_chestnut.png", "textures/entity/horse/horse_brown.png", "textures/entity/horse/horse_black.png", "textures/entity/horse/horse_gray.png", "textures/entity/horse/horse_darkbrown.png"};
   public static String[] textArray_3 = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};

   public static void updateEntity(Entity var0, World var1) {
      if (var1 != null) {
         DataWatcher var2 = var0.getDataWatcher();
         var2.t = var0.getPosition();
         var2.E = var1.getBiomeGenForCoords(var2.t);
         UUID var3 = var0.getUniqueID();
         if (var0 instanceof EntityVillager) {
            updateVillagerData(var3, (EntityVillager)var0);
         }
      }

   }

   public static void onEntityRemoved(Entity var0, World var1) {
   }

   public static void updateVillagerData(UUID var0, EntityVillager var1) {
      Entity var2 = WorldUtil.getEntityForUUID(var0);
      if (var2 instanceof EntityVillager var3) {
         int var4 = var3.getProfession();
         var1.setProfession(var4);
         int var5 = Reflector.getFieldInt(var3, Reflector.reflectorField_23, 0);
         Reflector.setFieldInt(var1, Reflector.reflectorField_23, var5);
         int var6 = Reflector.getFieldInt(var3, Reflector.reflectorField_24, 0);
         Reflector.setFieldInt(var1, Reflector.reflectorField_24, var6);
      }

   }

   public static void onWorldChanged(World var0, World var1) {
      if (var1 != null) {
         List var3 = var1.getLoadedEntityList();

         for(int var4 = 0; var4 < var3.size(); ++var4) {
            Entity var5 = (Entity)var3.get(var4);
            updateEntity(var5, var1);
         }
      }

      entityDataProvider.setEntity((Entity)null);
      tileEntityData.setTileEntity((TileEntity)null);
   }

   public static ResourceLocation getResourceLocationForResourceLocation(ResourceLocation var0) {
      if (!isActive) {
         return var0;
      } else if (isResolving) {
         return var0;
      } else {
         ResourceLocation var5;
         try {
            isResolving = true;
            IRandomEntity var2 = getIRandomEntity();
            if (var2 == null) {
               ResourceLocation var1 = var0;
               return var1;
            }

            String var3 = var0.getResourcePath();
            if (var3.startsWith("horse/")) {
               var3 = resolveHorseTexture(var3, "horse/".length());
            }

            if (var3.startsWith("textures/entity/") || var3.startsWith("textures/painting/")) {
               RandomEntityProperties var4 = (RandomEntityProperties)propertiesMap.get(var3);
               if (var4 == null) {
                  ResourceLocation var11 = var0;
                  return var11;
               }

               var5 = var4.computeResourceLocation(var0, var2);
               ResourceLocation var6 = var5;
               return var6;
            }

            var5 = var0;
         } finally {
            isResolving = false;
         }

         return var5;
      }
   }

   public static String resolveHorseTexture(String var0, int var1) {
      if (textArray_2 != null && textArray_3 != null) {
         int var3 = 0;
         if (var3 < textArray_3.length) {
            String var4 = textArray_3[var3];
            if (var0.startsWith(var4, var1)) {
               return textArray_2[var3];
            }

            ++var3;
         }

         return var0;
      } else {
         return var0;
      }
   }

   public static IRandomEntity getIRandomEntity() {
      if (renderGlobal.renderedEntity != null) {
         entityDataProvider.setEntity(renderGlobal.renderedEntity);
         return entityDataProvider;
      } else {
         if (tileEntityRendererDispatcher.t != null) {
            TileEntity var0 = tileEntityRendererDispatcher.t;
            if (var0.getWorld() != null) {
               tileEntityData.setTileEntity(var0);
               return tileEntityData;
            }
         }

         return null;
      }
   }

   public static RandomEntityProperties computeRandomEntityProperties(ResourceLocation var0, boolean var1) {
      String var2 = var0.getResourcePath();
      ResourceLocation var3 = computeResourceLocation(var0, var1);
      if (var3 != null) {
         RandomEntityProperties var4 = computeRandomEntityProperties(var3, var0);
         if (var4 != null) {
            return var4;
         }
      }

      ResourceLocation[] var5 = computeResourceArray(var0, var1);
      return var5 == null ? null : new RandomEntityProperties(var2, var5);
   }

   public static RandomEntityProperties computeRandomEntityProperties(ResourceLocation var0, ResourceLocation var1) {
      try {
         String var2 = var0.getResourcePath();
         String var10000 = var1.getResourcePath();
         logInfo(var10000 + ", properties: " + var2);
         InputStream var3 = Config.getResourceStream(var0);
         if (var3 == null) {
            logError("Properties not found: " + var2);
            return null;
         } else {
            OrderedProperties var4 = new OrderedProperties();
            ((Properties)var4).load(var3);
            var3.close();
            RandomEntityProperties var5 = new RandomEntityProperties(var4, var2, var1);
            return !var5.isValid(var2) ? null : var5;
         }
      } catch (FileNotFoundException var6) {
         logError("File not found: " + var1.getResourcePath());
         return null;
      } catch (IOException var7) {
         var7.printStackTrace();
         return null;
      }
   }

   public static ResourceLocation computeResourceLocation(ResourceLocation var0, boolean var1) {
      ResourceLocation var2 = computeResourceLocation_2(var0, var1);
      if (var2 == null) {
         return null;
      } else {
         String var3 = var2.C();
         String var4 = var2.getResourcePath();
         String var5 = StringPathUtils.removeSuffix(var4, ".png");
         String var6 = var5 + ".properties";
         ResourceLocation var7 = new ResourceLocation(var3, var6);
         if (Config.hasResource(var7)) {
            return var7;
         } else {
            String var8 = stripVariantSuffix(var5);
            if (var8 == null) {
               return null;
            } else {
               ResourceLocation var9 = new ResourceLocation(var3, var8 + ".properties");
               return Config.hasResource(var9) ? var9 : null;
            }
         }
      }
   }

   public static ResourceLocation computeResourceLocation_2(ResourceLocation var0, boolean var1) {
      String var2 = var0.C();
      String var3 = var0.getResourcePath();
      String var4 = "textures/";
      String var5 = "optifine/random/";
      if (var1) {
         var4 = "textures/entity/";
         var5 = "mcpatcher/mob/";
      }

      if (!var3.startsWith(var4)) {
         return null;
      } else {
         String var6 = StringPathUtils.replacePrefix(var3, var4, var5);
         return new ResourceLocation(var2, var6);
      }
   }

   public static String toVanillaTexturePath(String var0) {
      return var0.startsWith("optifine/random/") ? StringPathUtils.replacePrefix(var0, "optifine/random/", "textures/") : (var0.startsWith("mcpatcher/mob/") ? StringPathUtils.replacePrefix(var0, "mcpatcher/mob/", "textures/entity/") : null);
   }

   public static ResourceLocation computeResourceLocation(ResourceLocation var0, int var1) {
      if (var0 == null) {
         return null;
      } else {
         String var2 = var0.getResourcePath();
         int var3 = var2.lastIndexOf(46);
         if (var3 < 0) {
            return null;
         } else {
            String var4 = var2.substring(0, var3);
            String var5 = var2.substring(var3);
            String var6 = var4 + var1 + var5;
            ResourceLocation var7 = new ResourceLocation(var0.C(), var6);
            return var7;
         }
      }
   }

   public static String stripVariantSuffix(String var0) {
      for(int var2 = 0; var2 < textArray.length; ++var2) {
         String var3 = textArray[var2];
         if (var0.endsWith(var3)) {
            String var4 = StringPathUtils.removeSuffix(var0, var3);
            return var4;
         }
      }

      return null;
   }

   public static ResourceLocation[] computeResourceArray(ResourceLocation var0, boolean var1) {
      ArrayList var3 = new ArrayList();
      var3.add(var0);
      ResourceLocation var4 = computeResourceLocation_2(var0, var1);
      if (var4 == null) {
         return null;
      } else {
         int var5 = 1;
         if (var5 < var3.size() + 10) {
            int var6 = var5 + 1;
            ResourceLocation var7 = computeResourceLocation(var4, var6);
            if (Config.hasResource(var7)) {
               var3.add(var7);
            }

            ++var5;
         }

         if (var3.size() <= 1) {
            return null;
         } else {
            ResourceLocation[] var9 = (ResourceLocation[])var3.toArray(new ResourceLocation[var3.size()]);
            String var10000 = var0.getResourcePath();
            logInfo(var10000 + ", variants: " + var9.length);
            return var9;
         }
      }
   }

   public static void reload() {
      propertiesMap.clear();
      isActive = false;
      if (Config.isRandomEntities()) {
         loadProperties();
      }

   }

   public static void loadProperties() {
      renderGlobal = Config.getRenderGlobal();
      tileEntityRendererDispatcher = TileEntityRendererDispatcher.instance;
      String[] var1 = new String[]{"optifine/random/", "mcpatcher/mob/"};
      String[] var2 = new String[]{".png", ".properties"};
      String[] var3 = ResourcePackUtil.computeTextArray(var1, var2);
      HashSet var4 = new HashSet();
      int var5 = 0;
      if (var5 < var3.length) {
         String var6 = var3[var5];
         var6 = StringPathUtils.removeSuffixes(var6, var2);
         var6 = StringPathUtils.trimTrailing(var6, "0123456789");
         var6 = var6 + ".png";
         String var7 = toVanillaTexturePath(var6);
         if (!var4.contains(var7)) {
            var4.add(var7);
            ResourceLocation var8 = new ResourceLocation(var7);
            if (Config.hasResource(var8)) {
               RandomEntityProperties var9 = (RandomEntityProperties)propertiesMap.get(var7);
               if (var9 == null) {
                  var9 = computeRandomEntityProperties(var8, false);
                  if (var9 == null) {
                     var9 = computeRandomEntityProperties(var8, true);
                  }

                  if (var9 != null) {
                     propertiesMap.put(var7, var9);
                  }
               }
            }
         }

         ++var5;
      }

      isActive = !propertiesMap.isEmpty();
   }

   public static void logInfo(String var0) {
      Config.info("RandomEntities: " + var0);
   }

   public static void logError(String var0) {
      Config.warn("RandomEntities: " + var0);
   }

   static {
      isActive = false;
      entityDataProvider = new EntityDataProvider();
      tileEntityData = new TileEntityData();
      isResolving = false;
      textArray = new String[]{"_armor", "_eyes", "_exploding", "_shooting", "_fur", "_eyes", "_invulnerable", "_angry", "_tame", "_collar"};
      textArray_2 = (String[])ReflectionUtil.getFieldValueAt((Object)null, EntityHorse.class, String[].class, 2);
      textArray_3 = (String[])ReflectionUtil.getFieldValueAt((Object)null, EntityHorse.class, String[].class, 3);
   }
}
