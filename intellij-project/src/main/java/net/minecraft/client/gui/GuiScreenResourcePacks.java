package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.client.resources.ResourcePackListEntryDefault;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.ResourcePackRepository$Entry;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

public class GuiScreenResourcePacks extends GuiScreen {
   public static final Logger logger = LogManager.getLogger();
   public final GuiScreen parentScreen;
   public List availableResourcePacks;
   public List selectedResourcePacks;
   public GuiResourcePackAvailable availableResourcePacksList;
   public GuiResourcePackSelected selectedResourcePacksList;
   public boolean changed = false;

   public GuiScreenResourcePacks(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void initGui() {
      this.buttonList.add(new GuiOptionButton(2, this.width / 2 - 154, this.height - 48, I18n.format("resourcePack.openFolder", new Object[0])));
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 4, this.height - 48, I18n.format("gui.done", new Object[0])));
      if (!this.changed) {
         this.availableResourcePacks = Lists.newArrayList();
         this.selectedResourcePacks = Lists.newArrayList();
         ResourcePackRepository var2 = this.mc.getResourcePackRepository();
         var2.updateRepositoryEntriesAll();
         ArrayList var3 = Lists.newArrayList(var2.getRepositoryEntriesAll());
         var3.removeAll(var2.getRepositoryEntries());

         for(ResourcePackRepository$Entry var5 : client.util.DecompilerRuntime.<ResourcePackRepository$Entry>asIterable(var3)) {
            this.availableResourcePacks.add(new ResourcePackListEntryFound(this, var5));
         }

         for(ResourcePackRepository$Entry var7 : client.util.DecompilerRuntime.<ResourcePackRepository$Entry>asIterable(Lists.reverse(var2.getRepositoryEntries()))) {
            this.selectedResourcePacks.add(new ResourcePackListEntryFound(this, var7));
         }

         this.selectedResourcePacks.add(new ResourcePackListEntryDefault(this));
      }

      this.availableResourcePacksList = new GuiResourcePackAvailable(this.mc, 200, this.height, this.availableResourcePacks);
      this.availableResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 - 4 - 200);
      this.availableResourcePacksList.registerScrollButtons(7, 8);
      this.selectedResourcePacksList = new GuiResourcePackSelected(this.mc, 200, this.height, this.selectedResourcePacks);
      this.selectedResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 + 4);
      this.selectedResourcePacksList.registerScrollButtons(7, 8);
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.selectedResourcePacksList.handleMouseInput();
      this.availableResourcePacksList.handleMouseInput();
   }

   public boolean hasResourcePackEntry(ResourcePackListEntry var1) {
      return this.selectedResourcePacks.contains(var1);
   }

   public List getListContaining(ResourcePackListEntry var1) {
      return this.hasResourcePackEntry(var1) ? this.selectedResourcePacks : this.availableResourcePacks;
   }

   public List getAvailableResourcePacks() {
      return this.availableResourcePacks;
   }

   public List getSelectedResourcePacks() {
      return this.selectedResourcePacks;
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 2) {
            File var3 = this.mc.getResourcePackRepository().getDirResourcepacks();
            String var4 = var3.getAbsolutePath();
            if (Util.getOSType() == Util$EnumOS.OSX) {
               try {
                  logger.info(var4);
                  Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var4});
                  return;
               } catch (IOException var10) {
                  logger.error("Couldn't open file", var10);
               }
            } else if (Util.getOSType() == Util$EnumOS.WINDOWS) {
               String var5 = String.format("cmd.exe /C start \"Open file\" \"%s\"", var4);

               try {
                  Runtime.getRuntime().exec(var5);
                  return;
               } catch (IOException var9) {
                  logger.error("Couldn't open file", var9);
               }
            }

            boolean var14 = false;

            try {
               Class var6 = Class.forName("java.awt.Desktop");
               Object var7 = var6.getMethod("getDesktop").invoke((Object)null);
               var6.getMethod("browse", URI.class).invoke(var7, var3.toURI());
            } catch (Throwable var8) {
               logger.error("Couldn't open link", var8);
               var14 = true;
            }

            if (var14) {
               logger.info("Opening via system class!");
               Sys.openURL("file://" + var4);
            }
         } else if (var1.id == 1) {
            if (this.changed) {
               ArrayList var11 = Lists.newArrayList();

               for(ResourcePackListEntry var15 : client.util.DecompilerRuntime.<ResourcePackListEntry>asIterable(this.selectedResourcePacks)) {
                  if (var15 instanceof ResourcePackListEntryFound) {
                     var11.add(((ResourcePackListEntryFound)var15).N());
                  }
               }

               Collections.reverse(var11);
               this.mc.getResourcePackRepository().setRepositories(var11);
               this.mc.gameSettings.resourcePacks.clear();
               this.mc.gameSettings.incompatibleResourcePacks.clear();

               for(ResourcePackRepository$Entry var16 : client.util.DecompilerRuntime.<ResourcePackRepository$Entry>asIterable(var11)) {
                  this.mc.gameSettings.resourcePacks.add(var16.getResourcePackName());
                  if (var16.w() != 1) {
                     this.mc.gameSettings.incompatibleResourcePacks.add(var16.getResourcePackName());
                  }
               }

               this.mc.gameSettings.saveOptions();
               this.mc.refreshResources();
            }

            this.mc.displayGuiScreen(this.parentScreen);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      this.availableResourcePacksList.mouseClicked(var1, var2, var3);
      this.selectedResourcePacksList.mouseClicked(var1, var2, var3);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawBackground(0);
      this.availableResourcePacksList.drawScreen(var1, var2, var3);
      this.selectedResourcePacksList.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.title", new Object[0]), this.width / 2, 16, 16777215);
      this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.folderInfo", new Object[0]), this.width / 2 - 77, this.height - 26, 8421504);
      super.drawScreen(var1, var2, var3);
   }

   public void markChanged() {
      this.changed = true;
   }
}
