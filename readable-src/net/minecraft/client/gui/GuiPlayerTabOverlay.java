package net.minecraft.client.gui;

import client.management.FriendManager;
import client.management.NickDetectorManager;
import client.management.OnlineUser;
import client.management.TargetManager;
import client.util.ChatRankFormatter;
import client.util.ColorUtil;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import exhibition.Client;
import exhibition.management.OnlineUsersManager;
import exhibition.module.impl.other.StreamerMode;
import exhibition.module.impl.render.TargetESP;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.IScoreObjectiveCriteria$EnumRenderType;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings$GameType;

public class GuiPlayerTabOverlay extends Gui {
   public static final Ordering C = Ordering.from(new GuiPlayerTabOverlay$PlayerComparator());
   public final Minecraft mc;
   public final GuiIngame guiIngame;
   public IChatComponent footer;
   public IChatComponent header;
   public long lastTimeOpened;
   public boolean isBeingRendered;

   public GuiPlayerTabOverlay(Minecraft var1, GuiIngame var2) {
      this.mc = var1;
      this.guiIngame = var2;
   }

   public String D(NetworkPlayerInfo var1) {
      String var3 = var1.getDisplayName() != null ? var1.getDisplayName().getFormattedText() : ScorePlayerTeam.formatPlayerName(var1.getPlayerTeam(), var1.getGameProfile().getName());

      try {
         OnlineUsersManager var4 = OnlineUsersManager.getInstance();
         String var5 = var1.getGameProfile().getName();
         OnlineUser var6 = var4.getOnlineUser(var5);
         if (var6 != null) {
            var3 = ChatRankFormatter.insertRankTag(var3, var5, var6.username, var6.rank);
         }
      } catch (Exception var8) {
      }

      if (Client.getModuleManager().isClass(StreamerMode.class) && (Boolean)((StreamerMode)Client.getModuleManager().getObjectForClass(StreamerMode.class)).computeSetting("PROTECT").getValue() && this.mc.thePlayer != null) {
         if (var3.contains(Minecraft.getMinecraft().session.getProfile().getName())) {
            var3 = var3.replace(Minecraft.getMinecraft().session.getProfile().getName(), "§d§l" + Client.getAuthenticatedUser().getForumUsername() + "§r");
         } else {
            for(Map.Entry var10 : client.util.DecompilerRuntime.<Map.Entry>asIterable(FriendManager.hashMap.entrySet())) {
               String var11 = (String)var10.getKey();
               String var7 = (String)var10.getValue();
               if (var3.contains(var11) && var11.length() >= 3) {
                  var3 = var3.replace(var11, "§d§l" + var7 + "§r");
               }
            }
         }
      }

      return var3;
   }

   public void updatePlayerList(boolean var1) {
      if (var1 && !this.isBeingRendered) {
         this.lastTimeOpened = Minecraft.getSystemTime();
      }

      this.isBeingRendered = var1;
   }

