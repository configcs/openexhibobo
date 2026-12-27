package net.minecraft.client.renderer;

import client.minecraft.Reflector;
import client.minecraft.SVertexBuilder;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public class WorldVertexBufferUploader {
   public void draw(WorldRenderer var1) {
      if (var1.g() > 0) {
         if (var1.getDrawMode() == 7 && Config.isShadersGeometryWorkaround()) {
            var1.a();
         }

         VertexFormat var3 = var1.getVertexFormat();
         int var4 = var3.getNextOffset();
         ByteBuffer var5 = var1.h();
         List var6 = var3.getElements();
         boolean var7 = Reflector.reflectorMethod_85.exists();
         boolean var8 = Reflector.reflectorMethod_86.exists();

         for (int var9 = 0; var9 < var6.size(); var9++) {
            VertexFormatElement var10 = (VertexFormatElement)var6.get(var9);
            VertexFormatElement$EnumUsage var11 = var10.getUsage();
            if (var7) {
               Reflector.invoke(var11, Reflector.reflectorMethod_85, new Object[]{var3, var9, var4, var5});
            } else {
               int var12 = var10.getType().y();
               int var13 = var10.t();
               var5.position(var3.getOffset(var9));
               switch (WorldVertexBufferUploader$1.r[var11.ordinal()]) {
                  case 1:
                     GL11.glVertexPointer(var10.getElementCount(), var12, var4, var5);
                     GL11.glEnableClientState(32884);
                     break;
                  case 2:
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + var13);
                     GL11.glTexCoordPointer(var10.getElementCount(), var12, var4, var5);
                     GL11.glEnableClientState(32888);
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                     break;
                  case 3:
                     GL11.glColorPointer(var10.getElementCount(), var12, var4, var5);
                     GL11.glEnableClientState(32886);
                     break;
                  case 4:
                     GL11.glNormalPointer(var12, var4, var5);
                     GL11.glEnableClientState(32885);
               }
            }
         }

         if (var1.I()) {
            var1.t();
         } else if (Config.isShaders()) {
            SVertexBuilder.drawArrays(var1.getDrawMode(), 0, var1.g(), var1);
         } else {
            GL11.glDrawArrays(var1.getDrawMode(), 0, var1.g());
         }

         int var14 = 0;

         for (int var15 = var6.size(); var14 < var15; var14++) {
            VertexFormatElement var16 = (VertexFormatElement)var6.get(var14);
            VertexFormatElement$EnumUsage var17 = var16.getUsage();
            if (var8) {
               Reflector.invoke(var17, Reflector.reflectorMethod_86, new Object[]{var3, var14, var4, var5});
            } else {
               int var18 = var16.t();
               switch (WorldVertexBufferUploader$1.r[var17.ordinal()]) {
                  case 1:
                     GL11.glDisableClientState(32884);
                     break;
                  case 2:
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + var18);
                     GL11.glDisableClientState(32888);
                     OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                     break;
                  case 3:
                     GL11.glDisableClientState(32886);
                     GlStateManager.resetColor();
                     break;
                  case 4:
                     GL11.glDisableClientState(32885);
               }
            }
         }
      }

      var1.reset();
   }
}
