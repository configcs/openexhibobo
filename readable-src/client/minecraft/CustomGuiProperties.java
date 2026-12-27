package client.minecraft;

import client.gui.CustomContainerGuiLoader;
import client.gui.CustomContainerType;
import client.minecraft.optifine.CustomRenderType;
import client.minecraft.optifine.CustomTextureManager;
import client.util.ReflectorField;
import client.util.StringPathUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.biome.BiomeGenBase;

public class CustomGuiProperties {
   public String guiName = null;
   public String basePath = null;
   public CustomContainerType customContainerType = null;
   public Map textureMap = null;
   public NbtTagValue nbtTagValue = null;
   public BiomeGenBase[] biomeGenBaseArray = null;
   public IntRangeList intRangeList = null;
   public Boolean boolVal = null;
   public Boolean boolVal_2 = null;
   public Boolean boolVal_3 = null;
   public Boolean boolVal_4 = null;
   public IntRangeList intRangeList_2 = null;
   public MetadataMatcher[] metadataMatcherArray = null;
   public CustomRenderType[] customRenderTypeArray = null;
   public EnumDyeColor[] enumDyeColorArray = null;
   public static final CustomRenderType[] customRenderTypeArray_2;
   public static final CustomRenderType[] customRenderTypeArray_3;
   public static final CustomRenderType[] customRenderTypeArray_4;
   public static final EnumDyeColor[] enumDyeColorArray_2;
   public static final ResourceLocation resource;
   public static final ResourceLocation resource_2;
   public static final ResourceLocation resource_3;
   public static final ResourceLocation resource_4;
   public static final ResourceLocation resource_5;
   public static final ResourceLocation resource_6;
   public static final ResourceLocation resource_7;
   public static final ResourceLocation resource_8;
   public static final ResourceLocation resource_9;
   public static final ResourceLocation resource_10;
   public static final ResourceLocation resource_11;
   public static final ResourceLocation resource_12;
   public static final ResourceLocation resource_13;

   public CustomGuiProperties(Properties var1, String var2) {
      ConnectedParser var3 = new ConnectedParser("CustomGuis");
      this.guiName = var3.getBaseName(var2);
      this.basePath = var3.getDirectory(var2);
      this.customContainerType = (CustomContainerType)var3.computeEnum(var1.getProperty("container"), CustomContainerType.values(), "container");
      this.textureMap = parseTextureMap(var1, "texture", this.customContainerType, "textures/gui/", this.basePath);
      this.nbtTagValue = var3.computeNbtTagValue("name", var1.getProperty("name"));
      this.biomeGenBaseArray = var3.computeBiomeGenBaseArray(var1.getProperty("biomes"));
      this.intRangeList = var3.computeIntRangeList(var1.getProperty("heights"));
      this.boolVal = var3.parseBooleanObject(var1.getProperty("large"));
      this.boolVal_2 = var3.parseBooleanObject(var1.getProperty("trapped"));
      this.boolVal_3 = var3.parseBooleanObject(var1.getProperty("christmas"));
      this.boolVal_4 = var3.parseBooleanObject(var1.getProperty("ender"));
      this.intRangeList_2 = var3.computeIntRangeList(var1.getProperty("levels"));
      this.metadataMatcherArray = var3.computeMetadataMatcherArray(var1.getProperty("professions"));
      CustomRenderType[] var4 = computeCustomRenderTypeArray(this.customContainerType);
      this.customRenderTypeArray = (CustomRenderType[])var3.computeEnumValueArray(var1.getProperty("variants"), var4, "variants", customRenderTypeArray_4);
      this.enumDyeColorArray = computeEnumDyeColorArray(var1.getProperty("colors"));
   }

   public static CustomRenderType[] computeCustomRenderTypeArray(CustomContainerType var0) {
      return var0 == CustomContainerType.HORSE ? customRenderTypeArray_2 : (var0 == CustomContainerType.DISPENSER ? customRenderTypeArray_3 : new CustomRenderType[0]);
   }

   public static EnumDyeColor[] computeEnumDyeColorArray(String var0) {
      if (var0 == null) {
         return null;
      } else {
         var0 = var0.toLowerCase();
         String[] var2 = Config.tokenize(var0, " ");
         EnumDyeColor[] var3 = new EnumDyeColor[var2.length];

         for(int var4 = 0; var4 < var2.length; ++var4) {
            String var5 = var2[var4];
            EnumDyeColor var6 = computeEnumDyeColor(var5);
            if (var6 == null) {
               logError("Invalid color: " + var5);
               return enumDyeColorArray_2;
            }

            var3[var4] = var6;
         }

         return var3;
      }
   }

