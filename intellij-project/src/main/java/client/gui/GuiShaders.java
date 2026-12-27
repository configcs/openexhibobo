package client.gui;

import client.gui.component.IconButton;
import client.minecraft.ShaderOptionSwitches;
import client.minecraft.ShaderPackList;
import client.minecraft.Shaders;
import client.minecraft.TextureUtils;
import client.minecraft.TooltipGuiScreen;
import client.minecraft.TooltipManager;
import client.minecraft.optifine.ShaderOptionButton;
import client.minecraft.optifine.ShaderPackListProvider;
import client.minecraft.optifine.ShaderSetting;
import client.util.LanguageFileLoader;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import org.lwjgl.Sys;

public class GuiShaders extends TooltipGuiScreen {
   public GuiScreen screen;
   public String title = "Shaders";
   public TooltipManager tooltipManager = new TooltipManager(this, new ShaderPackListProvider());
   public int updateTimer = -1;
   public ShaderPackList shaderPackList;
   public boolean hasApplied = false;
   public static float[] amountArray = new float[]{
      0.5F, 0.6F, 0.6666667F, 0.75F, 0.8333333F, 0.9F, 1.0F, 1.1666666F, 1.3333334F, 1.5F, 1.6666666F, 1.8F, 2.0F
   };
   public static String[] textArray = new String[]{"0.5x", "0.6x", "0.66x", "0.75x", "0.83x", "0.9x", "1x", "1.16x", "1.33x", "1.5x", "1.66x", "1.8x", "2x"};
   public static float defaultQualityMul = 1.0F;
   public static float[] amountArray_2 = new float[]{0.0625F, 0.125F, 0.25F};
   public static String[] textArray_2 = new String[]{"0.5x", "1x", "2x"};
   public static float defaultHandDepth = 0.125F;
   public static final int OS_UNKNOWN = 0;
   public static final int OS_WINDOWS = 1;
   public static final int OS_OSX = 2;
   public static final int OS_SOLARIS = 3;
   public static final int OS_LINUX = 4;
   public static final Integer[] intValArray = new Integer[]{4, 3, null, 2, null, null};

   public GuiShaders(GuiScreen var1, GameSettings var2) {
      this.screen = var1;
   }

