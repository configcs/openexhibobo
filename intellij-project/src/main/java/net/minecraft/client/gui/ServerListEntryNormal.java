package net.minecraft.client.gui;

import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerListEntryNormal implements GuiListExtended$IGuiListEntry {
   public static final Logger logger = LogManager.getLogger();
   public static final ThreadPoolExecutor v = new ScheduledThreadPoolExecutor(5, (new ThreadFactoryBuilder()).setNameFormat("Server Pinger #%d").setDaemon(true).build());
   public static final ResourceLocation UNKNOWN_SERVER = new ResourceLocation("textures/misc/unknown_server.png");
   public static final ResourceLocation SERVER_SELECTION_BUTTONS = new ResourceLocation("textures/gui/server_selection.png");
   public final GuiMultiplayer owner;
   public final Minecraft mc;
   public final ServerData server;
   public final ResourceLocation serverIcon;
   public String R;
   public DynamicTexture I;
   public long Z;

   public ServerListEntryNormal(GuiMultiplayer var1, ServerData var2) {
      this.owner = var1;
      this.server = var2;
      this.mc = Minecraft.getMinecraft();
      this.serverIcon = new ResourceLocation("servers/" + var2.serverIP + "/icon");
      this.I = (DynamicTexture)this.mc.getTextureManager().getTexture(this.serverIcon);
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      if (!this.server.I) {
         this.server.I = true;
         this.server.pingToServer = -2L;
         this.server.serverMOTD = "";
         this.server.populationInfo = "";
         v.submit(new ServerListEntryNormal$1(this));
      }

      boolean var10 = this.server.version > 47;
      boolean var11 = this.server.version < 47;
      boolean var12 = var10 || var11;
      this.mc.fontRendererObj.drawStringWithShadow(this.server.serverName, (float)(var2 + 32 + 3), (float)(var3 + 1), 16777215);
      List var13 = this.mc.fontRendererObj.listFormattedStringToWidth(this.server.serverMOTD, var4 - 32 - 2);

      for(int var14 = 0; var14 < Math.min(var13.size(), 2); ++var14) {
         this.mc.fontRendererObj.drawStringWithShadow((String)var13.get(var14), (float)(var2 + 32 + 3), (float)(var3 + 12 + this.mc.fontRendererObj.FONT_HEIGHT * var14), 8421504);
      }

      String var24 = var12 ? String.valueOf(EnumChatFormatting.DARK_RED) + this.server.gameVersion : this.server.populationInfo;
      int var15 = this.mc.fontRendererObj.getStringWidthCached(var24);
      this.mc.fontRendererObj.drawStringWithShadow(var24, (float)(var2 + var4 - var15 - 15 - 2), (float)(var3 + 1), 8421504);
      byte var16 = 0;
      String var17 = null;
      int var18;
      String var19;
      if (var12) {
         var18 = 5;
         var19 = var10 ? "Client out of date!" : "Server out of date!";
         var17 = this.server.playerList;
      } else if (this.server.I && this.server.pingToServer != -2L) {
         if (this.server.pingToServer < 0L) {
            var18 = 5;
         } else if (this.server.pingToServer < 150L) {
            var18 = 0;
         } else if (this.server.pingToServer < 300L) {
            var18 = 1;
         } else if (this.server.pingToServer < 600L) {
            var18 = 2;
         } else if (this.server.pingToServer < 1000L) {
            var18 = 3;
         } else {
            var18 = 4;
         }

         if (this.server.pingToServer < 0L) {
            var19 = "(no connection)";
         } else {
            var19 = this.server.pingToServer + "ms";
            var17 = this.server.playerList;
         }
      } else {
         var16 = 1;
         var18 = (int)(Minecraft.getSystemTime() / 100L + (long)(var1 * 2) & 7L);
         if (var18 > 4) {
            var18 = 8 - var18;
         }

         var19 = "Pinging...";
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.icons);
      Gui.drawModalRectWithCustomSizedTexture(var2 + var4 - 15, var3, (float)(var16 * 10), (float)(176 + var18 * 8), 10, 8, 256.0F, 256.0F);
      if (this.server.getBase64EncodedIconData() != null && !this.server.getBase64EncodedIconData().equals(this.R)) {
         this.R = this.server.getBase64EncodedIconData();
         this.prepareServerIcon();
         this.owner.getServerList().saveServerList();
      }

      if (this.I != null) {
         this.drawTextureAt(var2, var3, this.serverIcon);
      } else {
         this.drawTextureAt(var2, var3, UNKNOWN_SERVER);
      }

      int var20 = var6 - var2;
      int var21 = var7 - var3;
      if (var20 >= var4 - 15 && var20 <= var4 - 5 && var21 >= 0 && var21 <= 8) {
         this.owner.setHoveringText(var19);
      } else if (var20 >= var4 - var15 - 15 - 2 && var20 <= var4 - 15 - 2 && var21 >= 0 && var21 <= 8) {
         this.owner.setHoveringText(var17);
      }

      if (this.mc.gameSettings.touchscreen || var8) {
         this.mc.getTextureManager().bindTexture(SERVER_SELECTION_BUTTONS);
         Gui.H((float)var2, (float)var3, (float)(var2 + 32), (float)(var3 + 32), -1601138544);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         int var22 = var6 - var2;
         int var23 = var7 - var3;
         if (this.g()) {
            if (var22 < 32 && var22 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.Q(this, var1)) {
            if (var22 < 16 && var23 < 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.E(this, var1)) {
            if (var22 < 16 && var23 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }
      }

   }

   public void drawTextureAt(int var1, int var2, ResourceLocation var3) {
      this.mc.getTextureManager().bindTexture(var3);
      GlStateManager.enableBlend();
      Gui.drawModalRectWithCustomSizedTexture(var1, var2, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      GlStateManager.disableBlend();
   }

   public boolean g() {
      return true;
   }

   public void prepareServerIcon() {
      if (this.server.getBase64EncodedIconData() == null) {
         this.mc.getTextureManager().deleteTexture(this.serverIcon);
         this.I = null;
      } else {
         ByteBuf var2 = Unpooled.copiedBuffer(this.server.getBase64EncodedIconData(), Charsets.UTF_8);
         ByteBuf var3 = Base64.decode(var2);

         BufferedImage var4;
         label80: {
            try {
               var4 = TextureUtil.readBufferedImage(new ByteBufInputStream(var3));
               Validate.validState(var4.getWidth() == 64, "Must be 64 pixels wide", new Object[0]);
               Validate.validState(var4.getHeight() == 64, "Must be 64 pixels high", new Object[0]);
               break label80;
            } catch (Throwable var9) {
               logger.error("Invalid icon for server " + this.server.serverName + " (" + this.server.serverIP + ")", var9);
               this.server.setBase64EncodedIconData((String)null);
            } finally {
               var2.release();
               var3.release();
            }

            return;
         }

         if (this.I == null) {
            this.I = new DynamicTexture(var4.getWidth(), var4.getHeight());
            this.mc.getTextureManager().loadTexture(this.serverIcon, this.I);
         }

         var4.getRGB(0, 0, var4.getWidth(), var4.getHeight(), this.I.getTextureData(), 0, var4.getWidth());
         this.I.updateDynamicTexture();
      }

   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var5 <= 32) {
         if (var5 < 32 && var5 > 16 && this.g()) {
            this.owner.selectServer(var1);
            this.owner.connectToSelected();
            return true;
         }

         if (var5 < 16 && var6 < 16 && this.owner.Q(this, var1)) {
            this.owner.c(this, var1, GuiScreen.isShiftKeyDown());
            return true;
         }

         if (var5 < 16 && var6 > 16 && this.owner.E(this, var1)) {
            this.owner.b(this, var1, GuiScreen.isShiftKeyDown());
            return true;
         }
      }

      this.owner.selectServer(var1);
      if (Minecraft.getSystemTime() - this.Z < 250L) {
         this.owner.connectToSelected();
      }

      this.Z = Minecraft.getSystemTime();
      return false;
   }

   public void setSelected(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }

   public ServerData getServerData() {
      return this.server;
   }
}