   public static EnumDyeColor computeEnumDyeColor(String var0) {
      if (var0 == null) {
         return null;
      } else {
         EnumDyeColor[] var2 = EnumDyeColor.values();
         int var3 = 0;
         if (var3 < var2.length) {
            EnumDyeColor var4 = var2[var3];
            if (var4.getName().equals(var0)) {
               return var4;
            }

            if (var4.I().equals(var0)) {
               return var4;
            }

            ++var3;
         }

         return null;
      }
   }

   public static ResourceLocation computeResourceLocation(String var0, String var1) {
      if (var0 == null) {
         return null;
      } else {
         var0 = var0.trim();
         String var2 = CustomTextureManager.normalizeResourcePath(var0, var1);
         if (!var2.endsWith(".png")) {
            var2 = var2 + ".png";
         }

         return new ResourceLocation(var1 + "/" + var2);
      }
   }

   public static Map parseTextureMap(Properties var0, String var1, CustomContainerType var2, String var3, String var4) {
      HashMap var6 = new HashMap();
      String var7 = var0.getProperty(var1);
      if (var7 != null) {
         ResourceLocation var8 = computeResourceLocation(var2);
         ResourceLocation var9 = computeResourceLocation(var7, var4);
         if (var8 != null && var9 != null) {
            var6.put(var8, var9);
         }
      }

      String var17 = var1 + ".";
      Iterator var18 = var0.keySet().iterator();
      if (var18.hasNext()) {
         Object var10 = var18.next();
         String var11 = (String)var10;
         if (var11.startsWith(var17)) {
            String var12 = var11.substring(var17.length());
            var12 = var12.replace('\\', '/');
            var12 = StringPathUtils.stripPrefixAndSuffix(var12, "/", ".png");
            String var13 = var3 + var12 + ".png";
            String var14 = var0.getProperty(var11);
            ResourceLocation var15 = new ResourceLocation(var13);
            ResourceLocation var16 = computeResourceLocation(var14, var4);
            var6.put(var15, var16);
         }
      }

      return var6;
   }

   public static ResourceLocation computeResourceLocation(CustomContainerType var0) {
      if (var0 == null) {
         return null;
      } else {
         switch (var0.ordinal()) {
            case 0 -> {
               return resource;
            }
            case 1 -> {
               return resource_2;
            }
            case 2 -> {
               return resource_3;
            }
            case 3 -> {
               return resource_4;
            }
            case 4 -> {
               return resource_5;
            }
            case 5 -> {
               return resource_7;
            }
            case 6 -> {
               return resource_8;
            }
            case 7 -> {
               return resource_9;
            }
            case 8 -> {
               return resource_10;
            }
            case 9 -> {
               return resource_6;
            }
            case 10 -> {
               return resource_13;
            }
            case 11 -> {
               return resource_12;
            }
            case 12 -> {
               return null;
            }
            case 13 -> {
               return resource_11;
            }
            default -> {
               return null;
            }
         }
      }
   }

   public boolean isValid(String var1) {
      if (this.guiName != null && this.guiName.length() > 0) {
         if (this.basePath == null) {
            logError("No base path found: " + var1);
            return false;
         } else if (this.customContainerType == null) {
            logError("No container found: " + var1);
            return false;
         } else if (this.textureMap.isEmpty()) {
            logError("No texture found: " + var1);
            return false;
         } else if (this.metadataMatcherArray == ConnectedParser.metadataMatcherArray) {
            logError("Invalid professions or careers: " + var1);
            return false;
         } else if (this.customRenderTypeArray == customRenderTypeArray_4) {
            logError("Invalid variants: " + var1);
            return false;
         } else if (this.enumDyeColorArray == enumDyeColorArray_2) {
            logError("Invalid colors: " + var1);
            return false;
         } else {
            return true;
         }
      } else {
         logError("No name found: " + var1);
         return false;
      }
   }

   public static void logError(String var0) {
      Config.warn("[CustomGuis] " + var0);
   }

   public boolean isCustomContainerType(CustomContainerType var1, BlockPos var2, IBlockAccess var3) {
      if (this.customContainerType != var1) {
         return false;
      } else {
         if (this.biomeGenBaseArray != null) {
            BiomeGenBase var4 = var3.getBiomeGenForCoords(var2);
            if (!MatchUtils.isBiomeGenBase(var4, this.biomeGenBaseArray)) {
               return false;
            }
         }

         return this.intRangeList == null || this.intRangeList.matches(var2.getY());
      }
   }

