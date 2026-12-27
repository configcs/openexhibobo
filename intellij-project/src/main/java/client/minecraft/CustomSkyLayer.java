package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import client.util.BlendUtil;
import client.util.MathHelper;
import client.util.SmoothFloat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class CustomSkyLayer {
   public String source = null;
   public int startFadeIn = -1;
   public int endFadeIn = -1;
   public int startFadeOut = -1;
   public int endFadeOut = -1;
   public int blendMode = 1;
   public boolean rotate = false;
   public float speed = 1.0F;
   public float[] amountArray;
   public IntRangeList intRangeList;
   public int daysLoop;
   public boolean weatherClear;
   public boolean weatherRain;
   public boolean weatherThunder;
   public BiomeGenBase[] biomeGenBaseArray;
   public IntRangeList intRangeList_2;
   public float transition;
   public SmoothFloat smoothFloat;
   public int glTextureId;
   public World world;
   public static final float[] amountArray_2 = new float[]{1.0F, 0.0F, 0.0F};
   public static final String CLEAR = "clear";
   public static final String RAIN = "rain";
   public static final String THUNDER = "thunder";
   public static final long DEFAULT_DAYS_LOOP = 8745501502916788232L;

   public CustomSkyLayer(Properties var1, String var2) {
      this.amountArray = amountArray_2;
      this.intRangeList = null;
      this.daysLoop = (int)DEFAULT_DAYS_LOOP;
      this.weatherClear = true;
      this.weatherRain = false;
      this.weatherThunder = false;
      this.biomeGenBaseArray = null;
      this.intRangeList_2 = null;
      this.transition = 1.0F;
      this.smoothFloat = null;
      this.glTextureId = -1;
      this.world = null;
      ConnectedParser var3 = new ConnectedParser("CustomSky");
      this.source = var1.getProperty("source", var2);
      this.startFadeIn = this.parseTime(var1.getProperty("startFadeIn"));
      this.endFadeIn = this.parseTime(var1.getProperty("endFadeIn"));
      this.startFadeOut = this.parseTime(var1.getProperty("startFadeOut"));
      this.endFadeOut = this.parseTime(var1.getProperty("endFadeOut"));
      this.blendMode = BlendUtil.parseBlendMode(var1.getProperty("blend"));
      this.rotate = this.parseBoolean(var1.getProperty("rotate"), true);
      this.speed = this.parseFloat(var1.getProperty("speed"), 1.0F);
      this.amountArray = this.computeAmountArray(var1.getProperty("axis"), amountArray_2);
      this.intRangeList = var3.computeIntRangeList(var1.getProperty("days"));
      this.daysLoop = var3.parseInt(var1.getProperty("daysLoop"), 8);
      List var4 = this.parseWeatherList(var1.getProperty("weather", "clear"));
      this.weatherClear = var4.contains("clear");
      this.weatherRain = var4.contains("rain");
      this.weatherThunder = var4.contains("thunder");
      this.biomeGenBaseArray = var3.computeBiomeGenBaseArray(var1.getProperty("biomes"));
      this.intRangeList_2 = var3.computeIntRangeList(var1.getProperty("heights"));
      this.transition = this.parseFloat(var1.getProperty("transition"), 1.0F);
   }

   public List parseWeatherList(String var1) {
      List var3 = Arrays.asList("clear", "rain", "thunder");
      ArrayList var4 = new ArrayList();
      String[] var5 = Config.tokenize(var1, " ");

      for(int var6 = 0; var6 < var5.length; ++var6) {
         String var7 = var5[var6];
         if (!var3.contains(var7)) {
            Config.warn("Unknown weather: " + var7);
         } else {
            var4.add(var7);
         }
      }

      return var4;
   }

   public int parseTime(String var1) {
      if (var1 == null) {
         return -1;
      } else {
         String[] var2 = Config.tokenize(var1, ":");
         if (var2.length != 2) {
            Config.warn("Invalid time: " + var1);
            return -1;
         } else {
            String var3 = var2[0];
            String var4 = var2[1];
            int var5 = Config.parseInt(var3, -1);
            int var6 = Config.parseInt(var4, -1);
            if (var5 >= 0 && var5 <= 23 && var6 >= 0 && var6 <= 59) {
               var5 -= 6;
               if (var5 < 0) {
                  var5 += 24;
               }

               int var7 = var5 * 1000 + (int)((double)var6 / (double)60.0F * (double)1000.0F);
               return var7;
            } else {
               Config.warn("Invalid time: " + var1);
               return -1;
            }
         }
      }
   }

   public boolean parseBoolean(String var1, boolean var2) {
      if (var1 == null) {
         return var2;
      } else if (var1.equalsIgnoreCase("true")) {
         return true;
      } else if (var1.equalsIgnoreCase("false")) {
         return false;
      } else {
         Config.warn("Unknown boolean: " + var1);
         return var2;
      }
   }

   public float parseFloat(String var1, float var2) {
      if (var1 == null) {
         return var2;
      } else {
         float var3 = Config.parseFloat(var1, Float.MIN_VALUE);
         if (var3 == Float.MIN_VALUE) {
            Config.warn("Invalid value: " + var1);
            return var2;
         } else {
            return var3;
         }
      }
   }

   public float[] computeAmountArray(String var1, float[] var2) {
      if (var1 == null) {
         return var2;
      } else {
         String[] var4 = Config.tokenize(var1, " ");
         if (var4.length != 3) {
            Config.warn("Invalid axis: " + var1);
            return var2;
         } else {
            float[] var5 = new float[3];
            int var6 = 0;
            if (var6 < var4.length) {
               var5[var6] = Config.parseFloat(var4[var6], Float.MIN_VALUE);
               if (var5[var6] == Float.MIN_VALUE) {
                  Config.warn("Invalid axis: " + var1);
                  return var2;
               }

               if (var5[var6] < -1.0F || var5[var6] > 1.0F) {
                  Config.warn("Invalid axis values: " + var1);
                  return var2;
               }

               ++var6;
            }

            float var11 = var5[0];
            float var7 = var5[1];
            float var8 = var5[2];
            if (var11 * var11 + var7 * var7 + var8 * var8 < 1.0E-5F) {
               Config.warn("Invalid axis values: " + var1);
               return var2;
            } else {
               float[] var9 = new float[]{var8, var7, -var11};
               return var9;
            }
         }
      }
   }

   public boolean normalizeAndValidate(String var1) {
      if (this.source == null) {
         Config.warn("No source texture: " + var1);
         return false;
      } else {
         this.source = CustomTextureManager.normalizeResourcePath(this.source, CustomTextureManager.getDirectory(var1));
         if (this.startFadeIn >= 0 && this.endFadeIn >= 0 && this.endFadeOut >= 0) {
            int var2 = this.wrapDayTime(this.endFadeIn - this.startFadeIn);
            if (this.startFadeOut < 0) {
               this.startFadeOut = this.wrapDayTime(this.endFadeOut - var2);
               if (this.matches(this.startFadeOut, this.startFadeIn, this.endFadeIn)) {
                  this.startFadeOut = this.endFadeIn;
               }
            }

            int var3 = this.wrapDayTime(this.startFadeOut - this.endFadeIn);
            int var4 = this.wrapDayTime(this.endFadeOut - this.startFadeOut);
            int var5 = this.wrapDayTime(this.startFadeIn - this.endFadeOut);
            int var6 = var2 + var3 + var4 + var5;
            if (var6 != 24000) {
               Config.warn("Invalid fadeIn/fadeOut times, sum is not 24h: " + var6);
               return false;
            } else if (this.speed < 0.0F) {
               Config.warn("Invalid speed: " + this.speed);
               return false;
            } else if (this.daysLoop <= 0) {
               Config.warn("Invalid daysLoop: " + this.daysLoop);
               return false;
            } else {
               return true;
            }
         } else {
            Config.warn("Invalid times, required are: startFadeIn, endFadeIn and endFadeOut.");
            return false;
         }
      }
   }

   public int wrapDayTime(int var1) {
      while(var1 >= 24000) {
         var1 -= 24000;
      }

      while(var1 < 0) {
         var1 += 24000;
      }

      return var1;
   }

   public void renderLayer(World var1, int var2, float var3, float var4, float var5) {
      float var6 = this.getFloatForWorld(var1);
      float var7 = this.getWeatherBrightness(var4, var5);
      float var8 = this.getFadeAlpha(var2);
      float var9 = var6 * var7 * var8;
      var9 = Config.clamp(var9, 0.0F, 1.0F);
      if (var9 >= 1.0E-4F) {
         GlStateManager.bindTexture(this.glTextureId);
         BlendUtil.applyBlend(this.blendMode, var9);
         GlStateManager.pushMatrix();
         if (this.rotate) {
            float var10 = 0.0F;
            if (this.speed != (float)Math.round(this.speed)) {
               long var11 = (var1.z() + 18000L) / 24000L;
               double var13 = (double)(this.speed % 1.0F);
               double var15 = (double)var11 * var13;
               var10 = (float)(var15 % (double)1.0F);
            }

            GlStateManager.rotate(360.0F * (var10 + var3 * this.speed), this.amountArray[0], this.amountArray[1], this.amountArray[2]);
         }

         Tessellator var18 = Tessellator.getInstance();
         GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
         this.renderQuad(var18, 4);
         GlStateManager.pushMatrix();
         GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
         this.renderQuad(var18, 1);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
         this.renderQuad(var18, 0);
         GlStateManager.popMatrix();
         GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderQuad(var18, 5);
         GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderQuad(var18, 2);
         GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
         this.renderQuad(var18, 3);
         GlStateManager.popMatrix();
      }

   }

   public float getFloatForWorld(World var1) {
      if (this.biomeGenBaseArray == null && this.intRangeList_2 == null) {
         return 1.0F;
      } else {
         float var2 = this.getFloatForWorld_2(var1);
         if (this.smoothFloat == null) {
            this.smoothFloat = new SmoothFloat(var2, this.transition);
         }

         var2 = this.smoothFloat.update(var2);
         return var2;
      }
   }

   public float getFloatForWorld_2(World var1) {
      Entity var2 = Minecraft.getMinecraft().getRenderViewEntity();
      if (var2 == null) {
         return 0.0F;
      } else {
         BlockPos var3 = var2.getPosition();
         if (this.biomeGenBaseArray != null) {
            BiomeGenBase var4 = var1.getBiomeGenForCoords(var3);
            if (var4 == null) {
               return 0.0F;
            }

            if (!MatchUtils.isBiomeGenBase(var4, this.biomeGenBaseArray)) {
               return 0.0F;
            }
         }

         return this.intRangeList_2 != null && !this.intRangeList_2.matches(var3.getY()) ? 0.0F : 1.0F;
      }
   }

   public float getWeatherBrightness(float var1, float var2) {
      float var3 = 1.0F - var1;
      float var4 = var1 - var2;
      float var5 = 0.0F;
      if (this.weatherClear) {
         var5 += var3;
      }

      if (this.weatherRain) {
         var5 += var4;
      }

      if (this.weatherThunder) {
         var5 += var2;
      }

      var5 = MathHelper.clamp(var5, 0.0F, 1.0F);
      return var5;
   }

   public float getFadeAlpha(int var1) {
      if (this.matches(var1, this.startFadeIn, this.endFadeIn)) {
         int var4 = this.wrapDayTime(this.endFadeIn - this.startFadeIn);
         int var5 = this.wrapDayTime(var1 - this.startFadeIn);
         return (float)var5 / (float)var4;
      } else if (this.matches(var1, this.endFadeIn, this.startFadeOut)) {
         return 1.0F;
      } else if (this.matches(var1, this.startFadeOut, this.endFadeOut)) {
         int var2 = this.wrapDayTime(this.endFadeOut - this.startFadeOut);
         int var3 = this.wrapDayTime(var1 - this.startFadeOut);
         return 1.0F - (float)var3 / (float)var2;
      } else {
         return 0.0F;
      }
   }

   public void renderQuad(Tessellator var1, int var2) {
      WorldRenderer var3 = var1.getWorldRenderer();
      double var4 = (double)(var2 % 3) / (double)3.0F;
      double var6 = (double)(var2 / 3) / (double)2.0F;
      var3.begin(7, DefaultVertexFormats.POSITION_TEX);
      var3.pos((double)-100.0F, (double)-100.0F, (double)-100.0F).tex(var4, var6).w();
      var3.pos((double)-100.0F, (double)-100.0F, (double)100.0F).tex(var4, var6 + (double)0.5F).w();
      var3.pos((double)100.0F, (double)-100.0F, (double)100.0F).tex(var4 + 0.3333333333333333, var6 + (double)0.5F).w();
      var3.pos((double)100.0F, (double)-100.0F, (double)-100.0F).tex(var4 + 0.3333333333333333, var6).w();
      var1.draw();
   }

   public boolean isWorld(World var1, int var2) {
      if (var1 != this.world) {
         this.world = var1;
         this.smoothFloat = null;
      }

      if (this.matches(var2, this.endFadeOut, this.startFadeIn)) {
         return false;
      } else if (this.intRangeList == null) {
         return true;
      } else {
         long var4 = var1.z();

         long var6;
         for(var6 = var4 - (long)this.startFadeIn; var6 < 0L; var6 += 24000L * (long)this.daysLoop) {
         }

         int var8 = (int)(var6 / 24000L);
         int var9 = var8 % this.daysLoop;
         return this.intRangeList.matches(var9);
      }
   }

   public boolean matches(int var1, int var2, int var3) {
      return var2 <= var3 ? var1 >= var2 && var1 <= var3 : var1 >= var2 || var1 <= var3;
   }

   public String toString() {
      int var1 = this.endFadeOut;
      int var2 = this.startFadeOut;
      int var3 = this.endFadeIn;
      int var4 = this.startFadeIn;
      return this.source + ", " + var4 + "-" + var3 + " " + var2 + "-" + var1;
   }
}
