package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;

public class ShaderGroup {
   public Framebuffer mainFramebuffer;
   public IResourceManager resourceManager;
   public String shaderGroupName;
   public final List listShaders = Lists.newArrayList();
   public final Map mapFramebuffers = Maps.newHashMap();
   public final List listFramebuffers = Lists.newArrayList();
   public Matrix4f projectionMatrix;
   public int mainFramebufferWidth;
   public int mainFramebufferHeight;
   public float r;
   public float i;

   public ShaderGroup(TextureManager var1, IResourceManager var2, Framebuffer var3, ResourceLocation var4) throws JsonException, IOException, JsonSyntaxException {
      this.resourceManager = var2;
      this.mainFramebuffer = var3;
      this.r = 0.0F;
      this.i = 0.0F;
      this.mainFramebufferWidth = var3.framebufferWidth;
      this.mainFramebufferHeight = var3.framebufferHeight;
      this.shaderGroupName = var4.toString();
      this.resetProjectionMatrix();
      this.parseGroup(var1, var4);
   }

   public void parseGroup(TextureManager var1, ResourceLocation var2) throws JsonException, IOException, JsonSyntaxException {
      JsonParser var4 = new JsonParser();
      InputStream var5 = null;

      try {
         IResource var6 = this.resourceManager.getResource(var2);
         var5 = var6.getInputStream();
         JsonObject var23 = var4.parse(IOUtils.toString(var5, Charsets.UTF_8)).getAsJsonObject();
         if (JsonUtils.isJsonArray(var23, "targets")) {
            JsonArray var8 = var23.getAsJsonArray("targets");
            int var9 = 0;

            for(JsonElement var11 : var8) {
               try {
                  this.initTarget(var11);
               } catch (Exception var20) {
                  JsonException var13 = JsonException.J(var20);
                  var13.v("targets[" + var9 + "]");
                  throw var13;
               }

               ++var9;
            }
         }

         if (JsonUtils.isJsonArray(var23, "passes")) {
            JsonArray var24 = var23.getAsJsonArray("passes");
            int var25 = 0;

            for(JsonElement var27 : var24) {
               try {
                  this.parsePass(var1, var27);
               } catch (Exception var19) {
                  JsonException var28 = JsonException.J(var19);
                  var28.v("passes[" + var25 + "]");
                  throw var28;
               }

               ++var25;
            }
         }
      } catch (Exception var21) {
         JsonException var7 = JsonException.J(var21);
         var7.P(var2.getResourcePath());
         throw var7;
      } finally {
         IOUtils.closeQuietly(var5);
      }

   }

   public void initTarget(JsonElement var1) throws JsonException {
      if (JsonUtils.isString(var1)) {
         this.addFramebuffer(var1.getAsString(), this.mainFramebufferWidth, this.mainFramebufferHeight);
      } else {
         JsonObject var3 = JsonUtils.getJsonObject(var1, "target");
         String var4 = JsonUtils.getString(var3, "name");
         int var5 = JsonUtils.getInt(var3, "width", this.mainFramebufferWidth);
         int var6 = JsonUtils.getInt(var3, "height", this.mainFramebufferHeight);
         if (this.mapFramebuffers.containsKey(var4)) {
            throw new JsonException(var4 + " is already defined");
         }

         this.addFramebuffer(var4, var5, var6);
      }

   }

   public void parsePass(TextureManager var1, JsonElement var2) throws JsonException, IOException {
      JsonObject var4 = JsonUtils.getJsonObject(var2, "pass");
      String var5 = JsonUtils.getString(var4, "name");
      String var6 = JsonUtils.getString(var4, "intarget");
      String var7 = JsonUtils.getString(var4, "outtarget");
      Framebuffer var8 = this.getFramebuffer(var6);
      Framebuffer var9 = this.getFramebuffer(var7);
      if (var8 == null) {
         throw new JsonException("Input target '" + var6 + "' does not exist");
      } else if (var9 == null) {
         throw new JsonException("Output target '" + var7 + "' does not exist");
      } else {
         Shader var10 = this.addShader(var5, var8, var9);
         JsonArray var11 = JsonUtils.getJsonArray(var4, "auxtargets", (JsonArray)null);
         if (var11 != null) {
            int var12 = 0;

            for(JsonElement var14 : var11) {
               try {
                  JsonObject var15 = JsonUtils.getJsonObject(var14, "auxtarget");
                  String var31 = JsonUtils.getString(var15, "name");
                  String var17 = JsonUtils.getString(var15, "id");
                  Framebuffer var18 = this.getFramebuffer(var17);
                  if (var18 == null) {
                     ResourceLocation var19 = new ResourceLocation("textures/effect/" + var17 + ".png");

                     try {
                        this.resourceManager.getResource(var19);
                     } catch (FileNotFoundException var25) {
                        throw new JsonException("Render target or texture '" + var17 + "' does not exist");
                     }

                     var1.bindTexture(var19);
                     ITextureObject var20 = var1.getTexture(var19);
                     int var21 = JsonUtils.getInt(var15, "width");
                     int var22 = JsonUtils.getInt(var15, "height");
                     boolean var23 = JsonUtils.getBoolean(var15, "bilinear");
                     if (var23) {
                        GL11.glTexParameteri(3553, 10241, 9729);
                        GL11.glTexParameteri(3553, 10240, 9729);
                     } else {
                        GL11.glTexParameteri(3553, 10241, 9728);
                        GL11.glTexParameteri(3553, 10240, 9728);
                     }

                     var10.addAuxFramebuffer(var31, var20.getGlTextureId(), var21, var22);
                  } else {
                     var10.addAuxFramebuffer(var31, var18, var18.framebufferTextureWidth, var18.framebufferTextureHeight);
                  }
               } catch (Exception var26) {
                  JsonException var16 = JsonException.J(var26);
                  var16.v("auxtargets[" + var12 + "]");
                  throw var16;
               }

               ++var12;
            }
         }

         JsonArray var27 = JsonUtils.getJsonArray(var4, "uniforms", (JsonArray)null);
         if (var27 != null) {
            int var28 = 0;

            for(JsonElement var30 : var27) {
               try {
                  this.initUniform(var30);
               } catch (Exception var24) {
                  JsonException var32 = JsonException.J(var24);
                  var32.v("uniforms[" + var28 + "]");
                  throw var32;
               }

               ++var28;
            }
         }

      }
   }

