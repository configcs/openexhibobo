package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BlockTallGrass$EnumType;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.Keyboard;

public class GuiFlatPresets extends GuiScreen {
   public static final List FLAT_WORLD_PRESETS = Lists.newArrayList();
   public final GuiCreateFlatWorld parentScreen;
   public String presetsTitle;
   public String presetsShare;
   public String H;
   public GuiFlatPresets$ListSlot g;
   public GuiButton s;
   public GuiTextField w;

   public GuiFlatPresets(GuiCreateFlatWorld var1) {
      this.parentScreen = var1;
   }

   public void initGui() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      this.presetsTitle = I18n.format("createWorld.customize.presets.title", new Object[0]);
      this.presetsShare = I18n.format("createWorld.customize.presets.share", new Object[0]);
      this.H = I18n.format("createWorld.customize.presets.list", new Object[0]);
      this.w = new GuiTextField(2, this.fontRendererObj, 50, 40, this.width - 100, 20);
      this.g = new GuiFlatPresets$ListSlot(this);
      this.w.setMaxStringLength(1230);
      this.w.setText(this.parentScreen.I());
      this.buttonList.add(this.s = new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("createWorld.customize.presets.select", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel", new Object[0])));
      this.w();
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.g.handleMouseInput();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      this.w.mouseClicked(var1, var2, var3);
      super.mouseClicked(var1, var2, var3);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (!this.w.textboxKeyTyped(var1, var2)) {
         super.keyTyped(var1, var2);
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0 && this.m()) {
         this.parentScreen.f(this.w.getText());
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (var1.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.g.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.presetsTitle, this.width / 2, 8, 16777215);
      this.Q(this.fontRendererObj, this.presetsShare, 50, 30, 10526880);
      this.Q(this.fontRendererObj, this.H, 50, 70, 10526880);
      this.w.drawTextBox();
      super.drawScreen(var1, var2, var3);
   }

   public void updateScreen() {
      this.w.updateCursorCounter();
      super.updateScreen();
   }

   public void w() {
      boolean var1 = this.m();
      this.s.enabled = var1;
   }

   public boolean m() {
      return this.g.u > -1 && this.g.u < FLAT_WORLD_PRESETS.size() || this.w.getText().length() > 1;
   }

   public static void m(String var0, Item var1, BiomeGenBase var2, FlatLayerInfo[] var3) {
      w(var0, var1, 0, var2, (List)null, var3);
   }

   public static void t(String var0, Item var1, BiomeGenBase var2, List var3, FlatLayerInfo[] var4) {
      w(var0, var1, 0, var2, var3, var4);
   }

   public static void w(String var0, Item var1, int var2, BiomeGenBase var3, List var4, FlatLayerInfo[] var5) {
      FlatGeneratorInfo var6 = new FlatGeneratorInfo();

      for(int var7 = var5.length - 1; var7 >= 0; --var7) {
         var6.getFlatLayers().add(var5[var7]);
      }

      var6.setBiome(var3.biomeID);
      var6.t();
      if (var4 != null) {
         for(String var8 : client.util.DecompilerRuntime.<String>asIterable(var4)) {
            var6.getWorldFeatures().put(var8, Maps.newHashMap());
         }
      }

      FLAT_WORLD_PRESETS.add(new GuiFlatPresets$LayerItem(var1, var2, var0, var6.toString()));
   }

   static {
      t("Classic Flat", Item.getItemFromBlock(Blocks.grass), BiomeGenBase.plains, Arrays.asList("village"), new FlatLayerInfo[]{new FlatLayerInfo(1, Blocks.grass), new FlatLayerInfo(2, Blocks.dirt), new FlatLayerInfo(1, Blocks.bedrock)});
      t("Tunnelers' Dream", Item.getItemFromBlock(Blocks.stone), BiomeGenBase.FY, Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"), new FlatLayerInfo[]{new FlatLayerInfo(1, Blocks.grass), new FlatLayerInfo(5, Blocks.dirt), new FlatLayerInfo(230, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
      t("Water World", Items.water_bucket, BiomeGenBase.deepOcean, Arrays.asList("biome_1", "oceanmonument"), new FlatLayerInfo[]{new FlatLayerInfo(90, Blocks.water), new FlatLayerInfo(5, Blocks.sand), new FlatLayerInfo(5, Blocks.dirt), new FlatLayerInfo(5, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
      w("Overworld", Item.getItemFromBlock(Blocks.tallgrass), BlockTallGrass$EnumType.GRASS.getMeta(), BiomeGenBase.plains, Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"), new FlatLayerInfo[]{new FlatLayerInfo(1, Blocks.grass), new FlatLayerInfo(3, Blocks.dirt), new FlatLayerInfo(59, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
      t("Snowy Kingdom", Item.getItemFromBlock(Blocks.snow_layer), BiomeGenBase.icePlains, Arrays.asList("village", "biome_1"), new FlatLayerInfo[]{new FlatLayerInfo(1, Blocks.snow_layer), new FlatLayerInfo(1, Blocks.grass), new FlatLayerInfo(3, Blocks.dirt), new FlatLayerInfo(59, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
      t("Bottomless Pit", Items.feather, BiomeGenBase.plains, Arrays.asList("village", "biome_1"), new FlatLayerInfo[]{new FlatLayerInfo(1, Blocks.grass), new FlatLayerInfo(3, Blocks.dirt), new FlatLayerInfo(2, Blocks.cobblestone)});
      t("Desert", Item.getItemFromBlock(Blocks.sand), BiomeGenBase.desert, Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"), new FlatLayerInfo[]{new FlatLayerInfo(8, Blocks.sand), new FlatLayerInfo(52, Blocks.sandstone), new FlatLayerInfo(3, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
      m("Redstone Ready", Items.redstone, BiomeGenBase.desert, new FlatLayerInfo[]{new FlatLayerInfo(52, Blocks.sandstone), new FlatLayerInfo(3, Blocks.stone), new FlatLayerInfo(1, Blocks.bedrock)});
   }
}
