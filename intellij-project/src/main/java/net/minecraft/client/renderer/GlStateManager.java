package net.minecraft.client.renderer;

import client.minecraft.RenderBitsets;
import client.minecraft.Shaders;
import client.util.AlphaTestState;
import client.util.BlendState;
import client.util.LockCounter;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class GlStateManager {
   public static GlStateManager$AlphaState alphaState = new GlStateManager$AlphaState();
   public static GlStateManager$BooleanState lightingState = new GlStateManager$BooleanState(2896);
   public static GlStateManager$BooleanState[] lightState = new GlStateManager$BooleanState[8];
   public static GlStateManager$ColorMaterialState colorMaterialState = new GlStateManager$ColorMaterialState();
   public static GlStateManager$BlendState blendState = new GlStateManager$BlendState();
   public static GlStateManager$DepthState depthState = new GlStateManager$DepthState();
   public static GlStateManager$FogState fogState = new GlStateManager$FogState();
   public static GlStateManager$CullState cullState = new GlStateManager$CullState();
   public static GlStateManager$PolygonOffsetState polygonOffsetState = new GlStateManager$PolygonOffsetState();
   public static GlStateManager$ColorLogicState colorLogicState = new GlStateManager$ColorLogicState();
   public static GlStateManager$TexGenState texGenState = new GlStateManager$TexGenState();
   public static GlStateManager$ClearState clearState = new GlStateManager$ClearState();
   public static GlStateManager$StencilState stencilState = new GlStateManager$StencilState();
   public static GlStateManager$BooleanState normalizeState = new GlStateManager$BooleanState(2977);
   public static int activeTextureUnit = 0;
   public static GlStateManager$TextureState[] textureState = new GlStateManager$TextureState[32];
   public static int activeShadeModel = 7425;
   public static GlStateManager$BooleanState rescaleNormalState = new GlStateManager$BooleanState(32826);
   public static GlStateManager$ColorMask colorMaskState = new GlStateManager$ColorMask();
   public static GlStateManager$Color colorState = new GlStateManager$Color();
   public static boolean clearEnabled = true;
   public static LockCounter alphaTestLock = new LockCounter();
   public static AlphaTestState trackedAlphaTestState = new AlphaTestState();
   public static LockCounter blendLock = new LockCounter();
   public static BlendState trackedBlendState = new BlendState();
   public static boolean isCompilingList = false;

   public static void pushAttrib() {
      GL11.glPushAttrib(8256);
   }

   public static void popAttrib() {
      GL11.glPopAttrib();
   }

   public static void disableAlpha() {
      if (alphaTestLock.isLocked()) {
         trackedAlphaTestState.disable();
      } else {
         alphaState.alphaTest.setDisabled();
      }

   }

   public static void enableAlpha() {
      if (alphaTestLock.isLocked()) {
         trackedAlphaTestState.enable();
      } else {
         alphaState.alphaTest.setEnabled();
      }

   }

   public static void alphaFunc(int var0, float var1) {
      if (alphaTestLock.isLocked()) {
         trackedAlphaTestState.setFuncAndRef(var0, var1);
      } else if (var0 != alphaState.func || var1 != alphaState.ref) {
         alphaState.func = var0;
         alphaState.ref = var1;
         GL11.glAlphaFunc(var0, var1);
      }

   }

   public static void enableLighting() {
      lightingState.setEnabled();
   }

   public static void disableLighting() {
      lightingState.setDisabled();
   }

   public static void enableLight(int var0) {
      lightState[var0].setEnabled();
   }

   public static void disableLight(int var0) {
      lightState[var0].setDisabled();
   }

   public static void enableColorMaterial() {
      colorMaterialState.colorMaterial.setEnabled();
   }

   public static void disableColorMaterial() {
      colorMaterialState.colorMaterial.setDisabled();
   }

   public static void colorMaterial(int var0, int var1) {
      if (var0 != colorMaterialState.face || var1 != colorMaterialState.mode) {
         colorMaterialState.face = var0;
         colorMaterialState.mode = var1;
         GL11.glColorMaterial(var0, var1);
      }

   }

   public static void disableDepth() {
      depthState.depthTest.setDisabled();
   }

   public static void enableDepth() {
      depthState.depthTest.setEnabled();
   }

   public static void depthFunc(int var0) {
      if (var0 != depthState.depthFunc) {
         depthState.depthFunc = var0;
         GL11.glDepthFunc(var0);
      }

   }

   public static void depthMask(boolean var0) {
      if (var0 != depthState.maskEnabled) {
         depthState.maskEnabled = var0;
         GL11.glDepthMask(var0);
      }

   }

   public static void disableBlend() {
      if (blendLock.isLocked()) {
         trackedBlendState.disable();
      } else {
         blendState.blend.setDisabled();
      }

   }

   public static void enableBlend() {
      if (blendLock.isLocked()) {
         trackedBlendState.enable();
      } else {
         blendState.blend.setEnabled();
      }

   }

   public static void blendFunc(int var0, int var1) {
      if (blendLock.isLocked()) {
         trackedBlendState.setFactors(var0, var1);
      } else if (var0 != blendState.srcFactor || var1 != blendState.dstFactor || var0 != blendState.srcFactorAlpha || var1 != blendState.dstFactorAlpha) {
         blendState.srcFactor = var0;
         blendState.dstFactor = var1;
         blendState.srcFactorAlpha = var0;
         blendState.dstFactorAlpha = var1;
         if (Config.isShaders()) {
            Shaders.shaderUniform4i.setValue(var0, var1, var0, var1);
         }

         GL11.glBlendFunc(var0, var1);
      }

   }

   public static void tryBlendFuncSeparate(int var0, int var1, int var2, int var3) {
      if (blendLock.isLocked()) {
         trackedBlendState.setFactors(var0, var1, var2, var3);
      } else if (var0 != blendState.srcFactor || var1 != blendState.dstFactor || var2 != blendState.srcFactorAlpha || var3 != blendState.dstFactorAlpha) {
         blendState.srcFactor = var0;
         blendState.dstFactor = var1;
         blendState.srcFactorAlpha = var2;
         blendState.dstFactorAlpha = var3;
         if (Config.isShaders()) {
            Shaders.shaderUniform4i.setValue(var0, var1, var2, var3);
         }

         OpenGlHelper.glBlendFunc(var0, var1, var2, var3);
      }

   }

   public static void enableFog() {
      fogState.fog.setEnabled();
   }

   public static void disableFog() {
      fogState.fog.setDisabled();
   }

   public static void setFog(int var0) {
      if (var0 != fogState.mode) {
         fogState.mode = var0;
         GL11.glFogi(2917, var0);
         if (Config.isShaders()) {
            Shaders.setFogMode(var0);
         }
      }

   }

   public static void setFogDensity(float var0) {
      if (var0 < 0.0F) {
         var0 = 0.0F;
      }

      if (var0 != fogState.density) {
         fogState.density = var0;
         GL11.glFogf(2914, var0);
         if (Config.isShaders()) {
            Shaders.setFogDensity(var0);
         }
      }

   }

   public static void setFogStart(float var0) {
      if (var0 != fogState.start) {
         fogState.start = var0;
         GL11.glFogf(2915, var0);
      }

   }

   public static void setFogEnd(float var0) {
      if (var0 != fogState.end) {
         fogState.end = var0;
         GL11.glFogf(2916, var0);
      }

   }

   public static void fog(int var0, FloatBuffer var1) {
      GL11.glFog(var0, var1);
   }

   public static void fogi(int var0, int var1) {
      GL11.glFogi(var0, var1);
   }

   public static void enableCull() {
      cullState.cullFace.setEnabled();
   }

   public static void disableCull() {
      cullState.cullFace.setDisabled();
   }

   public static void cullFace(int var0) {
      if (var0 != cullState.mode) {
         cullState.mode = var0;
         GL11.glCullFace(var0);
      }

   }

   public static void enablePolygonOffset() {
      polygonOffsetState.polygonOffsetFill.setEnabled();
   }

   public static void disablePolygonOffset() {
      polygonOffsetState.polygonOffsetFill.setDisabled();
   }

   public static void doPolygonOffset(float var0, float var1) {
      if (var0 != polygonOffsetState.factor || var1 != polygonOffsetState.units) {
         polygonOffsetState.factor = var0;
         polygonOffsetState.units = var1;
         GL11.glPolygonOffset(var0, var1);
      }

   }

   public static void enableColorLogic() {
      colorLogicState.colorLogicOp.setEnabled();
   }

   public static void disableColorLogic() {
      colorLogicState.colorLogicOp.setDisabled();
   }

   public static void colorLogicOp(int var0) {
      if (var0 != colorLogicState.opcode) {
         colorLogicState.opcode = var0;
         GL11.glLogicOp(var0);
      }

   }

   public static void enableTexGenCoord(GlStateManager$TexGen var0) {
      texGenCoord(var0).textureGen.setEnabled();
   }

   public static void disableTexGenCoord(GlStateManager$TexGen var0) {
      texGenCoord(var0).textureGen.setDisabled();
   }

   public static void texGen(GlStateManager$TexGen var0, int var1) {
      GlStateManager$TexGenCoord var2 = texGenCoord(var0);
      if (var1 != var2.param) {
         var2.param = var1;
         GL11.glTexGeni(var2.coord, 9472, var1);
      }

   }

   public static void texGen(GlStateManager$TexGen var0, int var1, FloatBuffer var2) {
      GL11.glTexGen(texGenCoord(var0).coord, var1, var2);
   }

   public static GlStateManager$TexGenCoord texGenCoord(GlStateManager$TexGen var0) {
      switch (var0.ordinal()) {
         case 0 -> {
            return texGenState.s;
         }
         case 1 -> {
            return texGenState.t;
         }
         case 2 -> {
            return texGenState.r;
         }
         case 3 -> {
            return texGenState.q;
         }
         default -> {
            return texGenState.s;
         }
      }
   }

   public static void setActiveTexture(int var0) {
      if (activeTextureUnit != var0 - OpenGlHelper.defaultTexUnit) {
         activeTextureUnit = var0 - OpenGlHelper.defaultTexUnit;
         OpenGlHelper.setActiveTexture(var0);
      }

   }

   public static void enableTexture2D() {
      textureState[activeTextureUnit].texture2DState.setEnabled();
   }

   public static void disableTexture2D() {
      textureState[activeTextureUnit].texture2DState.setDisabled();
   }

   public static int generateTexture() {
      return GL11.glGenTextures();
   }

   public static void deleteTexture(int var0) {
      if (var0 != 0) {
         GL11.glDeleteTextures(var0);

         for(GlStateManager$TextureState var4 : textureState) {
            if (var4.textureName == var0) {
               var4.textureName = 0;
            }
         }
      }

   }

   public static void bindTexture(int var0) {
      if (var0 != textureState[activeTextureUnit].textureName) {
         textureState[activeTextureUnit].textureName = var0;
         GL11.glBindTexture(3553, var0);
         if (RenderBitsets.isEnabled()) {
            RenderBitsets.markTextureBound(var0);
         }
      }

   }

   public static void enableNormalize() {
      normalizeState.setEnabled();
   }

   public static void disableNormalize() {
      normalizeState.setDisabled();
   }

   public static void shadeModel(int var0) {
      if (var0 != activeShadeModel) {
         activeShadeModel = var0;
         GL11.glShadeModel(var0);
      }

   }

   public static void enableRescaleNormal() {
      rescaleNormalState.setEnabled();
   }

   public static void disableRescaleNormal() {
      rescaleNormalState.setDisabled();
   }

   public static void viewport(int var0, int var1, int var2, int var3) {
      GL11.glViewport(var0, var1, var2, var3);
   }

   public static void colorMask(boolean var0, boolean var1, boolean var2, boolean var3) {
      if (var0 != colorMaskState.red || var1 != colorMaskState.green || var2 != colorMaskState.blue || var3 != colorMaskState.alpha) {
         colorMaskState.red = var0;
         colorMaskState.green = var1;
         colorMaskState.blue = var2;
         colorMaskState.alpha = var3;
         GL11.glColorMask(var0, var1, var2, var3);
      }

   }

   public static void clearDepth(double var0) {
      if (var0 != clearState.depth) {
         clearState.depth = var0;
         GL11.glClearDepth(var0);
      }

   }

   public static void clearColor(float var0, float var1, float var2, float var3) {
      if (var0 != clearState.color.red || var1 != clearState.color.green || var2 != clearState.color.blue || var3 != clearState.color.alpha) {
         clearState.color.red = var0;
         clearState.color.green = var1;
         clearState.color.blue = var2;
         clearState.color.alpha = var3;
         GL11.glClearColor(var0, var1, var2, var3);
      }

   }

   public static void clear(int var0) {
      if (clearEnabled) {
         GL11.glClear(var0);
      }

   }

   public static void matrixMode(int var0) {
      GL11.glMatrixMode(var0);
   }

   public static void loadIdentity() {
      GL11.glLoadIdentity();
   }

   public static void pushMatrix() {
      GL11.glPushMatrix();
   }

   public static void popMatrix() {
      GL11.glPopMatrix();
   }

   public static void getFloat(int var0, FloatBuffer var1) {
      GL11.glGetFloat(var0, var1);
   }

   public static void ortho(double var0, double var2, double var4, double var6, double var8, double var10) {
      GL11.glOrtho(var0, var2, var4, var6, var8, var10);
   }

   public static void rotate(float var0, float var1, float var2, float var3) {
      GL11.glRotatef(var0, var1, var2, var3);
   }

   public static void scale(float var0, float var1, float var2) {
      GL11.glScalef(var0, var1, var2);
   }

   public static void scale(double var0, double var2, double var4) {
      GL11.glScaled(var0, var2, var4);
   }

   public static void translate(float var0, float var1, float var2) {
      GL11.glTranslatef(var0, var1, var2);
   }

   public static void translate(double var0, double var2, double var4) {
      GL11.glTranslated(var0, var2, var4);
   }

   public static void multMatrix(FloatBuffer var0) {
      GL11.glMultMatrix(var0);
   }

   public static void color(float var0, float var1, float var2, float var3) {
      if (var0 != colorState.red || var1 != colorState.green || var2 != colorState.blue || var3 != colorState.alpha) {
         colorState.red = var0;
         colorState.green = var1;
         colorState.blue = var2;
         colorState.alpha = var3;
         GL11.glColor4f(var0, var1, var2, var3);
      }

   }

   public static void color(float var0, float var1, float var2) {
      color(var0, var1, var2, 1.0F);
   }

   public static void resetColor() {
      colorState.red = colorState.green = colorState.blue = colorState.alpha = -1.0F;
   }

   public static void normalPointer(int var0, int var1, ByteBuffer var2) {
      GL11.glNormalPointer(var0, var1, var2);
   }

   public static void texCoordPointer(int var0, int var1, int var2, int var3) {
      GL11.glTexCoordPointer(var0, var1, var2, (long)var3);
   }

   public static void texCoordPointer(int var0, int var1, int var2, ByteBuffer var3) {
      GL11.glTexCoordPointer(var0, var1, var2, var3);
   }

   public static void vertexPointer(int var0, int var1, int var2, int var3) {
      GL11.glVertexPointer(var0, var1, var2, (long)var3);
   }

   public static void vertexPointer(int var0, int var1, int var2, ByteBuffer var3) {
      GL11.glVertexPointer(var0, var1, var2, var3);
   }

   public static void colorPointer(int var0, int var1, int var2, int var3) {
      GL11.glColorPointer(var0, var1, var2, (long)var3);
   }

   public static void colorPointer(int var0, int var1, int var2, ByteBuffer var3) {
      GL11.glColorPointer(var0, var1, var2, var3);
   }

   public static void disableClientState(int var0) {
      GL11.glDisableClientState(var0);
   }

   public static void enableClientState(int var0) {
      GL11.glEnableClientState(var0);
   }

   public static void begin(int var0) {
      GL11.glBegin(var0);
   }

   public static void end() {
      GL11.glEnd();
   }

   public static void drawArrays(int var0, int var1, int var2) {
      GL11.glDrawArrays(var0, var1, var2);
      if (Config.isShaders() && !isCompilingList) {
         int var4 = Shaders.shaderProgram_32.getCountInstances();
         if (var4 > 1) {
            for(int var5 = 1; var5 < var4; ++var5) {
               Shaders.uniformIntTracker_48.setValue(var5);
               GL11.glDrawArrays(var0, var1, var2);
            }

            Shaders.uniformIntTracker_48.setValue(0);
         }
      }

   }

   public static void callList(int var0) {
      GL11.glCallList(var0);
      if (Config.isShaders() && !isCompilingList) {
         int var2 = Shaders.shaderProgram_32.getCountInstances();
         if (var2 > 1) {
            for(int var3 = 1; var3 < var2; ++var3) {
               Shaders.uniformIntTracker_48.setValue(var3);
               GL11.glCallList(var0);
            }

            Shaders.uniformIntTracker_48.setValue(0);
         }
      }

   }

   public static void callLists(IntBuffer var0) {
      GL11.glCallLists(var0);
      if (Config.isShaders() && !isCompilingList) {
         int var2 = Shaders.shaderProgram_32.getCountInstances();
         if (var2 > 1) {
            for(int var3 = 1; var3 < var2; ++var3) {
               Shaders.uniformIntTracker_48.setValue(var3);
               GL11.glCallLists(var0);
            }

            Shaders.uniformIntTracker_48.setValue(0);
         }
      }

   }

   public static void deleteLists(int var0, int var1) {
      GL11.glDeleteLists(var0, var1);
   }

   public static void newList(int var0, int var1) {
      GL11.glNewList(var0, var1);
      isCompilingList = true;
   }

   public static void endList() {
      GL11.glEndList();
      isCompilingList = false;
   }

   public static int getError() {
      return GL11.glGetError();
   }

   public static void texImage2D(int var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, IntBuffer var8) {
      GL11.glTexImage2D(var0, var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public static void texSubImage2D(int var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, IntBuffer var8) {
      GL11.glTexSubImage2D(var0, var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public static void copyTexSubImage2D(int var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      GL11.glCopyTexSubImage2D(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static void getTexImage(int var0, int var1, int var2, int var3, IntBuffer var4) {
      GL11.glGetTexImage(var0, var1, var2, var3, var4);
   }

   public static void texParameterf(int var0, int var1, float var2) {
      GL11.glTexParameterf(var0, var1, var2);
   }

   public static void texParameteri(int var0, int var1, int var2) {
      GL11.glTexParameteri(var0, var1, var2);
   }

   public static int getTexLevelParameteri(int var0, int var1, int var2) {
      return GL11.glGetTexLevelParameteri(var0, var1, var2);
   }

   public static int getActiveTextureUnit() {
      return OpenGlHelper.defaultTexUnit + activeTextureUnit;
   }

   public static void rebindTexture() {
      GL11.glBindTexture(3553, textureState[activeTextureUnit].textureName);
   }

   public static int getBoundTexture() {
      return textureState[activeTextureUnit].textureName;
   }

   public static void checkTexture() {
      if (Config.isMainThread()) {
         int var0 = GL11.glGetInteger(34016);
         int var1 = GL11.glGetInteger(32873);
         int var2 = getActiveTextureUnit();
         int var3 = getBoundTexture();
         if (var3 > 0 && (var0 != var2 || var1 != var3)) {
            Config.info("checkTexture: act: " + var2 + ", glAct: " + var0 + ", tex: " + var3 + ", glTex: " + var1);
         }
      }

   }

   public static void deleteTextures(IntBuffer var0) {
      var0.rewind();

      while(var0.position() < var0.limit()) {
         int var2 = var0.get();
         deleteTexture(var2);
      }

      var0.rewind();
   }

   public static boolean isFogEnabled() {
      return fogState.fog.currentState;
   }

   public static void setFogEnabled(boolean var0) {
      fogState.fog.setState(var0);
   }

   public static void pushAlphaTestState(AlphaTestState var0) {
      if (!alphaTestLock.isLocked()) {
         captureAlphaTestState(trackedAlphaTestState);
         applyAlphaTestState(var0);
         alphaTestLock.acquire();
      }

   }

   public static void popAlphaTestState() {
      if (alphaTestLock.release()) {
         applyAlphaTestState(trackedAlphaTestState);
      }

   }

   public static void captureAlphaTestState(AlphaTestState var0) {
      if (alphaTestLock.isLocked()) {
         var0.processAlphaTestState(trackedAlphaTestState);
      } else {
         var0.setState(alphaState.alphaTest.currentState, alphaState.func, alphaState.ref);
      }

   }

   public static void applyAlphaTestState(AlphaTestState var0) {
      if (alphaTestLock.isLocked()) {
         trackedAlphaTestState.processAlphaTestState(var0);
      } else {
         alphaState.alphaTest.setState(var0.isEnabled());
         alphaFunc(var0.getFunc(), var0.getAmount());
      }

   }

   public static void pushBlendState(BlendState var0) {
      if (!blendLock.isLocked()) {
         captureBlendState(trackedBlendState);
         applyBlendState(var0);
         blendLock.acquire();
      }

   }

   public static void popBlendState() {
      if (blendLock.release()) {
         applyBlendState(trackedBlendState);
      }

   }

   public static void captureBlendState(BlendState var0) {
      if (blendLock.isLocked()) {
         var0.processBlendState(trackedBlendState);
      } else {
         var0.setState(blendState.blend.currentState, blendState.srcFactor, blendState.dstFactor, blendState.srcFactorAlpha, blendState.dstFactorAlpha);
      }

   }

   public static void applyBlendState(BlendState var0) {
      if (blendLock.isLocked()) {
         trackedBlendState.processBlendState(var0);
      } else {
         blendState.blend.setState(var0.isEnabled());
         if (!var0.hasSeparateAlpha()) {
            blendFunc(var0.getSrcFactor(), var0.getDstFactor());
         } else {
            tryBlendFuncSeparate(var0.getSrcFactor(), var0.getDstFactor(), var0.getSrcFactorAlpha(), var0.getDstFactorAlpha());
         }
      }

   }

   public static void multiDrawArrays(int var0, IntBuffer var1, IntBuffer var2) {
      GL14.glMultiDrawArrays(var0, var1, var2);
      if (Config.isShaders() && !isCompilingList) {
         int var4 = Shaders.shaderProgram_32.getCountInstances();
         if (var4 > 1) {
            for(int var5 = 1; var5 < var4; ++var5) {
               Shaders.uniformIntTracker_48.setValue(var5);
               GL14.glMultiDrawArrays(var0, var1, var2);
            }

            Shaders.uniformIntTracker_48.setValue(0);
         }
      }

   }

   static {
      for(int var14 = 0; var14 < 8; ++var14) {
         lightState[var14] = new GlStateManager$BooleanState(16384 + var14);
      }

      for(int var15 = 0; var15 < textureState.length; ++var15) {
         textureState[var15] = new GlStateManager$TextureState();
      }

   }
}
