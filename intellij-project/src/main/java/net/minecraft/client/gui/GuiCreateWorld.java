package net.minecraft.client.gui;

import java.io.IOException;
import java.util.Random;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Keyboard;

public class GuiCreateWorld extends GuiScreen {
   public GuiScreen parentScreen;
   public GuiTextField worldNameField;
   public GuiTextField worldSeedField;
   public String saveDirName;
   public String gameMode = "survival";
   public String savedGameMode;
   public boolean generateStructuresEnabled = true;
   public boolean allowCheats;
   public boolean L;
   public boolean H;
   public boolean hardCoreMode;
   public boolean n;
   public boolean inMoreWorldOptionsDisplay;
   public GuiButton C;
   public GuiButton d;
   public GuiButton btnMapFeatures;
   public GuiButton btnBonusItems;
   public GuiButton btnMapType;
   public GuiButton btnAllowCommands;
   public GuiButton btnCustomizeType;
   public String gameModeDesc1;
   public String gameModeDesc2;
   public String worldSeed;
   public String worldName;
   public int selectedIndex;
   public String chunkProviderSettingsJson = "";
   public static final String[] disallowedFilenames = new String[]{"CON", "COM", "PRN", "AUX", "CLOCK$", "NUL", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"};

   public GuiCreateWorld(GuiScreen var1) {
      this.parentScreen = var1;
      this.worldSeed = "";
      this.worldName = I18n.format("selectWorld.newWorld", new Object[0]);
   }

   public void updateScreen() {
      this.worldNameField.updateCursorCounter();
      this.worldSeedField.updateCursorCounter();
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("selectWorld.create", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel", new Object[0])));
      this.buttonList.add(this.C = new GuiButton(2, this.width / 2 - 75, 115, 150, 20, I18n.format("selectWorld.gameMode", new Object[0])));
      this.buttonList.add(this.d = new GuiButton(3, this.width / 2 - 75, 187, 150, 20, I18n.format("selectWorld.moreWorldOptions", new Object[0])));
      this.buttonList.add(this.btnMapFeatures = new GuiButton(4, this.width / 2 - 155, 100, 150, 20, I18n.format("selectWorld.mapFeatures", new Object[0])));
      this.btnMapFeatures.visible = false;
      this.buttonList.add(this.btnBonusItems = new GuiButton(7, this.width / 2 + 5, 151, 150, 20, I18n.format("selectWorld.bonusItems", new Object[0])));
      this.btnBonusItems.visible = false;
      this.buttonList.add(this.btnMapType = new GuiButton(5, this.width / 2 + 5, 100, 150, 20, I18n.format("selectWorld.mapType", new Object[0])));
      this.btnMapType.visible = false;
      this.buttonList.add(this.btnAllowCommands = new GuiButton(6, this.width / 2 - 155, 151, 150, 20, I18n.format("selectWorld.allowCommands", new Object[0])));
      this.btnAllowCommands.visible = false;
      this.buttonList.add(this.btnCustomizeType = new GuiButton(8, this.width / 2 + 5, 120, 150, 20, I18n.format("selectWorld.customizeType", new Object[0])));
      this.btnCustomizeType.visible = false;
      this.worldNameField = new GuiTextField(9, this.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.worldNameField.setFocused(true);
      this.worldNameField.setText(this.worldName);
      this.worldSeedField = new GuiTextField(10, this.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.worldSeedField.setText(this.worldSeed);
      this.showMoreWorldOptions(this.inMoreWorldOptionsDisplay);
      this.calcSaveDirName();
      this.updateDisplayState();
   }

   public void calcSaveDirName() {
      this.saveDirName = this.worldNameField.getText().trim();

      for(char var5 : ChatAllowedCharacters.allowedCharactersArray) {
         this.saveDirName = this.saveDirName.replace(var5, '_');
      }

      if (StringUtils.isEmpty(this.saveDirName)) {
         this.saveDirName = "World";
      }

      this.saveDirName = getUncollidingSaveDirName(this.mc.getSaveLoader(), this.saveDirName);
   }

   public void updateDisplayState() {
      GuiButton var10000 = this.C;
      String var10001 = I18n.format("selectWorld.gameMode", new Object[0]);
      var10000.displayString = var10001 + ": " + I18n.format("selectWorld.gameMode." + this.gameMode, new Object[0]);
      this.gameModeDesc1 = I18n.format("selectWorld.gameMode." + this.gameMode + ".line1", new Object[0]);
      this.gameModeDesc2 = I18n.format("selectWorld.gameMode." + this.gameMode + ".line2", new Object[0]);
      this.btnMapFeatures.displayString = I18n.format("selectWorld.mapFeatures", new Object[0]) + " ";
      if (this.generateStructuresEnabled) {
         var10001 = this.btnMapFeatures.displayString;
         this.btnMapFeatures.displayString = var10001 + I18n.format("options.on", new Object[0]);
      } else {
         var10001 = this.btnMapFeatures.displayString;
         this.btnMapFeatures.displayString = var10001 + I18n.format("options.off", new Object[0]);
      }

      this.btnBonusItems.displayString = I18n.format("selectWorld.bonusItems", new Object[0]) + " ";
      if (this.H && !this.hardCoreMode) {
         var10001 = this.btnBonusItems.displayString;
         this.btnBonusItems.displayString = var10001 + I18n.format("options.on", new Object[0]);
      } else {
         var10001 = this.btnBonusItems.displayString;
         this.btnBonusItems.displayString = var10001 + I18n.format("options.off", new Object[0]);
      }

      var10000 = this.btnMapType;
      var10001 = I18n.format("selectWorld.mapType", new Object[0]);
      var10000.displayString = var10001 + " " + I18n.format(WorldType.worldTypes[this.selectedIndex].getTranslateName(), new Object[0]);
      this.btnAllowCommands.displayString = I18n.format("selectWorld.allowCommands", new Object[0]) + " ";
      if (this.allowCheats && !this.hardCoreMode) {
         var10001 = this.btnAllowCommands.displayString;
         this.btnAllowCommands.displayString = var10001 + I18n.format("options.on", new Object[0]);
      } else {
         var10001 = this.btnAllowCommands.displayString;
         this.btnAllowCommands.displayString = var10001 + I18n.format("options.off", new Object[0]);
      }

   }

   public static String getUncollidingSaveDirName(ISaveFormat var0, String var1) {
      var1 = var1.replaceAll("[\\./\"]", "_");

      for(String var6 : disallowedFilenames) {
         if (var1.equalsIgnoreCase(var6)) {
            var1 = "_" + var1 + "_";
         }
      }

      while(var0.getWorldInfo(var1) != null) {
         var1 = var1 + "-";
      }

      return var1;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 1) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (var1.id == 0) {
            this.mc.displayGuiScreen((GuiScreen)null);
            if (this.n) {
               return;
            }

            this.n = true;
            long var3 = (new Random()).nextLong();
            String var5 = this.worldSeedField.getText();
            if (!StringUtils.isEmpty(var5)) {
               try {
                  long var6 = Long.parseLong(var5);
                  if (var6 != 0L) {
                     var3 = var6;
                  }
               } catch (NumberFormatException var8) {
                  var3 = (long)var5.hashCode();
               }
            }

            WorldSettings$GameType var9 = WorldSettings$GameType.getByName(this.gameMode);
            WorldSettings var7 = new WorldSettings(var3, var9, this.generateStructuresEnabled, this.hardCoreMode, WorldType.worldTypes[this.selectedIndex]);
            var7.setWorldName(this.chunkProviderSettingsJson);
            if (this.H && !this.hardCoreMode) {
               var7.E();
            }

            if (this.allowCheats && !this.hardCoreMode) {
               var7.F();
            }

            this.mc.launchIntegratedServer(this.saveDirName, this.worldNameField.getText().trim(), var7);
         } else if (var1.id == 3) {
            this.toggleMoreWorldOptions();
         } else if (var1.id == 2) {
            if (this.gameMode.equals("survival")) {
               if (!this.L) {
                  this.allowCheats = false;
               }

               this.hardCoreMode = false;
               this.gameMode = "hardcore";
               this.hardCoreMode = true;
               this.btnAllowCommands.enabled = false;
               this.btnBonusItems.enabled = false;
               this.updateDisplayState();
            } else if (this.gameMode.equals("hardcore")) {
               if (!this.L) {
                  this.allowCheats = true;
               }

               this.hardCoreMode = false;
               this.gameMode = "creative";
               this.updateDisplayState();
               this.hardCoreMode = false;
               this.btnAllowCommands.enabled = true;
               this.btnBonusItems.enabled = true;
            } else {
               if (!this.L) {
                  this.allowCheats = false;
               }

               this.gameMode = "survival";
               this.updateDisplayState();
               this.btnAllowCommands.enabled = true;
               this.btnBonusItems.enabled = true;
               this.hardCoreMode = false;
            }

            this.updateDisplayState();
         } else if (var1.id == 4) {
            this.generateStructuresEnabled = !this.generateStructuresEnabled;
            this.updateDisplayState();
         } else if (var1.id == 7) {
            this.H = !this.H;
            this.updateDisplayState();
         } else if (var1.id == 5) {
            ++this.selectedIndex;
            if (this.selectedIndex >= WorldType.worldTypes.length) {
               this.selectedIndex = 0;
            }

            while(!this.canSelectCurWorldType()) {
               ++this.selectedIndex;
               if (this.selectedIndex >= WorldType.worldTypes.length) {
                  this.selectedIndex = 0;
               }
            }

            this.chunkProviderSettingsJson = "";
            this.updateDisplayState();
            this.showMoreWorldOptions(this.inMoreWorldOptionsDisplay);
         } else if (var1.id == 6) {
            this.L = true;
            this.allowCheats = !this.allowCheats;
            this.updateDisplayState();
         } else if (var1.id == 8) {
            if (WorldType.worldTypes[this.selectedIndex] == WorldType.FLAT) {
               this.mc.displayGuiScreen(new GuiCreateFlatWorld(this, this.chunkProviderSettingsJson));
            } else {
               this.mc.displayGuiScreen(new GuiCustomizeWorldScreen(this, this.chunkProviderSettingsJson));
            }
         }
      }

   }

   public boolean canSelectCurWorldType() {
      WorldType var1 = WorldType.worldTypes[this.selectedIndex];
      return var1 != null && var1.getCanBeCreated() ? (var1 == WorldType.DEBUG_WORLD ? isShiftKeyDown() : true) : false;
   }

   public void toggleMoreWorldOptions() {
      this.showMoreWorldOptions(!this.inMoreWorldOptionsDisplay);
   }

   public void showMoreWorldOptions(boolean var1) {
      this.inMoreWorldOptionsDisplay = var1;
      if (WorldType.worldTypes[this.selectedIndex] == WorldType.DEBUG_WORLD) {
         this.C.visible = !this.inMoreWorldOptionsDisplay;
         this.C.enabled = false;
         if (this.savedGameMode == null) {
            this.savedGameMode = this.gameMode;
         }

         this.gameMode = "spectator";
         this.btnMapFeatures.visible = false;
         this.btnBonusItems.visible = false;
         this.btnMapType.visible = this.inMoreWorldOptionsDisplay;
         this.btnAllowCommands.visible = false;
         this.btnCustomizeType.visible = false;
      } else {
         this.C.visible = !this.inMoreWorldOptionsDisplay;
         this.C.enabled = true;
         if (this.savedGameMode != null) {
            this.gameMode = this.savedGameMode;
            this.savedGameMode = null;
         }

         this.btnMapFeatures.visible = this.inMoreWorldOptionsDisplay && WorldType.worldTypes[this.selectedIndex] != WorldType.CUSTOMIZED;
         this.btnBonusItems.visible = this.inMoreWorldOptionsDisplay;
         this.btnMapType.visible = this.inMoreWorldOptionsDisplay;
         this.btnAllowCommands.visible = this.inMoreWorldOptionsDisplay;
         this.btnCustomizeType.visible = this.inMoreWorldOptionsDisplay && (WorldType.worldTypes[this.selectedIndex] == WorldType.FLAT || WorldType.worldTypes[this.selectedIndex] == WorldType.CUSTOMIZED);
      }

      this.updateDisplayState();
      if (this.inMoreWorldOptionsDisplay) {
         this.d.displayString = I18n.format("gui.done", new Object[0]);
      } else {
         this.d.displayString = I18n.format("selectWorld.moreWorldOptions", new Object[0]);
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (this.worldNameField.isFocused() && !this.inMoreWorldOptionsDisplay) {
         this.worldNameField.textboxKeyTyped(var1, var2);
         this.worldName = this.worldNameField.getText();
      } else if (this.worldSeedField.isFocused() && this.inMoreWorldOptionsDisplay) {
         this.worldSeedField.textboxKeyTyped(var1, var2);
         this.worldSeed = this.worldSeedField.getText();
      }

      if (var2 == 28 || var2 == 156) {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

      ((GuiButton)this.buttonList.get(0)).enabled = this.worldNameField.getText().length() > 0;
      this.calcSaveDirName();
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      if (this.inMoreWorldOptionsDisplay) {
         this.worldSeedField.mouseClicked(var1, var2, var3);
      } else {
         this.worldNameField.mouseClicked(var1, var2, var3);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("selectWorld.create", new Object[0]), this.width / 2, 20, -1);
      if (this.inMoreWorldOptionsDisplay) {
         this.Q(this.fontRendererObj, I18n.format("selectWorld.enterSeed", new Object[0]), this.width / 2 - 100, 47, -6250336);
         this.Q(this.fontRendererObj, I18n.format("selectWorld.seedInfo", new Object[0]), this.width / 2 - 100, 85, -6250336);
         if (this.btnMapFeatures.visible) {
            this.Q(this.fontRendererObj, I18n.format("selectWorld.mapFeatures.info", new Object[0]), this.width / 2 - 150, 122, -6250336);
         }

         if (this.btnAllowCommands.visible) {
            this.Q(this.fontRendererObj, I18n.format("selectWorld.allowCommands.info", new Object[0]), this.width / 2 - 150, 172, -6250336);
         }

         this.worldSeedField.drawTextBox();
         if (WorldType.worldTypes[this.selectedIndex].q()) {
            this.fontRendererObj.drawSplitString(I18n.format(WorldType.worldTypes[this.selectedIndex].getTranslatedInfo(), new Object[0]), this.btnMapType.xPosition + 2, this.btnMapType.yPosition + 22, this.btnMapType.getButtonWidth(), 10526880);
         }
      } else {
         this.Q(this.fontRendererObj, I18n.format("selectWorld.enterName", new Object[0]), this.width / 2 - 100, 47, -6250336);
         this.Q(this.fontRendererObj, I18n.format("selectWorld.resultFolder", new Object[0]) + " " + this.saveDirName, this.width / 2 - 100, 85, -6250336);
         this.worldNameField.drawTextBox();
         this.Q(this.fontRendererObj, this.gameModeDesc1, this.width / 2 - 100, 137, -6250336);
         this.Q(this.fontRendererObj, this.gameModeDesc2, this.width / 2 - 100, 149, -6250336);
      }

      super.drawScreen(var1, var2, var3);
   }

   public void recreateFromExistingWorld(WorldInfo var1) {
      this.worldName = I18n.format("selectWorld.newWorld.copyOf", new Object[]{var1.getWorldName()});
      this.worldSeed = "" + var1.getSeed();
      this.selectedIndex = var1.getTerrainType().p();
      this.chunkProviderSettingsJson = var1.getGeneratorOptions();
      this.generateStructuresEnabled = var1.isMapFeaturesEnabled();
      this.allowCheats = var1.areCommandsAllowed();
      if (var1.isHardcoreModeEnabled()) {
         this.gameMode = "hardcore";
      } else if (var1.getGameType().R()) {
         this.gameMode = "survival";
      } else if (var1.getGameType().isCreative()) {
         this.gameMode = "creative";
      }

   }
}
