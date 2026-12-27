package client.util;

import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;

public final class StencilUtil {
   public static final StencilUtil INSTANCE = new StencilUtil();
   public final HashMap hashMap = new HashMap();
   public int currentLayer = 1;
   public boolean alwaysPass;

   public static StencilUtil getINSTANCE() {
      return INSTANCE;
   }

   public void setAlwaysPass(boolean var1) {
      this.alwaysPass = var1;
   }

   public static void initStencilBuffer() {
      Framebuffer var0 = Minecraft.getMinecraft().getFramebuffer();
      if (var0 != null && var0.depthBuffer > -1) {
         EXTFramebufferObject.glDeleteRenderbuffersEXT(var0.depthBuffer);
         int var1 = EXTFramebufferObject.glGenRenderbuffersEXT();
         EXTFramebufferObject.glBindRenderbufferEXT(36161, var1);
         EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
         EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, var1);
         EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, var1);
         var0.depthBuffer = -1;
      }

   }

   public static void processFramebuffer(Framebuffer var0) {
      EXTFramebufferObject.glDeleteRenderbuffersEXT(var0.depthBuffer);
      int var1 = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, var1);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, var1);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, var1);
   }

   public void pushLayer() {
      if (this.currentLayer == 1) {
         GL11.glClearStencil(0);
         GL11.glClear(1024);
      }

      GL11.glEnable(2960);
      ++this.currentLayer;
      if (this.currentLayer > this.getMaxMask()) {
         System.out.println("StencilUtil: Reached maximum amount of layers!");
         this.currentLayer = 1;
      }

   }

   public void popLayer() {
      if (this.currentLayer == 1) {
         System.out.println("StencilUtil: No layers found!");
      } else {
         --this.currentLayer;
         if (this.currentLayer == 1) {
            GL11.glDisable(2960);
         }

         StencilState var2 = (StencilState)this.hashMap.remove(this.currentLayer);
         if (var2 != null) {
            var2.apply();
         }

      }
   }

   public void resetLayers() {
      GL11.glClearStencil(0);
      GL11.glClear(1024);
      this.hashMap.clear();
      this.currentLayer = 1;
   }

   public void beginWriteStencil() {
      this.applyState(new StencilState(this, this.alwaysPass ? 519 : 512, this.currentLayer, this.getMaxMask(), 7681, 7680, 7680));
   }

   public void beginWriteStencil(boolean var1) {
      this.applyState(new StencilState(this, this.alwaysPass ? 519 : 512, var1 ? this.currentLayer : this.currentLayer - 1, this.getMaxMask(), 7681, 7681, 7681));
   }

   public void applyNotEqualStencil() {
      this.applyState(new StencilState(this, 517, this.currentLayer, this.getMaxMask(), 7680, 7680, 7680));
   }

   public void applyEqualStencil() {
      this.applyState(new StencilState(this, 514, this.currentLayer, this.getMaxMask(), 7680, 7680, 7680));
   }

   public void applyState(StencilState var1) {
      GL11.glStencilFunc(StencilState.stencilFunc, StencilState.ref, StencilState.mask);
      GL11.glStencilOp(StencilState.sfail, StencilState.dpfail, StencilState.dppass);
      this.hashMap.put(this.currentLayer, var1);
   }

   public StencilState getStencilState() {
      return (StencilState)this.hashMap.get(this.currentLayer);
   }

   public int getCurrentLayer() {
      return this.currentLayer;
   }

   public int getStencilBits() {
      return GL11.glGetInteger(3415);
   }

   public int getMaxMask() {
      return (int)(Math.pow((double)2.0F, (double)this.getStencilBits()) - (double)1.0F);
   }

   public void drawCircle(double var1, double var3, double var5) {
      GL11.glBegin(6);
      int var8 = 0;
      if (var8 <= 360) {
         double var9 = Math.sin((double)var8 * Math.PI / (double)180.0F) * var5;
         double var11 = Math.cos((double)var8 * Math.PI / (double)180.0F) * var5;
         GL11.glVertex2d(var1 + var9, var3 + var11);
         ++var8;
      }

      GL11.glEnd();
   }

   public void drawRect(double var1, double var3, double var5, double var7) {
      GL11.glBegin(7);
      GL11.glVertex2d(var1, var7);
      GL11.glVertex2d(var5, var7);
      GL11.glVertex2d(var5, var3);
      GL11.glVertex2d(var1, var3);
      GL11.glEnd();
   }
}