   public boolean isCustomContainerType(CustomContainerType var1, BlockPos var2, IBlockAccess var3, GuiScreen var4) {
      if (!this.isCustomContainerType(var1, var2, var3)) {
         return false;
      } else {
         if (this.nbtTagValue != null) {
            String var5 = getStringForGuiScreen(var4);
            if (!this.nbtTagValue.matchesValue(var5)) {
               return false;
            }
         }

         switch (var1.ordinal()) {
            case 1:
               return this.isBlockPos(var2, var3);
            case 2:
            case 4:
            default:
               return true;
            case 3:
               return this.isBlockPos_2(var2, var3);
            case 5:
               return this.isBlockPos_3(var2, var3);
         }
      }
   }

   public static String getStringForGuiScreen(GuiScreen var0) {
      IWorldNameable var1 = getIWorldNameableForGuiScreen(var0);
      return var1 == null ? null : var1.getDisplayName().getUnformattedText();
   }

   public static IWorldNameable getIWorldNameableForGuiScreen(GuiScreen var0) {
      return (IWorldNameable)(var0 instanceof GuiBeacon ? computeIWorldNameable(var0, Reflector.reflectorField_25) : (var0 instanceof GuiBrewingStand ? computeIWorldNameable(var0, Reflector.reflectorField_26) : (var0 instanceof GuiChest ? computeIWorldNameable(var0, Reflector.reflectorField_27) : (var0 instanceof GuiDispenser ? ((GuiDispenser)var0).dispenserInventory : (var0 instanceof GuiEnchantment ? computeIWorldNameable(var0, Reflector.reflectorField_28) : (var0 instanceof GuiFurnace ? computeIWorldNameable(var0, Reflector.reflectorField_29) : (var0 instanceof GuiHopper ? computeIWorldNameable(var0, Reflector.reflectorField_30) : null)))))));
   }

   public static IWorldNameable computeIWorldNameable(GuiScreen var0, ReflectorField var1) {
      Object var2 = Reflector.getFieldValue(var0, var1);
      return !(var2 instanceof IWorldNameable) ? null : (IWorldNameable)var2;
   }

   public boolean isBlockPos(BlockPos var1, IBlockAccess var2) {
      TileEntity var3 = var2.getTileEntity(var1);
      if (!(var3 instanceof TileEntityBeacon var4)) {
         return false;
      } else if (this.intRangeList_2 != null) {
         NBTTagCompound var5 = new NBTTagCompound();
         var4.writeToNBT(var5);
         int var6 = var5.getInteger("Levels");
         return this.intRangeList_2.matches(var6);
      } else {
         return true;
      }
   }

   public boolean isBlockPos_2(BlockPos var1, IBlockAccess var2) {
      TileEntity var3 = var2.getTileEntity(var1);
      if (var3 instanceof TileEntityChest var5) {
         return this.isTileEntityChest(var5, var1, var2);
      } else if (var3 instanceof TileEntityEnderChest var4) {
         return this.isTileEntityEnderChest(var4, var1, var2);
      } else {
         return false;
      }
   }

   public boolean isTileEntityChest(TileEntityChest var1, BlockPos var2, IBlockAccess var3) {
      boolean var4 = var1.adjacentChestXNeg != null || var1.adjacentChestXPos != null || var1.adjacentChestZNeg != null || var1.adjacentChestZPos != null;
      boolean var5 = var1.getChestType() == 1;
      boolean var6 = CustomContainerGuiLoader.isChristmas;
      boolean var7 = false;
      return this.matches(var4, var5, var6, var7);
   }

   public boolean isTileEntityEnderChest(TileEntityEnderChest var1, BlockPos var2, IBlockAccess var3) {
      return this.matches(false, false, false, true);
   }

   public boolean matches(boolean var1, boolean var2, boolean var3, boolean var4) {
      return (this.boolVal == null || this.boolVal == var1) && (this.boolVal_2 == null || this.boolVal_2 == var2) && (this.boolVal_3 == null || this.boolVal_3 == var3) && (this.boolVal_4 == null || this.boolVal_4 == var4);
   }

   public boolean isBlockPos_3(BlockPos var1, IBlockAccess var2) {
      TileEntity var3 = var2.getTileEntity(var1);
      if (!(var3 instanceof TileEntityDispenser var4)) {
         return false;
      } else if (this.customRenderTypeArray != null) {
         CustomRenderType var5 = this.computeCustomRenderType(var4);
         return Config.contains(var5, this.customRenderTypeArray);
      } else {
         return true;
      }
   }

