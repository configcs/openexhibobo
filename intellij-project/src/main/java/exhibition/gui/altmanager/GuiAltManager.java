package exhibition.gui.altmanager;

import client.gui.altmanager.AccountButton;
import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltSortType;
import client.gui.altmanager.AltStatus;
import client.management.DiscordRpcManager;
import client.management.NotificationType;
import client.misc.YqEnumSwitchMap;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.security.AuthServer;
import exhibition.Client;
import exhibition.gui.generators.gui.AlteningGeneratorGUI;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.management.notifications.NotificationManager;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiAltManager extends PanoramaScreen {
   public GuiButton guiButton;
   public GuiButton guiButton_2;
   public GuiButton guiButton_3;
   public AltLoginThread altLoginThread;
   public int scrollOffset;
   public AltAccount altAccount = null;
   public String statusText = EnumChatFormatting.GRAY + "Idle...";
   public boolean draggingScrollbar = false;
   public GuiScreen screen;
   public GuiTextField guiTextField;
   public static AltSortType altSortType = AltSortType.Chronological;
   public AccountButton accountButton;

   public GuiAltManager(GuiScreen var1) {
      this.screen = var1;
   }

   @Override
   public void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 1:
            if (!this.altAccount.isValidForAltService()) {
               if (!Client.altService.toggleServer()) {
                  NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
                  return;
               }

               if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
                  Client.sSLVerification.enableTrustAll();
               } else {
                  Client.sSLVerification.restoreDefaultSsl();
               }

               NotificationManager.getInstance()
                  .postTyped("Swapped Service", "Logging in with " + Client.altService.getAuthServer().getText_2(), NotificationType.notificationType_4);
            }

            (this.altLoginThread = new AltLoginThread(this.altAccount)).start();
            break;
         case 2:
            if (this.altLoginThread != null) {
               this.altLoginThread = null;
            }

            if (this.altAccount == null) {
               return;
            }

            if (AltManager.alts.remove(this.altAccount)) {
               this.statusText = "§aRemoved.";
            }

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (Exception var12) {
            }

            this.altAccount = null;
            break;
         case 3:
            this.mc.displayGuiScreen(new GuiAddAlt(this));
            break;
         case 4:
            this.mc.displayGuiScreen(new GuiAltLogin(this));
            break;
         case 5:
            if (!AltManager.alts.isEmpty()) {
               List var22 = AltManager.alts;
               Random var27 = new Random();
               AltAccount var29 = (AltAccount)var22.get(var27.nextInt(AltManager.alts.size()));
               if (!var29.isValidForAltService()) {
                  if (!Client.altService.toggleServer()) {
                     NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
                     return;
                  }

                  if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
                     Client.sSLVerification.enableTrustAll();
                  } else {
                     Client.sSLVerification.restoreDefaultSsl();
                  }

                  NotificationManager.getInstance()
                     .postTyped("Swapped Service", "Logging in with " + Client.altService.getAuthServer().getText_2(), NotificationType.notificationType_4);
               }

               (this.altLoginThread = new AltLoginThread(var29)).start();
            }
            break;
         case 6:
            this.mc.displayGuiScreen(new GuiRenameAlt(this));
            break;
         case 7:
            this.mc.displayGuiScreen(this.screen);
            break;
         case 8:
            try {
               AltManager.alts.clear();
               Client.getFileManager().getAltFileForClass(Alts.class).processFile();
            } catch (IOException var11) {
               var11.printStackTrace();
            }

            this.statusText = "§bReloaded!";
            break;
         case 9:
            if (AltManager.altAccount != null) {
               NotificationManager.getInstance()
                  .postNotification(
                     "Logging In!", "Logging into last alt (" + AltManager.altAccount.getDisplayName() + ")", 2000L, NotificationType.notificationType_3
                  );
               if (!AltManager.altAccount.isValidForAltService()) {
                  if (!Client.altService.toggleServer()) {
                     NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
                     return;
                  }

                  if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
                     Client.sSLVerification.enableTrustAll();
                  } else {
                     Client.sSLVerification.restoreDefaultSsl();
                  }

                  NotificationManager.getInstance()
                     .postTyped("Swapped Service", "Logging in with " + Client.altService.getAuthServer().getText_2(), NotificationType.notificationType_4);
               }

               (this.altLoginThread = new AltLoginThread(AltManager.altAccount)).start();
            }
            break;
         case 10:
            switch (altSortType) {
               case Chronological:
                  altSortType = AltSortType.Status;
                  break;
               case Name:
                  altSortType = AltSortType.TheAltening;
                  break;
               case Status:
                  altSortType = AltSortType.Name;
                  break;
               case TheAltening:
                  altSortType = AltSortType.Chronological;
            }

            this.accountButton.displayString = altSortType.toString();
            break;
         case 11:
            if (!AltManager.alts.isEmpty()) {
               List var21 = AltManager.alts;
               Random var26 = new Random();
               List var28 = (List) (var21.stream()
                  .filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isNotBanned())
                  .filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isValidForAltService())
                  .filter((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$5((client.gui.altmanager.AltAccount) p0))
                  .collect(Collectors.toList()));
               if (var28.isEmpty()) {
                  return;
               }

               AltAccount var6 = (AltAccount)var28.get(var26.nextInt(var28.size()));

               try {
                  if (!var6.isValidForAltService()) {
                     if (!Client.altService.toggleServer()) {
                        NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
                        return;
                     }

                     if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
                        Client.sSLVerification.enableTrustAll();
                     } else {
                        Client.sSLVerification.restoreDefaultSsl();
                     }

                     NotificationManager.getInstance()
                        .postTyped("Swapped Service", "Logging in with " + Client.altService.getAuthServer().getText_2(), NotificationType.notificationType_4);
                  }

                  (this.altLoginThread = new AltLoginThread(var6)).start();
               } catch (Exception var13) {
                  this.statusText = "§cError with random alt";
               }
            }
            break;
         case 12:
            this.mc.displayGuiScreen(new AlteningGeneratorGUI(this));
            break;
         case 13:
            if (!Client.altService.toggleServer()) {
               NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
            }

            if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
               Client.sSLVerification.enableTrustAll();
            } else {
               Client.sSLVerification.restoreDefaultSsl();
            }

            var1.displayString = Client.altService.getAuthServer().getText_2();
            break;
         case 14:
            if (AltManager.alts.isEmpty()) {
               return;
            }

            List var20 = AltManager.alts;
            List var25 = (List) (var20.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$0(((client.gui.altmanager.AltAccount) p0))).collect(Collectors.toList()));
            var25.forEach((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$1(((client.gui.altmanager.AltAccount) p0)));
            this.statusText = "Removed §c" + var25.size() + "§f NW alts.";
            NotificationManager.getInstance()
               .postTyped("Removed Alts", "Removed §c" + var25.size() + "§r Not Working alts.", NotificationType.notificationType_3);

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (Exception var15) {
            }
            break;
         case 15:
            if (AltManager.alts.isEmpty()) {
               return;
            }

            List var19 = AltManager.alts;
            List var24 = (List) (var19.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$2(((client.gui.altmanager.AltAccount) p0))).collect(Collectors.toList()));
            var19.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$3(((client.gui.altmanager.AltAccount) p0))).forEach((java.lang.Object p0) -> var24.add(p0));
            var24.forEach((java.lang.Object p0) -> GuiAltManager.lambda$actionPerformed$4(((client.gui.altmanager.AltAccount) p0)));
            this.statusText = "Removed §c" + var24.size() + "§f Banned alts.";
            NotificationManager.getInstance().postTyped("Removed Alts", "Removed §c" + var24.size() + "§r Banned alts.", NotificationType.notificationType_3);

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (Exception var14) {
            }
            break;
         case 16:
            try (PrintWriter var18 = new PrintWriter(new FileWriter(new File(Client.getFile_3().getAbsolutePath() + File.separator + "AltExport.txt")))) {
               for (AltAccount var5 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
                  if (var5.getAltStatus() != AltStatus.Banned && var5.getAltStatus() != AltStatus.TempBan && !var5.isAltComEmail()) {
                     var18.println(var5.getText_2() + ":" + var5.getText_3());
                  }
               }

               var18.flush();
            } catch (IOException var17) {
               var17.printStackTrace();
            }
            break;
         case 4206969:
            if (this.altAccount != null) {
               this.altAccount.setFavorite(!this.altAccount.isFavorite());
               this.statusText = this.altAccount.isFavorite() ? "§6Favorited Alt." : "§cUnfavorited Alt.";

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var10) {
                  var10.printStackTrace();
               }
            } else if (!AltManager.alts.isEmpty()) {
               for (AltAccount var4 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
                  if (var4.getDisplayName().equals(this.mc.session.N())) {
                     this.altAccount = var4;
                     this.altAccount.setFavorite(!this.altAccount.isFavorite());
                     this.statusText = this.altAccount.isFavorite() ? "§6Favorited Alt." : "§cUnfavorited Alt.";

                     try {
                        Client.getFileManager().getAltFileForClass(Alts.class).save();
                     } catch (IOException var9) {
                        var9.printStackTrace();
                     }
                     break;
                  }
               }
            }
      }
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      this.renderPanorama(var1, var2, var3);
      List var5 = this.getFilteredAlts();
      int var6 = (34 + this.height - 51) / 26 - 3;
      float var7 = this.scrollOffset / 26.0F;
      float var8 = var5.size() * 26.0F;
      int var9 = var8 > var6 * 26 ? var5.size() * 26 - var6 * 26 : 0;
      if (Mouse.hasWheel()) {
         int var10 = Mouse.getDWheel();
         if (var10 < 0 && this.scrollOffset < var9) {
            this.scrollOffset += 26;
            if (this.scrollOffset < 0) {
               this.scrollOffset = 0;
            }
         } else if (var10 > 0) {
            this.scrollOffset -= 26;
            if (this.scrollOffset < 0) {
               this.scrollOffset = 0;
            }
         }
      }

      StringBuilder var33 = new StringBuilder(Minecraft.getMinecraft().session.N());

      for (AltAccount var12 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
         if (var12.getDisplayName().contentEquals(var33)) {
            if (var12.getAltStatus() == AltStatus.Banned) {
               var33.insert(0, "§c");
            }

            if (var12.getAltStatus() == AltStatus.TempBan) {
               var33.insert(0, "§6");
            }
         }
      }

      String var34 = var33.toString();
      this.Q(this.fontRendererObj, var34, 10, 10, 14540253);
      FontRenderer var35 = this.fontRendererObj;
      int var10000 = AltManager.alts.size();
      long var10001 = AltManager.alts.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$drawScreen$6(((client.gui.altmanager.AltAccount) p0))).count();
      long var10002 = AltManager.alts.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$drawScreen$7(((client.gui.altmanager.AltAccount) p0))).count();
      long var23 = AltManager.alts.stream().filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isNotBanned()).count();
      long var25 = AltManager.alts.stream().filter((java.lang.Object p0) -> GuiAltManager.lambda$drawScreen$8(((client.gui.altmanager.AltAccount) p0))).count();
      long var27 = var10002;
      long var29 = var10001;
      int var31 = var10000;
      String var13 = "Alts: " + var31 + " | Ban: " + var29 + " | Temp: " + var27 + " | NW: " + var25 + " | UB: " + var23;
      this.drawCenteredString(var35, var13, this.width / 2, 10, -1);
      this.drawCenteredString(this.fontRendererObj, this.altLoginThread == null ? this.statusText : this.altLoginThread.getText(), this.width / 2, 20, -1);
      RenderUtil.drawBorderedRect(50.0, 33.0, this.width - 50, this.height - 51, 1.0, ColorUtil.grayscale(50, 60), ColorUtil.grayscale(1, 125));
      GL11.glPushMatrix();
      this.applyScissor(0.0F, 33.0F, this.width, this.height - 50);
      GL11.glEnable(3089);
      byte var14 = 38;
      boolean var15 = false;

      for (AltAccount var17 : client.util.DecompilerRuntime.<AltAccount>asIterable(var5)) {
         if (var17.getAltStatus() == AltStatus.TempBan && var17.getTime() < System.currentTimeMillis()) {
            var17.setTime(-1L);
            var17.setAltStatus(AltStatus.Working);
            NotificationManager.getInstance().postTyped("Alt Unbanned!", var17.getDisplayName() + "'s ban has expired!", NotificationType.notificationType_3);
            var15 = true;
         }

         if (var17.getText_2().contains("@alt.com") && var17.getTime() < System.currentTimeMillis() && var17.getAltStatus() != AltStatus.NotWorking) {
            NotificationManager.getInstance().postTyped("Alt Expired!", var17.getText_2() + "'s token has expired!", NotificationType.notificationType_3);
            var15 = true;
            var17.setAltStatus(AltStatus.NotWorking);
         }

         if (this.matches(var14)) {
            String var18;
            if (var17.getDisplayName().equals("")) {
               var18 = var17.getText_2();
            } else {
               var18 = var17.getDisplayName();
            }

            if (var18.equalsIgnoreCase(this.mc.session.N())) {
               var18 = "§n" + var18;
            }

            if (var17 == AltManager.altAccount) {
               var18 = "* " + var18;
            }

            String var19 = var17.getAltStatus().equals(AltStatus.Banned) ? "§c" : (var17.getAltStatus().equals(AltStatus.NotWorking) ? "§m" : "");
            if (var17.getText_2().contains("@alt.com")) {
               var19 = var19 + " TheAltening: ";
            }

            var18 = var19
               + var18
               + "§r §7| "
               + (
                  !var17.getAltStatus().equals(AltStatus.TempBan) && var17.isCustomEmail()
                     ? var17.getAltStatus().getText()
                     : var17.getAltStatus().getText() + " - " + this.getStringForAltAccount(var17)
               );
            if (var17.getText_3().equals("")) {
               String var20 = "§cCracked";
            } else {
               String var41 = var17.getText_3().replaceAll(".", "*");
            }

            if (var17 == this.altAccount) {
               boolean var21 = var1 >= 78
                  && var2 >= var14 - this.scrollOffset - 4
                  && var1 <= this.width - 77
                  && var2 <= var14 - this.scrollOffset + 20
                  && var1 >= 0
                  && var2 >= 33
                  && var1 <= this.width
                  && var2 <= this.height - 50;
               if (var21 && Mouse.isButtonDown(0)) {
                  RenderUtil.drawBorderedRect(
                     78.0, var14 - this.scrollOffset - 4, this.width - 77, var14 - this.scrollOffset + 20, 1.0, ColorUtil.grayscale(50, 60), -2142943931
                  );
               } else if (var21) {
                  RenderUtil.drawBorderedRect(
                     78.0, var14 - this.scrollOffset - 4, this.width - 77, var14 - this.scrollOffset + 20, 1.0, ColorUtil.grayscale(50, 60), -2142088622
                  );
               } else {
                  RenderUtil.drawBorderedRect(
                     78.0, var14 - this.scrollOffset - 4, this.width - 77, var14 - this.scrollOffset + 20, 1.0, ColorUtil.grayscale(50, 60), -2144259791
                  );
               }

               boolean var22 = var1 >= this.width - 76
                  && var1 <= this.width - 52
                  && var2 >= var14 - this.scrollOffset - 4
                  && var2 <= var14 - this.scrollOffset + 20;
               RenderUtil.drawBorderedRect(
                  this.width - 76,
                  var14 - this.scrollOffset - 4,
                  this.width - 52,
                  var14 - this.scrollOffset + 20,
                  1.0,
                  ColorUtil.grayscale(50, 60),
                  var22 ? -2142088622 : -2144259791
               );
               GlStateManager.pushMatrix();
               GlStateManager.translate(this.width - 74 + 10, var14 - this.scrollOffset, 0.0F);
               GlStateManager.scale(0.5, 0.5, 0.5);
               this.mc.fontRendererObj.drawStringWithShadow("Change", -var35.getStringWidthCached("Change") / 2.0, 0.0, ColorUtil.grayscale(230, 255));
               this.mc.fontRendererObj.drawStringWithShadow("Account", 0.0 - var35.getStringWidthCached("Account") / 2.0, 12.0, ColorUtil.grayscale(230, 255));
               this.mc.fontRendererObj.drawStringWithShadow("Status", 0.0 - var35.getStringWidthCached("Status") / 2.0, 24.0, ColorUtil.grayscale(230, 255));
               GlStateManager.popMatrix();
               var22 = var1 >= 52 && var1 <= 77 && var2 >= var14 - this.scrollOffset - 4 && var2 <= var14 - this.scrollOffset + 20;
               RenderUtil.drawBorderedRect(
                  52.0,
                  var14 - this.scrollOffset - 4,
                  77.0,
                  var14 - this.scrollOffset + 20,
                  1.0,
                  ColorUtil.grayscale(50, 60),
                  var22 ? -2142088622 : -2144259791
               );
               GlStateManager.pushMatrix();
               GlStateManager.translate(64.5, var14 - this.scrollOffset, 0.0);
               GlStateManager.scale(0.5, 0.5, 0.5);
               this.mc.fontRendererObj.drawStringWithShadow("Favorite", -var35.getStringWidthCached("Favorite") / 2.0, 6.0, ColorUtil.grayscale(230, 255));
               this.mc.fontRendererObj.drawStringWithShadow("Account", 0.0 - var35.getStringWidthCached("Account") / 2.0, 18.0, ColorUtil.grayscale(230, 255));
               GlStateManager.popMatrix();
            } else if (this.matches(var1, var2, var14 - this.scrollOffset) && Mouse.isButtonDown(0)) {
               RenderUtil.drawBorderedRect(
                  52.0, var14 - this.scrollOffset - 4, this.width - 52, var14 - this.scrollOffset + 20, 1.0, -ColorUtil.grayscale(50, 60), -2146101995
               );
            } else if (this.matches(var1, var2, var14 - this.scrollOffset)) {
               RenderUtil.drawBorderedRect(
                  52.0, var14 - this.scrollOffset - 4, this.width - 52, var14 - this.scrollOffset + 20, 1.0, ColorUtil.grayscale(50, 60), -2145180893
               );
            }

            String var43 = var17.isFavorite() ? "§6❤ §f" : "§7" + (AltManager.alts.indexOf(var17) + 1) + ". §f";
            this.drawCenteredString(this.fontRendererObj, var43 + var18, this.width / 2, var14 - this.scrollOffset, -1);
            var14 += 26;
         }
      }

      GL11.glDisable(3089);
      GL11.glPopMatrix();
      float var36 = this.height - 51 - 34;
      if (var8 > var6 * 26) {
         boolean var37 = var1 >= this.width - 50.5 && var1 <= this.width - 45.5 && var2 >= 34 && var2 <= this.height - 51;
         RenderUtil.drawBorderedRect(this.width - 50, 33.0, this.width - 46, this.height - 51, 0.5, ColorUtil.grayscale(50, 60), ColorUtil.grayscale(1, 125));
         float var39 = var36 * (var6 * 26 / var8);
         float var40 = var36 * (var7 / var5.size());
         float var42 = 34.0F + var40;
         if (this.draggingScrollbar && !Mouse.isButtonDown(0)) {
            this.draggingScrollbar = false;
         }

         if (var37 && Mouse.isButtonDown(0)) {
            this.draggingScrollbar = true;
         }

         if (this.draggingScrollbar) {
            float var44 = (var2 - 34 - var39 / 2.0F) / var36;
            this.scrollOffset = (int)(var8 * var44) / 26 * 26;
         }

         boolean var45 = var1 >= this.width - 49 && var1 <= this.width - 47 && var2 >= var42 && var2 <= var42 + var39;
         RenderUtil.drawRectImmediate(
            this.width - 49,
            var42,
            this.width - 47,
            var42 + var39 - 1.0F,
            this.draggingScrollbar ? -1 : (var45 ? ColorUtil.grayscale(255, 175) : ColorUtil.grayscale(255, 125))
         );
      }

      if (var15) {
         try {
            Client.getFileManager().getAltFileForClass(Alts.class).save();
         } catch (IOException var32) {
            var32.printStackTrace();
         }
      }

      super.drawScreen(var1, var2, var3);
      if (this.altAccount == null) {
         this.guiButton.enabled = false;
         this.guiButton_2.enabled = false;
         this.guiButton_3.enabled = false;
      } else {
         this.guiButton.enabled = true;
         this.guiButton_2.enabled = true;
         this.guiButton_3.enabled = true;
      }

      if (Keyboard.isKeyDown(200)) {
         this.scrollOffset -= 26;
      } else if (Keyboard.isKeyDown(208) && this.scrollOffset < var9) {
         this.scrollOffset += 26;
      }

      if (this.scrollOffset < 0) {
         this.scrollOffset = 0;
      }

      if (this.scrollOffset > var9) {
         this.scrollOffset = var9;
      }

      this.guiTextField.drawTextBox();
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Search Alt", this.width / 2 + 120, this.height - 18, ColorUtil.grayscale(180));
      }
   }

   public String getStringForAltAccount(AltAccount var1) {
      long var2 = var1.getTime() - System.currentTimeMillis();
      long var4 = var2 / 1000L % 60L;
      long var6 = var2 / 60000L % 60L;
      long var8 = var2 / 3600000L % 24L;
      long var10 = var2 / 86400000L;
      StringBuilder var12 = new StringBuilder();
      if (var10 > 0L) {
         var12.append(var10).append("d ");
      }

      if (var8 > 0L) {
         var12.append(var8).append("h ");
      }

      if (var6 > 0L) {
         var12.append(var6).append("m ");
      }

      if (var4 >= 0L) {
         var12.append(var4).append("s");
      }

      if (var1.getTime() < System.currentTimeMillis() && var1.isAltComEmail()) {
         var12.append("Expired");
      }

      return var12.toString();
   }

   @Override
   public void initGui() {
      try {
         AltManager.alts.clear();
         Client.getFileManager().getAltFileForClass(Alts.class).processFile();
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      DiscordRpcManager.updatePresence("Alt Manager", "");
      this.guiTextField = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 + 116, this.height - 22, 72, 16);
      this.buttonList.add(new AccountButton(4206969, 2, 30, 47, 20, "Favorite Current"));
      this.buttonList.add(new AccountButton(12, this.width - 43, 30, 40, 20, "Altening-Gen"));
      this.buttonList.add(new AccountButton(13, this.width - 43, 55, 40, 20, Client.altService.getAuthServer().getText_2()));
      this.buttonList.add(new AccountButton(14, this.width - 43, 80, 40, 20, "Remove NW"));
      this.buttonList.add(new AccountButton(15, this.width - 43, 105, 40, 20, "Remove Ban'd"));
      this.buttonList.add(new AccountButton(16, this.width - 43, 130, 40, 20, "Export Alts"));
      this.buttonList.add(this.accountButton = new AccountButton(10, this.width - 125, 5, 75, 20, altSortType.toString()));
      this.buttonList.add(this.guiButton = new AccountButton(1, this.width / 2 - 122, this.height - 48, 50, 20, "Login"));
      this.buttonList.add(this.guiButton_2 = new AccountButton(2, this.width / 2 - 40, this.height - 24, 77, 20, "Remove"));
      this.buttonList.add(new AccountButton(3, this.width / 2 + 6, this.height - 48, 30, 20, "Add Alt"));
      AccountButton var2 = new AccountButton(9, this.width / 2 + 4 + 35, this.height - 48, 50, 20, "Last Alt");
      this.buttonList.add(new AccountButton(11, this.width / 2 + 4 + 88, this.height - 48, 99, 20, "Random Unbanned Alt"));
      var2.enabled = AltManager.altAccount != null;
      this.buttonList.add(var2);
      this.buttonList.add(new AccountButton(4, this.width / 2 - 68, this.height - 48, 70, 20, "Direct Login"));
      this.buttonList.add(new AccountButton(5, this.width / 2 - 122, this.height - 24, 78, 20, "Random Alt"));
      this.buttonList.add(this.guiButton_3 = new AccountButton(6, this.width / 2 + 39, this.height - 24, 73, 20, "Edit Alt"));
      this.buttonList.add(new AccountButton(7, this.width / 2 - 190, this.height - 24, 65, 20, "Back"));
      this.buttonList.add(new AccountButton(8, this.width / 2 - 190, this.height - 48, 65, 20, "Reload"));
      this.guiButton.enabled = false;
      this.guiButton_2.enabled = false;
      this.guiButton_3.enabled = false;
      super.initGui();
   }

   @Override
   public void keyTyped(char var1, int var2) {
      this.guiTextField.textboxKeyTyped(var1, var2);
      if ((var1 == '\t' || var1 == '\r') && this.guiTextField.isFocused()) {
         this.scrollOffset = 0;
         this.guiTextField.setFocused(!this.guiTextField.isFocused());
      }

      try {
         super.keyTyped(var1, var2);
      } catch (IOException var4) {
         var4.printStackTrace();
      }
   }

   public boolean matches(int var1) {
      return var1 - this.scrollOffset <= this.height - 50;
   }

   public boolean matches(int var1, int var2, int var3) {
      return var1 >= 52
         && var2 >= var3 - 4
         && var1 <= this.width - 52
         && var2 <= var3 + 20
         && var1 >= 0
         && var2 >= 33
         && var1 <= this.width
         && var2 <= this.height - 50;
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      this.guiTextField.mouseClicked(var1, var2, var3);
      if (this.scrollOffset < 0) {
         this.scrollOffset = 0;
      }

      int var5 = 38 - this.scrollOffset;

      for (AltAccount var7 : client.util.DecompilerRuntime.<AltAccount>asIterable(this.getFilteredAlts())) {
         boolean var8 = var1 >= this.width - 76 && var1 <= this.width - 52 && var2 >= var5 - 4 && var2 <= var5 + 20;
         if (var8 && var7 == this.altAccount) {
            switch (YqEnumSwitchMap.valueArray[var7.getAltStatus().ordinal()]) {
               case 1:
                  var7.setTime(-1L);
                  var7.setAltStatus(AltStatus.Working);
                  break;
               case 2:
                  var7.setTime(-1L);
                  var7.setAltStatus(AltStatus.Banned);
                  break;
               case 3:
                  var7.setTime(-1L);
                  var7.setAltStatus(AltStatus.NotWorking);
                  break;
               case 4:
                  var7.setTime(-1L);
                  var7.setAltStatus(AltStatus.Unchecked);
                  break;
               case 5:
                  var7.setTime(-1L);
                  var7.setAltStatus(AltStatus.Working);
            }

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (IOException var11) {
               var11.printStackTrace();
            }

            return;
         }

         boolean var9 = var1 >= 52 && var1 <= 77 && var2 >= var5 - this.scrollOffset - 4 && var2 <= var5 - this.scrollOffset + 20;
         if (var9 && var7 == this.altAccount) {
            this.altAccount.setFavorite(!this.altAccount.isFavorite());
            this.statusText = this.altAccount.isFavorite() ? "§6Favorited Alt." : "§cUnfavorited Alt.";

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (IOException var12) {
               var12.printStackTrace();
            }

            return;
         }

         if (this.matches(var1, var2, var5)) {
            if (var7 == this.altAccount) {
               this.actionPerformed(this.guiButton);
               return;
            }

            this.altAccount = var7;
            return;
         }

         var5 += 26;
      }

      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var13) {
         var13.printStackTrace();
      }
   }

   public List getFilteredAlts() {
      ArrayList var2 = new ArrayList();
      AltManager.alts.forEach((java.lang.Object p0) -> this.lambda$getAlts$9((java.util.List)null, ((client.gui.altmanager.AltAccount) p0)));
      switch (altSortType) {
         case Name:
            var2.sort(Comparator.comparing(AltAccount::getDisplayName));
            break;
         case Status:
            var2.sort(Comparator.comparing(AltAccount::getAltStatus));
            break;
         case TheAltening:
            var2.sort(Comparator.comparing(AltAccount::isCustomEmail));
      }

      var2.sort(Comparator.comparing(GuiAltManager::lambda$getAlts$10));
      return var2;
   }

   public void applyScissor(float var1, float var2, float var3, float var4) {
      ScaledResolution var5 = new ScaledResolution(this.mc);
      int var6 = var5.getScaleFactor();
      GL11.glScissor((int)(var1 * var6), (int)((var5.getScaledHeight() - var4) * var6), (int)((var3 - var1) * var6), (int)((var4 - var2) * var6));
   }

   public static Boolean lambda$getAlts$10(AltAccount var0) {
      return !var0.isFavorite();
   }

   public void lambda$getAlts$9(List var1, AltAccount var2) {
      if (this.guiTextField.getText().isEmpty()
         || var2.getDisplayName().toLowerCase().contains(this.guiTextField.getText().toLowerCase())
         || var2.getText_2().toLowerCase().contains(this.guiTextField.getText().toLowerCase())) {
         var1.add(var2);
      }
   }

   public static boolean lambda$drawScreen$8(AltAccount var0) {
      return var0.getAltStatus().equals(AltStatus.NotWorking);
   }

   public static boolean lambda$drawScreen$7(AltAccount var0) {
      return var0.getAltStatus().equals(AltStatus.TempBan);
   }

   public static boolean lambda$drawScreen$6(AltAccount var0) {
      return var0.getAltStatus().equals(AltStatus.Banned);
   }

   public static boolean lambda$actionPerformed$5(AltAccount var0) {
      return !var0.isFavorite();
   }

   public static void lambda$actionPerformed$4(AltAccount var0) {
      AltManager.alts.remove(var0);
   }

   public static boolean lambda$actionPerformed$3(AltAccount var0) {
      return var0.getTime() > System.currentTimeMillis() && TimeUnit.MILLISECONDS.toDays(var0.getTime() - System.currentTimeMillis()) > 180L;
   }

   public static boolean lambda$actionPerformed$2(AltAccount var0) {
      return var0.getAltStatus() == AltStatus.Banned || var0.getAltStatus() == AltStatus.TempBan;
   }

   public static void lambda$actionPerformed$1(AltAccount var0) {
      AltManager.alts.remove(var0);
   }

   public static boolean lambda$actionPerformed$0(AltAccount var0) {
      return var0.getAltStatus() == AltStatus.NotWorking;
   }
}
