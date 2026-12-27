package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonBlendingMode;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShaderManager {
   public static final Logger logger = LogManager.getLogger();
   public static final ShaderDefault defaultShaderUniform = new ShaderDefault();
   public static ShaderManager staticShaderManager = null;
   public static int currentProgram = -1;
   public static boolean j = true;
   public final Map shaderSamplers = Maps.newHashMap();
   public final List samplerNames = Lists.newArrayList();
   public final List shaderSamplerLocations = Lists.newArrayList();
   public final List shaderUniforms = Lists.newArrayList();
   public final List shaderUniformLocations = Lists.newArrayList();
   public final Map mappedShaderUniforms = Maps.newHashMap();
   public final int program;
   public final String programFilename;
   public final boolean useFaceCulling;
   public boolean isDirty;
   public final JsonBlendingMode d;
   public final List attribLocations;
   public final List attributes;
   public final ShaderLoader b;
   public final ShaderLoader C;

   public ShaderManager(IResourceManager var1, String var2) throws JsonException, IOException {
      JsonParser var4 = new JsonParser();
      ResourceLocation var5 = new ResourceLocation("shaders/program/" + var2 + ".json");
      this.programFilename = var2;
      InputStream var6 = null;

      try {
         var6 = var1.getResource(var5).getInputStream();
         JsonObject var7 = var4.parse(IOUtils.toString(var6, Charsets.UTF_8)).getAsJsonObject();
         String var29 = JsonUtils.getString(var7, "vertex");
         String var9 = JsonUtils.getString(var7, "fragment");
         JsonArray var10 = JsonUtils.getJsonArray(var7, "samplers", (JsonArray)null);
         if (var10 != null) {
            int var11 = 0;

            for(JsonElement var13 : var10) {
               try {
                  this.parseSampler(var13);
               } catch (Exception var26) {
                  JsonException var15 = JsonException.J(var26);
                  var15.v("samplers[" + var11 + "]");
                  throw var15;
               }

               ++var11;
            }
         }

         JsonArray var30 = JsonUtils.getJsonArray(var7, "attributes", (JsonArray)null);
         if (var30 != null) {
            int var31 = 0;
            this.attribLocations = Lists.newArrayListWithCapacity(var30.size());
            this.attributes = Lists.newArrayListWithCapacity(var30.size());

            for(JsonElement var14 : var30) {
               try {
                  this.attributes.add(JsonUtils.getString(var14, "attribute"));
               } catch (Exception var25) {
                  JsonException var16 = JsonException.J(var25);
                  var16.v("attributes[" + var31 + "]");
                  throw var16;
               }

               ++var31;
            }
         } else {
            this.attribLocations = null;
            this.attributes = null;
         }

         JsonArray var32 = JsonUtils.getJsonArray(var7, "uniforms", (JsonArray)null);
         if (var32 != null) {
            int var34 = 0;

            for(JsonElement var38 : var32) {
               try {
                  this.parseUniform(var38);
               } catch (Exception var24) {
                  JsonException var17 = JsonException.J(var24);
                  var17.v("uniforms[" + var34 + "]");
                  throw var17;
               }

               ++var34;
            }
         }

         this.d = JsonBlendingMode.f(JsonUtils.getJsonObject(var7, "blend", (JsonObject)null));
         this.useFaceCulling = JsonUtils.getBoolean(var7, "cull", true);
         this.b = ShaderLoader.loadShader(var1, ShaderLoader$ShaderType.VERTEX, var29);
         this.C = ShaderLoader.loadShader(var1, ShaderLoader$ShaderType.FRAGMENT, var9);
         this.program = ShaderLinkHelper.getStaticShaderLinkHelper().createProgram();
         ShaderLinkHelper.getStaticShaderLinkHelper().linkProgram(this);
         this.setupUniforms();
         if (this.attributes != null) {
            for(String var37 : client.util.DecompilerRuntime.<String>asIterable(this.attributes)) {
               int var39 = OpenGlHelper.glGetAttribLocation(this.program, var37);
               this.attribLocations.add(var39);
            }
         }
      } catch (Exception var27) {
         JsonException var8 = JsonException.J(var27);
         var8.P(var5.getResourcePath());
         throw var8;
      } finally {
         IOUtils.closeQuietly(var6);
      }

      this.markDirty();
   }

   public void deleteShader() {
      ShaderLinkHelper.getStaticShaderLinkHelper().deleteShader(this);
   }

   public void endShader() {
      OpenGlHelper.glUseProgram(0);
      currentProgram = -1;
      staticShaderManager = null;
      j = true;

      for(int var2 = 0; var2 < this.shaderSamplerLocations.size(); ++var2) {
         if (this.shaderSamplers.get(this.samplerNames.get(var2)) != null) {
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + var2);
            GlStateManager.bindTexture(0);
         }
      }

   }

   public void useShader() {
      this.isDirty = false;
      staticShaderManager = this;
      this.d.o();
      if (this.program != currentProgram) {
         OpenGlHelper.glUseProgram(this.program);
         currentProgram = this.program;
      }

      if (this.useFaceCulling) {
         GlStateManager.enableCull();
      } else {
         GlStateManager.disableCull();
      }

      for(int var2 = 0; var2 < this.shaderSamplerLocations.size(); ++var2) {
         if (this.shaderSamplers.get(this.samplerNames.get(var2)) != null) {
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + var2);
            GlStateManager.enableTexture2D();
            Object var3 = this.shaderSamplers.get(this.samplerNames.get(var2));
            int var4 = -1;
            if (var3 instanceof Framebuffer) {
               var4 = ((Framebuffer)var3).framebufferTexture;
            } else if (var3 instanceof ITextureObject) {
               var4 = ((ITextureObject)var3).getGlTextureId();
            } else if (var3 instanceof Integer) {
               var4 = (Integer)var3;
            }

            if (var4 != -1) {
               GlStateManager.bindTexture(var4);
               OpenGlHelper.glUniform1i(OpenGlHelper.glGetUniformLocation(this.program, (CharSequence)this.samplerNames.get(var2)), var2);
            }
         }
      }

      for(ShaderUniform var6 : client.util.DecompilerRuntime.<ShaderUniform>asIterable(this.shaderUniforms)) {
         var6.upload();
      }

   }

   public void markDirty() {
      this.isDirty = true;
   }

   public ShaderUniform W(String var1) {
      return this.mappedShaderUniforms.containsKey(var1) ? (ShaderUniform)this.mappedShaderUniforms.get(var1) : null;
   }

   public ShaderUniform getShaderUniformOrDefault(String var1) {
      return (ShaderUniform)(this.mappedShaderUniforms.containsKey(var1) ? (ShaderUniform)this.mappedShaderUniforms.get(var1) : defaultShaderUniform);
   }

   public void setupUniforms() {
      int var2 = 0;

      for(int var3 = 0; var2 < this.samplerNames.size(); ++var3) {
         String var4 = (String)this.samplerNames.get(var2);
         int var5 = OpenGlHelper.glGetUniformLocation(this.program, var4);
         if (var5 == -1) {
            logger.warn("Shader " + this.programFilename + "could not find sampler named " + var4 + " in the specified shader program.");
            this.shaderSamplers.remove(var4);
            this.samplerNames.remove(var3);
            --var3;
         } else {
            this.shaderSamplerLocations.add(var5);
         }

         ++var2;
      }

      for(ShaderUniform var8 : client.util.DecompilerRuntime.<ShaderUniform>asIterable(this.shaderUniforms)) {
         String var9 = var8.getShaderName();
         int var6 = OpenGlHelper.glGetUniformLocation(this.program, var9);
         if (var6 == -1) {
            logger.warn("Could not find uniform named " + var9 + " in the specified shader program.");
         } else {
            this.shaderUniformLocations.add(var6);
            var8.setUniformLocation(var6);
            this.mappedShaderUniforms.put(var9, var8);
         }
      }

   }

   public void parseSampler(JsonElement var1) throws JsonException {
      JsonObject var3 = JsonUtils.getJsonObject(var1, "sampler");
      String var4 = JsonUtils.getString(var3, "name");
      if (!JsonUtils.isString(var3, "file")) {
         this.shaderSamplers.put(var4, (Object)null);
         this.samplerNames.add(var4);
      } else {
         this.samplerNames.add(var4);
      }

   }

   public void addSamplerTexture(String var1, Object var2) {
      if (this.shaderSamplers.containsKey(var1)) {
         this.shaderSamplers.remove(var1);
      }

      this.shaderSamplers.put(var1, var2);
      this.markDirty();
   }

   public void parseUniform(JsonElement var1) throws JsonException {
      JsonObject var3 = JsonUtils.getJsonObject(var1, "uniform");
      String var4 = JsonUtils.getString(var3, "name");
      int var5 = ShaderUniform.parseType(JsonUtils.getString(var3, "type"));
      int var6 = JsonUtils.getInt(var3, "count");
      float[] var7 = new float[Math.max(var6, 16)];
      JsonArray var8 = JsonUtils.getJsonArray(var3, "values");
      if (var8.size() != var6 && var8.size() > 1) {
         throw new JsonException("Invalid amount of values specified (expected " + var6 + ", found " + var8.size() + ")");
      } else {
         int var9 = 0;

         for(JsonElement var11 : var8) {
            try {
               var7[var9] = JsonUtils.getFloat(var11, "value");
            } catch (Exception var14) {
               JsonException var13 = JsonException.J(var14);
               var13.v("values[" + var9 + "]");
               throw var13;
            }

            ++var9;
         }

         if (var6 > 1 && var8.size() == 1) {
            while(var9 < var6) {
               var7[var9] = var7[0];
               ++var9;
            }
         }

         int var15 = var6 > 1 && var6 <= 4 && var5 < 8 ? var6 - 1 : 0;
         ShaderUniform var16 = new ShaderUniform(var4, var5 + var15, var6, this);
         if (var5 <= 3) {
            var16.set((int)var7[0], (int)var7[1], (int)var7[2], (int)var7[3]);
         } else if (var5 <= 7) {
            var16.U(var7[0], var7[1], var7[2], var7[3]);
         } else {
            var16.set(var7);
         }

         this.shaderUniforms.add(var16);
      }
   }

   public ShaderLoader x() {
      return this.b;
   }

   public ShaderLoader A() {
      return this.C;
   }

   public int getProgram() {
      return this.program;
   }

   static {
      currentProgram = -1;
      j = true;
   }
}
