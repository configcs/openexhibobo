package client.minecraft;

import client.util.EntityOcclusionTracker;
import client.util.ResourceLocationResolver;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class DynamicLights {
   public static final DynamicLightMap dynamicLightMap = new DynamicLightMap();
   public static final Map entityLightLevels = new HashMap();
   public static final Map itemLightLevels = new HashMap();
   public static long lastReloadTime = 0L;
   public static final double MAX_LIGHT_DISTANCE = (double)7.5F;
   public static final double MAX_LIGHT_DISTANCE_SQ = (double)56.25F;
   public static final int LIGHT_LEVEL_FULL = 15;
   public static final int LIGHT_LEVEL_BURNING = 15;
   public static final int LIGHT_LEVEL_BLAZE = 10;
   public static final int LIGHT_LEVEL_MAGMA_CUBE = 8;
   public static final int LIGHT_LEVEL_MAGMA_CUBE_HOT = 13;
   public static final int LIGHT_LEVEL_ITEM = 8;
   public static final int LIGHT_LEVEL_ITEM_GLOW = 8;
   public static boolean isConfigLoaded = false;
   public static final long RELOAD_INTERVAL_MS = 50L;

   public static void onEntityAdded(Entity var0, RenderGlobal var1) {
   }

   public static void onEntityRemoved(Entity var0, RenderGlobal var1) {
      synchronized(dynamicLightMap) {
         EntityOcclusionTracker var3 = dynamicLightMap.computeEntityOcclusionTracker(var0.getEntityId());
         if (var3 != null) {
            var3.processRenderGlobal_2(var1);
         }

      }
   }

   public static void processRenderGlobal(RenderGlobal var0) {
      long var2 = System.currentTimeMillis();
      if (var2 >= lastReloadTime + RELOAD_INTERVAL_MS) {
         lastReloadTime = var2;
         if (!isConfigLoaded) {
            reloadProperties();
         }

         synchronized(dynamicLightMap) {
            processRenderGlobal_2(var0);
            if (dynamicLightMap.size() > 0) {
               List var5 = dynamicLightMap.getTrackers();

               for(int var6 = 0; var6 < var5.size(); ++var6) {
                  EntityOcclusionTracker var7 = (EntityOcclusionTracker)var5.get(var6);
                  var7.processRenderGlobal(var0);
               }
            }
         }
      }

   }

   public static void reloadProperties() {
      isConfigLoaded = true;
      entityLightLevels.clear();
      itemLightLevels.clear();
      String[] var1 = ReflectorForge.getTextArray();

      for(int var2 = 0; var2 < var1.length; ++var2) {
         String var3 = var1[var2];

         try {
            ResourceLocation var4 = new ResourceLocation(var3, "optifine/dynamic_lights.properties");
            InputStream var5 = Config.getResourceStream(var4);
            loadProperties(var5, var4.toString(), var3);
         } catch (IOException var6) {
         }
      }

      if (entityLightLevels.size() > 0) {
         Config.info("DynamicLights entities: " + entityLightLevels.size());
      }

      if (itemLightLevels.size() > 0) {
         Config.info("DynamicLights items: " + itemLightLevels.size());
      }

   }

   public static void loadProperties(InputStream var0, String var1, String var2) {
      if (var0 != null) {
         try {
            OrderedProperties var3 = new OrderedProperties();
            ((Properties)var3).load(var0);
            var0.close();
            Config.info("DynamicLights: Parsing " + var1);
            ConnectedParser var4 = new ConnectedParser("DynamicLights");
            parseEntries(((Properties)var3).getProperty("entities"), entityLightLevels, new EntityClassResolver(), var4, var1, var2);
            parseEntries(((Properties)var3).getProperty("items"), itemLightLevels, new ItemResolver(), var4, var1, var2);
         } catch (IOException var5) {
            Config.warn("DynamicLights: Error reading " + var1);
         }
      }

   }

   public static void parseEntries(String var0, Map var1, ResourceLocationResolver var2, ConnectedParser var3, String var4, String var5) {
      if (var0 != null) {
         String[] var7 = Config.tokenize(var0, " ");
         int var8 = 0;
         if (var8 < var7.length) {
            String var9 = var7[var8];
            String[] var10 = Config.tokenize(var9, ":");
            if (var10.length != 2) {
               var3.logError("Invalid entry: " + var9 + ", in:" + var4);
            }

            String var11 = var10[0];
            String var12 = var10[1];
            String var13 = var5 + ":" + var11;
            ResourceLocation var14 = new ResourceLocation(var13);
            Object var15 = var2.getObjectForResourceLocation(var14);
            if (var15 == null) {
               var3.logError("Object not found: " + var13);
            }

            int var16 = var3.parseInt(var12, -1);
            if (var16 >= 0 && var16 <= 15) {
               var1.put(var15, new Integer(var16));
            }

            var3.logError("Invalid light level: " + var9);
            ++var8;
         }
      }

   }

   public static void processRenderGlobal_2(RenderGlobal var0) {
      WorldClient var2 = var0.getWorldClient();
      if (var2 != null) {
         Iterator var3 = ((World)var2).getLoadedEntityList().iterator();
         if (var3.hasNext()) {
            Entity var4 = (Entity)var3.next();
            int var5 = getIntForEntity(var4);
            if (var5 > 0) {
               int var6 = var4.getEntityId();
               EntityOcclusionTracker var7 = dynamicLightMap.computeEntityOcclusionTracker_2(var6);
               if (var7 == null) {
                  var7 = new EntityOcclusionTracker(var4);
                  dynamicLightMap.computeEntityOcclusionTracker(var6, var7);
               }
            }

            int var8 = var4.getEntityId();
            EntityOcclusionTracker var10 = dynamicLightMap.computeEntityOcclusionTracker(var8);
            if (var10 != null) {
               var10.processRenderGlobal_2(var0);
            }
         }
      }

   }

   public static int combineBlockLight(BlockPos var0, int var1) {
      double var2 = getDoubleForBlockPos(var0);
      var1 = combineLightValue(var2, var1);
      return var1;
   }

   public static int combineEntityLight(Entity var0, int var1) {
      double var2 = (double)getIntForEntity(var0);
      var1 = combineLightValue(var2, var1);
      return var1;
   }

   public static int combineLightValue(double var0, int var2) {
      if (var0 > (double)0.0F) {
         int var3 = (int)(var0 * (double)16.0F);
         int var4 = var2 & 255;
         if (var3 > var4) {
            var2 &= -256;
            var2 |= var3;
         }
      }

      return var2;
   }

   public static double getDoubleForBlockPos(BlockPos var0) {
      double var2 = (double)0.0F;
      synchronized(dynamicLightMap) {
         List var5 = dynamicLightMap.getTrackers();
         int var6 = var5.size();
         int var7 = 0;
         if (var7 < var6) {
            EntityOcclusionTracker var8 = (EntityOcclusionTracker)var5.get(var7);
            int var9 = var8.getLightLevel();
            if (var9 > 0) {
               double var10 = var8.getVal_2();
               double var12 = var8.getVal_3();
               double var14 = var8.getVal_4();
               double var16 = (double)var0.getX() - var10;
               double var18 = (double)var0.getY() - var12;
               double var20 = (double)var0.getZ() - var14;
               double var22 = var16 * var16 + var18 * var18 + var20 * var20;
               if (var8.isInWater() && !Config.isClearWater()) {
                  var9 = Config.clamp(var9 - 2, 0, 15);
                  var22 *= (double)2.0F;
               }

               if (var22 <= (double)56.25F) {
                  double var24 = Math.sqrt(var22);
                  double var26 = (double)1.0F - var24 / (double)7.5F;
                  double var28 = var26 * (double)var9;
                  if (var28 > var2) {
                     var2 = var28;
                  }
               }
            }

            ++var7;
         }
      }

      double var4 = Config.clamp(var2, (double)0.0F, (double)15.0F);
      return var4;
   }

   public static int getIntForItemStack(ItemStack var0) {
      if (var0 == null) {
         return 0;
      } else {
         Item var1 = var0.getItem();
         if (var1 instanceof ItemBlock) {
            ItemBlock var2 = (ItemBlock)var1;
            Block var3 = var2.getBlock();
            if (var3 != null) {
               return var3.getLightValue();
            }
         }

         if (var1 == Items.lava_bucket) {
            return Blocks.lava.getLightValue();
         } else if (var1 != Items.blaze_rod && var1 != Items.blaze_powder) {
            if (var1 == Items.glowstone_dust) {
               return 8;
            } else if (var1 == Items.prismarine_crystals) {
               return 8;
            } else if (var1 == Items.magma_cream) {
               return 8;
            } else if (var1 == Items.nether_star) {
               return Blocks.beacon.getLightValue() / 2;
            } else {
               if (!itemLightLevels.isEmpty()) {
                  Integer var4 = (Integer)itemLightLevels.get(var1);
                  if (var4 != null) {
                     return var4;
                  }
               }

               return 0;
            }
         } else {
            return 10;
         }
      }
   }

   public static int getIntForEntity(Entity var0) {
      if (var0 == Config.getMinecraft().getRenderViewEntity() && !Config.isDynamicLightsActive()) {
         return 0;
      } else {
         if (var0 instanceof EntityPlayer) {
            EntityPlayer var1 = (EntityPlayer)var0;
            if (var1.isSpectator()) {
               return 0;
            }
         }

         if (var0.isBurning()) {
            return 15;
         } else {
            if (!entityLightLevels.isEmpty()) {
               Integer var6 = (Integer)entityLightLevels.get(var0.getClass());
               if (var6 != null) {
                  return var6;
               }
            }

            if (var0 instanceof EntityFireball) {
               return 15;
            } else if (var0 instanceof EntityTNTPrimed) {
               return 15;
            } else if (var0 instanceof EntityBlaze) {
               EntityBlaze var11 = (EntityBlaze)var0;
               return var11.t() ? 15 : 10;
            } else if (var0 instanceof EntityMagmaCube) {
               EntityMagmaCube var10 = (EntityMagmaCube)var0;
               return (double)var10.squishFactor > 0.6 ? 13 : 8;
            } else {
               if (var0 instanceof EntityCreeper) {
                  EntityCreeper var7 = (EntityCreeper)var0;
                  if ((double)var7.getCreeperFlashIntensity(0.0F) > 0.001) {
                     return 15;
                  }
               }

               if (var0 instanceof EntityLivingBase) {
                  EntityLivingBase var9 = (EntityLivingBase)var0;
                  ItemStack var12 = var9.getHeldItem();
                  int var3 = getIntForItemStack(var12);
                  ItemStack var4 = var9.getEquipmentInSlot(4);
                  int var5 = getIntForItemStack(var4);
                  return Math.max(var3, var5);
               } else if (var0 instanceof EntityItem) {
                  EntityItem var8 = (EntityItem)var0;
                  ItemStack var2 = getItemStackForEntityItem(var8);
                  return getIntForItemStack(var2);
               } else {
                  return 0;
               }
            }
         }
      }
   }

   public static void processRenderGlobal_3(RenderGlobal var0) {
      synchronized(dynamicLightMap) {
         List var3 = dynamicLightMap.getTrackers();
         int var4 = 0;
         if (var4 < var3.size()) {
            EntityOcclusionTracker var5 = (EntityOcclusionTracker)var3.get(var4);
            var5.processRenderGlobal_2(var0);
            ++var4;
         }

         dynamicLightMap.clear();
      }
   }

   public static void clearLightMap() {
      synchronized(dynamicLightMap) {
         dynamicLightMap.clear();
      }
   }

   public static int getLightCount() {
      synchronized(dynamicLightMap) {
         return dynamicLightMap.size();
      }
   }

   public static ItemStack getItemStackForEntityItem(EntityItem var0) {
      ItemStack var1 = var0.getDataWatcher().getWatchableObjectItemStack(10);
      return var1;
   }

   static {
      lastReloadTime = 0L;
   }
}
