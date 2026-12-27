package exhibition.module.impl.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.gui.ArrayListRenderer;
import client.gui.GuiTheme;
import client.gui.HudArrayList;
import client.gui.HudArrayListRenderer;
import client.gui.HudElementsRenderer;
import client.gui.HudOverlay;
import client.gui.ImGuiManager;
import client.gui.click.ClickGuiSettings;
import client.gui.component.HudElement;
import client.gui.component.HudRenderer;
import client.gui.component.RenderBatch;
import client.management.SettingGroup;
import client.minecraft.MinecraftHolder;
import client.minecraft.ViaLoadingBase;
import client.misc.EiEnumSwitchMap;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.Bypass;
import client.module.hud.ClientWatermark;
import client.module.hud.HudContext;
import client.module.hud.TabGUI;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.FontRenderCallback;
import client.util.FontRendererWrapper;
import client.util.Fonts;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import client.util.ThemeColors;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import exhibition.Client;
import exhibition.gui.click.ui.Menu;
import exhibition.module.impl.other.AutoSkin;
import exhibition.module.impl.other.ChatCommands;
import exhibition.util.HypixelUtil;
import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class HUD extends Module {
   public final String speedKey = "SPEED";
   public final String colorKey = "COLOR";
   public final SettingGroup settingGroup;
   public final String clientNameKey = "CLIENT-NAME";
   public final ModeSetting arrayPosition = new ModeSetting("Array Position", "Top-Right", new String[]{"Top-Right", "Top-Left"});
   public final SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public final Setting warningList = new Setting("WARNING LIST", false);
   public final Setting sessionTime = new Setting("SESSION TIME", false);
   public final Setting protocol = new Setting("PROTOCOL", true);
   public final Setting tps = new Setting("TPS", true);
   public final Setting keybinds = new Setting("KEYBINDS", true);
   public final Setting info = new Setting("INFO", true);
   public final Setting potion = new Setting("POTION", true);
   public final Setting imgui = new Setting("IMGUI", true, "Use ImGui as clickgui when clientname = exhibobo");
   public final ResourceLocation resource = new ResourceLocation("textures/shit.png");
   public final ResourceLocation resource_2 = new ResourceLocation("textures/vapebig.png");
   public final ResourceLocation resource_3 = new ResourceLocation("textures/v4.png");
   public final ModeSetting fontRenderer = new ModeSetting("Font Renderer", "SmoothTTF", new String[]{"SmoothTTF", "Minecraft"});
   public int ping;
   public boolean draggingKeybinds;
   public double dragMouseStartX;
   public double dragMouseStartY;
   public double dragWidgetStartX;
   public double dragWidgetStartY;
   public final SmoothTransition smoothTransition_2 = new SmoothTransition(0.0F);
   public final SmoothTransition smoothTransition_3 = new SmoothTransition(0.0F);
   public final SimpleDateFormat simpleDateFormat = new SimpleDateFormat("hh:mm a");
   public final HudElement hudElement = new ArrayListRenderer();
   public final HudElement hudElement_2 = new HudArrayListRenderer();
   public final HudElement hudElement_3 = new ClientWatermark();
   public final HudElement hudElement_4 = new client.module.hud.ArrayListRenderer();
   public final HudElement hudElement_5 = new HudRenderer();
   public final HudElement hudElement_6 = new HudArrayList();
   public final HudElement hudElement_7 = new HudOverlay();
   public final HudElement hudElement_8 = new client.gui.component.ArrayListRenderer();
   public final HudElement hudElement_9 = new HudElementsRenderer();
   public int fadeColor;
   public final SmoothTransition smoothTransition_4 = new SmoothTransition(0.0F);
   public boolean fadeIn;

   public HUD(ModuleInfo var1) {
      super(var1);
      this.settingMap
         .put(
            "COLOR",
            new Setting(
               "COLOR",
               new ModeSetting("Color Mode", "White", new String[]{"Custom", "White", "Rainbow", "Fade", "Gradient", "Astolfo"}),
               "Choose the color for the arraylist."
            )
         );
      this.settingMap.put("SPEED", new Setting("SPEED", 15, "The speed colors will alternate from.", 1.0, 1.0, 10.0));
      this.settingMap.put("CLIENT-NAME", new Setting("CLIENT-NAME", "Exhibition", "Oh look mom, I can rename a client!"));
      this.settingMap.put("ARRAYPOS", new Setting("ARRAY", this.arrayPosition, "Array list positioning."));
      ArrayList var3 = new ArrayList();
      var3.add(this.warningList);
      var3.add(this.sessionTime);
      var3.add(this.info);
      var3.add(this.potion);
      var3.add(new Setting("NOSTALGIA", false));
      var3.add(new Setting("ARRAYLIST", true));
      var3.add(this.protocol);
      var3.add(new Setting("COORDS", false));
      var3.add(new Setting("SUFFIX", true));
      var3.add(new Setting("TIME", false));
      var3.add(new Setting("PING", false));
      var3.add(new Setting("FPS", false));
      var3.add(this.tps);
      var3.add(this.keybinds);
      Setting[] var4 = (Setting[]) var3.toArray(new Setting[var3.size()]);
      this.settingMap
         .put("OPTIONS", new Setting("OPTIONS", this.settingGroup = new SettingGroup("HUD Options", var4), "Extra options you can enable in the HUD."));
      this.settingMap.put("RENDERER", new Setting("RENDERER", this.fontRenderer, "Select which fontrenderer to use for the overlay."));
      this.registerSettings(new Setting[]{this.imgui});
   }

   @Override
   public Category getCategory() {
      return Category.category_7;
   }

   @EventSubscribe(x = {RenderGuiEvent.class, PlayerTickEvent.class})
   @Override
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerTickEvent) {
         Client.fontRendererWrapper.minecraftFont = this.fontRenderer.getText_2().equalsIgnoreCase("Minecraft");
         Client.fontRendererWrapper_2.minecraftFont = this.fontRenderer.getText_2().equalsIgnoreCase("Minecraft");
      } else {
         this.updateFadeColor();
         if (!mc.gameSettings.showDebugInfo) {
            RenderGuiEvent var3 = (RenderGuiEvent)var1;
            String var4 = (String)((Setting)this.settingMap.get("CLIENT-NAME")).getValue();
            this.smoothTransition.update(255.0F, ((Number)((Setting)this.settingMap.get("SPEED")).getValue()).intValue());
            if (this.smoothTransition.getIntValue() >= 255.0F) {
               this.smoothTransition.setAmount(0.0F);
            }

            float var5 = this.smoothTransition.getIntValue();
            boolean var6 = this.settingGroup.isSettingEnabled("TIME");
            boolean var7 = this.settingGroup.isSettingEnabled("FPS");
            boolean var8 = this.settingGroup.isSettingEnabled("PING");
            boolean var9 = (Boolean)this.protocol.getValue();
            boolean var10 = (Boolean)this.tps.getValue();
            boolean var11 = this.settingGroup.isSettingEnabled("NOSTALGIA");
            boolean var12 = this.settingGroup.isSettingEnabled("SUFFIX");
            boolean var13 = this.settingGroup.isSettingEnabled("ARRAYLIST");
            boolean var14 = (Boolean)this.keybinds.getValue();
            boolean var15 = this.settingGroup.isSettingEnabled("COORDS");
            boolean var16 = (Boolean)this.info.getValue();
            boolean var17 = (Boolean)this.potion.getValue();
            String var18 = this.fontRenderer.getText_2();
            FontRendererWrapper var19 = Client.fontRendererWrapper;
            String var20 = ((ModeSetting)((Setting)this.settingMap.get("COLOR")).getValue()).getText_2();
            int var21 = ((Number)((Setting)this.settingMap.get("SPEED")).getValue()).intValue();
            int var22 = ColorUtil.withAlpha(MathHelper.hsvToRGB(var5 / 255.0F % 1.0F, 0.55F, 0.9F), 255);
            int var23 = var20.equalsIgnoreCase("Rainbow")
               ? var22
               : (
                  !var20.equalsIgnoreCase("Fade") && !var20.equalsIgnoreCase("Gradient")
                     ? (
                        var20.equalsIgnoreCase("Astolfo")
                           ? ThemeColors.getThemeColor(var20, var5, 0, var21, false, 0)
                           : ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, 220)
                     )
                     : this.fadeColor
               );
            if (var14) {
               ScaledResolution var24 = var3.getScaledResolution();
               Setting var25 = ClickGuiSettings.khudwidth;
               Setting var26 = ClickGuiSettings.khudheight;
               boolean var27 = this.draggingKeybinds && (Keyboard.isKeyDown(1) || mc.currentScreen == null);
               if (var27) {
                  this.draggingKeybinds = false;
                  var25.setValue(this.dragWidgetStartX / var24.getScaledWidth());
                  var26.setValue(this.dragWidgetStartY / var24.getScaledHeight());
               }

               double var28 = var24.getScaledWidth() * ((Number)var25.getValue()).doubleValue();
               double var30 = var24.getScaledHeight() * ((Number)var26.getValue()).doubleValue();
               if (this.shouldShowKeybinds()) {
                  if (!Mouse.isButtonDown(0)) {
                     this.draggingKeybinds = false;
                  }

                  int var32 = var24.getScaledWidth();
                  int var33 = var24.getScaledHeight();
                  int var34 = Mouse.getX() * var32 / MinecraftHolder.mc.displayWidth;
                  int var35 = var33 - Mouse.getY() * var33 / MinecraftHolder.mc.displayHeight - 1;
                  boolean var36 = mc.currentScreen instanceof GuiChat
                     && var34 >= var28 - 30.0
                     && var34 <= var28 + var28 + Client.tTFFontRenderer_4.getStringWidth("Keybinds") - 1.5 + 30.0
                     && var35 >= var30 - 3.5
                     && var35 <= var30 + 7.5;
                  double var37 = var24.getScaleFactor() / Math.pow(var24.getScaleFactor(), 2.0);
                  if (var36 && !this.draggingKeybinds && Mouse.isButtonDown(0)) {
                     this.draggingKeybinds = true;
                     this.dragWidgetStartX = var28;
                     this.dragWidgetStartY = var30;
                     int var39 = Mouse.getX();
                     int var40 = mc.displayHeight - Mouse.getY();
                     this.dragMouseStartX = var39 * var37;
                     this.dragMouseStartY = var40 * var37;
                  }

                  if (this.draggingKeybinds) {
                     int var152 = Mouse.getX();
                     int var155 = mc.displayHeight - Mouse.getY();
                     double var41 = var152 * var37 - this.dragMouseStartX;
                     double var43 = var155 * var37 - this.dragMouseStartY;
                     var25.setValue((this.dragWidgetStartX + var41) / var24.getScaledWidth());
                     var26.setValue((this.dragWidgetStartY + var43) / var24.getScaledHeight());
                  }

                  this.smoothTransition_2.update(255.0F, 30);
                  this.smoothTransition_3.update(85.0F, 30);
               } else {
                  this.smoothTransition_2.update(0.0F, 30);
                  this.smoothTransition_3.update(0.0F, 30);
               }

               if (this.smoothTransition_2.getIntValue() > 0.0F) {
                  ArrayList var102 = new ArrayList();
                  int[] var110 = new int[]{12};

                  for (Module var146 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var146.isEnabled() || this.isModule_2(var146) || var146.smoothValue_2.getPrimaryValue() != -100.0F) {
                        var102.add(var146);
                     }

                     if (!var146.isEnabled() || this.isModule(var146) || !this.isModule_2(var146)) {
                        var146.smoothTransition.update(0.0F, 30);
                     }
                  }

                  RenderBatch.processConsumer((java.lang.Object p0) -> this.lambda$onEvent$0((java.util.List)null, 0, (int[])null, 0, ((client.util.FontRenderCallback) p0)));
                  GlStateManager.pushMatrix();
                  RenderUtil.drawRectImmediate(
                     var28 - 30.0,
                     var30 - 3.5,
                     var28 + Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("Keybinds") - 1.5 + 30.0,
                     var30 + 7.5,
                     new ColorRGBA(0, 0, 0, (int)this.smoothTransition_3.getIntValue()).toArgb()
                  );
                  ColorRGBA var120;
                  ColorRGBA var130;
                  if (var20.equalsIgnoreCase("Gradient")) {
                     var120 = new ColorRGBA(
                        ColorPalette.colorRGBA_7.getRed(),
                        ColorPalette.colorRGBA_7.getGreen(),
                        ColorPalette.colorRGBA_7.getBlue(),
                        (int)this.smoothTransition_2.getIntValue()
                     );
                     var130 = new ColorRGBA(
                        ColorPalette.colorRGBA_8.getRed(),
                        ColorPalette.colorRGBA_8.getGreen(),
                        ColorPalette.colorRGBA_8.getBlue(),
                        (int)this.smoothTransition_2.getIntValue()
                     );
                  } else if (var20.equalsIgnoreCase("Fade")) {
                     var120 = new ColorRGBA(
                        ColorPalette.colorRGBA_7.getRed(),
                        ColorPalette.colorRGBA_7.getGreen(),
                        ColorPalette.colorRGBA_7.getBlue(),
                        (int)this.smoothTransition_2.getIntValue()
                     );
                     var130 = new ColorRGBA(
                        (int)(ColorPalette.colorRGBA_7.getRed() * 0.4),
                        (int)(ColorPalette.colorRGBA_7.getGreen() * 0.4),
                        (int)(ColorPalette.colorRGBA_7.getBlue() * 0.4),
                        (int)this.smoothTransition_2.getIntValue()
                     );
                  } else if (var20.equalsIgnoreCase("White")) {
                     var120 = var130 = new ColorRGBA(255, 255, 255, (int)this.smoothTransition_2.getIntValue());
                  } else if (var20.equalsIgnoreCase("Astolfo")) {
                     int var140 = ThemeColors.getAstolfoColor(0);
                     int var147 = ThemeColors.getAstolfoColor(4);
                     var120 = new ColorRGBA(var140 >> 16 & 0xFF, var140 >> 8 & 0xFF, var140 & 0xFF, (int)this.smoothTransition_2.getIntValue());
                     var130 = new ColorRGBA(var147 >> 16 & 0xFF, var147 >> 8 & 0xFF, var147 & 0xFF, (int)this.smoothTransition_2.getIntValue());
                  } else {
                     var120 = var130 = new ColorRGBA(
                        ColorPalette.colorRGBA_7.getRed(),
                        ColorPalette.colorRGBA_7.getGreen(),
                        ColorPalette.colorRGBA_7.getBlue(),
                        (int)this.smoothTransition_2.getIntValue()
                     );
                  }

                  if (var20.equalsIgnoreCase("Rainbow")) {
                     RenderUtil.drawHorizontalGradient(
                        var28 - 30.0,
                        var30 - 3.5,
                        var28 + (Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("Keybinds") - 1.5 + 30.0) / 2.0 - 3.0,
                        var30 - 2.5,
                        ColorUtil.toArgb(55, 177, 218, (int)this.smoothTransition_2.getIntValue()),
                        ColorUtil.toArgb(204, 77, 198, (int)this.smoothTransition_2.getIntValue())
                     );
                     RenderUtil.drawHorizontalGradient(
                        var28 + (Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("Keybinds") - 1.5 + 30.0) / 2.0 - 3.0,
                        var30 - 3.5,
                        var28 + Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("Keybinds") - 1.5 + 30.0,
                        var30 - 2.5,
                        ColorUtil.toArgb(204, 77, 198, (int)this.smoothTransition_2.getIntValue()),
                        ColorUtil.toArgb(204, 227, 53, (int)this.smoothTransition_2.getIntValue())
                     );
                  } else {
                     RenderUtil.drawHorizontalGradient(
                        var28 - 30.0,
                        var30 - 3.5,
                        var28 + Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("Keybinds") - 1.5 + 30.0,
                        var30 - 2.5,
                        var120.toArgb(),
                        var130.toArgb()
                     );
                  }

                  String var141 = "keybinds";
                  Fonts.TAHOMA
                     .computeTTFFontRenderer(10)
                     .drawStringWithShadow(
                        var141, (float)var28, (float)var30 + 2.0F, new ColorRGBA(255, 255, 255, (int)this.smoothTransition_2.getIntValue()).toArgb()
                     );
                  GlStateManager.popMatrix();
               }
            }

            if (Client.sessionTicks != -1L && (Boolean)this.sessionTime.getValue()) {
               long var58 = Client.sessionTicks * 50L;
               long var63 = var58 / 1000L % 60L;
               long var79 = var58 / 60000L % 60L;
               long var91 = var58 / 3600000L % 24L;
               long var103 = var58 / 86400000L;
               StringBuilder var121 = new StringBuilder();
               if (var103 > 0L) {
                  var121.append(var103).append("d ");
               }

               if (var91 > 0L) {
                  var121.append(var91).append("h ");
               }

               if (var79 > 0L) {
                  var121.append(var79).append("m ");
               }

               if (var63 >= 0L) {
                  var121.append(var63).append("s");
               }

               String var131 = var121.toString();
               mc.fontRendererObj
                  .drawStringWithShadow(
                     var131,
                     (int)(var3.getScaledResolution().getScaledWidth_double() / 2.0 - mc.fontRendererObj.getStringWidthCached(var131) / 2),
                     BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? 50.0 : 30.0,
                     -1
                  );
            }

            Bypass var59 = (Bypass)Client.getModuleManager().getObjectForClass(Bypass.class);
            if ((Boolean)ClickGuiSettings.debug.getValue() && var59.isEnabled()) {
               String var60 = "Watchdog Off";
               if (var59.isGrimPostActive()) {
                  var60 = "Grim Post Check Disabled";
               }

               if (Bypass.modeSetting.getText_2().equalsIgnoreCase("Sentinel")) {
                  var60 = "Sentinel Off";
               }

               mc.fontRendererObj
                  .drawStringWithShadow(
                     var60, (int)(var3.getScaledResolution().getScaledWidth_double() / 2.0 - mc.fontRendererObj.getStringWidthCached(var60) / 2), 20.0, -1
                  );
            }

            if ((Boolean)this.warningList.getValue() && HypixelUtil.isScoreboardTitleContaining("PIT") && !HypixelUtil.isScoreboardLineContaining("Event")) {
               NetHandlerPlayClient var61 = MinecraftHolder.mc.thePlayer.sendQueue;
               List var64 = GuiPlayerTabOverlay.C.sortedCopy(var61.getPlayerInfoMap());
               double var71 = var3.getScaledResolution().getScaledWidth();
               double var29 = var3.getScaledResolution().getScaledHeight();
               boolean var31 = false;
               ArrayList var104 = new ArrayList();

               for (NetworkPlayerInfo var122 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(var64)) {
                  String var132 = ScorePlayerTeam.formatPlayerName(var122.getPlayerTeam(), var122.getGameProfile().getName());
                  String var142 = var122.getGameProfile().getName();
                  if (!var132.equals("§r" + var142) && !var132.equals(var142) && !var132.equals("§r" + var142 + "§r") && !var132.equals(var142 + "§r")) {
                     String[] var148 = new String[]{"§2", "§9", "§c"};

                     for (String var157 : var148) {
                        if (var132.contains(var157 + " " + var142)) {
                           if (!var31) {
                              var31 = true;
                           }

                           var104.add(var157 + var142);
                           break;
                        }
                     }
                  }
               }

               if (!var104.isEmpty()) {
                  int var112 = 0;
                  mc.fontRendererObj
                     .drawStringWithShadow("§nPossible Staff", var71 / 2.0 - mc.fontRendererObj.getStringWidthCached("§nPossible Staff") / 2.0, 70.0, -1);
                  var112 += 12;

                  for (String var133 : client.util.DecompilerRuntime.<String>asIterable((List)var104.stream().sorted().collect(Collectors.toList()))) {
                     mc.fontRendererObj.drawStringWithShadow(var133, var71 / 2.0 - mc.fontRendererObj.getStringWidthCached(var133) / 2.0, 70 + var112, -1);
                     var112 += 10;
                  }
               }
            }

            GuiTheme var62 = getGuiTheme();
            if (var62.isCustomTheme()) {
               int var70 = var62 == GuiTheme.ETB ? -45748 : (var62 == GuiTheme.NOVOLINE ? ColorUtil.toArgb(138, 138, 255) : ColorUtil.toArgb(203, 206, 209));
               String var78 = var62 == GuiTheme.ETB ? "§72.0§r " : (var62 == GuiTheme.NOVOLINE ? "Novoline" : "Virtue");
               boolean var86 = this.arrayPosition.getText_2().equalsIgnoreCase("top-left");
               String var90 = getProtocolVersion();
               String var96 = this.getCurrentTime();
               HudContext var101 = new HudContext(
                  this,
                  var3,
                  var62,
                  var19,
                  var20,
                  var5,
                  var23,
                  var70,
                  var78,
                  this.resource,
                  this.resource_2,
                  this.resource_3,
                  var13,
                  var12,
                  var11,
                  var9,
                  var7,
                  var8,
                  var10,
                  var6,
                  this.ping,
                  var21,
                  var86,
                  var90,
                  var96,
                  var15,
                  var16,
                  var17,
                  var18
               );
               switch (EiEnumSwitchMap.valueArray[var62.ordinal()]) {
                  case 1:
                     this.hudElement.render(this, var3, var101);
                     break;
                  case 2:
                     this.hudElement_2.render(this, var3, var101);
                     break;
                  case 3:
                     this.hudElement_3.render(this, var3, var101);
                     break;
                  case 4:
                     this.hudElement_4.render(this, var3, var101);
                     break;
                  case 5:
                     this.hudElement_5.render(this, var3, var101);
                     break;
                  case 6:
                     this.hudElement_6.render(this, var3, var101);
                     break;
                  case 7:
                     this.hudElement_7.render(this, var3, var101);
                     break;
                  case 8:
                     this.hudElement_8.render(this, var3, var101);
                     break;
                  case 9:
                     this.hudElement_9.render(this, var3, var101);
               }
            } else {
               if (var11) {
                  Date var65 = new Date();
                  String var72 = this.simpleDateFormat.format(var65);
                  if (var4.equalsIgnoreCase("") || var4.equalsIgnoreCase("Exhibition")) {
                     var4 = "Exhibition";
                  }

                  String var80 = "§7" + var4;
                  if (var9) {
                     var80 = var80 + " §7[§f" + getProtocolVersion() + "§7]§f";
                  }

                  if (var6) {
                     var80 = var80 + " §7[§f" + var72 + "§7]§f";
                  }

                  if (var7) {
                     var80 = var80 + " §7[§f" + Minecraft.getDebugFPS() + " FPS§7]§f";
                  }

                  if (var8) {
                     var80 = var80 + " §7[§f" + this.ping + "ms§7]§f";
                  }

                  if (var10) {
                     var80 = var80 + " §7[§f" + Client.getTps() + "§7]§f";
                  }

                  mc.fontRendererObj.drawStringWithShadow(var80, 2.0, 2.0, var22);
                  mc.fontRendererObj.drawStringWithShadow(var4.substring(0, 1), 2.0, 2.0, 12386236);
                  boolean var87 = this.arrayPosition.getText_2().equalsIgnoreCase("top-left");
                  int var92 = var87 ? (Client.getModuleManager().isClass(TabGUI.class) ? 76 : 12) : 1;
                  if (var13) {
                     ArrayList var97 = new ArrayList();

                     for (Module var134 : (Module[])Client.getModuleManager().getObjArray()) {
                        if (var134.isEnabled() || var134.smoothValue.getPrimaryValue() != -50.0F) {
                           var97.add(var134);
                        }

                        if (!var134.isEnabled() || this.isModule(var134)) {
                           var134.smoothValue.transitionTo(var87 ? -50.0 : var3.getScaledResolution().getScaledWidth(), -20.0, 0.6F);
                        }
                     }

                     var97.sort(Comparator.comparingDouble((java.lang.Object p0) -> HUD.lambda$onEvent$1(false, ((client.module.Module) p0))));

                     for (Module var115 : client.util.DecompilerRuntime.<Module>asIterable(var97)) {
                        if (var5 > 255.0F) {
                           var5 = 0.0F;
                        }

                        String var125 = var12 && var115.getText() != null ? " §7" + var115.getText() : "";
                        float var135 = var87
                           ? 2.0F
                           : var3.getScaledResolution().getScaledWidth() - mc.fontRendererObj.getStringWidthCached(var115.getMain() + var125) - 1;
                        if (var115.isEnabled() && !this.isModule(var115)) {
                           var115.smoothValue.transitionTo(var135, var92, 0.35F);
                        }

                        int var143 = ThemeColors.getIntForLegacyCategory_2(var115.getLegacyCategory());
                        mc.fontRendererObj
                           .drawStringWithShadow(
                              var115.getMain() + var125, (double)var115.smoothValue.getPrimaryValue(), (double)var115.smoothValue.getSecondaryValue(), var143
                           );
                        if (var115.isEnabled() && !this.isModule(var115)) {
                           var5 += 9.0F;
                           var92 += 9;
                        }
                     }
                  }
               } else {
                  if (var4.equalsIgnoreCase("") || var4.toLowerCase().equalsIgnoreCase("Astolfo")) {
                     var4 = "Exhibition";
                  }

                  String var66 = (!var4.toLowerCase().startsWith("novoline") && !var4.toLowerCase().startsWith("astolfo") ? "§l" : "") + var4.charAt(0);
                  String var73 = new ChatComponentText(var4.substring(1).replace("&", "§")).getFormattedText();
                  Date var81 = new Date();
                  String var88 = this.simpleDateFormat.format(var81);
                  if (var9) {
                     String var10001 = var19.minecraftFont ? "" : "§l";
                     String var45 = getProtocolVersion();
                     String var46 = var10001;
                     var73 = var73 + " §7[§r" + var46 + var45 + "§7]§f";
                  }

                  if (var6) {
                     String var158 = var19.minecraftFont ? "" : "§l";
                     String var47 = var88;
                     String var48 = var158;
                     var73 = var73 + " §7[§r" + var48 + var47 + "§7]§f";
                  }

                  if (var7) {
                     String var159 = var19.minecraftFont ? "" : "§l";
                     int var49 = Minecraft.getDebugFPS();
                     String var50 = var159;
                     var73 = var73 + " §7[§r" + var50 + var49 + " FPS§7]§f";
                  }

                  if (var8) {
                     String var160 = var19.minecraftFont ? "" : "§l";
                     int var51 = this.ping;
                     String var52 = var160;
                     var73 = var73 + " §7[§r" + var52 + var51 + "ms§7]§f";
                  }

                  if (var10) {
                     String var161 = var19.minecraftFont ? "" : "§l";
                     String var53 = Client.getTps();
                     String var54 = var161;
                     var73 = var73 + " §7[§r" + var54 + var53 + "§7]§f";
                  }

                  GlStateManager.pushMatrix();
                  GlStateManager.translate(2.0F, 2.0F, 0.0F);
                  var19.drawStringWithShadow(var66, 0.0, 0.0, var23);
                  float var93 = var4.length() >= 2
                     ? var19.getFontHeight(var66 + "§r" + var4.charAt(1)) - var19.getFontHeight(var66) - var19.getFontHeight(var4.substring(1, 2))
                     : 0.0F;
                  var19.drawStringWithShadow((var19.minecraftFont ? "" : "§l") + var73, var19.getFontHeight(var66) + var93, 0.0, ColorUtil.grayscale(255, 220));
                  GlStateManager.popMatrix();
                  boolean var98 = this.arrayPosition.getText_2().equalsIgnoreCase("top-left");
                  int var107 = var98 ? (Client.getModuleManager().isClass(TabGUI.class) ? 76 : 12) : 1;
                  if (var13) {
                     ArrayList var116 = new ArrayList();

                     for (Module var149 : (Module[])Client.getModuleManager().getObjArray()) {
                        if (var149.isEnabled() || var149.smoothValue.getPrimaryValue() != -50.0F) {
                           var116.add(var149);
                        }

                        if (!var149.isEnabled() || this.isModule(var149)) {
                           var149.smoothValue.transitionTo(var98 ? -50.0 : var3.getScaledResolution().getScaledWidth(), -var107, 0.35F);
                        }
                     }

                     var116.sort(Comparator.comparingDouble((java.lang.Object p0) -> HUD.lambda$onEvent$2((client.util.FontRendererWrapper)null, false, ((client.module.Module) p0))));
                     int var127 = 0;

                     for (Module var145 : client.util.DecompilerRuntime.<Module>asIterable(var116)) {
                        if (var5 > 255.0F) {
                           var5 -= 255.0F;
                        }

                        String var150 = var12 && var145.getText() != null ? " §7" + var145.getText() : "";
                        float var151 = var98 ? 2.0F : var3.getScaledResolution().getScaledWidth() - var19.getFontHeight(var145.getMain() + var150) - 1.0F;
                        if (var145.isEnabled() && !this.isModule(var145)) {
                           var145.smoothValue.transitionTo(var151, var107, 0.35F);
                        }

                        int var154 = ThemeColors.getThemeColor(var20, var5, var107, var21, false, var127);
                        var19.drawStringWithShadow(
                           (var19.minecraftFont ? "" : "§l") + var145.getMain() + var150,
                           var145.smoothValue.getPrimaryValue(),
                           var145.smoothValue.getSecondaryValue(),
                           var154
                        );
                        if (var145.isEnabled() && !this.isModule(var145)) {
                           var5 += 9.0F;
                           var107 += 9;
                           var127++;
                        }
                     }
                  }
               }

               if (var15) {
                  boolean var67 = mc.currentScreen instanceof GuiChat;
                  String var74 = String.format(
                     (var11 ? "§7XYZ:  §r" : (var19.minecraftFont ? "" : "§l")) + "%d %d %d",
                     (int)mc.thePlayer.posX,
                     (int)mc.thePlayer.posY,
                     (int)mc.thePlayer.posZ
                  );
                  double var82 = Math.sqrt(
                        Math.pow(mc.thePlayer.posX - mc.thePlayer.lastTickPosX, 2.0) + Math.pow(mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ, 2.0)
                     )
                     * 20.0;
                  if (mc.timer.timerSpeed > 1.0F) {
                     var82 *= mc.timer.timerSpeed;
                  }

                  String var94 = String.format((var11 ? "§7b/s:  §r" : (var19.minecraftFont ? "" : "§l")) + "%.2f", var82);
                  if (var11) {
                     mc.fontRendererObj
                        .drawStringWithShadow(
                           var74,
                           var3.getScaledResolution().getScaledWidth() / 2.0 - mc.fontRendererObj.getStringWidthCached(var74) / 2.0,
                           BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? 20.0 : 2.0,
                           var23
                        );
                     mc.fontRendererObj
                        .drawStringWithShadow(
                           var94,
                           var3.getScaledResolution().getScaledWidth() / 2.0 - mc.fontRendererObj.getStringWidthCached(var94) / 2.0,
                           BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? 30.0 : 12.0,
                           var23
                        );
                  } else {
                     String var99 = "§7" + (var19.minecraftFont ? "" : "§l") + "XYZ: ";
                     String var108 = "§7" + (var19.minecraftFont ? "" : "§l") + "b/s: ";
                     float var117 = var19.getFontHeight(var99);
                     float var128 = var19.getFontHeight(var108);
                     var19.drawStringWithShadow(var99, 2.0, var3.getScaledResolution().getScaledHeight() - (var67 ? 25 : 12), var23);
                     var19.drawStringWithShadow(var74, 2.0F + var117, var3.getScaledResolution().getScaledHeight() - (var67 ? 25 : 12), var23);
                     double var138 = var19.getFontHeight(var99 + var74) + 5.0F;
                     var19.drawStringWithShadow(var108, 2.0 + var138, var3.getScaledResolution().getScaledHeight() - (var67 ? 25 : 12), var23);
                     var19.drawStringWithShadow(var94, 2.0 + var138 + var128, var3.getScaledResolution().getScaledHeight() - (var67 ? 25 : 12), var23);
                  }
               }

               if (var16) {
                  String var68 = null;
                  String var75 = Client.getAuthenticatedUser().getForumUsername();
                  if (var68 == null) {
                     var68 = "§7"
                        + (
                           var75.equals("Arithmo")
                              ? "Goated Build"
                              : (
                                 var75.equals("Neohack")
                                    ? "Special ED Developer Build"
                                    : (
                                       var75.equals("eZeeWin") || var75.equals("Incognito")
                                          ? "Special ED Build"
                                          : (
                                             var75.equals("Koala")
                                                ? "Loser Build"
                                                : (
                                                   var75.equals("peh")
                                                      ? "Public Servant Build"
                                                      : (
                                                         !var75.equals("Cygnus") && !var75.equals("Kaxon") && !var75.equals("Latch")
                                                            ? (
                                                               !var75.equals("Anthrecite") && !var75.equals("belle")
                                                                  ? (var75.equals("Max") ? "Bum Build" : (var75.equals("Sunal") ? "Developer Build" : "Build"))
                                                                  : "§dTranny Build"
                                                            )
                                                            : "§dFurfag Build"
                                                      )
                                                )
                                          )
                                    )
                              )
                        );
                  }

                  int var55 = Client.accountUid;
                  String var56 = var75;
                  String var57 = Client.buildVersion;
                  String var83 = var68 + " §l- §f§l" + var57 + " §7§l- §l" + var56 + " UID " + var55;
                  if (Client.accountUid == -1) {
                     var83 = var68 + " §l- §f§l" + Client.buildVersion + " §7§l- §l" + var75 + " Offline";
                  }

                  var19.drawStringWithShadow(
                     var83,
                     var3.getScaledResolution().getScaledWidth() - var19.getFontHeight(var83) + (var19.minecraftFont ? -1 : 0),
                     var3.getScaledResolution().getScaledHeight()
                        - (mc.currentScreen instanceof GuiChat ? 16.0F + var19.getStringWidth(var83) : var19.getStringWidth(var83)),
                     ColorUtil.grayscale(255, 220)
                  );
               }

               if (var17) {
                  ArrayList var69 = new ArrayList();

                  for (Object var84 : mc.thePlayer.getActivePotionEffects()) {
                     var69.add((PotionEffect)var84);
                  }

                  var69.sort(Comparator.comparingDouble(HUD::lambda$onEvent$3));
                  float var77 = mc.currentScreen instanceof GuiChat
                     ? -(16.0F + Client.fontRendererWrapper.getStringWidth("SpEgYy") + 3.0F)
                     : -(Client.fontRendererWrapper.getStringWidth("SpEgYy") + 3.0F);

                  for (PotionEffect var89 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var69)) {
                     Potion var95 = Potion.potionTypes[var89.getPotionID()];
                     String var100 = I18n.format(var95.getName(), new Object[0]);
                     String var109 = "";
                     if (var89.getAmplifier() == 1) {
                        var100 = var100 + " II";
                     } else if (var89.getAmplifier() == 2) {
                        var100 = var100 + " III";
                     } else if (var89.getAmplifier() == 3) {
                        var100 = var100 + " IV";
                     }

                     if (var89.getDuration() < 600 && var89.getDuration() > 300) {
                        var109 = var109 + "§6 " + Potion.getDurationString(var89);
                     } else if (var89.getDuration() < 300) {
                        var109 = var109 + "§c " + Potion.getDurationString(var89);
                     } else if (var89.getDuration() > 600) {
                        var109 = var109 + "§7 " + Potion.getDurationString(var89);
                     }

                     Color var118 = new Color(var95.R());
                     Client.fontRendererWrapper
                        .drawStringWithShadow(
                           var100,
                           var3.getScaledResolution().getScaledWidth() - Client.fontRendererWrapper.getFontHeight(var100 + var109) - 1.0F,
                           var3.getScaledResolution().getScaledHeight() - 9 + var77,
                           ColorUtil.toArgb(var118.getRed(), var118.getGreen(), var118.getBlue())
                        );
                     Client.fontRendererWrapper
                        .drawStringWithShadow(
                           var109,
                           var3.getScaledResolution().getScaledWidth() - Client.fontRendererWrapper.getFontHeight(var109) - 1.0F,
                           var3.getScaledResolution().getScaledHeight() - 9 + var77,
                           -1
                        );
                     var77 -= 9.0F;
                  }
               }
            }
         }
      }
   }

   public static String getProtocolVersion() {
      String var0 = "1.8.x";
      if (mc.getNetHandler() != null && mc.getNetHandler().getNetworkManager() != null) {
         ProtocolVersion var1 = ProtocolVersion.getProtocol(ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion());
         var0 = var1.getName();
      }

      return var0;
   }

   public FontRendererWrapper getFontRendererWrapper() {
      return Client.fontRendererWrapper;
   }

   public void updateFadeColor() {
      if (this.smoothTransition_4.getIntValue() >= 255.0F || this.smoothTransition_4.getIntValue() <= -1.0F) {
         this.fadeIn = !this.fadeIn;
      }

      this.smoothTransition_4.update(this.fadeIn ? 255.0F : -1.0F, ((Number)((Setting)this.settingMap.get("SPEED")).getValue()).intValue());
      double var2 = this.smoothTransition_4.getNormalizedValue();
      int var4 = ColorPalette.colorRGBA_7.red;
      int var5 = ColorPalette.colorRGBA_7.green;
      int var6 = ColorPalette.colorRGBA_7.blue;
      int var7 = ColorPalette.colorRGBA_8.red;
      int var8 = ColorPalette.colorRGBA_8.green;
      int var9 = ColorPalette.colorRGBA_8.blue;
      if (((ModeSetting)((Setting)this.settingMap.get("COLOR")).getValue()).getText_2().equalsIgnoreCase("Gradient")) {
         this.fadeColor = ThemeColors.interpolateColor(ColorUtil.toArgb(var7, var8, var9), ColorUtil.toArgb(var4, var5, var6), var2);
      } else {
         this.fadeColor = ThemeColors.interpolateColor(
            ColorUtil.toArgb((int)(var4 * 0.6), (int)(var5 * 0.6), (int)(var6 * 0.6)), ColorUtil.toArgb(var4, var5, var6), var2
         );
      }
   }

   public boolean shouldShowKeybinds() {
      List var1 = Arrays.stream((Module[])Client.getModuleManager().getObjArray()).filter(this::lambda$shouldShow$4).collect(Collectors.toList());
      return !var1.isEmpty() ? true : mc.currentScreen instanceof GuiChat;
   }

   public int getArrayColor() {
      String var1 = ((ModeSetting)((Setting)this.settingMap.get("COLOR")).getValue()).getText_2();
      float var2 = this.smoothTransition.getIntValue();
      int var3 = ((Number)((Setting)this.settingMap.get("SPEED")).getValue()).intValue();
      int var4 = ColorUtil.withAlpha(MathHelper.hsvToRGB(var2 / 255.0F % 1.0F, 0.55F, 0.9F), 255);
      return var1.equalsIgnoreCase("Rainbow")
         ? var4
         : (
            !var1.equalsIgnoreCase("Fade") && !var1.equalsIgnoreCase("Gradient")
               ? (
                  var1.equalsIgnoreCase("Astolfo")
                     ? ThemeColors.getThemeColor(var1, var2, 0, var3, false, 0)
                     : ColorUtil.toArgb(ColorPalette.colorRGBA_7.red, ColorPalette.colorRGBA_7.green, ColorPalette.colorRGBA_7.blue, 220)
               )
               : this.fadeColor
         );
   }

   public String getCurrentTime() {
      String var1 = this.simpleDateFormat.format(new Date());
      if (var1.startsWith("0")) {
         var1 = var1.replaceFirst("0", "");
      }

      return var1;
   }

   public static GuiTheme getGuiTheme() {
      HUD var0 = (HUD)((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).getModule();
      return GuiTheme.computeGuiTheme((String)((Setting)var0.settingMap.get("CLIENT-NAME")).getValue());
   }

   public boolean isEtbTheme() {
      return getGuiTheme() == GuiTheme.ETB;
   }

   public boolean isVapeTheme() {
      return getGuiTheme() == GuiTheme.VAPE;
   }

   public boolean isModernTheme() {
      return getGuiTheme() == GuiTheme.MODERN && (Boolean)this.imgui.getValue() && ImGuiManager.isInitialized();
   }

   public boolean isOldTheme() {
      return getGuiTheme() == GuiTheme.OLD;
   }

   public boolean isVirtueTheme() {
      return getGuiTheme() == GuiTheme.VIRTUE;
   }

   public boolean isModule(Module var1) {
      return this.isClass(var1.getClass()) || var1.isHidden();
   }

   public boolean isClass(Class var1) {
      return var1.equals(ChatCommands.class) || var1.equals(TabGUI.class) || var1.equals(Menu.class) || var1.equals(HUD.class) || var1.equals(AutoSkin.class);
   }

   public boolean isModule_2(Module var1) {
      return var1.getKeybind().getKeyCode() != 0;
   }

   public boolean lambda$shouldShow$4(Module var1) {
      return !this.isModule((Module)var1) && ((Module)var1).isEnabled() && this.isModule_2((Module)var1);
   }

   public static double lambda$onEvent$3(PotionEffect var0) {
      return -Client.fontRendererWrapper.getFontHeight(I18n.format(Potion.potionTypes[var0.getPotionID()].getName(), new Object[0]));
   }

   public static double lambda$onEvent$2(FontRendererWrapper var0, boolean var1, Module var2) {
      return -MathUtil.roundToMultiple(var0.getFontHeight(var1 && var2.getText() != null ? var2.getMain() + " " + var2.getText() : var2.getMain()), 0.5);
   }

   public static double lambda$onEvent$1(boolean var0, Module var1) {
      return -mc.fontRendererObj.getStringWidthCached(var0 && var1.getText() != null ? var1.getMain() + " " + var1.getText() : var1.getMain());
   }

   public void lambda$onEvent$0(List var1, double var2, int[] var4, double var5, FontRenderCallback var7) {
      for (Module var10 : client.util.DecompilerRuntime.<Module>asIterable(var1)) {
         float var11 = (float)(var2 - 30.0);
         if (var10.isEnabled() && !this.isModule(var10) && this.isModule_2(var10)) {
            if (var10.resetHudPosition) {
               var10.smoothValue_2.setVal_2(var4[0]);
               var10.resetHudPosition = false;
               var10.smoothTransition.setAmount(0.0F);
            }

            var10.smoothValue_2.transitionTo(var11, var4[0], 0.35F);
            var10.smoothTransition.update(255.0F, 30);
         }

         var7.drawTextWithShadow(
            Fonts.TAHOMA.computeTTFFontRenderer(10),
            var10.getMain(),
            var11,
            (float)(var5 + var10.smoothValue_2.getSecondaryValue()),
            new ColorRGBA(255, 255, 255, (int)var10.smoothTransition.getIntValue()).toArgb()
         );
         var7.drawTextWithShadow(
            Fonts.TAHOMA.computeTTFFontRenderer(10),
            "[" + var10.getKeybind().getText().toLowerCase() + "]",
            (float)(var2 + 49.0 - Fonts.TAHOMA.computeTTFFontRenderer(10).getStringWidth("[" + var10.getKeybind().getText().toLowerCase() + "]")),
            (float)(var5 + var10.smoothValue_2.getSecondaryValue()),
            new ColorRGBA(255, 255, 255, (int)var10.smoothTransition.getIntValue()).toArgb()
         );
         if (var10.isEnabled() && !this.isModule(var10) && this.isModule_2(var10)) {
            var4[0] += 6;
         }
      }
   }
}
