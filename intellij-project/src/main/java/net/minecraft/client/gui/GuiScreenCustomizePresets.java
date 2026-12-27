package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.gen.ChunkProviderSettings$Factory;
import org.lwjgl.input.Keyboard;

public class GuiScreenCustomizePresets extends GuiScreen {
   public static final List T = Lists.newArrayList();
   public GuiScreenCustomizePresets$ListPreset g;
   public GuiButton x;
   public GuiTextField n;
   public GuiCustomizeWorldScreen w;
   public String F = "Customize World Presets";
   public String C;
   public String W;

   public GuiScreenCustomizePresets(GuiCustomizeWorldScreen var1) {
      this.w = var1;
   }

   public void initGui() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      this.F = I18n.format("createWorld.customize.custom.presets.title", new Object[0]);
      this.C = I18n.format("createWorld.customize.presets.share", new Object[0]);
      this.W = I18n.format("createWorld.customize.presets.list", new Object[0]);
      this.n = new GuiTextField(2, this.fontRendererObj, 50, 40, this.width - 100, 20);
      this.g = new GuiScreenCustomizePresets$ListPreset(this);
      this.n.setMaxStringLength(2000);
      this.n.setText(this.w.h());
      this.buttonList.add(this.x = new GuiButton(0, this.width / 2 - 102, this.height - 27, 100, 20, I18n.format("createWorld.customize.presets.select", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 3, this.height - 27, 100, 20, I18n.format("gui.cancel", new Object[0])));
      this.Q();
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.g.handleMouseInput();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      this.n.mouseClicked(var1, var2, var3);
      super.mouseClicked(var1, var2, var3);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (!this.n.textboxKeyTyped(var1, var2)) {
         super.keyTyped(var1, var2);
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      switch (var1.id) {
         case 0:
            this.w.M(this.n.getText());
            this.mc.displayGuiScreen(this.w);
            break;
         case 1:
            this.mc.displayGuiScreen(this.w);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.g.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.F, this.width / 2, 8, 16777215);
      this.Q(this.fontRendererObj, this.C, 50, 30, 10526880);
      this.Q(this.fontRendererObj, this.W, 50, 70, 10526880);
      this.n.drawTextBox();
      super.drawScreen(var1, var2, var3);
   }

   public void updateScreen() {
      this.n.updateCursorCounter();
      super.updateScreen();
   }

   public void Q() {
      this.x.enabled = this.u();
   }

   public boolean u() {
      return this.g.c > -1 && this.g.c < T.size() || this.n.getText().length() > 1;
   }

   static {
      ChunkProviderSettings$Factory var14 = ChunkProviderSettings$Factory.jsonToFactory("{ \"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":5000.0, \"mainNoiseScaleY\":1000.0, \"mainNoiseScaleZ\":5000.0, \"baseSize\":8.5, \"stretchY\":8.0, \"biomeDepthWeight\":2.0, \"biomeDepthOffset\":0.5, \"biomeScaleWeight\":2.0, \"biomeScaleOffset\":0.375, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":255 }");
      ResourceLocation var15 = new ResourceLocation("textures/gui/presets/water.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.waterWorld", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":3000.0, \"heightScale\":6000.0, \"upperLimitScale\":250.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":10.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }");
      var15 = new ResourceLocation("textures/gui/presets/isles.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.isleLand", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":5000.0, \"mainNoiseScaleY\":1000.0, \"mainNoiseScaleZ\":5000.0, \"baseSize\":8.5, \"stretchY\":5.0, \"biomeDepthWeight\":2.0, \"biomeDepthOffset\":1.0, \"biomeScaleWeight\":4.0, \"biomeScaleOffset\":1.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }");
      var15 = new ResourceLocation("textures/gui/presets/delight.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.caveDelight", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":738.41864, \"heightScale\":157.69133, \"upperLimitScale\":801.4267, \"lowerLimitScale\":1254.1643, \"depthNoiseScaleX\":374.93652, \"depthNoiseScaleZ\":288.65228, \"depthNoiseScaleExponent\":1.2092624, \"mainNoiseScaleX\":1355.9908, \"mainNoiseScaleY\":745.5343, \"mainNoiseScaleZ\":1183.464, \"baseSize\":1.8758626, \"stretchY\":1.7137525, \"biomeDepthWeight\":1.7553768, \"biomeDepthOffset\":3.4701107, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":2.535211, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":63 }");
      var15 = new ResourceLocation("textures/gui/presets/madness.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.mountains", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":1000.0, \"mainNoiseScaleY\":3000.0, \"mainNoiseScaleZ\":1000.0, \"baseSize\":8.5, \"stretchY\":10.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":20 }");
      var15 = new ResourceLocation("textures/gui/presets/drought.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.drought", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":2.0, \"lowerLimitScale\":64.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":12.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":false, \"seaLevel\":6 }");
      var15 = new ResourceLocation("textures/gui/presets/chaos.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.caveChaos", new Object[0]), var15, var14));
      var14 = ChunkProviderSettings$Factory.jsonToFactory("{\"coordinateScale\":684.412, \"heightScale\":684.412, \"upperLimitScale\":512.0, \"lowerLimitScale\":512.0, \"depthNoiseScaleX\":200.0, \"depthNoiseScaleZ\":200.0, \"depthNoiseScaleExponent\":0.5, \"mainNoiseScaleX\":80.0, \"mainNoiseScaleY\":160.0, \"mainNoiseScaleZ\":80.0, \"baseSize\":8.5, \"stretchY\":12.0, \"biomeDepthWeight\":1.0, \"biomeDepthOffset\":0.0, \"biomeScaleWeight\":1.0, \"biomeScaleOffset\":0.0, \"useCaves\":true, \"useDungeons\":true, \"dungeonChance\":8, \"useStrongholds\":true, \"useVillages\":true, \"useMineShafts\":true, \"useTemples\":true, \"useRavines\":true, \"useWaterLakes\":true, \"waterLakeChance\":4, \"useLavaLakes\":true, \"lavaLakeChance\":80, \"useLavaOceans\":true, \"seaLevel\":40 }");
      var15 = new ResourceLocation("textures/gui/presets/luck.png");
      T.add(new GuiScreenCustomizePresets$Info(I18n.format("createWorld.customize.custom.preset.goodLuck", new Object[0]), var15, var14));
   }
}
