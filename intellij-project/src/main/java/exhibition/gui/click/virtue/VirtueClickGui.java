package exhibition.gui.click.virtue;

import client.gui.CommandChatGui;
import client.gui.click.Panel;
import client.gui.component.CategoryPanel;
import client.module.LegacyCategory;
import client.module.Module;
import exhibition.Client;
import exhibition.management.ModuleManager;
import exhibition.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

public class VirtueClickGui extends GuiScreen {
   public final File file = FileUtils.computeFile("VirtueGui");
   public static final float PANEL_SPACING = 2.0F;
   public CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
   public static VirtueClickGui INSTANCE;
   public static CommandChatGui commandChatGui;
   public boolean awaitingKeybind;

   public static void resetInstance() {
      INSTANCE = new VirtueClickGui();
   }

   public VirtueClickGui() {
      double var2 = (double)20.0F;
      double var4 = (double)50.0F;
      double var6 = (double)0.0F;

      for(LegacyCategory var11 : LegacyCategory.getLegacyCategoryArray()) {
         var6 = Math.max((double)Client.fontRenderer.getStringWidthCached(var11.getText()) * 1.1, var6);

         for(Module var15 : (Module[])Client.getModuleManager().getObjArray()) {
            if (var15.getLegacyCategory().equals(var11)) {
               var6 = Math.max(var6, (double)Client.fontRenderer.getStringWidthCached(var15.getMain()));
            }
         }

         CategoryPanel var16 = new CategoryPanel(var11, var2, (double)50.0F, var6);
         this.copyOnWriteArrayList.add(var16);
         var2 += (double)100.0F;
      }

      this.loadPanelState();
      this.savePanelState();
      commandChatGui = new CommandChatGui();
   }

   public void loadPanelState() {
      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(this.file))) {
         if (var4 != null && !var4.trim().isEmpty()) {
            String[] var5 = var4.split(":");
            if (var5.length >= 4) {
               String var6 = var5[0];
               String var7 = var5[1];
               String var8 = var5[2];
               String var9 = var5[3];
               CategoryPanel var10 = this.computeCategoryPanel(var6);
               if (var10 != null) {
                  int var11;
                  int var12;
                  try {
                     var11 = Integer.parseInt(var7.trim());
                     var12 = Integer.parseInt(var8.trim());
                  } catch (NumberFormatException var14) {
                     continue;
                  }

                  Boolean var13 = Boolean.parseBoolean(var9);
                  ((Panel)var10).setValArray(new double[]{(double)0.0F, (double)0.0F});
                  ((Panel)var10).setDragging(true);
                  if (((Panel)var10).getHandle() != null) {
                     ((Panel)var10).getHandle().mouseClickMove(var11, var12, 0);
                  }

                  ((Panel)var10).setDragging(false);
                  ((Panel)var10).setExpanded(var13);
               }
            }
         }
      }

   }

   public void savePanelState() {
      ArrayList var2 = new ArrayList();

      for(CategoryPanel var4 : client.util.DecompilerRuntime.<CategoryPanel>asIterable(this.copyOnWriteArrayList)) {
         String var5 = ((LegacyCategory)var4.getObj()).getText();
         String var6 = "" + (int)var4.getVal();
         String var7 = "" + (int)var4.getVal_2();
         String var8 = Boolean.toString(var4.isExpanded());
         var2.add(String.format("%s:%s:%s:%s", var5, var6, var7, var8));
      }

      FileUtils.processFile(this.file, var2, true);
   }

   public CategoryPanel computeCategoryPanel(String var1) {
      for(CategoryPanel var4 : client.util.DecompilerRuntime.<CategoryPanel>asIterable(this.copyOnWriteArrayList)) {
         if (((LegacyCategory)var4.getObj()).getText().equalsIgnoreCase(var1)) {
            return var4;
         }
      }

      return null;
   }

   public void drawScreen(int var1, int var2, float var3) {
      GlStateManager.pushMatrix();

      for(Panel var6 : client.util.DecompilerRuntime.<Panel>asIterable(this.copyOnWriteArrayList)) {
         var6.render(var1, var2);
      }

      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      commandChatGui.render(var1, var2);
      GlStateManager.popMatrix();
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      for(Panel var6 : client.util.DecompilerRuntime.<Panel>asIterable(this.getCopyOnWriteArrayList())) {
         var6.mouseClicked(var1, var2, var3);
      }

      commandChatGui.mouseClicked(var1, var2, var3);
      this.savePanelState();
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      for(Panel var8 : client.util.DecompilerRuntime.<Panel>asIterable(this.copyOnWriteArrayList)) {
         if (var8.getHandle() != null) {
            var8.getHandle().mouseClickMove(var1, var2, var3);
         }
      }

      this.savePanelState();
   }

   public void mouseReleased(int var1, int var2, int var3) {
      for(Panel var6 : client.util.DecompilerRuntime.<Panel>asIterable(this.copyOnWriteArrayList)) {
         var6.mouseReleased(var1, var2, var3);
      }

      this.savePanelState();
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (!this.awaitingKeybind && !commandChatGui.matches(var2, var1)) {
         super.keyTyped(var1, var2);
      }

      for(Panel var5 : client.util.DecompilerRuntime.<Panel>asIterable(this.copyOnWriteArrayList)) {
         var5.keyTyped(var2, var1);
      }

   }

   public void onGuiClosed() {
      ModuleManager.saveModules();
      ModuleManager.saveSettings();
      super.onGuiClosed();
   }

   public Panel computePanel(int var1, int var2) {
      ArrayList var4 = new ArrayList();

      for(CategoryPanel var6 : client.util.DecompilerRuntime.<CategoryPanel>asIterable(this.copyOnWriteArrayList)) {
         if (var6.matches(var1, var2) || var6.getHandle().matches(var1, var2)) {
            var4.add(var6);
         }
      }

      if (!var4.isEmpty()) {
         CategoryPanel var7 = (CategoryPanel)var4.get(var4.size() - 1);
         this.copyOnWriteArrayList.remove(var7);
         this.copyOnWriteArrayList.add(var7);
         return var7;
      } else {
         return null;
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public static VirtueClickGui getINSTANCE() {
      return INSTANCE;
   }

   public CopyOnWriteArrayList getCopyOnWriteArrayList() {
      return this.copyOnWriteArrayList;
   }

   public boolean isAwaitingKeybind() {
      return this.awaitingKeybind;
   }

   public void setAwaitingKeybind(boolean var1) {
      this.awaitingKeybind = var1;
   }
}
