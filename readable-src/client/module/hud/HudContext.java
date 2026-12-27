package client.module.hud;

import client.event.RenderGuiEvent;
import client.gui.GuiTheme;
import client.util.FontRendererWrapper;
import exhibition.module.impl.hud.HUD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

public class HudContext {
   public final HUD hud;
   public final RenderGuiEvent renderGuiEvent;
   public final ScaledResolution scaledResolution;
   public final Minecraft mc;
   public final GuiTheme guiTheme;
   public final FontRendererWrapper fontRendererWrapper;
   public final String colorMode;
   public final float colorOffset;
   public final int accentColor;
   public final int themeColor;
   public final String clientName;
   public final ResourceLocation resource;
   public final ResourceLocation resource_2;
   public final ResourceLocation resource_3;
   public final boolean showArrayList;
   public final boolean showSuffix;
   public final boolean nostalgia;
   public final boolean showProtocol;
   public final boolean showFps;
   public final boolean showPing;
   public final boolean showTps;
   public final boolean showTime;
   public final int ping;
   public final int colorSpeed;
   public final boolean arrayOnLeft;
   public final String protocolVersion;
   public final String currentTime;
   public final boolean showCoords;
   public final boolean showInfo;
   public final boolean showPotion;
   public final String fontMode;

   public HudContext(HUD var1, RenderGuiEvent var2, GuiTheme var3, FontRendererWrapper var4, String var5, float var6, int var7, int var8, String var9, ResourceLocation var10, ResourceLocation var11, ResourceLocation var12, boolean var13, boolean var14, boolean var15, boolean var16, boolean var17, boolean var18, boolean var19, boolean var20, int var21, int var22, boolean var23, String var24, String var25, boolean var26, boolean var27, boolean var28, String var29) {
      this.hud = var1;
      this.renderGuiEvent = var2;
      this.scaledResolution = var2.getScaledResolution();
      this.fontMode = var29;
      this.mc = HUD.mc;
      this.guiTheme = var3;
      this.fontRendererWrapper = var4;
      this.colorMode = var5;
      this.colorOffset = var6;
      this.accentColor = var7;
      this.themeColor = var8;
      this.clientName = var9;
      this.resource = var10;
      this.resource_2 = var11;
      this.resource_3 = var12;
      this.showArrayList = var13;
      this.showSuffix = var14;
      this.nostalgia = var15;
      this.showProtocol = var16;
      this.showFps = var17;
      this.showPing = var18;
      this.showTps = var19;
      this.showTime = var20;
      this.ping = var21;
      this.colorSpeed = var22;
      this.arrayOnLeft = var23;
      this.protocolVersion = var24;
      this.currentTime = var25;
      this.showCoords = var26;
      this.showInfo = var27;
      this.showPotion = var28;
   }
}
