package net.minecraft.client.gui;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import exhibition.Client;
import exhibition.gui.click.ClickGui;
import exhibition.gui.click.virtue.VirtueClickGui;
import exhibition.management.keybinding.KeyHandler;
import exhibition.module.impl.hud.HUD;
import java.awt.Toolkit;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.stream.GuiTwitchUserMode;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityList;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import tv.twitch.chat.ChatUserInfo;

public abstract class GuiScreen extends Gui implements GuiYesNoCallback {
   public static final Logger LOGGER = LogManager.getLogger();
   public static final Set PROTOCOLS = Sets.newHashSet(new String[]{"http", "https"});
   public static final Splitter NEWLINE_SPLITTER = Splitter.on('\n');
   public Minecraft mc;
   public RenderItem itemRender;
   public int width;
   public int height;
   public List buttonList = Lists.newArrayList();
   public List labelList = Lists.newArrayList();
   public boolean allowUserInput;
   public FontRenderer fontRendererObj;
   public GuiButton selectedButton;
   public int eventButton;
   public long lastMouseEvent;
   public int touchValue;
   public URI clickedLinkURI;

   public void drawScreen(int var1, int var2, float var3) {
      for(int var5 = 0; var5 < this.buttonList.size(); ++var5) {
         ((GuiButton)this.buttonList.get(var5)).drawButton(this.mc, var1, var2);
      }

      for(int var6 = 0; var6 < this.labelList.size(); ++var6) {
         ((GuiLabel)this.labelList.get(var6)).drawLabel(this.mc, var1, var2);
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == 1) {
         this.mc.displayGuiScreen((GuiScreen)null);
         if (this.mc.currentScreen == null) {
            this.mc.setIngameFocus();
         }
      }

   }

   public static String getClipboardString() {
      try {
         Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents((Object)null);
         if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            return (String)var0.getTransferData(DataFlavor.stringFlavor);
         }
      } catch (Exception var1) {
      }

