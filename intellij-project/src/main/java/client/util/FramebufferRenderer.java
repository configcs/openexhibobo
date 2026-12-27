package client.util;

import exhibition.Client;
import exhibition.module.impl.render.TestRearCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;

public class FramebufferRenderer {
   public static boolean bound;
   public static int instanceCount;
   public int width;
   public int height;
   public Framebuffer framebuffer;
   public float yaw;
   public float pitch;
   public double interpolatedX;
   public double interpolatedY;
   public double interpolatedZ;
   public boolean ready;
   public boolean rearCamera;
   public Minecraft mc;

   public FramebufferRenderer() {
      this(false);
   }

   public FramebufferRenderer(boolean var1) {
      this.width = 360;
      this.height = 200;
      this.rearCamera = var1;
      this.mc = Minecraft.getMinecraft();
      this.framebuffer = new Framebuffer(this.width, this.height, true);
      this.createFramebuffer();
      if (instanceCount == 0) {
      }

   }

   public void unbindFramebuffer(boolean var1) {
      if (var1) {
         this.framebuffer.bindFramebuffer(true);
      }

      this.framebuffer.unbindFramebuffer();
      bound = var1;
   }

   public void updateState() {
   }

   public boolean isRearCameraEnabled() {
      return Client.getModuleManager().isClass(TestRearCamera.class);
   }

   public void renderFramebuffer(double var1, double var3, double var5, double var7) {
   }

   public void processEntity_2(Entity var1) {
      this.interpolatedX = var1.lastTickPosX - (var1.lastTickPosX - var1.posX) * (double)this.mc.timer.elapsedPartialTicks;
      this.interpolatedY = var1.lastTickPosY - (var1.lastTickPosY - var1.posY) * (double)this.mc.timer.elapsedPartialTicks;
      this.interpolatedZ = var1.lastTickPosZ - (var1.lastTickPosZ - var1.posZ) * (double)this.mc.timer.elapsedPartialTicks;
   }

   public void processEntity(Entity var1) {
      this.processEntity_2(var1);
      this.yaw = var1.rotationYaw;
      this.pitch = var1.rotationPitch;
   }

   public void createFramebuffer() {
      this.framebuffer.createFramebuffer(this.width, this.height);
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidth(int var1) {
      this.width = var1;
      this.ready = false;
   }

   public int getHeight() {
      return this.height;
   }

   public void setHeight(int var1) {
      this.height = var1;
      this.ready = false;
   }

   public boolean isReady() {
      return this.ready;
   }

   public FramebufferRenderer computeFramebufferRenderer(boolean var1) {
      this.rearCamera = var1;
      return this;
   }

   public static boolean isBound() {
      return bound;
   }

   public static void setBound(boolean var0) {
      bound = var0;
   }
}