   @Override
   public void initGui() {
      this.title = I18n.format("of.options.shadersTitle", new Object[0]);
      if (Shaders.properties_2 == null) {
         Shaders.processFile();
      }

      byte var2 = 120;
      byte var3 = 20;
      int var4 = this.width - var2 - 10;
      byte var5 = 30;
      byte var6 = 20;
      int var7 = this.width - var2 - 20;
      this.shaderPackList = new ShaderPackList(this, var7, this.height, var5, this.height - 50, 16);
      this.shaderPackList.registerScrollButtons(7, 8);
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.ANTIALIASING, var4, 0 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.NORMAL_MAP, var4, 1 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.SPECULAR_MAP, var4, 2 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.RENDER_RES_MUL, var4, 3 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.SHADOW_RES_MUL, var4, 4 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.HAND_DEPTH_MUL, var4, 5 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.OLD_HAND_LIGHT, var4, 6 * var6 + var5, var2, var3));
      this.buttonList.add(new ShaderOptionButton(ShaderSetting.OLD_LIGHTING, var4, 7 * var6 + var5, var2, var3));
      int var8 = Math.min(150, var7 / 2 - 10);
      int var9 = var7 / 4 - var8 / 2;
      int var10 = this.height - 25;
      this.buttonList.add(new GuiButton(201, var9, var10, var8 - 22 + 1, var3, LanguageFileLoader.translate("of.options.shaders.shadersFolder")));
      this.buttonList.add(new IconButton(210, var9 + var8 - 22 - 1, var10));
      this.buttonList.add(new GuiButton(202, var7 / 4 * 3 - var8 / 2, this.height - 25, var8, var3, I18n.format("gui.done", new Object[0])));
      this.buttonList.add(new GuiButton(203, var4, this.height - 25, var2, var3, LanguageFileLoader.translate("of.options.shaders.shaderOptions")));
      this.updateButtonStates();
   }

   public void updateButtonStates() {
      boolean var2 = Config.isShaders();

      for (GuiButton var4 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         if (var4.id != 201 && var4.id != 202 && var4.id != 210 && var4.id != ShaderSetting.ANTIALIASING.ordinal()) {
            var4.enabled = var2;
         }
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.shaderPackList.handleMouseInput();
   }

   @Override
   public void actionPerformed(GuiButton var1) {
      this.processFile(var1, false);
   }

   @Override
   public void actionPerformedRightClick(GuiButton var1) {
      this.processFile(var1, true);
   }

   public void processFile(GuiButton var1, boolean var2) {
      if (var1.enabled) {
         if (!(var1 instanceof ShaderOptionButton var13)) {
            if (!var2) {
               switch (var1.id) {
                  case 201:
                     switch (getOSType()) {
                        case 1:
                           String var4 = String.format("cmd.exe /C start \"Open file\" \"%s\"", Shaders.file.getAbsolutePath());

                           try {
                              Runtime.getRuntime().exec(var4);
                              return;
                           } catch (IOException var11) {
                              var11.printStackTrace();
                              break;
                           }
                        case 2:
                           try {
                              Runtime.getRuntime().exec(new String[]{"/usr/bin/open", Shaders.file.getAbsolutePath()});
                              return;
                           } catch (IOException var10) {
                              var10.printStackTrace();
                           }
                     }

                     boolean var12 = false;

                     try {
                        Class var14 = Class.forName("java.awt.Desktop");
                        Object var15 = var14.getMethod("getDesktop").invoke(null);
                        var14.getMethod("browse", URI.class).invoke(var15, new File(this.mc.mcDataDir, "shaderpacks").toURI());
                     } catch (Throwable var9) {
                        var9.printStackTrace();
                        var12 = true;
                     }

                     if (var12) {
                        Config.info("Opening via system class!");
                        Sys.openURL("file://" + Shaders.file.getAbsolutePath());
                     }
                     break;
                  case 202:
                     Shaders.storeConfig();
                     this.hasApplied = true;
                     this.mc.displayGuiScreen(this.screen);
                     break;
                  case 203:
                     GuiShaderOptions var5 = new GuiShaderOptions(this, Config.getGameSettings());
                     Config.getMinecraft().displayGuiScreen(var5);
                     break;
                  case 210:
                     try {
                        Class var6 = Class.forName("java.awt.Desktop");
                        Object var7 = var6.getMethod("getDesktop").invoke(null);
                        var6.getMethod("browse", URI.class).invoke(var7, new URI("http://optifine.net/shaderPacks"));
                     } catch (Throwable var8) {
                        var8.printStackTrace();
                     }
                  case 204:
                  case 205:
                  case 206:
                  case 207:
                  case 208:
                  case 209:
                  default:
                     this.shaderPackList.actionPerformed(var1);
               }
            }
         } else {
            switch (ShaderOptionSwitches.valueArray[var13.getShaderSetting().ordinal()]) {
               case 1:
                  Shaders.nextAntialiasingLevel(!var2);
                  if (this.isShiftKeyDown()) {
                     Shaders.configAntialiasingLevel = 0;
                  }

                  Shaders.uninit();
                  break;
               case 2:
                  Shaders.configNormalMap = !Shaders.configNormalMap;
                  if (this.isShiftKeyDown()) {
                     Shaders.configNormalMap = true;
                  }

                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 3:
                  Shaders.configSpecularMap = !Shaders.configSpecularMap;
                  if (this.isShiftKeyDown()) {
                     Shaders.configSpecularMap = true;
                  }

                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 4:
                  Shaders.configRenderResMul = this.cycleFloatOption(Shaders.configRenderResMul, amountArray, defaultQualityMul, !var2, this.isShiftKeyDown());
                  Shaders.uninit();
                  Shaders.scheduleResize();
                  break;
               case 5:
                  Shaders.configShadowResMul = this.cycleFloatOption(Shaders.configShadowResMul, amountArray, defaultQualityMul, !var2, this.isShiftKeyDown());
                  Shaders.uninit();
                  Shaders.scheduleResizeShadow();
                  break;
               case 6:
                  Shaders.configHandDepthMul = this.cycleFloatOption(Shaders.configHandDepthMul, amountArray_2, defaultHandDepth, !var2, this.isShiftKeyDown());
                  Shaders.uninit();
                  break;
               case 7:
                  Shaders.booleanShaderOption_2.cycleValue(!var2);
                  if (this.isShiftKeyDown()) {
                     Shaders.booleanShaderOption_2.reset();
                  }

                  Shaders.uninit();
                  break;
               case 8:
                  Shaders.booleanShaderOption.cycleValue(!var2);
                  if (this.isShiftKeyDown()) {
                     Shaders.booleanShaderOption.reset();
                  }

                  Shaders.updateBlockLightLevel();
                  Shaders.uninit();
                  this.mc.scheduleResourcesRefresh();
                  break;
               case 9:
                  Shaders.configTweakBlockDamage = !Shaders.configTweakBlockDamage;
                  break;
               case 10:
                  Shaders.configCloudShadow = !Shaders.configCloudShadow;
                  break;
               case 11:
                  Shaders.configTexMinFilB = (Shaders.configTexMinFilB + 1) % 3;
                  Shaders.configTexMinFilN = Shaders.configTexMinFilS = Shaders.configTexMinFilB;
                  var1.displayString = "Tex Min: " + Shaders.textArray[Shaders.configTexMinFilB];
                  TextureUtils.updateTextureFilters();
                  break;
               case 12:
                  Shaders.configTexMagFilN = (Shaders.configTexMagFilN + 1) % 2;
                  var1.displayString = "Tex_n Mag: " + Shaders.textArray_2[Shaders.configTexMagFilN];
                  TextureUtils.updateTextureFilters();
                  break;
               case 13:
                  Shaders.configTexMagFilS = (Shaders.configTexMagFilS + 1) % 2;
                  var1.displayString = "Tex_s Mag: " + Shaders.textArray_2[Shaders.configTexMagFilS];
                  TextureUtils.updateTextureFilters();
                  break;
               case 14:
                  Shaders.configShadowClipFrustum = !Shaders.configShadowClipFrustum;
                  var1.displayString = "ShadowClipFrustrum: " + getOnOffString(Shaders.configShadowClipFrustum);
                  TextureUtils.updateTextureFilters();
            }

            var13.updateDisplayString();
         }
      }
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();
      if (!this.hasApplied) {
         Shaders.storeConfig();
      }
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.shaderPackList.drawScreen(var1, var2, var3);
      if (this.updateTimer <= 0) {
         this.shaderPackList.refresh();
         this.updateTimer += 20;
      }

      this.drawCenteredString(this.fontRendererObj, this.title + " ", this.width / 2, 15, 16777215);
      String var7 = Shaders.glRendererString;
      String var8 = Shaders.glVendorString;
      String var9 = Shaders.glVersionString;
      String var5 = "OpenGL: " + var9 + ", " + var8 + ", " + var7;
      int var6 = this.fontRendererObj.getStringWidthCached(var5);
      if (var6 < this.width - 5) {
         this.drawCenteredString(this.fontRendererObj, var5, this.width / 2, this.height - 40, 8421504);
      } else {
         this.Q(this.fontRendererObj, var5, 5, this.height - 40, 8421504);
      }

      super.drawScreen(var1, var2, var3);
      this.tooltipManager.drawTooltip(var1, var2, this.buttonList);
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.updateTimer--;
   }

   public Minecraft getMinecraft() {
      return this.mc;
   }

   public void drawCenteredText(String var1, int var2, int var3, int var4) {
      this.drawCenteredString(this.fontRendererObj, var1, var2, var3, var4);
   }

   public static String getOnOffString(boolean var0) {
      String var1 = LanguageFileLoader.getOnText();
      String var2 = LanguageFileLoader.getOffText();
      return var0 ? var1 : var2;
   }

   public static String getAntialiasingString(int var0) {
      return var0 == 2 ? "FXAA 2x" : (var0 == 4 ? "FXAA 4x" : LanguageFileLoader.getOffText());
   }

   public static String getOptionLabel(float var0, float[] var1, String[] var2) {
      int var3 = getOptionIndex(var0, var1);
      return var2[var3];
   }

   public float cycleFloatOption(float var1, float[] var2, float var3, boolean var4, boolean var5) {
      if (var5) {
         return var3;
      }

      int var7 = getOptionIndex(var1, var2);
      if (var4) {
         if (++var7 >= var2.length) {
            var7 = 0;
         }
      } else if (--var7 < 0) {
         var7 = var2.length - 1;
      }

      return var2[var7];
   }

   public static int getOptionIndex(float var0, float[] var1) {
      for (int var3 = 0; var3 < var1.length; var3++) {
         float var4 = var1[var3];
         if (var4 >= var0) {
            return var3;
         }
      }

      return var1.length - 1;
   }

   public static String getQualityString(float var0) {
      return getOptionLabel(var0, amountArray, textArray);
   }

   public static String getHandDepthString(float var0) {
      return getOptionLabel(var0, amountArray_2, textArray_2);
   }

   public static int getOSType() {
      String var0 = System.getProperty("os.name").toLowerCase();
      return var0.contains("win")
         ? 1
         : (
            var0.contains("mac")
               ? 2
               : (var0.contains("solaris") ? 3 : (var0.contains("sunos") ? 3 : (var0.contains("linux") ? 4 : (var0.contains("unix") ? 4 : 0))))
         );
   }

   public boolean isShiftKeyDownInstance() {
      return GuiScreen.isShiftKeyDown();
   }
}
