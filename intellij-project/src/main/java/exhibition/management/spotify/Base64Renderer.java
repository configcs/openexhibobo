package exhibition.management.spotify;

import client.minecraft.optifine.CustomTextureManager;
import com.google.common.base.Charsets;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalNotification;
import com.google.common.collect.Maps;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.lwjgl.opengl.GL11;

public class Base64Renderer {
   public static Cache cache;
   public String base64Text;
   public ITextureObject iTextureObject;
   public ResourceLocation resource;
   public ResourceLocation resource_2;
   public boolean smoothTexture;
   public int x;
   public int y;
   public int width;
   public int height;
   public ThreadDownloadImageData threadDownloadImageData;
   public final Map customTextures;

   public Base64Renderer() {
      this(new ResourceLocation("textures/track.png"));
   }

   public Base64Renderer(ResourceLocation var1) {
      this(var1, 64, 64);
   }

   public Base64Renderer(int var1, int var2) {
      this(new ResourceLocation("textures/track.png"), var1, var2);
   }

   public Base64Renderer(ResourceLocation var1, int var2, int var3) {
      this.smoothTexture = false;
      this.customTextures = Maps.newHashMap();
      this.resource_2 = var1;
      this.width = var2;
      this.height = var3;
   }

   public void drawCurrent() {
      this.drawDefault(this.x, this.y, this.width, this.height);
   }