   public void initUniform(JsonElement var1) throws JsonException {
      JsonObject var3 = JsonUtils.getJsonObject(var1, "uniform");
      String var4 = JsonUtils.getString(var3, "name");
      ShaderUniform var5 = ((Shader)this.listShaders.get(this.listShaders.size() - 1)).getShaderManager().W(var4);
      if (var5 == null) {
         throw new JsonException("Uniform '" + var4 + "' does not exist");
      } else {
         float[] var6 = new float[4];
         int var7 = 0;

         for(JsonElement var9 : JsonUtils.getJsonArray(var3, "values")) {
            try {
               var6[var7] = JsonUtils.getFloat(var9, "value");
            } catch (Exception var12) {
               JsonException var11 = JsonException.J(var12);
               var11.v("values[" + var7 + "]");
               throw var11;
            }

            ++var7;
         }

         switch (var7) {
            case 0:
            default:
               break;
            case 1:
               var5.set(var6[0]);
               break;
            case 2:
               var5.set(var6[0], var6[1]);
               break;
            case 3:
               var5.set(var6[0], var6[1], var6[2]);
               break;
            case 4:
               var5.set(var6[0], var6[1], var6[2], var6[3]);
         }

      }
   }

   public Framebuffer getFramebufferRaw(String var1) {
      return (Framebuffer)this.mapFramebuffers.get(var1);
   }

   public void addFramebuffer(String var1, int var2, int var3) {
      Framebuffer var4 = new Framebuffer(var2, var3, true);
      var4.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.mapFramebuffers.put(var1, var4);
      if (var2 == this.mainFramebufferWidth && var3 == this.mainFramebufferHeight) {
         this.listFramebuffers.add(var4);
      }

   }

   public void deleteShaderGroup() {
      for(Framebuffer var3 : client.util.DecompilerRuntime.<Framebuffer>asIterable(this.mapFramebuffers.values())) {
         var3.deleteFramebuffer();
      }

      for(Shader var5 : client.util.DecompilerRuntime.<Shader>asIterable(this.listShaders)) {
         var5.deleteShader();
      }

      this.listShaders.clear();
   }

   public Shader addShader(String var1, Framebuffer var2, Framebuffer var3) throws JsonException, IOException {
      Shader var4 = new Shader(this.resourceManager, var1, var2, var3);
      this.listShaders.add(this.listShaders.size(), var4);
      return var4;
   }

   public void resetProjectionMatrix() {
      this.projectionMatrix = new Matrix4f();
      this.projectionMatrix.setIdentity();
      this.projectionMatrix.m00 = 2.0F / (float)this.mainFramebuffer.framebufferTextureWidth;
      this.projectionMatrix.m11 = 2.0F / (float)(-this.mainFramebuffer.framebufferTextureHeight);
      this.projectionMatrix.m22 = -0.0020001999F;
      this.projectionMatrix.m33 = 1.0F;
      this.projectionMatrix.m03 = -1.0F;
      this.projectionMatrix.m13 = 1.0F;
      this.projectionMatrix.m23 = -1.0001999F;
   }

   public void createBindFramebuffers(int var1, int var2) {
      this.mainFramebufferWidth = this.mainFramebuffer.framebufferTextureWidth;
      this.mainFramebufferHeight = this.mainFramebuffer.framebufferTextureHeight;
      this.resetProjectionMatrix();

      for(Shader var5 : client.util.DecompilerRuntime.<Shader>asIterable(this.listShaders)) {
         var5.setProjectionMatrix(this.projectionMatrix);
      }

      for(Framebuffer var7 : client.util.DecompilerRuntime.<Framebuffer>asIterable(this.listFramebuffers)) {
         var7.createBindFramebuffer(var1, var2);
      }

   }

   public void loadShaderGroup(float var1) {
      if (var1 < this.i) {
         this.r += 1.0F - this.i;
         this.r += var1;
      } else {
         this.r += var1 - this.i;
      }

      for(this.i = var1; this.r > 20.0F; this.r -= 20.0F) {
      }

      for(Shader var4 : client.util.DecompilerRuntime.<Shader>asIterable(this.listShaders)) {
         var4.loadShader(this.r / 20.0F);
      }

   }

   public final String getShaderGroupName() {
      return this.shaderGroupName;
   }

   public Framebuffer getFramebuffer(String var1) {
      return var1 == null ? null : (var1.equals("minecraft:main") ? this.mainFramebuffer : (Framebuffer)this.mapFramebuffers.get(var1));
   }
}
