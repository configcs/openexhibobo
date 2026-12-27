package client.minecraft;

import client.minecraft.optifine.UniformIntTracker;
import client.util.ShaderUniform2i;
import client.util.ShaderUniformMatrix4;
import client.util.ShaderUniformVec3;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

public enum StandardShaderUniform {
   BIOME("biome"),
   TEMPERATURE("temperature"),
   RAINFALL("rainfall"),
   HELD_ITEM_ID(Shaders.uniformIntTracker_36),
   HELD_BLOCK_LIGHT_VALUE(Shaders.uniformIntTracker_37),
   HELD_ITEM_ID2(Shaders.uniformIntTracker_38),
   HELD_BLOCK_LIGHT_VALUE2(Shaders.uniformIntTracker_39),
   WORLD_TIME(Shaders.uniformIntTracker_41),
   WORLD_DAY(Shaders.uniformIntTracker_42),
   MOON_PHASE(Shaders.uniformIntTracker_43),
   FRAME_COUNTER(Shaders.uniformIntTracker_44),
   FRAME_TIME(Shaders.shaderUniform1f_2),
   FRAME_TIME_COUNTER(Shaders.shaderUniform1f_3),
   SUN_ANGLE(Shaders.shaderUniform1f_4),
   SHADOW_ANGLE(Shaders.shaderUniform1f_5),
   RAIN_STRENGTH(Shaders.shaderUniform1f_6),
   ASPECT_RATIO(Shaders.shaderUniform1f_7),
   VIEW_WIDTH(Shaders.shaderUniform1f_8),
   VIEW_HEIGHT(Shaders.shaderUniform1f_9),
   NEAR(Shaders.shaderUniform1f_10),
   FAR(Shaders.shaderUniform1f_11),
   WETNESS(Shaders.shaderUniform1f_12),
   EYE_ALTITUDE(Shaders.shaderUniform1f_13),
   EYE_BRIGHTNESS(Shaders.shaderUniform2i, new String[]{"x", "y"}),
   TERRAIN_TEXTURE_SIZE(Shaders.shaderUniform2i_3, new String[]{"x", "y"}),
   TERRRAIN_ICON_SIZE(Shaders.uniformIntTracker_45),
   IS_EYE_IN_WATER(Shaders.uniformIntTracker_46),
   NIGHT_VISION(Shaders.shaderUniform1f_14),
   BLINDNESS(Shaders.shaderUniform1f_15),
   SCREEN_BRIGHTNESS(Shaders.shaderUniform1f_16),
   HIDE_GUI(Shaders.uniformIntTracker_47),
   CENTER_DEPT_SMOOTH(Shaders.shaderUniform1f_17),
   ATLAS_SIZE(Shaders.shaderUniform2i_4, new String[]{"x", "y"}),
   CAMERA_POSITION(Shaders.shaderUniformVec3_8, new String[]{"x", "y", "z"}),
   PREVIOUS_CAMERA_POSITION(Shaders.shaderUniformVec3_7, new String[]{"x", "y", "z"}),
   SUN_POSITION(Shaders.shaderUniformVec3_3, new String[]{"x", "y", "z"}),
   MOON_POSITION(Shaders.shaderUniformVec3_4, new String[]{"x", "y", "z"}),
   SHADOW_LIGHT_POSITION(Shaders.shaderUniformVec3_5, new String[]{"x", "y", "z"}),
   UP_POSITION(Shaders.shaderUniformVec3_6, new String[]{"x", "y", "z"}),
   SKY_COLOR(Shaders.shaderUniformVec3_2, new String[]{"r", "g", "b"}),
   GBUFFER_PROJECTION(Shaders.shaderUniformMatrix4_4, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   GBUFFER_PROJECTION_INVERSE(Shaders.shaderUniformMatrix4_5, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   GBUFFER_PREVIOUS_PROJECTION(Shaders.shaderUniformMatrix4_3, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   GBUFFER_MODEL_VIEW(Shaders.shaderUniformMatrix4, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   GBUFFER_MODEL_VIEW_INVERSE(Shaders.shaderUniformMatrix4_2, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   GBUFFER_PREVIOUS_MODEL_VIEW(Shaders.shaderUniformMatrix4_6, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   SHADOW_PROJECTION(Shaders.shaderUniformMatrix4_7, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   SHADOW_PROJECTION_INVERSE(Shaders.shaderUniformMatrix4_8, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   SHADOW_MODEL_VIEW(Shaders.shaderUniformMatrix4_9, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"}),
   SHADOW_MODEL_VIEW_INVERSE(Shaders.shaderUniformMatrix4_10, new String[]{"0", "1", "2", "3"}, new String[]{"0", "1", "2", "3"});

   public String uniformName;
   public ShaderUniform shaderUniform;
   public String[] textArray;
   public String[] textArray_2;
   public static final StandardShaderUniform[] standardShaderUniformArray = getStandardShaderUniformArray();

   StandardShaderUniform(String arg2) {
      this.uniformName = arg2;
   }

   StandardShaderUniform(ShaderUniform arg2) {
      this.uniformName = arg2.getText();
      this.shaderUniform = arg2;
      if (!isInstanceOfAny(arg2, new Class[]{ShaderUniform1f.class, UniformIntTracker.class})) {
         throw new IllegalArgumentException("Invalid uniform type for enum: " + this + ", uniform: " + arg2.getClass().getName());
      }
   }

   StandardShaderUniform(ShaderUniform arg2, String[] arg3) {
      this.uniformName = arg2.getText();
      this.shaderUniform = arg2;
      this.textArray = arg3;
      if (!isInstanceOfAny(arg2, new Class[]{ShaderUniform2i.class, ShaderUniform2f.class, ShaderUniformVec3.class, ShaderUniform4f.class})) {
         throw new IllegalArgumentException("Invalid uniform type for enum: " + this + ", uniform: " + arg2.getClass().getName());
      }
   }

   StandardShaderUniform(ShaderUniform arg2, String[] arg3, String[] arg4) {
      this.uniformName = arg2.getText();
      this.shaderUniform = arg2;
      this.textArray = arg3;
      this.textArray_2 = arg4;
      if (!isInstanceOfAny(arg2, new Class[]{ShaderUniformMatrix4.class})) {
         throw new IllegalArgumentException("Invalid uniform type for enum: " + this + ", uniform: " + arg2.getClass().getName());
      }
   }

   public String getText() {
      return this.uniformName;
   }

   public ShaderUniform getShaderUniform() {
      return this.shaderUniform;
   }

   public String[] getTextArray() {
      return this.textArray;
   }

   public String[] getTextArray_2() {
      return this.textArray_2;
   }

   public float getFloatValue(int var1, int var2) {
      if (this.textArray == null || var1 >= 0 && var1 <= this.textArray.length) {
         if (this.textArray_2 == null || var2 >= 0 && var2 <= this.textArray_2.length) {
            switch (this) {
               case BIOME:
                  BlockPos var3 = Shaders.getBlockPos();
                  BiomeGenBase var4 = Shaders.getWorld().getBiomeGenForCoords(var3);
                  return var4.biomeID;
               case TEMPERATURE:
                  BlockPos var5 = Shaders.getBlockPos();
                  BiomeGenBase var6 = Shaders.getWorld().getBiomeGenForCoords(var5);
                  return var6 != null ? var6.getFloatTemperature(var5) : 0.0F;
               case RAINFALL:
                  BlockPos var7 = Shaders.getBlockPos();
                  BiomeGenBase var8 = Shaders.getWorld().getBiomeGenForCoords(var7);
                  return var8 != null ? var8.getFloatRainfall() : 0.0F;
               default:
                  if (this.shaderUniform instanceof ShaderUniform1f) {
                     return ((ShaderUniform1f)this.shaderUniform).getAmount();
                  } else if (this.shaderUniform instanceof UniformIntTracker) {
                     return ((UniformIntTracker)this.shaderUniform).getIntValue();
                  } else if (this.shaderUniform instanceof ShaderUniform2i) {
                     return ((ShaderUniform2i)this.shaderUniform).getValueArray()[var1];
                  } else if (this.shaderUniform instanceof ShaderUniform2f) {
                     return ((ShaderUniform2f)this.shaderUniform).getAmountArray()[var1];
                  } else if (this.shaderUniform instanceof ShaderUniformVec3) {
                     return ((ShaderUniformVec3)this.shaderUniform).getAmountArray()[var1];
                  } else if (this.shaderUniform instanceof ShaderUniform4f) {
                     return ((ShaderUniform4f)this.shaderUniform).getAmountArray()[var1];
                  } else if (this.shaderUniform instanceof ShaderUniformMatrix4) {
                     return ((ShaderUniformMatrix4)this.shaderUniform).getMatrixElement(var1, var2);
                  } else {
                     throw new IllegalArgumentException("Unknown uniform type: " + this);
                  }
            }
         } else {
            Config.warn("Invalid index2, parameter: " + this + ", index: " + var2);
            return 0.0F;
         }
      } else {
         Config.warn("Invalid index1, parameter: " + this + ", index: " + var1);
         return 0.0F;
      }
   }

   public static boolean isInstanceOfAny(Object var0, Class[] var1) {
      if (var0 == null) {
         return false;
      }

      Class var2 = var0.getClass();

      for (int var3 = 0; var3 < var1.length; var3++) {
         Class var4 = var1[var3];
         if (var4.isAssignableFrom(var2)) {
            return true;
         }
      }

      return false;
   }

   public static StandardShaderUniform[] getStandardShaderUniformArray() {
      return new StandardShaderUniform[]{
         BIOME,
         TEMPERATURE,
         RAINFALL,
         HELD_ITEM_ID,
         HELD_BLOCK_LIGHT_VALUE,
         HELD_ITEM_ID2,
         HELD_BLOCK_LIGHT_VALUE2,
         WORLD_TIME,
         WORLD_DAY,
         MOON_PHASE,
         FRAME_COUNTER,
         FRAME_TIME,
         FRAME_TIME_COUNTER,
         SUN_ANGLE,
         SHADOW_ANGLE,
         RAIN_STRENGTH,
         ASPECT_RATIO,
         VIEW_WIDTH,
         VIEW_HEIGHT,
         NEAR,
         FAR,
         WETNESS,
         EYE_ALTITUDE,
         EYE_BRIGHTNESS,
         TERRAIN_TEXTURE_SIZE,
         TERRRAIN_ICON_SIZE,
         IS_EYE_IN_WATER,
         NIGHT_VISION,
         BLINDNESS,
         SCREEN_BRIGHTNESS,
         HIDE_GUI,
         CENTER_DEPT_SMOOTH,
         ATLAS_SIZE,
         CAMERA_POSITION,
         PREVIOUS_CAMERA_POSITION,
         SUN_POSITION,
         MOON_POSITION,
         SHADOW_LIGHT_POSITION,
         UP_POSITION,
         SKY_COLOR,
         GBUFFER_PROJECTION,
         GBUFFER_PROJECTION_INVERSE,
         GBUFFER_PREVIOUS_PROJECTION,
         GBUFFER_MODEL_VIEW,
         GBUFFER_MODEL_VIEW_INVERSE,
         GBUFFER_PREVIOUS_MODEL_VIEW,
         SHADOW_PROJECTION,
         SHADOW_PROJECTION_INVERSE,
         SHADOW_MODEL_VIEW,
         SHADOW_MODEL_VIEW_INVERSE
      };
   }
}
