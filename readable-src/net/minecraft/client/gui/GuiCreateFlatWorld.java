package net.minecraft.client.gui;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.gen.FlatGeneratorInfo;

public class GuiCreateFlatWorld extends GuiScreen {
   public final GuiCreateWorld createWorldGui;
   public FlatGeneratorInfo theFlatGeneratorInfo = FlatGeneratorInfo.getDefaultFlatGenerator();
   public String flatWorldTitle;
   public String f;
   public String L;
   public GuiCreateFlatWorld$Details createFlatWorldListSlotGui;
   public GuiButton s;
   public GuiButton o;
   public GuiButton d;

   public GuiCreateFlatWorld(GuiCreateWorld var1, String var2) {
      this.createWorldGui = var1;
      this.f(var2);
   }

   public String I() {
      return this.theFlatGeneratorInfo.toString();
   }

   public void f(String var1) {
      this.theFlatGeneratorInfo = FlatGeneratorInfo.createFlatGeneratorFromString(var1);
   }

   public void initGui() {
      this.buttonList.clear();
      this.flatWorldTitle = I18n.format("createWorld.customize.flat.title", new Object[0]);
      this.f = I18n.format("createWorld.customize.flat.tile", new Object[0]);
      this.L = I18n.format("createWorld.customize.flat.height", new Object[0]);
      this.createFlatWorldListSlotGui = new GuiCreateFlatWorld$Details(this);
      List var10000 = this.buttonList;
      int var10005 = this.width / 2 - 154;
      int var10006 = this.height - 52;
      String var10009 = I18n.format("createWorld.customize.flat.addLayer", new Object[0]);
      var10000.add(this.s = new GuiButton(2, var10005, var10006, 100, 20, var10009 + " (NYI)"));
      var10000 = this.buttonList;
      var10005 = this.width / 2 - 50;
      var10006 = this.height - 52;
      var10009 = I18n.format("createWorld.customize.flat.editLayer", new Object[0]);
      var10000.add(this.o = new GuiButton(3, var10005, var10006, 100, 20, var10009 + " (NYI)"));
      this.buttonList.add(this.d = new GuiButton(4, this.width / 2 - 155, this.height - 52, 150, 20, I18n.format("createWorld.customize.flat.removeLayer", new Object[0])));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("gui.done", new Object[0])));
      this.buttonList.add(new GuiButton(5, this.width / 2 + 5, this.height - 52, 150, 20, I18n.format("createWorld.customize.presets", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel", new Object[0])));
      this.s.visible = this.o.visible = false;
      this.theFlatGeneratorInfo.t();
      this.h();
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.createFlatWorldListSlotGui.handleMouseInput();
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      int var3 = this.theFlatGeneratorInfo.getFlatLayers().size() - this.createFlatWorldListSlotGui.W - 1;
      if (var1.id == 1) {
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (var1.id == 0) {
         this.createWorldGui.chunkProviderSettingsJson = this.I();
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (var1.id == 5) {
         this.mc.displayGuiScreen(new GuiFlatPresets(this));
      } else if (var1.id == 4 && this.r()) {
         this.theFlatGeneratorInfo.getFlatLayers().remove(var3);
         this.createFlatWorldListSlotGui.W = Math.min(this.createFlatWorldListSlotGui.W, this.theFlatGeneratorInfo.getFlatLayers().size() - 1);
      }

      this.theFlatGeneratorInfo.t();
      this.h();
   }

   public void h() {
      boolean var1 = this.r();
      this.d.enabled = var1;
      this.o.enabled = var1;
      this.o.enabled = false;
      this.s.enabled = false;
   }

   public boolean r() {
      return this.createFlatWorldListSlotGui.W > -1 && this.createFlatWorldListSlotGui.W < this.theFlatGeneratorInfo.getFlatLayers().size();
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.createFlatWorldListSlotGui.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.flatWorldTitle, this.width / 2, 8, 16777215);
      int var4 = this.width / 2 - 92 - 16;
      this.Q(this.fontRendererObj, this.f, var4, 32, 16777215);
      this.Q(this.fontRendererObj, this.L, var4 + 2 + 213 - this.fontRendererObj.getStringWidthCached(this.L), 32, 16777215);
      super.drawScreen(var1, var2, var3);
   }
}
