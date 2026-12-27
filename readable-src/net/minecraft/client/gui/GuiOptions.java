package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.gui.stream.GuiStreamOptions;
import net.minecraft.client.gui.stream.GuiStreamUnavailable;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.client.stream.IStream;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.EnumDifficulty;

public class GuiOptions extends GuiScreen implements GuiYesNoCallback {
   public static final GameSettings$Options[] F;
   public final GuiScreen o;
   public final GameSettings game_settings_1;
   public GuiButton d;
   public GuiLockIconButton L;
   public String y = "Options";

   public GuiOptions(GuiScreen var1, GameSettings var2) {
      this.o = var1;
      this.game_settings_1 = var2;
   }

   public void initGui() {
      int var2 = 0;
      this.y = I18n.format("options.title", new Object[0]);

      for(GameSettings$Options var6 : F) {
         if (var6.H()) {
            this.buttonList.add(new GuiOptionSlider(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6));
         } else {
            GuiOptionButton var7 = new GuiOptionButton(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6, this.game_settings_1.getKeyBinding(var6));
            this.buttonList.add(var7);
         }

         ++var2;
      }

      if (this.mc.theWorld != null) {
         EnumDifficulty var8 = this.mc.theWorld.getDifficulty();
         this.d = new GuiButton(108, this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), 150, 20, this.u(var8));
         this.buttonList.add(this.d);
         if (this.mc.isSingleplayer() && !this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
            this.d.setWidth(this.d.getButtonWidth() - 20);
            this.L = new GuiLockIconButton(109, this.d.xPosition + this.d.getButtonWidth(), this.d.yPosition);
            this.buttonList.add(this.L);
            this.L.e(this.mc.theWorld.getWorldInfo().isDifficultyLocked());
            this.L.enabled = !this.L.k();
            this.d.enabled = !this.L.k();
         } else {
            this.d.enabled = false;
         }
      } else {
         GuiOptionButton var9 = new GuiOptionButton(GameSettings$Options.REALMS_NOTIFICATIONS.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), GameSettings$Options.REALMS_NOTIFICATIONS, this.game_settings_1.getKeyBinding(GameSettings$Options.REALMS_NOTIFICATIONS));
         this.buttonList.add(var9);
      }

      this.buttonList.add(new GuiButton(110, this.width / 2 - 155, this.height / 6 + 48 - 6, 150, 20, I18n.format("options.skinCustomisation", new Object[0])));
      this.buttonList.add(new GuiOptions$1(this, 8675309, this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
      this.buttonList.add(new GuiButton(106, this.width / 2 - 155, this.height / 6 + 72 - 6, 150, 20, I18n.format("options.sounds", new Object[0])));
      this.buttonList.add(new GuiButton(107, this.width / 2 + 5, this.height / 6 + 72 - 6, 150, 20, I18n.format("options.stream", new Object[0])));
      this.buttonList.add(new GuiButton(101, this.width / 2 - 155, this.height / 6 + 96 - 6, 150, 20, I18n.format("options.video", new Object[0])));
      this.buttonList.add(new GuiButton(100, this.width / 2 + 5, this.height / 6 + 96 - 6, 150, 20, I18n.format("options.controls", new Object[0])));
      this.buttonList.add(new GuiButton(102, this.width / 2 - 155, this.height / 6 + 120 - 6, 150, 20, I18n.format("options.language", new Object[0])));
      this.buttonList.add(new GuiButton(103, this.width / 2 + 5, this.height / 6 + 120 - 6, 150, 20, I18n.format("options.chat.title", new Object[0])));
      this.buttonList.add(new GuiButton(105, this.width / 2 - 155, this.height / 6 + 144 - 6, 150, 20, I18n.format("options.resourcepack", new Object[0])));
      this.buttonList.add(new GuiButton(104, this.width / 2 + 5, this.height / 6 + 144 - 6, 150, 20, I18n.format("options.snooper.view", new Object[0])));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done", new Object[0])));
   }

   public String u(EnumDifficulty var1) {
      ChatComponentText var2 = new ChatComponentText("");
      var2.appendSibling(new ChatComponentTranslation("options.difficulty", new Object[0]));
      var2.appendText(": ");
      var2.appendSibling(new ChatComponentTranslation(var1.getDifficultyResourceKey(), new Object[0]));
      return var2.getFormattedText();
   }

   public void confirmClicked(boolean var1, int var2) {
      this.mc.displayGuiScreen(this);
      if (var2 == 109 && var1 && this.mc.theWorld != null) {
         this.mc.theWorld.getWorldInfo().setDifficultyLocked(true);
         this.L.e(true);
         this.L.enabled = false;
         this.d.enabled = false;
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id < 100 && var1 instanceof GuiOptionButton) {
            GameSettings$Options var3 = ((GuiOptionButton)var1).returnEnumOptions();
            this.game_settings_1.setOptionValue(var3, 1);
            var1.displayString = this.game_settings_1.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 108) {
            this.mc.theWorld.getWorldInfo().setDifficulty(EnumDifficulty.getDifficultyEnum(this.mc.theWorld.getDifficulty().getDifficultyId() + 1));
            this.d.displayString = this.u(this.mc.theWorld.getDifficulty());
         }

         if (var1.id == 109) {
            this.mc.displayGuiScreen(new GuiYesNo(this, (new ChatComponentTranslation("difficulty.lock.title", new Object[0])).getFormattedText(), (new ChatComponentTranslation("difficulty.lock.question", new Object[]{new ChatComponentTranslation(this.mc.theWorld.getWorldInfo().getDifficulty().getDifficultyResourceKey(), new Object[0])})).getFormattedText(), 109));
         }

         if (var1.id == 110) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiCustomizeSkin(this));
         }

         if (var1.id == 8675309) {
            this.mc.entityRenderer.activateNextShader();
         }

         if (var1.id == 101) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiVideoSettings(this, this.game_settings_1));
         }

         if (var1.id == 100) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiControls(this, this.game_settings_1));
         }

         if (var1.id == 102) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiLanguage(this, this.game_settings_1, this.mc.getLanguageManager()));
         }

         if (var1.id == 103) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new ScreenChatOptions(this, this.game_settings_1));
         }

         if (var1.id == 104) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiSnooper(this, this.game_settings_1));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.o);
         }

         if (var1.id == 105) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiScreenResourcePacks(this));
         }

         if (var1.id == 106) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiScreenOptionsSounds(this, this.game_settings_1));
         }

         if (var1.id == 107) {
            this.mc.gameSettings.saveOptions();
            IStream var4 = this.mc.getTwitchStream();
            if (var4.isLoggedIn() && var4.isStreamingAvailable()) {
               this.mc.displayGuiScreen(new GuiStreamOptions(this, this.game_settings_1));
            } else {
               GuiStreamUnavailable.g(this);
            }
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.y, this.width / 2, 15, 16777215);
      super.drawScreen(var1, var2, var3);
   }

   static {
      F = new GameSettings$Options[]{GameSettings$Options.FOV};
   }
}
