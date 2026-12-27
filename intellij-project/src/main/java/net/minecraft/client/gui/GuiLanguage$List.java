package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiLanguage$List extends GuiSlot {
   public final List langCodeList;
   public final Map languageMap;
   final GuiLanguage p;
   public static final String a = "gui.done";
   public static final long c = -6210958065064214529L;

   public GuiLanguage$List(final GuiLanguage var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 32, var1.height - 65 + 4, 18);
      this.p = var1;
      this.langCodeList = Lists.newArrayList();
      this.languageMap = Maps.newHashMap();

      for(Language var5 : client.util.DecompilerRuntime.<Language>asIterable(var1.languageManager.getLanguages())) {
         this.languageMap.put(var5.getLanguageCode(), var5);
         this.langCodeList.add(var5.getLanguageCode());
      }

   }

   public int getSize() {
      return this.langCodeList.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      Language var5 = (Language)this.languageMap.get(this.langCodeList.get(var1));
      this.p.languageManager.setCurrentLanguage(var5);
      this.p.game_settings_3.language = var5.getLanguageCode();
      this.mc.refreshResources();
      this.p.fontRendererObj.setUnicodeFlag(this.p.languageManager.isCurrentLocaleUnicode() || this.p.game_settings_3.forceUnicodeFont);
      this.p.fontRendererObj.setBidiFlag(this.p.languageManager.isCurrentLanguageBidirectional());
      this.p.Y.displayString = I18n.format("gui.done", new Object[0]);
      this.p.f.displayString = this.p.game_settings_3.getKeyBinding(GameSettings$Options.FORCE_UNICODE_FONT);
      this.p.game_settings_3.saveOptions();
   }

   public boolean isSelected(int var1) {
      return ((String)this.langCodeList.get(var1)).equals(this.p.languageManager.getCurrentLanguage().getLanguageCode());
   }

   public int getContentHeight() {
      return this.getSize() * 18;
   }

   public void drawBackground() {
      this.p.drawDefaultBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.p.fontRendererObj.setBidiFlag(true);
      this.p.drawCenteredString(this.p.fontRendererObj, ((Language)this.languageMap.get(this.langCodeList.get(var1))).toString(), this.width / 2, var3 + 1, (int)c);
      this.p.fontRendererObj.setBidiFlag(this.p.languageManager.getCurrentLanguage().isBidirectional());
   }
}