   public void drawDefault(int var1, int var2, int var3, int var4) {
      this.drawWithColor(var1, var2, var3, var4, 1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void drawWithColor(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      if (this.iTextureObject == null) {
         if (this.resource_2 != null) {
            this.drawTexture(var1, var2, var3, var4, this.resource_2, var5, var6, var7, var8);
         }
      } else {
         this.drawTexture(var1, var2, var3, var4, this.resource, var5, var7, var6, var8);
      }

   }

   public void drawTexture(int var1, int var2, int var3, int var4, ResourceLocation var5, float var6, float var7, float var8, float var9) {
      this.bindTexture(var5);
      GlStateManager.color(var6, var7, var8, var9);
      GlStateManager.disableBlend();
      if (this.smoothTexture) {
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9986);
      }

      Gui.drawModalRectWithCustomSizedTexture(var1, var2, 0.0F, 0.0F, var3, var4, (float)var3, (float)var4);
      if (this.smoothTexture) {
         GL11.glTexParameteri(3553, 10240, 9728);
         GL11.glTexParameteri(3553, 10241, 9984);
      }

   }

   public String getText() {
      return this.base64Text;
   }

   public void setBase64ImageByName(String var1, String var2) {
      this.base64Text = var1;
      this.resource = new ResourceLocation("exhi", var2);
      this.iTextureObject = (ITextureObject)this.getTexture(this.resource);
      this.decodeBase64Text();
   }

   public Object getTexture(Object var1) {
      return var1 instanceof ResourceLocation && ((ResourceLocation)var1).C().equals("exhi") && this.customTextures.containsKey(var1) ? this.customTextures.get(var1) : CustomTextureManager.getITextureObjectForResourceLocation((ResourceLocation)var1);
   }

   public void setBase64Image(String var1, ResourceLocation var2) {
      this.base64Text = var1;
      this.resource = var2;
      this.iTextureObject = (ITextureObject)this.getTexture(this.resource);
      this.decodeBase64Text();
   }

   public void clear() {
      this.processResourceLocation(this.resource);
      this.base64Text = null;
      this.resource = null;
      this.iTextureObject = null;
   }

   public void decodeBase64Text() {
      if (this.base64Text == null) {
         this.processResourceLocation(this.resource);
         this.iTextureObject = null;
      } else {
         ByteBuf var1 = Unpooled.copiedBuffer(this.base64Text, Charsets.UTF_8);
         ByteBuf var2 = null;

         BufferedImage var3;
         label92: {
            try {
               var2 = Base64.decode(var1);
               var3 = getBufferedImageForInputStream(new ByteBufInputStream(var2));
               Validate.validState(var3.getWidth() == this.width, "Must be " + this.width + " pixels wide", new Object[0]);
               Validate.validState(var3.getHeight() == this.height, "Must be " + this.height + " pixels high", new Object[0]);
               break label92;
            } catch (Exception var8) {
               System.out.println("Could not prepare base64 renderer image");
               var8.printStackTrace();
               this.processResourceLocation(this.resource);
               this.iTextureObject = null;
            } finally {
               var1.release();
               if (var2 != null) {
                  var2.release();
               }

            }

            return;
         }

         if (this.iTextureObject == null) {
            this.iTextureObject = (ITextureObject)this.createTexture(this.resource, this.width, this.height);
         }

         this.updateTextureImage(this.iTextureObject, var3);
      }
   }

   public void updateTextureImage(Object var1, BufferedImage var2) {
      var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), ((DynamicTexture)var1).getTextureData(), 0, var2.getWidth());
      ((DynamicTexture)var1).updateDynamicTexture();
   }

   public Object createTexture(Object var1, int var2, int var3) {
      DynamicTexture var5 = new DynamicTexture(var2, var3);
      if (((ResourceLocation)var1).C().equals("exhi")) {
         this.customTextures.put((ResourceLocation)var1, var5);
      } else {
         Minecraft.getMinecraft().getTextureManager().loadTexture((ResourceLocation)var1, var5);
      }

      return var5;
   }

   public void bindTexture(Object var1) {
      if (var1 instanceof ResourceLocation && ((ResourceLocation)var1).C().equals("exhi") && this.customTextures.containsKey(var1)) {
         GlStateManager.bindTexture(((DynamicTexture)this.customTextures.get(var1)).getGlTextureId());
      } else if (var1 instanceof ResourceLocation) {
         Minecraft.getMinecraft().getTextureManager().bindTexture((ResourceLocation)var1);
      }

   }

   public void deleteTexture(Object var1) {
      if (var1 instanceof ResourceLocation && ((ResourceLocation)var1).C().equals("exhi") && this.customTextures.containsKey(var1)) {
         this.customTextures.remove(var1);
         Minecraft.getMinecraft().getTextureManager().deleteTexture((ResourceLocation)var1);
      }

   }

   public static BufferedImage getBufferedImageForInputStream(InputStream var0) throws IOException {
      BufferedImage var1;
      try {
         var1 = ImageIO.read(var0);
      } finally {
         IOUtils.closeQuietly(var0);
      }

      return var1;
   }

   public void processResourceLocation(ResourceLocation var1) {
      this.deleteTexture(var1);
   }

   public int getX() {
      return this.x;
   }

   public void setX(int var1) {
      this.x = var1;
   }

   public int getY() {
      return this.y;
   }

   public void setY(int var1) {
      this.y = var1;
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidth(int var1) {
      this.width = var1;
   }

   public int getHeight() {
      return this.height;
   }

   public void setHeight(int var1) {
      this.height = var1;
   }

   public void setSize(int var1) {
      this.width = var1;
      this.height = var1;
   }

   public boolean isSmoothTexture() {
      return this.smoothTexture;
   }

   public void setSmoothTexture(boolean var1) {
      this.smoothTexture = var1;
   }

   public static Base64Renderer computeBase64Renderer(BufferedImage var0, String var1) {
      Base64Renderer var2 = (Base64Renderer)cache.getIfPresent(var1);
      if (var2 != null) {
         return var2;
      } else {
         Base64Renderer var3 = new Base64Renderer((ResourceLocation)null, var0.getWidth(), var0.getHeight());
         cache.put(var1, var3);

         try {
            ByteBuf var4 = Unpooled.buffer();
            ImageIO.write(var0, "PNG", new ByteBufOutputStream(var4));
            ByteBuf var5 = Base64.encode(var4);
            String var6 = var5.toString(Charsets.UTF_8);
            var3.setBase64ImageByName(var6, var1);
         } catch (Exception var9) {
            PrintStream var10000 = System.out;
            String var7 = String.valueOf(var9);
            var10000.println("Could not load icon " + var1 + var7);
         }

         return var3;
      }
   }

   public static Base64Renderer computeBase64Renderer_2(BufferedImage var0, String var1) {
      Base64Renderer var2 = (Base64Renderer)cache.getIfPresent(var1);
      if (var2 != null) {
         return var2;
      } else {
         Base64Renderer var3 = new Base64Renderer((ResourceLocation)null, var0.getWidth(), var0.getHeight());
         var3.setBufferedImage(var0, var1);
         cache.put(var1, var3);
         return var3;
      }
   }

   public void setBufferedImage(BufferedImage var1, String var2) {
      this.resource = new ResourceLocation("exhi", var2);
      this.iTextureObject = (ITextureObject)this.createTexture(this.resource, var1.getWidth(), var1.getHeight());
      this.updateTextureImage(this.iTextureObject, var1);
   }

   public static void lambda$static$1(RemovalNotification var0) {
      Base64Renderer var1 = (Base64Renderer)var0.getValue();
      if (var1 != null) {
         var1.clear();
      }

   }

   public static int lambda$static$0(String var0, Base64Renderer var1) {
      String var2 = var1.getText();
      return var2 == null ? 0 : var2.length();
   }

   static {
      cache = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).maximumWeight(1000000L).weigher(Base64Renderer::lambda$static$0).removalListener(Base64Renderer::lambda$static$1).build();
   }
}