   public CustomRenderType computeCustomRenderType(TileEntityDispenser var1) {
      return var1 instanceof TileEntityDropper ? CustomRenderType.DROPPER : CustomRenderType.DISPENSER;
   }

   public boolean isCustomContainerType(CustomContainerType var1, Entity var2, IBlockAccess var3) {
      if (!this.isCustomContainerType(var1, var2.getPosition(), var3)) {
         return false;
      } else {
         if (this.nbtTagValue != null) {
            String var4 = var2.getName();
            if (!this.nbtTagValue.matchesValue(var4)) {
               return false;
            }
         }

         switch (var1.ordinal()) {
            case 9 -> {
               return this.isEntity_2(var2, var3);
            }
            case 10 -> {
               return this.isEntity(var2, var3);
            }
            default -> {
               return true;
            }
         }
      }
   }

   public boolean isEntity(Entity var1, IBlockAccess var2) {
      if (!(var1 instanceof EntityVillager var4)) {
         return false;
      } else if (this.metadataMatcherArray == null) {
         return true;
      } else {
         int var5 = var4.getProfession();
         int var6 = Reflector.getFieldInt(var4, Reflector.reflectorField_23, -1);
         if (var6 < 0) {
            return false;
         } else {
            boolean var7 = false;

            for(int var8 = 0; var8 < this.metadataMatcherArray.length; ++var8) {
               MetadataMatcher var9 = this.metadataMatcherArray[var8];
               if (var9.matches(var5, var6)) {
                  var7 = true;
                  break;
               }
            }

            return var7;
         }
      }
   }

   public boolean isEntity_2(Entity var1, IBlockAccess var2) {
      if (!(var1 instanceof EntityHorse var3)) {
         return false;
      } else if (this.customRenderTypeArray != null) {
         CustomRenderType var4 = this.getCustomRenderTypeForEntityHorse(var3);
         return Config.contains(var4, this.customRenderTypeArray);
      } else {
         return true;
      }
   }

   public CustomRenderType getCustomRenderTypeForEntityHorse(EntityHorse var1) {
      int var2 = var1.getHorseType();
      switch (var2) {
         case 0 -> {
            return CustomRenderType.HORSE;
         }
         case 1 -> {
            return CustomRenderType.DONKEY;
         }
         case 2 -> {
            return CustomRenderType.MULE;
         }
         default -> {
            return null;
         }
      }
   }

   public CustomContainerType getCustomContainerType() {
      return this.customContainerType;
   }

   public ResourceLocation getResourceLocationForResourceLocation(ResourceLocation var1) {
      ResourceLocation var2 = (ResourceLocation)this.textureMap.get(var1);
      return var2 == null ? var1 : var2;
   }

   public String toString() {
      String var10000 = this.guiName;
      String var10001 = String.valueOf(this.customContainerType);
      String var1 = String.valueOf(this.textureMap);
      String var2 = var10001;
      String var3 = var10000;
      return "name: " + var3 + ", container: " + var2 + ", textures: " + var1;
   }

   static {
      customRenderTypeArray_2 = new CustomRenderType[]{CustomRenderType.HORSE, CustomRenderType.DONKEY, CustomRenderType.MULE, CustomRenderType.LLAMA};
      customRenderTypeArray_3 = new CustomRenderType[]{CustomRenderType.DISPENSER, CustomRenderType.DROPPER};
      customRenderTypeArray_4 = new CustomRenderType[0];
      enumDyeColorArray_2 = new EnumDyeColor[0];
      resource = new ResourceLocation("textures/gui/container/anvil.png");
      resource_2 = new ResourceLocation("textures/gui/container/beacon.png");
      resource_3 = new ResourceLocation("textures/gui/container/brewing_stand.png");
      resource_4 = new ResourceLocation("textures/gui/container/generic_54.png");
      resource_5 = new ResourceLocation("textures/gui/container/crafting_table.png");
      resource_6 = new ResourceLocation("textures/gui/container/horse.png");
      resource_7 = new ResourceLocation("textures/gui/container/dispenser.png");
      resource_8 = new ResourceLocation("textures/gui/container/enchanting_table.png");
      resource_9 = new ResourceLocation("textures/gui/container/furnace.png");
      resource_10 = new ResourceLocation("textures/gui/container/hopper.png");
      resource_11 = new ResourceLocation("textures/gui/container/inventory.png");
      resource_12 = new ResourceLocation("textures/gui/container/shulker_box.png");
      resource_13 = new ResourceLocation("textures/gui/container/villager.png");
   }
}
