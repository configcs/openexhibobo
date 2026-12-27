package client.module;

import client.event.EventBus;
import client.event.EventListener;
import client.management.JsonConfig;
import client.management.NotificationType;
import client.minecraft.MinecraftHolder;
import client.module.misc.ToggleSounds;
import client.util.Keybind;
import client.util.Setting;
import client.util.SettingMap;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import client.util.SoundUtil;
import exhibition.Client;
import exhibition.management.ModuleManager;
import exhibition.management.keybinding.KeyHandler;
import exhibition.management.notifications.NotificationManager;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.util.ResourceLocation;

public abstract class Module extends JsonConfig implements EventListener, Toggleable, IModule, MinecraftHolder {
   public final ModuleInfo moduleInfo;
   public final SettingMap settingMap = new SettingMap();
   public String suffix;
   public String secondaryText = "";
   public boolean hidden;
   public Keybind keybind;
   public boolean enabled;
   public boolean holdMode;
   public boolean unusedFlagA;
   public boolean unusedFlagB;
   public double unusedDoubleA;
   public double unusedDoubleB;
   public float unusedFloatA;
   public float unusedFloatB;
   public int unusedIntA;
   public int unusedIntB;
   public SmoothValue smoothValue = new SmoothValue((double)0.0F, (double)0.0F);
   public SmoothValue smoothValue_2 = new SmoothValue((double)0.0F, (double)0.0F);
   public ModuleManager moduleManager = Client.getModuleManager();
   public final ResourceLocation resource = new ResourceLocation("sounds/music/sound_buttons_button17.wav");
   public final ResourceLocation resource_2 = new ResourceLocation("sounds/music/sound_buttons_button18.wav");
   public final ResourceLocation resource_3 = new ResourceLocation("sounds/music/sound_buttons_combine_button1.wav");
   public final ResourceLocation resource_4 = new ResourceLocation("sounds/music/sound_buttons_combine_button2.wav");
   public final ResourceLocation resource_5 = new ResourceLocation("sounds/music/sound_buttons_sigma_on.wav");
   public final ResourceLocation resource_6 = new ResourceLocation("sounds/music/sound_buttons_sigma_off.wav");
   public final ResourceLocation resource_7 = new ResourceLocation("sounds/music/sound_buttons_hanabi1_on.wav");
   public final ResourceLocation resource_8 = new ResourceLocation("sounds/music/sound_buttons_hanabi1_off.wav");
   public final ResourceLocation resource_9 = new ResourceLocation("sounds/music/sound_buttons_hanabi2_on.wav");
   public final ResourceLocation resource_10 = new ResourceLocation("sounds/music/sound_buttons_hanabi2_off.wav");
   public final ResourceLocation resource_11 = new ResourceLocation("sounds/music/sound_buttons_foodbyte_on.wav");
   public final ResourceLocation resource_12 = new ResourceLocation("sounds/music/sound_buttons_foodbyte_off.wav");
   public final ResourceLocation resource_13 = new ResourceLocation("sounds/music/sound_buttons_haa_on.wav");
   public final ResourceLocation resource_14 = new ResourceLocation("sounds/music/sound_buttons_haa_off.wav");
   public final ResourceLocation resource_15 = new ResourceLocation("sounds/music/sound_buttons_hachimi_on.wav");
   public final ResourceLocation resource_16 = new ResourceLocation("sounds/music/sound_buttons_hachimi_off.wav");
   public final ResourceLocation resource_17 = new ResourceLocation("sounds/music/sound_buttons_qq.wav");
   public final ResourceLocation resource_18 = new ResourceLocation("sounds/music/sound_buttons_qq.wav");
   public boolean resetArrayListPosition = false;
   public boolean resetHudPosition = false;
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);

   public Module(ModuleInfo var1) {
      this.moduleInfo = var1;
      this.processKeybind(new Keybind(this, var1.keyCode, var1.keyModifier, false));
   }

   public void toggle() {
      this.enabled = !this.enabled;
      ToggleSounds var2 = (ToggleSounds)((ToggleSounds)Client.getModuleManager().getObjectForClass(ToggleSounds.class)).getModule();
      ModuleManager.saveModules();
      ModuleManager.saveSettings();
      if (this.enabled) {
         EventBus.processEventListener(this);
         this.onEnable();
         this.resetArrayListPosition = true;
         this.resetHudPosition = true;
         this.smoothTransition = new SmoothTransition(0.0F);
         if (!var2.modeSetting.getText_2().equalsIgnoreCase("None")) {
            switch (var2.modeSetting.getText_2()) {
               case "HL1" -> SoundUtil.playSound(this.resource, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "HL2" -> SoundUtil.playSound(this.resource_3, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Sigma" -> SoundUtil.playSound(this.resource_5, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Hanabi1" -> SoundUtil.playSound(this.resource_7, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Hanabi2" -> SoundUtil.playSound(this.resource_9, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "WhiteZhijun" -> SoundUtil.playSound(this.resource_11, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "haa" -> SoundUtil.playSound(this.resource_13, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "hachimi" -> SoundUtil.playSound(this.resource_15, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "QQ" -> SoundUtil.playSound(this.resource_17, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Button" -> SoundUtil.playSound("random.click");
            }
         }

         if ((Boolean)var2.sendNoti.getValue()) {
            NotificationManager.getInstance().postNotification("Toggled module.", "Enable " + this.getMain(), 1000L, NotificationType.notificationType_3);
         }
      } else {
         EventBus.processEventListener_2(this);
         this.onDisable();
         if (!var2.modeSetting.getText_2().equalsIgnoreCase("None")) {
            switch (var2.modeSetting.getText_2()) {
               case "HL1" -> SoundUtil.playSound(this.resource_2, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "HL2" -> SoundUtil.playSound(this.resource_4, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Sigma" -> SoundUtil.playSound(this.resource_6, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Hanabi1" -> SoundUtil.playSound(this.resource_8, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Hanabi2" -> SoundUtil.playSound(this.resource_10, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "WhiteZhijun" -> SoundUtil.playSound(this.resource_12, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "haa" -> SoundUtil.playSound(this.resource_14, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "hachimi" -> SoundUtil.playSound(this.resource_16, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "QQ" -> SoundUtil.playSound(this.resource_18, mc.gameSettings.getSoundLevel(SoundCategory.MASTER));
               case "Button" -> SoundUtil.playSound("random.click");
            }
         }

         if ((Boolean)var2.sendNoti.getValue()) {
            NotificationManager.getInstance().postNotification("Toggled module.", "Disable " + this.getMain(), 1000L, NotificationType.notificationType_3);
         }
      }

      this.onToggle();
   }

   public void onToggle() {
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onWorldJoin() {
   }

   public void onKeyPressed() {
      if (!this.holdMode) {
         this.toggle();
      } else if (!this.enabled) {
         this.toggle();
      }

   }

   public void onKeyReleased() {
      if (this.holdMode && this.enabled) {
         this.toggle();
      }

   }

   public void processKeybind(Keybind var1) {
      if (var1 != null) {
         if (this.keybind == null) {
            this.keybind = var1;
            KeyHandler.processKeybind(this.keybind);
         } else {
            boolean var3 = var1.getKeyCode() == this.keybind.getKeyCode();
            boolean var4 = var1.getKeyModifier() == this.keybind.getKeyModifier();
            if (var3 && !var4) {
               KeyHandler.replaceKeybind(this, this.keybind, var1);
            } else if (!var3) {
               if (KeyHandler.matches(this.keybind.getKeyCode())) {
                  KeyHandler.removeKeybind(this, this.keybind);
               }

               KeyHandler.processKeybind(var1);
            }

            this.keybind.processKeybind(var1);
            this.moduleInfo.keyCode = this.keybind.getKeyCode();
            this.moduleInfo.keyModifier = this.keybind.getKeyModifier();
         }
      }
   }

   public Keybind getKeybind() {
      return this.keybind;
   }

   public static Setting computeSetting(SettingMap var0, String var1) {
      var1 = var1.toUpperCase();
      if (var0.containsKey(var1)) {
         return (Setting)var0.get(var1);
      } else {
         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var0.keySet())) {
            if (var4.startsWith(var1)) {
               return (Setting)var0.get(var4);
            }
         }

         return null;
      }
   }

   public void registerSettings(Setting[] var1) {
      for(Setting var6 : var1) {
         this.isSetting(var6);
      }

   }

   public boolean isSetting(Setting var1) {
      if (this.settingMap.containsKey(var1.getText())) {
         return false;
      } else {
         this.settingMap.put(var1.getText(), var1);
         return true;
      }
   }

   public boolean registerNamedSetting(String var1, Setting var2) {
      if (this.settingMap.containsKey(var1)) {
         return false;
      } else {
         this.settingMap.put(var1, var2);
         return true;
      }
   }

   public Module getModule() {
      return this;
   }

   public Setting computeSetting(String var1) {
      return (Setting)this.settingMap.get(var1);
   }

   public String getText() {
      return this.suffix;
   }

   public void setText(String var1) {
      this.suffix = var1;
   }

   public SettingMap getSettingMap() {
      return this.settingMap;
   }

   public String getMain() {
      return this.moduleInfo.name;
   }

   public String getText_2() {
      return this.secondaryText;
   }

   public void setText_2(String var1) {
      this.secondaryText = var1;
   }

   public String getDescription() {
      return this.moduleInfo.description;
   }

   public LegacyCategory getLegacyCategory() {
      return this.moduleInfo.legacyCategory;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean isHidden() {
      return this.hidden;
   }

   public void setHidden(boolean var1) {
      this.hidden = var1;
   }

   public boolean isHoldMode() {
      return this.holdMode;
   }

   public void setHoldMode(boolean var1) {
      this.holdMode = var1;
   }
}