   public void renderPlayerlist(int var1, Scoreboard var2, ScoreObjective var3) {
      if (!Client.getModuleManager().isClass(StreamerMode.class) || !StreamerMode.hideTabList) {
         NetHandlerPlayClient var5 = this.mc.thePlayer.sendQueue;
         List var6 = C.sortedCopy(var5.getPlayerInfoMap());
         int var7 = 0;
         int var8 = 0;

         for(NetworkPlayerInfo var10 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(var6)) {
            int var11 = this.mc.fontRendererObj.getStringWidthCached(this.D(var10));
            var7 = Math.max(var7, var11);
            if (var3 != null && var3.getRenderType() != IScoreObjectiveCriteria$EnumRenderType.HEARTS) {
               FontRenderer var10000 = this.mc.fontRendererObj;
               Score var10001 = var2.getValueFromObjective(var10.getGameProfile().getName(), var3);
               var11 = var10000.getStringWidthCached(" " + var10001.getScorePoints());
               var8 = Math.max(var8, var11);
            }
         }

         var6 = var6.subList(0, Math.min(var6.size(), 80));
         int var38 = var6.size();
         int var39 = var38;

         int var41;
         for(var41 = 1; var39 > 20; var39 = (var38 + var41 - 1) / var41) {
            ++var41;
         }

         boolean var12 = this.mc.isIntegratedServerRunning() || this.mc.getNetHandler().getNetworkManager().getIsencrypted();
         int var13;
         if (var3 != null) {
            if (var3.getRenderType() == IScoreObjectiveCriteria$EnumRenderType.HEARTS) {
               var13 = 90;
            } else {
               var13 = var8;
            }
         } else {
            var13 = 0;
         }

         int var14 = Math.min(var41 * ((var12 ? 9 : 0) + var7 + var13 + 13), var1 - 50) / var41;
         int var15 = var1 / 2 - (var14 * var41 + (var41 - 1) * 5) / 2;
         int var16 = 10;
         int var17 = var14 * var41 + (var41 - 1) * 5;
         List var18 = null;
         List var19 = null;
         if (this.header != null) {
            var18 = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), var1 - 50);

            for(String var21 : client.util.DecompilerRuntime.<String>asIterable(var18)) {
               var17 = Math.max(var17, this.mc.fontRendererObj.getStringWidthCached(var21));
            }
         }

