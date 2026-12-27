package client.gui;

import client.minecraft.ClientPlayerController;
import client.minecraft.CustomGuiProperties;
import client.minecraft.OrderedProperties;
import client.util.ResourcePackUtil;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.entity.Entity;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

public class CustomContainerGuiLoader {
   public static final Minecraft mc = Config.getMinecraft();
   public static final ClientPlayerController clientPlayerController = null;
   public static CustomGuiProperties[][] customGuiPropertiesMatrix = null;
   public static boolean isChristmas = true;

   public static ResourceLocation getResourceLocationForResourceLocation(ResourceLocation var0) {
      if (customGuiPropertiesMatrix == null) {
         return var0;
      } else {
         GuiScreen var1 = mc.currentScreen;
         if (!(var1 instanceof GuiContainer)) {
            return var0;
         } else if (var0.C().equals("minecraft") && var0.getResourcePath().startsWith("textures/gui/")) {
            if (clientPlayerController == null) {
               return var0;
            } else {
               WorldClient var2 = mc.theWorld;
               if (var2 == null) {
                  return var0;
               } else if (var1 instanceof GuiContainerCreative) {
                  return computeResourceLocation(CustomContainerType.CREATIVE, mc.thePlayer.getPosition(), var2, var0, var1);
               } else if (var1 instanceof GuiInventory) {
                  return computeResourceLocation(CustomContainerType.INVENTORY, mc.thePlayer.getPosition(), var2, var0, var1);
               } else {
                  BlockPos var3 = clientPlayerController.getBlockPos();
                  if (var3 != null) {
                     if (var1 instanceof GuiRepair) {
                        return computeResourceLocation(CustomContainerType.ANVIL, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiBeacon) {
                        return computeResourceLocation(CustomContainerType.BEACON, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiBrewingStand) {
                        return computeResourceLocation(CustomContainerType.BREWING_STAND, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiChest) {
                        return computeResourceLocation(CustomContainerType.CHEST, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiCrafting) {
                        return computeResourceLocation(CustomContainerType.CRAFTING, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiDispenser) {
                        return computeResourceLocation(CustomContainerType.DISPENSER, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiEnchantment) {
                        return computeResourceLocation(CustomContainerType.ENCHANTMENT, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiFurnace) {
                        return computeResourceLocation(CustomContainerType.FURNACE, var3, var2, var0, var1);
                     }

                     if (var1 instanceof GuiHopper) {
                        return computeResourceLocation(CustomContainerType.HOPPER, var3, var2, var0, var1);
                     }
                  }

                  Entity var4 = clientPlayerController.getEntity();
                  if (var4 != null) {
                     if (var1 instanceof GuiScreenHorseInventory) {
                        return computeResourceLocation(CustomContainerType.HORSE, var4, var2, var0);
                     }

                     if (var1 instanceof GuiMerchant) {
                        return computeResourceLocation(CustomContainerType.VILLAGER, var4, var2, var0);
                     }
                  }

                  return var0;
               }
            }
         } else {
            return var0;
         }
      }
   }

   public static ResourceLocation computeResourceLocation(CustomContainerType var0, BlockPos var1, IBlockAccess var2, ResourceLocation var3, GuiScreen var4) {
      CustomGuiProperties[] var6 = customGuiPropertiesMatrix[var0.ordinal()];
      if (var6 == null) {
         return var3;
      } else {
         for(int var7 = 0; var7 < var6.length; ++var7) {
            CustomGuiProperties var8 = var6[var7];
            if (var8.isCustomContainerType(var0, var1, var2, var4)) {
               return var8.getResourceLocationForResourceLocation(var3);
            }
         }

         return var3;
      }
   }

   public static ResourceLocation computeResourceLocation(CustomContainerType var0, Entity var1, IBlockAccess var2, ResourceLocation var3) {
      CustomGuiProperties[] var5 = customGuiPropertiesMatrix[var0.ordinal()];
      if (var5 == null) {
         return var3;
      } else {
         for(int var6 = 0; var6 < var5.length; ++var6) {
            CustomGuiProperties var7 = var5[var6];
            if (var7.isCustomContainerType(var0, var1, var2)) {
               return var7.getResourceLocationForResourceLocation(var3);
            }
         }

         return var3;
      }
   }

   public static void reload() {
      customGuiPropertiesMatrix = null;
      if (Config.isCustomGuis()) {
         ArrayList var1 = new ArrayList();
         IResourcePack[] var2 = Config.getResourcePacks();

         for(int var3 = var2.length - 1; var3 >= 0; --var3) {
            IResourcePack var4 = var2[var3];
            loadFromResourcePack(var4, var1);
         }

         customGuiPropertiesMatrix = getCustomGuiPropertiesMatrixForList(var1);
      }

   }

   public static CustomGuiProperties[][] getCustomGuiPropertiesMatrixForList(List var0) {
      if (var0.isEmpty()) {
         return null;
      } else {
         CustomGuiProperties[][] var2 = new CustomGuiProperties[CustomContainerType.VALUES.length][];

         for(int var3 = 0; var3 < var2.length; ++var3) {
            if (var0.size() > var3) {
               List var4 = (List)var0.get(var3);
               if (var4 != null) {
                  CustomGuiProperties[] var5 = (CustomGuiProperties[])var4.toArray(new CustomGuiProperties[var4.size()]);
                  var2[var3] = var5;
               }
            }
         }

         return var2;
      }
   }

   public static void loadFromResourcePack(IResourcePack var0, List var1) {
      String[] var3 = ResourcePackUtil.computeTextArray((IResourcePack)var0, (String)"optifine/gui/container/", (String)".properties", (String[])null);
      Arrays.sort(var3);

      for(int var4 = 0; var4 < var3.length; ++var4) {
         String var5 = var3[var4];
         Config.info("CustomGuis: " + var5);

         try {
            ResourceLocation var6 = new ResourceLocation(var5);
            InputStream var7 = var0.getInputStream(var6);
            if (var7 == null) {
               Config.warn("CustomGuis file not found: " + var5);
            } else {
               OrderedProperties var8 = new OrderedProperties();
               ((Properties)var8).load(var7);
               var7.close();
               CustomGuiProperties var9 = new CustomGuiProperties(var8, var5);
               if (var9.isValid(var5)) {
                  addCustomGuiProperties(var9, var1);
               }
            }
         } catch (FileNotFoundException var10) {
            Config.warn("CustomGuis file not found: " + var5);
         } catch (Exception var11) {
            var11.printStackTrace();
         }
      }

   }

   public static void addCustomGuiProperties(CustomGuiProperties var0, List var1) {
      if (var0.getCustomContainerType() == null) {
         log("Invalid container: " + String.valueOf(var0.getCustomContainerType()));
      } else {
         int var3 = var0.getCustomContainerType().ordinal();

         while(var1.size() <= var3) {
            var1.add((Object)null);
         }

         Object var4 = (List)var1.get(var3);
         if (var4 == null) {
            var4 = new ArrayList();
            var1.set(var3, var4);
         }

         ((List)var4).add(var0);
      }

   }

   public static ClientPlayerController getClientPlayerController() {
      return clientPlayerController;
   }

   public static void updatePlayerController(ClientPlayerController var0) {
   }

   public static boolean isChristmasTime() {
      Calendar var0 = Calendar.getInstance();
      return var0.get(2) + 1 == 12 && var0.get(5) >= 24 && var0.get(5) <= 26;
   }

   public static void log(String var0) {
      Config.warn("[CustomGuis] " + var0);
   }

   static {
      isChristmas = isChristmasTime();
   }
}
