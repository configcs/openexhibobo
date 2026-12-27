package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiSnooper extends GuiScreen {
   public final GuiScreen z;
   public final GameSettings game_settings_2;
   public final List y = Lists.newArrayList();
   public final List d = Lists.newArrayList();
   public String s;
   public String[] R;
   public GuiSnooper$List t;
   public GuiButton W;

   public GuiSnooper(GuiScreen var1, GameSettings var2) {
      this.z = var1;
      this.game_settings_2 = var2;
   }

   public void initGui() {
      this.s = I18n.format("options.snooper.title", new Object[0]);
      String var2 = I18n.format("options.snooper.desc", new Object[0]);
      ArrayList var3 = Lists.newArrayList();

      for(String var5 : client.util.DecompilerRuntime.<String>asIterable(this.fontRendererObj.listFormattedStringToWidth(var2, this.width - 30))) {
         var3.add(var5);
      }

      this.R = (String[])var3.toArray(new String[var3.size()]);
      this.y.clear();
      this.d.clear();
      this.buttonList.add(this.W = new GuiButton(1, this.width / 2 - 152, this.height - 30, 150, 20, this.game_settings_2.getKeyBinding(GameSettings$Options.SNOOPER_ENABLED)));
      this.buttonList.add(new GuiButton(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.format("gui.done", new Object[0])));
      boolean var7 = this.mc.getIntegratedServer() != null && this.mc.getIntegratedServer().getPlayerUsageSnooper() != null;

      for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable((new TreeMap(this.mc.getPlayerUsageSnooper().getCurrentStats())).entrySet())) {
         this.y.add((var7 ? "C " : "") + (String)var6.getKey());
         this.d.add(this.fontRendererObj.trimStringToWidth((String)var6.getValue(), this.width - 220));
      }

      if (var7) {
         for(Map.Entry var10 : client.util.DecompilerRuntime.<Map.Entry>asIterable((new TreeMap(this.mc.getIntegratedServer().getPlayerUsageSnooper().getCurrentStats())).entrySet())) {
            this.y.add("S " + (String)var10.getKey());
            this.d.add(this.fontRendererObj.trimStringToWidth((String)var10.getValue(), this.width - 220));
         }
      }

      this.t = new GuiSnooper$List(this);
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.t.handleMouseInput();
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 2) {
            this.game_settings_2.saveOptions();
            this.game_settings_2.saveOptions();
            this.mc.displayGuiScreen(this.z);
         }

         if (var1.id == 1) {
            this.game_settings_2.setOptionValue(GameSettings$Options.SNOOPER_ENABLED, 1);
            this.W.displayString = this.game_settings_2.getKeyBinding(GameSettings$Options.SNOOPER_ENABLED);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.t.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.s, this.width / 2, 8, 16777215);
      int var5 = 22;

      for(String var9 : this.R) {
         this.drawCenteredString(this.fontRendererObj, var9, this.width / 2, var5, 8421504);
         var5 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(var1, var2, var3);
   }
}
