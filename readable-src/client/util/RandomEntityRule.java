package client.util;

import client.minecraft.ConnectedParser;
import client.minecraft.EntityDataProvider;
import client.minecraft.IRandomEntity;
import client.minecraft.IntRangeList;
import client.minecraft.MatchUtils;
import client.minecraft.MetadataMatcher;
import client.minecraft.NbtTagValue;
import client.minecraft.RandomEntities;
import client.minecraft.RangeInt;
import client.minecraft.Reflector;
import client.minecraft.optifine.WeatherType;
import java.util.Properties;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class RandomEntityRule {
   public String path = null;
   public ResourceLocation resource = null;
   public final int variant;
   public int[] valueArray = null;
   public ResourceLocation[] resourceArray = null;
   public int[] valueArray_2 = null;
   public BiomeGenBase[] biomeGenBaseArray = null;
   public IntRangeList intRangeList = null;
   public IntRangeList intRangeList_2 = null;
   public boolean healthPercent = false;
   public NbtTagValue nbtTagValue = null;
   public int[] valueArray_3 = null;
   public int weightsSum = 1;
   public MetadataMatcher[] metadataMatcherArray = null;
   public EnumDyeColor[] enumDyeColorArray = null;
   public Boolean boolVal = null;
   public IntRangeList intRangeList_3 = null;
   public IntRangeList intRangeList_4 = null;
   public WeatherType[] weatherTypeArray = null;

   public RandomEntityRule(Properties var1, String var2, ResourceLocation var3, int var4, String var5, ConnectedParser var6) {
      this.path = var2;
      this.resource = var3;
      this.variant = var4;
      this.valueArray = var6.computeValueArray_2(var5);
      this.valueArray_2 = var6.computeValueArray_2(var1.getProperty("weights." + var4));
      this.biomeGenBaseArray = var6.computeBiomeGenBaseArray(var1.getProperty("biomes." + var4));
      this.intRangeList = var6.computeIntRangeList(var1.getProperty("heights." + var4));
      if (this.intRangeList == null) {
         this.intRangeList = this.computeIntRangeList(var1, var4);
      }

      String var7 = var1.getProperty("health." + var4);
      if (var7 != null) {
         this.healthPercent = var7.contains("%");
         var7 = var7.replace("%", "");
         this.intRangeList_2 = var6.computeIntRangeList(var7);
      }

      this.nbtTagValue = var6.computeNbtTagValue("name", var1.getProperty("name." + var4));
      this.metadataMatcherArray = var6.computeMetadataMatcherArray(var1.getProperty("professions." + var4));
      this.enumDyeColorArray = var6.computeEnumDyeColorArray(var1.getProperty("collarColors." + var4), "collar color", ConnectedParser.enumDyeColorArray);
      this.boolVal = var6.parseBooleanObject(var1.getProperty("baby." + var4));
      this.intRangeList_3 = var6.computeIntRangeList(var1.getProperty("moonPhase." + var4));
      this.intRangeList_4 = var6.computeIntRangeList(var1.getProperty("dayTime." + var4));
      this.weatherTypeArray = var6.computeWeatherTypeArray(var1.getProperty("weather." + var4), "weather." + var4, (WeatherType[])null);
   }

   public IntRangeList computeIntRangeList(Properties var1, int var2) {
      String var3 = var1.getProperty("minHeight." + var2);
      String var4 = var1.getProperty("maxHeight." + var2);
      if (var3 == null && var4 == null) {
         return null;
      } else {
         int var5 = 0;
         if (var3 != null) {
            var5 = Config.parseInt(var3, -1);
            if (var5 < 0) {
               Config.warn("Invalid minHeight: " + var3);
               return null;
            }
         }

         int var6 = 256;
         if (var4 != null) {
            var6 = Config.parseInt(var4, -1);
            if (var6 < 0) {
               Config.warn("Invalid maxHeight: " + var4);
               return null;
            }
         }

         if (var6 < 0) {
            Config.warn("Invalid minHeight, maxHeight: " + var3 + ", " + var4);
            return null;
         } else {
            IntRangeList var7 = new IntRangeList();
            var7.processRangeInt(new RangeInt(var5, var6));
            return var7;
         }
      }
   }

   public boolean isValid(String var1) {
      if (this.valueArray != null && this.valueArray.length != 0) {
         if (this.resourceArray != null) {
            return true;
         } else {
            this.resourceArray = new ResourceLocation[this.valueArray.length];
            boolean var3 = this.path.startsWith("mcpatcher/mob/");
            ResourceLocation var4 = RandomEntities.computeResourceLocation_2(this.resource, var3);
            if (var4 == null) {
               Config.warn("Invalid path: " + this.resource.getResourcePath());
               return false;
            } else {
               for(int var5 = 0; var5 < this.resourceArray.length; ++var5) {
                  int var6 = this.valueArray[var5];
                  if (var6 <= 1) {
                     this.resourceArray[var5] = this.resource;
                  } else {
                     ResourceLocation var7 = RandomEntities.computeResourceLocation(var4, var6);
                     if (var7 == null) {
                        Config.warn("Invalid path: " + this.resource.getResourcePath());
                        return false;
                     }

                     if (!Config.hasResource(var7)) {
                        Config.warn("Texture not found: " + var7.getResourcePath());
                        return false;
                     }

                     this.resourceArray[var5] = var7;
                  }
               }

               if (this.valueArray_2 != null) {
                  if (this.valueArray_2.length > this.resourceArray.length) {
                     Config.warn("More weights defined than skins, trimming weights: " + var1);
                     int[] var8 = new int[this.resourceArray.length];
                     System.arraycopy(this.valueArray_2, 0, var8, 0, var8.length);
                     this.valueArray_2 = var8;
                  }

                  if (this.valueArray_2.length < this.resourceArray.length) {
                     Config.warn("Less weights defined than skins, expanding weights: " + var1);
                     int[] var9 = new int[this.resourceArray.length];
                     System.arraycopy(this.valueArray_2, 0, var9, 0, this.valueArray_2.length);
                     int var11 = MathUtils.average(this.valueArray_2);

                     for(int var13 = this.valueArray_2.length; var13 < var9.length; ++var13) {
                        var9[var13] = var11;
                     }

                     this.valueArray_2 = var9;
                  }

                  this.valueArray_3 = new int[this.valueArray_2.length];
                  int var10 = 0;

                  for(int var12 = 0; var12 < this.valueArray_2.length; ++var12) {
                     if (this.valueArray_2[var12] < 0) {
                        Config.warn("Invalid weight: " + this.valueArray_2[var12]);
                        return false;
                     }

                     var10 += this.valueArray_2[var12];
                     this.valueArray_3[var12] = var10;
                  }

                  this.weightsSum = var10;
                  if (this.weightsSum <= 0) {
                     Config.warn("Invalid sum of all weights: " + var10);
                     this.weightsSum = 1;
                  }
               }

               if (this.metadataMatcherArray == ConnectedParser.metadataMatcherArray) {
                  Config.warn("Invalid professions or careers: " + var1);
                  return false;
               } else if (this.enumDyeColorArray == ConnectedParser.enumDyeColorArray) {
                  Config.warn("Invalid collar colors: " + var1);
                  return false;
               } else {
                  return true;
               }
            }
         }
      } else {
         Config.warn("Invalid skins for rule: " + this.variant);
         return false;
      }
   }

   public boolean isIRandomEntity(IRandomEntity var1) {
      if (this.biomeGenBaseArray != null && !MatchUtils.isBiomeGenBase(var1.getBiomeGenBase(), this.biomeGenBaseArray)) {
         return false;
      } else {
         if (this.intRangeList != null) {
            BlockPos var3 = var1.getBlockPos();
            if (var3 != null && !this.intRangeList.matches(var3.getY())) {
               return false;
            }
         }

         if (this.intRangeList_2 != null) {
            int var11 = var1.getHealth();
            if (this.healthPercent) {
               int var4 = var1.getMaxHealth();
               if (var4 > 0) {
                  var11 = (int)((double)(var11 * 100) / (double)var4);
               }
            }

            if (!this.intRangeList_2.matches(var11)) {
               return false;
            }
         }

         if (this.nbtTagValue != null) {
            String var12 = var1.getName();
            if (!this.nbtTagValue.matchesValue(var12)) {
               return false;
            }
         }

         if (this.metadataMatcherArray != null && var1 instanceof EntityDataProvider) {
            EntityDataProvider var13 = (EntityDataProvider)var1;
            Entity var19 = var13.getEntity();
            if (var19 instanceof EntityVillager) {
               EntityVillager var5 = (EntityVillager)var19;
               int var6 = var5.getProfession();
               int var7 = Reflector.getFieldInt(var5, Reflector.reflectorField_23, -1);
               if (var6 < 0 || var7 < 0) {
                  return false;
               }

               boolean var8 = false;
               int var9 = 0;
               if (var9 < this.metadataMatcherArray.length) {
                  MetadataMatcher var10 = this.metadataMatcherArray[var9];
                  if (var10.matches(var6, var7)) {
                     var8 = true;
                  }

                  ++var9;
               }

               if (!var8) {
                  return false;
               }
            }
         }

         if (this.enumDyeColorArray != null && var1 instanceof EntityDataProvider) {
            EntityDataProvider var14 = (EntityDataProvider)var1;
            Entity var20 = var14.getEntity();
            if (var20 instanceof EntityWolf) {
               EntityWolf var25 = (EntityWolf)var20;
               if (!var25.WAlt()) {
                  return false;
               }

               EnumDyeColor var27 = var25.getCollarColor();
               if (!Config.contains(var27, this.enumDyeColorArray)) {
                  return false;
               }
            }
         }

         if (this.boolVal != null && var1 instanceof EntityDataProvider) {
            EntityDataProvider var15 = (EntityDataProvider)var1;
            Entity var21 = var15.getEntity();
            if (var21 instanceof EntityLiving) {
               EntityLiving var26 = (EntityLiving)var21;
               if (var26.isChild() != this.boolVal) {
                  return false;
               }
            }
         }

         if (this.intRangeList_3 != null) {
            WorldClient var16 = Config.getMinecraft().theWorld;
            if (var16 != null) {
               int var22 = ((World)var16).getMoonPhase();
               if (!this.intRangeList_3.matches(var22)) {
                  return false;
               }
            }
         }

         if (this.intRangeList_4 != null) {
            WorldClient var17 = Config.getMinecraft().theWorld;
            if (var17 != null) {
               int var23 = (int)((World)var17).getWorldInfo().getWorldTime();
               if (!this.intRangeList_4.matches(var23)) {
                  return false;
               }
            }
         }

         if (this.weatherTypeArray != null) {
            WorldClient var18 = Config.getMinecraft().theWorld;
            if (var18 != null) {
               WeatherType var24 = WeatherType.computeWeatherType(var18, 0.0F);
               return ArrayUtil.matches(this.weatherTypeArray, var24);
            }
         }

         return true;
      }
   }

   public ResourceLocation computeResourceLocation(ResourceLocation var1, int var2) {
      if (this.resourceArray != null && this.resourceArray.length != 0) {
         int var4 = 0;
         if (this.valueArray_2 == null) {
            var4 = var2 % this.resourceArray.length;
         }

         int var5 = var2 % this.weightsSum;
         int var6 = 0;
         if (var6 < this.valueArray_3.length) {
            if (this.valueArray_3[var6] > var5) {
               var4 = var6;
            }

            ++var6;
         }

         return this.resourceArray[var4];
      } else {
         return var1;
      }
   }
}