      return "";
   }

   public static void setClipboardString(String var0) {
      if (!StringUtils.isEmpty(var0)) {
         try {
            StringSelection var1 = new StringSelection(var0);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, (ClipboardOwner)null);
         } catch (Exception var2) {
         }
      }

   }

   public void renderToolTip(ItemStack var1, int var2, int var3) {
      List var5 = var1.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);

      for(int var6 = 0; var6 < var5.size(); ++var6) {
         if (var6 == 0) {
            String var10002 = String.valueOf(var1.getRarity().rarityColor);
            var5.set(var6, var10002 + (String)var5.get(var6));
         } else {
            String var7 = String.valueOf(EnumChatFormatting.GRAY);
            var5.set(var6, var7 + (String)var5.get(var6));
         }
      }

      this.drawHoveringText(var5, var2, var3);
   }

   public void drawCreativeTabHoveringText(String var1, int var2, int var3) {
      this.drawHoveringText(Arrays.asList(var1), var2, var3);
   }

   public void drawHoveringText(List var1, int var2, int var3) {
      if (!var1.isEmpty()) {
         GlStateManager.disableRescaleNormal();
         RenderHelper.disableStandardItemLighting();
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         int var5 = 0;

         for(String var7 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
            int var8 = this.fontRendererObj.getStringWidthCached(var7);
            if (var8 > var5) {
               var5 = var8;
            }
         }

         int var14 = var2 + 12;
         int var15 = var3 - 12;
         int var16 = 8;
         if (var1.size() > 1) {
            var16 += 2 + (var1.size() - 1) * 10;
         }

         if (var14 + var5 > this.width) {
            var14 -= 28 + var5;
         }

         if (var15 + var16 + 6 > this.height) {
            var15 = this.height - var16 - 6;
         }

         this.zLevel = 300.0F;
         this.itemRender.zLevel = 300.0F;
         int var9 = -267386864;
         this.drawGradientRect(var14 - 3, var15 - 4, var14 + var5 + 3, var15 - 3, var9, var9);
         this.drawGradientRect(var14 - 3, var15 + var16 + 3, var14 + var5 + 3, var15 + var16 + 4, var9, var9);
         this.drawGradientRect(var14 - 3, var15 - 3, var14 + var5 + 3, var15 + var16 + 3, var9, var9);
         this.drawGradientRect(var14 - 4, var15 - 3, var14 - 3, var15 + var16 + 3, var9, var9);
         this.drawGradientRect(var14 + var5 + 3, var15 - 3, var14 + var5 + 4, var15 + var16 + 3, var9, var9);
         int var10 = 1347420415;
         int var11 = (var10 & 16711422) >> 1 | var10 & -16777216;
         this.drawGradientRect(var14 - 3, var15 - 3 + 1, var14 - 3 + 1, var15 + var16 + 3 - 1, var10, var11);
         this.drawGradientRect(var14 + var5 + 2, var15 - 3 + 1, var14 + var5 + 3, var15 + var16 + 3 - 1, var10, var11);
         this.drawGradientRect(var14 - 3, var15 - 3, var14 + var5 + 3, var15 - 3 + 1, var10, var10);
         this.drawGradientRect(var14 - 3, var15 + var16 + 2, var14 + var5 + 3, var15 + var16 + 3, var11, var11);

         for(int var12 = 0; var12 < var1.size(); ++var12) {
            String var13 = (String)var1.get(var12);
            this.fontRendererObj.drawStringWithShadow(var13, (double)((float)var14), (double)((float)var15), -1);
            if (var12 == 0) {
               var15 += 2;
            }

            var15 += 10;
         }

         this.zLevel = 0.0F;
         this.itemRender.zLevel = 0.0F;
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         RenderHelper.enableStandardItemLighting();
         GlStateManager.enableRescaleNormal();
      }

   }

   public void handleComponentHover(IChatComponent var1, int var2, int var3) {
      if (var1 != null && var1.getChatStyle().getChatHoverEvent() != null) {
         HoverEvent var5 = var1.getChatStyle().getChatHoverEvent();
         if (var5.getAction() == HoverEvent$Action.SHOW_ITEM) {
            ItemStack var6 = null;

            try {
               NBTTagCompound var7 = JsonToNBT.getTagFromJson(var5.getValue().getUnformattedText());
               if (var7 instanceof NBTTagCompound) {
                  var6 = ItemStack.loadItemStackFromNBT(var7);
               }
            } catch (NBTException var12) {
            }

            if (var6 != null) {
               this.renderToolTip(var6, var2, var3);
            } else {
               this.drawCreativeTabHoveringText(String.valueOf(EnumChatFormatting.RED) + "Invalid Item!", var2, var3);
            }
         } else if (var5.getAction() == HoverEvent$Action.SHOW_ENTITY) {
            if (this.mc.gameSettings.advancedItemTooltips) {
               try {
                  NBTTagCompound var13 = JsonToNBT.getTagFromJson(var5.getValue().getUnformattedText());
                  if (var13 instanceof NBTTagCompound) {
                     ArrayList var15 = Lists.newArrayList();
                     NBTTagCompound var8 = var13;
                     var15.add(var8.getString("name"));
                     if (var8.hasKey("type", 8)) {
                        String var9 = var8.getString("type");
                        var15.add("Type: " + var9 + " (" + EntityList.getIDFromString(var9) + ")");
                     }

                     var15.add(var8.getString("id"));
                     this.drawHoveringText(var15, var2, var3);
                  } else {
                     this.drawCreativeTabHoveringText(String.valueOf(EnumChatFormatting.RED) + "Invalid Entity!", var2, var3);
                  }
               } catch (NBTException var11) {
                  this.drawCreativeTabHoveringText(String.valueOf(EnumChatFormatting.RED) + "Invalid Entity!", var2, var3);
               }
            }
         } else if (var5.getAction() == HoverEvent$Action.SHOW_TEXT) {
            this.drawHoveringText(NEWLINE_SPLITTER.splitToList(var5.getValue().getFormattedText()), var2, var3);
         } else if (var5.getAction() == HoverEvent$Action.SHOW_ACHIEVEMENT) {
            StatBase var14 = StatList.getOneShotStat(var5.getValue().getUnformattedText());
            if (var14 != null) {
               IChatComponent var16 = var14.getStatName();
               ChatComponentTranslation var17 = new ChatComponentTranslation("stats.tooltip.type." + (var14.isAchievement() ? "achievement" : "statistic"), new Object[0]);
               var17.getChatStyle().setItalic(true);
               String var18 = var14 instanceof Achievement ? ((Achievement)var14).getDescription() : null;
               ArrayList var10 = Lists.newArrayList(new String[]{var16.getFormattedText(), var17.getFormattedText()});
               if (var18 != null) {
                  var10.addAll(this.fontRendererObj.listFormattedStringToWidth(var18, 150));
               }

               this.drawHoveringText(var10, var2, var3);
            } else {
               this.drawCreativeTabHoveringText(String.valueOf(EnumChatFormatting.RED) + "Invalid statistic/achievement!", var2, var3);
            }
         }

         GlStateManager.disableLighting();
      }

   }

   public void setText(String var1, boolean var2) {
   }

   public boolean handleComponentClick(IChatComponent var1) {
      if (var1 == null) {
         return false;
      } else {
         ClickEvent var3 = var1.getChatStyle().getChatClickEvent();
         if (isShiftKeyDown()) {
            if (var1.getChatStyle().getInsertion() != null) {
               this.setText(var1.getChatStyle().getInsertion(), false);
            }
         } else if (var3 != null) {
            if (var3.getAction() == ClickEvent$Action.OPEN_URL) {
               if (!this.mc.gameSettings.d4) {
                  return false;
               }

               try {
                  URI var4 = new URI(var3.getValue());
                  String var5 = var4.getScheme();
                  if (var5 == null) {
                     throw new URISyntaxException(var3.getValue(), "Missing protocol");
                  }

                  if (!PROTOCOLS.contains(var5.toLowerCase())) {
                     throw new URISyntaxException(var3.getValue(), "Unsupported protocol: " + var5.toLowerCase());
                  }

                  if (this.mc.gameSettings.chatLinksPrompt) {
                     this.clickedLinkURI = var4;
                     this.mc.displayGuiScreen(new GuiConfirmOpenLink(this, var3.getValue(), 31102009, false));
                  } else {
                     this.openWebLink(var4);
                  }
               } catch (URISyntaxException var6) {
                  LOGGER.error("Can't open url for " + String.valueOf(var3), var6);
               }
            } else if (var3.getAction() == ClickEvent$Action.OPEN_FILE) {
               URI var7 = (new File(var3.getValue())).toURI();
               this.openWebLink(var7);
            } else if (var3.getAction() == ClickEvent$Action.SUGGEST_COMMAND) {
               this.setText(var3.getValue(), true);
            } else if (var3.getAction() == ClickEvent$Action.RUN_COMMAND) {
               this.sendChatMessage(var3.getValue(), false);
            } else if (var3.getAction() == ClickEvent$Action.TWITCH_USER_INFO) {
               ChatUserInfo var8 = this.mc.getTwitchStream().getChatUserInfo(var3.getValue());
               if (var8 != null) {
                  this.mc.displayGuiScreen(new GuiTwitchUserMode(this.mc.getTwitchStream(), var8));
               } else {
                  LOGGER.error("Tried to handle twitch user but couldn't find them!");
               }
            } else {
               LOGGER.error("Don't know how to handle " + String.valueOf(var3));
            }

            return true;
         }

         return false;
      }
   }

   public void sendChatMessage(String var1) {
      this.sendChatMessage(var1, true);
   }

   public void sendChatMessage(String var1, boolean var2) {
      if (var2) {
         this.mc.ingameGUI.getChatGUI().addToSentMessages(var1);
      }

      this.mc.thePlayer.sendChatMessage(var1);
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      if (var3 == 0) {
         for(int var5 = 0; var5 < this.buttonList.size(); ++var5) {
            GuiButton var6 = (GuiButton)this.buttonList.get(var5);
            if (var6.mousePressed(this.mc, var1, var2)) {
               this.selectedButton = var6;
               var6.playPressSound(this.mc.getSoundHandler());
               this.actionPerformed(var6);
            }
         }
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      if (this.selectedButton != null && var3 == 0) {
         this.selectedButton.mouseReleased(var1, var2);
         this.selectedButton = null;
      }

   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
   }

   public void actionPerformed(GuiButton var1) throws IOException {
   }

   public void setWorldAndResolution(Minecraft var1, int var2, int var3) {
      this.mc = var1;
      this.itemRender = var1.getRenderItem();
      this.fontRendererObj = var1.fontRendererObj;
      this.width = var2;
      this.height = var3;
      this.buttonList.clear();
      this.initGui();
   }

   public void setGuiSize(int var1, int var2) {
      this.width = var1;
      this.height = var2;
   }

   public void initGui() {
   }

   public void handleInput() throws IOException {
      if (Mouse.isCreated()) {
         while(Mouse.next()) {
            if (ClickGui.isOpen()) {
               Client.getClickGui().handleMouseInput();
            } else {
               this.handleMouseInput();
            }
         }
      }

      if (Keyboard.isCreated()) {
         while(Keyboard.next()) {
            if (ClickGui.isOpen()) {
               Client.getClickGui().handleKeyboardInput();
            } else {
               boolean var2 = this.mc.currentScreen != null;
               KeyHandler.handleKeyboardInput(var2);
               this.handleKeyboardInput();
            }
         }
      }

   }

   public void handleMouseInput() throws IOException {
      int var2 = Mouse.getEventX() * this.width / this.mc.displayWidth;
      int var3 = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
      int var4 = Mouse.getEventButton();
      if (Mouse.getEventButtonState()) {
         if (this.mc.gameSettings.touchscreen && this.touchValue++ > 0) {
            return;
         }

         this.eventButton = var4;
         this.lastMouseEvent = Minecraft.getSystemTime();
         this.mouseClicked(var2, var3, this.eventButton);
      } else if (var4 != -1) {
         if (this.mc.gameSettings.touchscreen && --this.touchValue > 0) {
            return;
         }

         this.eventButton = -1;
         this.mouseReleased(var2, var3, var4);
      } else if (this.eventButton != -1 && this.lastMouseEvent > 0L) {
         long var5 = Minecraft.getSystemTime() - this.lastMouseEvent;
         this.mouseClickMove(var2, var3, this.eventButton, var5);
      }

   }

   public void handleKeyboardInput() throws IOException {
      char var1 = Keyboard.getEventCharacter();
      int var2 = Keyboard.getEventKey();
      if (Keyboard.getEventKeyState() && Client.INSTANCE != null && Client.getClickGui() != null && !(this.mc.currentScreen instanceof GuiChat) && !(this.mc.currentScreen instanceof VirtueClickGui)) {
         HUD var3 = (HUD)((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).getModule();
         boolean var4 = var3 == null || !var3.isModernTheme();
         boolean var5 = this.mc.currentScreen != null && this.mc.currentScreen != Client.getClickGui();
         if (var4 && var5 && (var2 == 54 || var2 == 210 || var2 == 211) && !Client.getClickGui().panel.isOpen) {
            Client.getClickGui().panel.isOpen = true;
            Keyboard.enableRepeatEvents(true);
            Client.getClickGui().grabMouse();
            return;
         }
      }

      if (Keyboard.getEventKeyState() || var1 >= ' ' && var2 == 0) {
         this.keyTyped(var1, var2);
      }

      this.mc.dispatchKeypresses();
   }

   public void updateScreen() {
   }

   public void onGuiClosed() {
   }

   public void drawDefaultBackground() {
      this.drawWorldBackground(0);
   }

   public void drawWorldBackground(int var1) {
      if (this.mc.theWorld != null) {
         this.drawGradientRect(0, 0, this.width, this.height, -1072689136, -804253680);
      } else {
         this.drawBackground(var1);
      }

   }

   public void drawBackground(int var1) {
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      Tessellator var2 = Tessellator.getInstance();
      WorldRenderer var3 = var2.getWorldRenderer();
      this.mc.getTextureManager().bindTexture(optionsBackground);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float var4 = 32.0F;
      var3.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var3.pos((double)0.0F, (double)this.height, (double)0.0F).tex((double)0.0F, (double)((float)this.height / 32.0F + (float)var1)).color(64, 64, 64, 255).w();
      var3.pos((double)this.width, (double)this.height, (double)0.0F).tex((double)((float)this.width / 32.0F), (double)((float)this.height / 32.0F + (float)var1)).color(64, 64, 64, 255).w();
      var3.pos((double)this.width, (double)0.0F, (double)0.0F).tex((double)((float)this.width / 32.0F), (double)var1).color(64, 64, 64, 255).w();
      var3.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)var1).color(64, 64, 64, 255).w();
      var2.draw();
   }

   public boolean doesGuiPauseGame() {
      return true;
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var2 == 31102009) {
         if (var1) {
            this.openWebLink(this.clickedLinkURI);
         }

         this.clickedLinkURI = null;
         this.mc.displayGuiScreen(this);
      }

   }

   public void openWebLink(URI var1) {
      try {
         Class var2 = Class.forName("java.awt.Desktop");
         Object var3 = var2.getMethod("getDesktop").invoke((Object)null);
         var2.getMethod("browse", URI.class).invoke(var3, var1);
      } catch (Throwable var4) {
         LOGGER.error("Couldn't open link", var4);
      }

   }

   public static boolean isCtrlKeyDown() {
      return Minecraft.isRunningOnMac ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
   }

   public static boolean isShiftKeyDown() {
      return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
   }

   public static boolean isAltKeyDown() {
      return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
   }

   public static boolean isKeyComboCtrlX(int var0) {
      return var0 == 45 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public static boolean isKeyComboCtrlV(int var0) {
      return var0 == 47 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public static boolean isKeyComboCtrlC(int var0) {
      return var0 == 46 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public static boolean isKeyComboCtrlA(int var0) {
      return var0 == 30 && isCtrlKeyDown() && !isShiftKeyDown() && !isAltKeyDown();
   }

   public void onResize(Minecraft var1, int var2, int var3) {
      this.setWorldAndResolution(var1, var2, var3);
   }
}
