package net.minecraft.client.gui;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiSelectWorld extends GuiScreen implements GuiYesNoCallback {
   public static final Logger logger = LogManager.getLogger();
   public final DateFormat Q = new SimpleDateFormat();
   public GuiScreen parentScreen;
   public String screenTitle = "Select world";
   public boolean l;
   public int selectedIndex;
   public List R;
   public GuiSelectWorld$List availableWorlds;
   public String S;
   public String d;
   public String[] F = new String[4];
   public boolean confirmingDelete;
   public GuiButton deleteButton;
   public GuiButton selectButton;
   public GuiButton renameButton;
   public GuiButton recreateButton;
   public static final long f = -8595568365009895425L;

   public GuiSelectWorld(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void initGui() {
      this.screenTitle = I18n.format("selectWorld.title", new Object[0]);

      try {
         this.loadLevelList();
      } catch (AnvilConverterException var2) {
         logger.error("Couldn't load level list", var2);
         this.mc.displayGuiScreen(new GuiErrorScreen("Unable to load worlds", var2.getMessage()));
         return;
      }

      this.S = I18n.format("selectWorld.world", new Object[0]);
      this.d = I18n.format("selectWorld.conversion", new Object[0]);
      this.F[WorldSettings$GameType.SURVIVAL.getID()] = I18n.format("gameMode.survival", new Object[0]);
      this.F[WorldSettings$GameType.CREATIVE.getID()] = I18n.format("gameMode.creative", new Object[0]);
      this.F[WorldSettings$GameType.ADVENTURE.getID()] = I18n.format("gameMode.adventure", new Object[0]);
      this.F[WorldSettings$GameType.SPECTATOR.getID()] = I18n.format("gameMode.spectator", new Object[0]);
      this.availableWorlds = new GuiSelectWorld$List(this, this.mc);
      this.availableWorlds.registerScrollButtons(4, 5);
      this.addWorldSelectionButtons();
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.availableWorlds.handleMouseInput();
   }

   public void loadLevelList() throws AnvilConverterException {
      ISaveFormat var1 = this.mc.getSaveLoader();
      this.R = var1.getSaveList();
      Collections.sort(this.R);
      this.selectedIndex = -1;
   }

   public String d(int var1) {
      return ((SaveFormatComparator)this.R.get(var1)).getFileName();
   }

   public String W(int var1) {
      String var2 = ((SaveFormatComparator)this.R.get(var1)).z();
      if (StringUtils.isEmpty(var2)) {
         String var10000 = I18n.format("selectWorld.world", new Object[0]);
         var2 = var10000 + " " + (var1 + 1);
      }

      return var2;
   }

   public void addWorldSelectionButtons() {
      this.buttonList.add(this.selectButton = new GuiButton(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.format("selectWorld.select", new Object[0])));
      this.buttonList.add(new GuiButton(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.format("selectWorld.create", new Object[0])));
      this.buttonList.add(this.renameButton = new GuiButton(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.format("selectWorld.rename", new Object[0])));
      this.buttonList.add(this.deleteButton = new GuiButton(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.format("selectWorld.delete", new Object[0])));
      this.buttonList.add(this.recreateButton = new GuiButton(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.format("selectWorld.recreate", new Object[0])));
      this.buttonList.add(new GuiButton(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.format("gui.cancel", new Object[0])));
      this.selectButton.enabled = false;
      this.deleteButton.enabled = false;
      this.renameButton.enabled = false;
      this.recreateButton.enabled = false;
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 2) {
            String var3 = this.W(this.selectedIndex);
            if (var3 != null) {
               this.confirmingDelete = true;
               GuiYesNo var4 = makeDeleteWorldYesNo(this, var3, this.selectedIndex);
               this.mc.displayGuiScreen(var4);
            }
         } else if (var1.id == 1) {
            this.k(this.selectedIndex);
         } else if (var1.id == 3) {
            this.mc.displayGuiScreen(new GuiCreateWorld(this));
         } else if (var1.id == 6) {
            this.mc.displayGuiScreen(new GuiRenameWorld(this, this.d(this.selectedIndex)));
         } else if (var1.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (var1.id == 7) {
            GuiCreateWorld var6 = new GuiCreateWorld(this);
            ISaveHandler var7 = this.mc.getSaveLoader().getSaveLoader(this.d(this.selectedIndex), false);
            WorldInfo var5 = var7.loadWorldInfo();
            var7.flush();
            var6.recreateFromExistingWorld(var5);
            this.mc.displayGuiScreen(var6);
         } else {
            this.availableWorlds.actionPerformed(var1);
         }
      }

   }

   public void k(int var1) {
      this.mc.displayGuiScreen((GuiScreen)null);
      if (!this.l) {
         this.l = true;
         String var2 = this.d(var1);
         if (var2 == null) {
            var2 = "World" + var1;
         }

         String var3 = this.W(var1);
         if (var3 == null) {
            var3 = "World" + var1;
         }

         if (this.mc.getSaveLoader().canLoadWorld(var2)) {
            this.mc.launchIntegratedServer(var2, var3, (WorldSettings)null);
         }
      }

   }

   public void confirmClicked(boolean var1, int var2) {
      if (this.confirmingDelete) {
         this.confirmingDelete = false;
         if (var1) {
            ISaveFormat var3 = this.mc.getSaveLoader();
            var3.flushCache();
            var3.deleteWorldDirectory(this.d(var2));

            try {
               this.loadLevelList();
            } catch (AnvilConverterException var5) {
               logger.error("Couldn't load level list", var5);
            }
         }

         this.mc.displayGuiScreen(this);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.availableWorlds.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, (int)f);
      super.drawScreen(var1, var2, var3);
   }

   public static GuiYesNo makeDeleteWorldYesNo(GuiYesNoCallback var0, String var1, int var2) {
      String var3 = I18n.format("selectWorld.deleteQuestion", new Object[0]);
      String var4 = "'" + var1 + "' " + I18n.format("selectWorld.deleteWarning", new Object[0]);
      String var5 = I18n.format("selectWorld.deleteButton", new Object[0]);
      String var6 = I18n.format("gui.cancel", new Object[0]);
      GuiYesNo var7 = new GuiYesNo(var0, var3, var4, var5, var6, var2);
      return var7;
   }
}
