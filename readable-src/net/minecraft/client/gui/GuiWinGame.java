package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.MusicTicker$MusicType;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiWinGame extends GuiScreen {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation MINECRAFT_LOGO = new ResourceLocation("textures/gui/title/minecraft.png");
   public static final ResourceLocation VIGNETTE_TEXTURE = new ResourceLocation("textures/misc/vignette.png");
   public int b;
   public List Y;
   public int L;
   public float o = 0.5F;

   public void updateScreen() {
      MusicTicker var1 = this.mc.getMusicTicker();
      SoundHandler var2 = this.mc.getSoundHandler();
      if (this.b == 0) {
         var1.q();
         var1.o(MusicTicker$MusicType.CREDITS);
         var2.resumeSounds();
      }

      var2.update();
      ++this.b;
      float var3 = (float)(this.L + this.height + this.height + 24) / this.o;
      if ((float)this.b > var3) {
         this.sendRespawnPacket();
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == 1) {
         this.sendRespawnPacket();
      }

   }

   public void sendRespawnPacket() {
      this.mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus$EnumState.PERFORM_RESPAWN));
      this.mc.displayGuiScreen((GuiScreen)null);
   }

   public boolean doesGuiPauseGame() {
      return true;
   }

   public void initGui() {
      if (this.Y == null) {
         this.Y = Lists.newArrayList();

         try {
            String var2 = "";
            String var10000 = String.valueOf(EnumChatFormatting.WHITE);
            String var3 = var10000 + String.valueOf(EnumChatFormatting.OBFUSCATED) + String.valueOf(EnumChatFormatting.GREEN) + String.valueOf(EnumChatFormatting.AQUA);
            short var4 = 274;
            InputStream var5 = this.mc.getResourceManager().getResource(new ResourceLocation("texts/end.txt")).getInputStream();
            BufferedReader var6 = new BufferedReader(new InputStreamReader(var5, Charsets.UTF_8));
            Random var7 = new Random(8124371L);

            while((var2 = var6.readLine()) != null) {
               String var8;
               String var9;
               for(var2 = var2.replaceAll("PLAYERNAME", this.mc.getSession().N()); var2.contains(var3); var2 = var8 + String.valueOf(EnumChatFormatting.WHITE) + String.valueOf(EnumChatFormatting.OBFUSCATED) + "XXXXXXXX".substring(0, var7.nextInt(4) + 3) + var9) {
                  int var10 = var2.indexOf(var3);
                  var8 = var2.substring(0, var10);
                  var9 = var2.substring(var10 + var3.length());
               }

               this.Y.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(var2, var4));
               this.Y.add("");
            }

            var5.close();

            for(int var19 = 0; var19 < 8; ++var19) {
               this.Y.add("");
            }

            var5 = this.mc.getResourceManager().getResource(new ResourceLocation("texts/credits.txt")).getInputStream();
            var6 = new BufferedReader(new InputStreamReader(var5, Charsets.UTF_8));

            while((var2 = var6.readLine()) != null) {
               var2 = var2.replaceAll("PLAYERNAME", this.mc.getSession().N());
               var2 = var2.replaceAll("\t", "    ");
               this.Y.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(var2, var4));
               this.Y.add("");
            }

            var5.close();
            this.L = this.Y.size() * 12;
         } catch (Exception var11) {
            logger.error("Couldn't load credits", var11);
         }
      }

   }

   public void drawWinGameScreen(int var1, int var2, float var3) {
      Tessellator var4 = Tessellator.getInstance();
      WorldRenderer var5 = var4.getWorldRenderer();
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      var5.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      int var6 = this.width;
      float var7 = 0.0F - ((float)this.b + var3) * 0.5F * this.o;
      float var8 = (float)this.height - ((float)this.b + var3) * 0.5F * this.o;
      float var9 = 0.015625F;
      float var10 = ((float)this.b + var3 - 0.0F) * 0.02F;
      float var11 = (float)(this.L + this.height + this.height + 24) / this.o;
      float var12 = (var11 - 20.0F - ((float)this.b + var3)) * 0.005F;
      if (var12 < var10) {
         var10 = var12;
      }

      if (var10 > 1.0F) {
         var10 = 1.0F;
      }

      var10 *= var10;
      var10 = var10 * 96.0F / 255.0F;
      var5.pos((double)0.0F, (double)this.height, (double)this.zLevel).tex((double)0.0F, (double)(var7 * var9)).color(var10, var10, var10, 1.0F).w();
      var5.pos((double)var6, (double)this.height, (double)this.zLevel).tex((double)((float)var6 * var9), (double)(var7 * var9)).color(var10, var10, var10, 1.0F).w();
      var5.pos((double)var6, (double)0.0F, (double)this.zLevel).tex((double)((float)var6 * var9), (double)(var8 * var9)).color(var10, var10, var10, 1.0F).w();
      var5.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)0.0F, (double)(var8 * var9)).color(var10, var10, var10, 1.0F).w();
      var4.draw();
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawWinGameScreen(var1, var2, var3);
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      short var7 = 274;
      int var8 = this.width / 2 - var7 / 2;
      int var9 = this.height + 50;
      float var10 = -((float)this.b + var3) * this.o;
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, var10, 0.0F);
      this.mc.getTextureManager().bindTexture(MINECRAFT_LOGO);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawTexturedModalRect(var8, var9, 0, 0, 155, 44);
      this.drawTexturedModalRect(var8 + 155, var9, 0, 45, 155, 44);
      int var11 = var9 + 200;

      for(int var12 = 0; var12 < this.Y.size(); ++var12) {
         if (var12 == this.Y.size() - 1) {
            float var13 = (float)var11 + var10 - (float)(this.height / 2 - 6);
            if (var13 < 0.0F) {
               GlStateManager.translate(0.0F, -var13, 0.0F);
            }
         }

         if ((float)var11 + var10 + 12.0F + 8.0F > 0.0F && (float)var11 + var10 < (float)this.height) {
            String var15 = (String)this.Y.get(var12);
            if (var15.startsWith("[C]")) {
               this.fontRendererObj.drawStringWithShadow(var15.substring(3), (double)((float)(var8 + (var7 - this.fontRendererObj.getStringWidthCached(var15.substring(3))) / 2)), (double)((float)var11), 16777215);
            } else {
               this.fontRendererObj.fontRandom.setSeed((long)var12 * 4238972211L + (long)(this.b / 4));
               this.fontRendererObj.drawStringWithShadow(var15, (double)((float)var8), (double)((float)var11), 16777215);
            }
         }

         var11 += 12;
      }

      GlStateManager.popMatrix();
      this.mc.getTextureManager().bindTexture(VIGNETTE_TEXTURE);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(0, 769);
      int var14 = this.width;
      int var16 = this.height;
      var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var6.pos((double)0.0F, (double)var16, (double)this.zLevel).tex((double)0.0F, (double)1.0F).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var6.pos((double)var14, (double)var16, (double)this.zLevel).tex((double)1.0F, (double)1.0F).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var6.pos((double)var14, (double)0.0F, (double)this.zLevel).tex((double)1.0F, (double)0.0F).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var6.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)0.0F, (double)0.0F).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var5.draw();
      GlStateManager.disableBlend();
      super.drawScreen(var1, var2, var3);
   }
}