         if (this.footer != null) {
            var19 = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), var1 - 50);

            for(String var47 : client.util.DecompilerRuntime.<String>asIterable(var19)) {
               var17 = Math.max(var17, this.mc.fontRendererObj.getStringWidthCached(var47));
            }
         }

         if (var18 != null) {
            H((float)(var1 / 2 - var17 / 2 - 1), (float)(var16 - 1), (float)(var1 / 2 + var17 / 2 + 1), (float)(var16 + var18.size() * this.mc.fontRendererObj.FONT_HEIGHT), Integer.MIN_VALUE);

            for(String var48 : client.util.DecompilerRuntime.<String>asIterable(var18)) {
               int var22 = this.mc.fontRendererObj.getStringWidthCached(var48);
               this.mc.fontRendererObj.drawStringWithShadow(var48, (double)((float)(var1 / 2 - var22 / 2)), (double)((float)var16), -1);
               var16 += this.mc.fontRendererObj.FONT_HEIGHT;
            }

            ++var16;
         }

         H((float)(var1 / 2 - var17 / 2 - 1), (float)(var16 - 1), (float)(var1 / 2 + var17 / 2 + 1), (float)(var16 + var39 * 9), Integer.MIN_VALUE);

         for(int var45 = 0; var45 < var38; ++var45) {
            int var49 = var45 / var39;
            int var51 = var45 % var39;
            int var23 = var15 + var49 * var14 + var49 * 5;
            int var24 = var16 + var51 * 9;
            H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), 553648127);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            if (var45 < var6.size()) {
               NetworkPlayerInfo var25 = (NetworkPlayerInfo)var6.get(var45);
               String var26 = this.D(var25);
               GameProfile var27 = var25.getGameProfile();
               OnlineUsersManager var28 = OnlineUsersManager.getInstance();
               OnlineUser var29 = var28.getOnlineUser(var27.getName());
               String var30 = var27.getName();
               if (var29 != null) {
                  H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), ColorUtil.toArgb(0, 255, 255, 160));
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               } else if (FriendManager.isFriend(var30)) {
                  H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), ColorUtil.toArgb(0, 255, 255, 160));
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               } else if (TargetManager.isTargeted(var30)) {
                  H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), ColorUtil.toArgb(255, 0, 0, 160));
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               } else if (NickDetectorManager.INSTANCE.isNickname(var30)) {
                  H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), ColorUtil.toArgb(255, 255, 0, 160));
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               } else {
                  EntityPlayer var31 = this.mc.theWorld.getPlayerEntityByUUID(var27.getId());
                  if (var31 != null && TargetESP.isEntityPlayer(var31)) {
                     H((float)var23, (float)var24, (float)(var23 + var14), (float)(var24 + 8), ColorUtil.toArgb(234, 36, 255, 100));
                     GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                  }
               }

               if (var12) {
                  EntityPlayer var54 = this.mc.theWorld.getPlayerEntityByUUID(var27.getId());
                  boolean var32 = var54 != null && var54.isWearing(EnumPlayerModelParts.CAPE) && (var27.getName().equals("Dinnerbone") || var27.getName().equals("Grumm"));
                  this.mc.getTextureManager().bindTexture(var25.getLocationSkin());
                  int var33 = 8 + (var32 ? 8 : 0);
                  int var34 = 8 * (var32 ? -1 : 1);
                  Gui.drawScaledCustomSizeModalRect(var23, var24, 8.0F, (float)var33, 8, var34, 8, 8, 64.0F, 64.0F);
                  if (var54 != null && var54.isWearing(EnumPlayerModelParts.HAT)) {
                     int var35 = 8 + (var32 ? 8 : 0);
                     int var36 = 8 * (var32 ? -1 : 1);
                     Gui.drawScaledCustomSizeModalRect(var23, var24, 40.0F, (float)var35, 8, var36, 8, 8, 64.0F, 64.0F);
                  }

                  var23 += 9;
               }

               if (var25.getGameType() == WorldSettings$GameType.SPECTATOR) {
                  String var57 = String.valueOf(EnumChatFormatting.ITALIC);
                  var26 = var57 + var26;
                  this.mc.fontRendererObj.drawStringWithShadow(var26, (double)((float)var23), (double)((float)var24), -1862270977);
               } else {
                  this.mc.fontRendererObj.drawStringWithShadow(var26, (double)((float)var23), (double)((float)var24), -1);
               }

               if (var3 != null && var25.getGameType() != WorldSettings$GameType.SPECTATOR) {
                  int var55 = var23 + var7 + 1;
                  int var56 = var55 + var13;
                  if (var56 - var55 > 5) {
                     this.drawScoreboardValues(var3, var24, var27.getName(), var55, var56, var25);
                  }
               }

               this.drawPing(var14, var23 - (var12 ? 9 : 0), var24, var25);
            }
         }

         if (var19 != null) {
            var16 = var16 + var39 * 9 + 1;
            H((float)(var1 / 2 - var17 / 2 - 1), (float)(var16 - 1), (float)(var1 / 2 + var17 / 2 + 1), (float)(var16 + var19.size() * this.mc.fontRendererObj.FONT_HEIGHT), Integer.MIN_VALUE);

            for(String var50 : client.util.DecompilerRuntime.<String>asIterable(var19)) {
               int var52 = this.mc.fontRendererObj.getStringWidthCached(var50);
               this.mc.fontRendererObj.drawStringWithShadow(var50, (double)((float)(var1 / 2 - var52 / 2)), (double)((float)var16), -1);
               var16 += this.mc.fontRendererObj.FONT_HEIGHT;
            }
         }

      }
   }

   public void drawPing(int var1, int var2, int var3, NetworkPlayerInfo var4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(icons);
      byte var6 = 0;
      byte var7 = 0;
      if (var4.N() < 0) {
         var7 = 5;
      } else if (var4.N() < 150) {
         var7 = 0;
      } else if (var4.N() < 300) {
         var7 = 1;
      } else if (var4.N() < 600) {
         var7 = 2;
      } else if (var4.N() < 1000) {
         var7 = 3;
      } else {
         var7 = 4;
      }

      this.zLevel += 100.0F;
      this.drawTexturedModalRect(var2 + var1 - 11, var3, 0 + var6 * 10, 176 + var7 * 8, 10, 8);
      this.zLevel -= 100.0F;
   }

   public void drawScoreboardValues(ScoreObjective var1, int var2, String var3, int var4, int var5, NetworkPlayerInfo var6) {
      int var8 = var1.getScoreboard().getValueFromObjective(var3, var1).getScorePoints();
      if (var1.getRenderType() == IScoreObjectiveCriteria$EnumRenderType.HEARTS) {
         this.mc.getTextureManager().bindTexture(icons);
         if (this.lastTimeOpened == var6.b()) {
            if (var8 < var6.f()) {
               var6.a(Minecraft.getSystemTime());
               var6.f((long)(this.guiIngame.getUpdateCounter() + 20));
            } else if (var8 > var6.f()) {
               var6.a(Minecraft.getSystemTime());
               var6.f((long)(this.guiIngame.getUpdateCounter() + 10));
            }
         }

         if (Minecraft.getSystemTime() - var6.m() > 1000L || this.lastTimeOpened != var6.b()) {
            var6.r(var8);
            var6.d(var8);
            var6.a(Minecraft.getSystemTime());
         }

         var6.G(this.lastTimeOpened);
         var6.r(var8);
         int var9 = MathHelper.ceilFloat((float)Math.max(var8, var6.M()) / 2.0F);
         int var10 = Math.max(MathHelper.ceilFloat((float)(var8 / 2)), Math.max(MathHelper.ceilFloat((float)(var6.M() / 2)), 10));
         boolean var11 = var6.k() > (long)this.guiIngame.getUpdateCounter() && (var6.k() - (long)this.guiIngame.getUpdateCounter()) / 3L % 2L == 1L;
         if (var9 > 0) {
            float var12 = Math.min((float)(var5 - var4 - 4) / (float)var10, 9.0F);
            if (var12 > 3.0F) {
               for(int var13 = var9; var13 < var10; ++var13) {
                  this.drawTexturedModalRect((float)var4 + (float)var13 * var12, (float)var2, var11 ? 25 : 16, 0, 9, 9);
               }

               for(int var17 = 0; var17 < var9; ++var17) {
                  this.drawTexturedModalRect((float)var4 + (float)var17 * var12, (float)var2, var11 ? 25 : 16, 0, 9, 9);
                  if (var11) {
                     if (var17 * 2 + 1 < var6.M()) {
                        this.drawTexturedModalRect((float)var4 + (float)var17 * var12, (float)var2, 70, 0, 9, 9);
                     }

                     if (var17 * 2 + 1 == var6.M()) {
                        this.drawTexturedModalRect((float)var4 + (float)var17 * var12, (float)var2, 79, 0, 9, 9);
                     }
                  }

                  if (var17 * 2 + 1 < var8) {
                     this.drawTexturedModalRect((float)var4 + (float)var17 * var12, (float)var2, var17 >= 10 ? 160 : 52, 0, 9, 9);
                  }

                  if (var17 * 2 + 1 == var8) {
                     this.drawTexturedModalRect((float)var4 + (float)var17 * var12, (float)var2, var17 >= 10 ? 169 : 61, 0, 9, 9);
                  }
               }
            } else {
               float var18 = MathHelper.clamp_float((float)var8 / 20.0F, 0.0F, 1.0F);
               int var14 = (int)((1.0F - var18) * 255.0F) << 16 | (int)(var18 * 255.0F) << 8;
               String var15 = "" + (float)var8 / 2.0F;
               if (var5 - this.mc.fontRendererObj.getStringWidthCached(var15 + "hp") >= var4) {
                  var15 = var15 + "hp";
               }

               this.mc.fontRendererObj.drawStringWithShadow(var15, (double)((float)((var5 + var4) / 2 - this.mc.fontRendererObj.getStringWidthCached(var15) / 2)), (double)((float)var2), var14);
            }
         }
      } else {
         String var10000 = String.valueOf(EnumChatFormatting.YELLOW);
         String var16 = var10000 + var8;
         this.mc.fontRendererObj.drawStringWithShadow(var16, (double)((float)(var5 - this.mc.fontRendererObj.getStringWidthCached(var16))), (double)((float)var2), 16777215);
      }

   }

   public void setFooter(IChatComponent var1) {
      this.footer = var1;
   }

   public void setHeader(IChatComponent var1) {
      this.header = var1;
   }

   public void resetFooterHeader() {
      this.header = null;
      this.footer = null;
   }
}
