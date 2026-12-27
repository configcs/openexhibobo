package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import java.io.IOException;
import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings$Factory;

public class GuiCustomizeWorldScreen extends GuiScreen implements GuiSlider$FormatHelper, GuiPageButtonList$GuiResponder {
   public GuiCreateWorld Z;
   public String t = "Customize World Settings";
   public String W = "Page 1 of 3";
   public String s = "Basic Settings";
   public String[] r = new String[4];
   public GuiPageButtonList Y;
   public GuiButton z;
   public GuiButton I;
   public GuiButton w;
   public GuiButton H;
   public GuiButton F;
   public GuiButton S;
   public GuiButton V;
   public GuiButton c;
   public boolean x = false;
   public int f = 0;
   public boolean g = false;
   public Predicate l = new GuiCustomizeWorldScreen$1(this);
   public ChunkProviderSettings$Factory C = new ChunkProviderSettings$Factory();
   public ChunkProviderSettings$Factory T;
   public Random random = new Random();

   public GuiCustomizeWorldScreen(GuiScreen var1, String var2) {
      this.Z = (GuiCreateWorld)var1;
      this.M(var2);
   }

   public void initGui() {
      int var1 = 0;
      int var2 = 0;
      if (this.Y != null) {
         var1 = this.Y.q();
         var2 = this.Y.getAmountScrolled();
      }

      this.t = I18n.format("options.customizeTitle", new Object[0]);
      this.buttonList.clear();
      this.buttonList.add(this.H = new GuiButton(302, 20, 5, 80, 20, I18n.format("createWorld.customize.custom.prev", new Object[0])));
      this.buttonList.add(this.F = new GuiButton(303, this.width - 100, 5, 80, 20, I18n.format("createWorld.customize.custom.next", new Object[0])));
      this.buttonList.add(this.w = new GuiButton(304, this.width / 2 - 187, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.defaults", new Object[0])));
      this.buttonList.add(this.I = new GuiButton(301, this.width / 2 - 92, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.randomize", new Object[0])));
      this.buttonList.add(this.c = new GuiButton(305, this.width / 2 + 3, this.height - 27, 90, 20, I18n.format("createWorld.customize.custom.presets", new Object[0])));
      this.buttonList.add(this.z = new GuiButton(300, this.width / 2 + 98, this.height - 27, 90, 20, I18n.format("gui.done", new Object[0])));
      this.w.enabled = this.x;
      this.S = new GuiButton(306, this.width / 2 - 55, 160, 50, 20, I18n.format("gui.yes", new Object[0]));
      this.S.visible = false;
      this.buttonList.add(this.S);
      this.V = new GuiButton(307, this.width / 2 + 5, 160, 50, 20, I18n.format("gui.no", new Object[0]));
      this.V.visible = false;
      this.buttonList.add(this.V);
      if (this.f != 0) {
         this.S.visible = true;
         this.V.visible = true;
      }

      this.C();
      if (var1 != 0) {
         this.Y.Q(var1);
         this.Y.scrollBy(var2);
         this.A();
      }

   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.Y.handleMouseInput();
   }

   public void C() {
      GuiPageButtonList$GuiListEntry[] var2 = new GuiPageButtonList$GuiListEntry[]{new GuiPageButtonList$GuiSlideEntry(160, I18n.format("createWorld.customize.custom.seaLevel", new Object[0]), true, this, 1.0F, 255.0F, (float)this.T.c), new GuiPageButtonList$GuiButtonEntry(148, I18n.format("createWorld.customize.custom.useCaves", new Object[0]), true, this.T.tV), new GuiPageButtonList$GuiButtonEntry(150, I18n.format("createWorld.customize.custom.useStrongholds", new Object[0]), true, this.T.te), new GuiPageButtonList$GuiButtonEntry(151, I18n.format("createWorld.customize.custom.useVillages", new Object[0]), true, this.T.tS), new GuiPageButtonList$GuiButtonEntry(152, I18n.format("createWorld.customize.custom.useMineShafts", new Object[0]), true, this.T.w), new GuiPageButtonList$GuiButtonEntry(153, I18n.format("createWorld.customize.custom.useTemples", new Object[0]), true, this.T.L), new GuiPageButtonList$GuiButtonEntry(210, I18n.format("createWorld.customize.custom.useMonuments", new Object[0]), true, this.T.tl), new GuiPageButtonList$GuiButtonEntry(154, I18n.format("createWorld.customize.custom.useRavines", new Object[0]), true, this.T.tW), new GuiPageButtonList$GuiButtonEntry(149, I18n.format("createWorld.customize.custom.useDungeons", new Object[0]), true, this.T.P), new GuiPageButtonList$GuiSlideEntry(157, I18n.format("createWorld.customize.custom.dungeonChance", new Object[0]), true, this, 1.0F, 100.0F, (float)this.T.G), new GuiPageButtonList$GuiButtonEntry(155, I18n.format("createWorld.customize.custom.useWaterLakes", new Object[0]), true, this.T.tL), new GuiPageButtonList$GuiSlideEntry(158, I18n.format("createWorld.customize.custom.waterLakeChance", new Object[0]), true, this, 1.0F, 100.0F, (float)this.T.t8), new GuiPageButtonList$GuiButtonEntry(156, I18n.format("createWorld.customize.custom.useLavaLakes", new Object[0]), true, this.T.m), new GuiPageButtonList$GuiSlideEntry(159, I18n.format("createWorld.customize.custom.lavaLakeChance", new Object[0]), true, this, 10.0F, 100.0F, (float)this.T.U), new GuiPageButtonList$GuiButtonEntry(161, I18n.format("createWorld.customize.custom.useLavaOceans", new Object[0]), true, this.T.q), new GuiPageButtonList$GuiSlideEntry(162, I18n.format("createWorld.customize.custom.fixedBiome", new Object[0]), true, this, -1.0F, 37.0F, (float)this.T.p), new GuiPageButtonList$GuiSlideEntry(163, I18n.format("createWorld.customize.custom.biomeSize", new Object[0]), true, this, 1.0F, 8.0F, (float)this.T.Q), new GuiPageButtonList$GuiSlideEntry(164, I18n.format("createWorld.customize.custom.riverSize", new Object[0]), true, this, 1.0F, 5.0F, (float)this.T.Y)};
      GuiPageButtonList$GuiListEntry[] var3 = new GuiPageButtonList$GuiListEntry[]{new GuiPageButtonList$GuiLabelEntry(416, I18n.format("tile.dirt.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(165, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.k), new GuiPageButtonList$GuiSlideEntry(166, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.O), new GuiPageButtonList$GuiSlideEntry(167, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.Z), new GuiPageButtonList$GuiSlideEntry(168, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.g), new GuiPageButtonList$GuiLabelEntry(417, I18n.format("tile.gravel.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(169, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.A), new GuiPageButtonList$GuiSlideEntry(170, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.d), new GuiPageButtonList$GuiSlideEntry(171, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.tU), new GuiPageButtonList$GuiSlideEntry(172, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.z), new GuiPageButtonList$GuiLabelEntry(418, I18n.format("tile.stone.granite.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(173, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.X), new GuiPageButtonList$GuiSlideEntry(174, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.tF), new GuiPageButtonList$GuiSlideEntry(175, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.t2), new GuiPageButtonList$GuiSlideEntry(176, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.D), new GuiPageButtonList$GuiLabelEntry(419, I18n.format("tile.stone.diorite.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(177, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.S), new GuiPageButtonList$GuiSlideEntry(178, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.tX), new GuiPageButtonList$GuiSlideEntry(179, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.s), new GuiPageButtonList$GuiSlideEntry(180, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.t1), new GuiPageButtonList$GuiLabelEntry(420, I18n.format("tile.stone.andesite.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(181, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.h), new GuiPageButtonList$GuiSlideEntry(182, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.tR), new GuiPageButtonList$GuiSlideEntry(183, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.C), new GuiPageButtonList$GuiSlideEntry(184, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.R), new GuiPageButtonList$GuiLabelEntry(421, I18n.format("tile.oreCoal.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(185, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.e), new GuiPageButtonList$GuiSlideEntry(186, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.K), new GuiPageButtonList$GuiSlideEntry(187, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.th), new GuiPageButtonList$GuiSlideEntry(189, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.B), new GuiPageButtonList$GuiLabelEntry(422, I18n.format("tile.oreIron.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(190, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.v), new GuiPageButtonList$GuiSlideEntry(191, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.a), new GuiPageButtonList$GuiSlideEntry(192, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.o), new GuiPageButtonList$GuiSlideEntry(193, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.i), new GuiPageButtonList$GuiLabelEntry(423, I18n.format("tile.oreGold.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(194, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.b), new GuiPageButtonList$GuiSlideEntry(195, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.t5), new GuiPageButtonList$GuiSlideEntry(196, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.tv), new GuiPageButtonList$GuiSlideEntry(197, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.u), new GuiPageButtonList$GuiLabelEntry(424, I18n.format("tile.oreRedstone.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(198, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.x), new GuiPageButtonList$GuiSlideEntry(199, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.tQ), new GuiPageButtonList$GuiSlideEntry(200, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.td), new GuiPageButtonList$GuiSlideEntry(201, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.M), new GuiPageButtonList$GuiLabelEntry(425, I18n.format("tile.oreDiamond.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(202, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.I), new GuiPageButtonList$GuiSlideEntry(203, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.J), new GuiPageButtonList$GuiSlideEntry(204, I18n.format("createWorld.customize.custom.minHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.N), new GuiPageButtonList$GuiSlideEntry(205, I18n.format("createWorld.customize.custom.maxHeight", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.tJ), new GuiPageButtonList$GuiLabelEntry(426, I18n.format("tile.oreLapis.name", new Object[0]), false), null, new GuiPageButtonList$GuiSlideEntry(206, I18n.format("createWorld.customize.custom.size", new Object[0]), false, this, 1.0F, 50.0F, (float)this.T.t), new GuiPageButtonList$GuiSlideEntry(207, I18n.format("createWorld.customize.custom.count", new Object[0]), false, this, 0.0F, 40.0F, (float)this.T.j), new GuiPageButtonList$GuiSlideEntry(208, I18n.format("createWorld.customize.custom.center", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.tx), new GuiPageButtonList$GuiSlideEntry(209, I18n.format("createWorld.customize.custom.spread", new Object[0]), false, this, 0.0F, 255.0F, (float)this.T.f)};
      GuiPageButtonList$GuiListEntry[] var4 = new GuiPageButtonList$GuiListEntry[]{new GuiPageButtonList$GuiSlideEntry(100, I18n.format("createWorld.customize.custom.mainNoiseScaleX", new Object[0]), false, this, 1.0F, 5000.0F, this.T.T), new GuiPageButtonList$GuiSlideEntry(101, I18n.format("createWorld.customize.custom.mainNoiseScaleY", new Object[0]), false, this, 1.0F, 5000.0F, this.T.H), new GuiPageButtonList$GuiSlideEntry(102, I18n.format("createWorld.customize.custom.mainNoiseScaleZ", new Object[0]), false, this, 1.0F, 5000.0F, this.T.V), new GuiPageButtonList$GuiSlideEntry(103, I18n.format("createWorld.customize.custom.depthNoiseScaleX", new Object[0]), false, this, 1.0F, 2000.0F, this.T.W), new GuiPageButtonList$GuiSlideEntry(104, I18n.format("createWorld.customize.custom.depthNoiseScaleZ", new Object[0]), false, this, 1.0F, 2000.0F, this.T.tu), new GuiPageButtonList$GuiSlideEntry(105, I18n.format("createWorld.customize.custom.depthNoiseScaleExponent", new Object[0]), false, this, 0.01F, 20.0F, this.T.tk), new GuiPageButtonList$GuiSlideEntry(106, I18n.format("createWorld.customize.custom.baseSize", new Object[0]), false, this, 1.0F, 25.0F, this.T.n), new GuiPageButtonList$GuiSlideEntry(107, I18n.format("createWorld.customize.custom.coordinateScale", new Object[0]), false, this, 1.0F, 6000.0F, this.T.ty), new GuiPageButtonList$GuiSlideEntry(108, I18n.format("createWorld.customize.custom.heightScale", new Object[0]), false, this, 1.0F, 6000.0F, this.T.r), new GuiPageButtonList$GuiSlideEntry(109, I18n.format("createWorld.customize.custom.stretchY", new Object[0]), false, this, 0.01F, 50.0F, this.T.t0), new GuiPageButtonList$GuiSlideEntry(110, I18n.format("createWorld.customize.custom.upperLimitScale", new Object[0]), false, this, 1.0F, 5000.0F, this.T.tT), new GuiPageButtonList$GuiSlideEntry(111, I18n.format("createWorld.customize.custom.lowerLimitScale", new Object[0]), false, this, 1.0F, 5000.0F, this.T.l), new GuiPageButtonList$GuiSlideEntry(112, I18n.format("createWorld.customize.custom.biomeDepthWeight", new Object[0]), false, this, 1.0F, 20.0F, this.T.y), new GuiPageButtonList$GuiSlideEntry(113, I18n.format("createWorld.customize.custom.biomeDepthOffset", new Object[0]), false, this, 0.0F, 20.0F, this.T.t6), new GuiPageButtonList$GuiSlideEntry(114, I18n.format("createWorld.customize.custom.biomeScaleWeight", new Object[0]), false, this, 1.0F, 20.0F, this.T.F), new GuiPageButtonList$GuiSlideEntry(115, I18n.format("createWorld.customize.custom.biomeScaleOffset", new Object[0]), false, this, 0.0F, 20.0F, this.T.E)};
      GuiPageButtonList$GuiListEntry[] var5 = new GuiPageButtonList$GuiListEntry[]{new GuiPageButtonList$GuiLabelEntry(400, I18n.format("createWorld.customize.custom.mainNoiseScaleX", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(132, String.format("%5.3f", this.T.T), false, this.l), new GuiPageButtonList$GuiLabelEntry(401, I18n.format("createWorld.customize.custom.mainNoiseScaleY", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(133, String.format("%5.3f", this.T.H), false, this.l), new GuiPageButtonList$GuiLabelEntry(402, I18n.format("createWorld.customize.custom.mainNoiseScaleZ", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(134, String.format("%5.3f", this.T.V), false, this.l), new GuiPageButtonList$GuiLabelEntry(403, I18n.format("createWorld.customize.custom.depthNoiseScaleX", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(135, String.format("%5.3f", this.T.W), false, this.l), new GuiPageButtonList$GuiLabelEntry(404, I18n.format("createWorld.customize.custom.depthNoiseScaleZ", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(136, String.format("%5.3f", this.T.tu), false, this.l), new GuiPageButtonList$GuiLabelEntry(405, I18n.format("createWorld.customize.custom.depthNoiseScaleExponent", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(137, String.format("%2.3f", this.T.tk), false, this.l), new GuiPageButtonList$GuiLabelEntry(406, I18n.format("createWorld.customize.custom.baseSize", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(138, String.format("%2.3f", this.T.n), false, this.l), new GuiPageButtonList$GuiLabelEntry(407, I18n.format("createWorld.customize.custom.coordinateScale", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(139, String.format("%5.3f", this.T.ty), false, this.l), new GuiPageButtonList$GuiLabelEntry(408, I18n.format("createWorld.customize.custom.heightScale", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(140, String.format("%5.3f", this.T.r), false, this.l), new GuiPageButtonList$GuiLabelEntry(409, I18n.format("createWorld.customize.custom.stretchY", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(141, String.format("%2.3f", this.T.t0), false, this.l), new GuiPageButtonList$GuiLabelEntry(410, I18n.format("createWorld.customize.custom.upperLimitScale", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(142, String.format("%5.3f", this.T.tT), false, this.l), new GuiPageButtonList$GuiLabelEntry(411, I18n.format("createWorld.customize.custom.lowerLimitScale", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(143, String.format("%5.3f", this.T.l), false, this.l), new GuiPageButtonList$GuiLabelEntry(412, I18n.format("createWorld.customize.custom.biomeDepthWeight", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(144, String.format("%2.3f", this.T.y), false, this.l), new GuiPageButtonList$GuiLabelEntry(413, I18n.format("createWorld.customize.custom.biomeDepthOffset", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(145, String.format("%2.3f", this.T.t6), false, this.l), new GuiPageButtonList$GuiLabelEntry(414, I18n.format("createWorld.customize.custom.biomeScaleWeight", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(146, String.format("%2.3f", this.T.F), false, this.l), new GuiPageButtonList$GuiLabelEntry(415, I18n.format("createWorld.customize.custom.biomeScaleOffset", new Object[0]) + ":", false), new GuiPageButtonList$EditBoxEntry(147, String.format("%2.3f", this.T.E), false, this.l)};
      this.Y = new GuiPageButtonList(this.mc, this.width, this.height, 32, this.height - 32, 25, this, new GuiPageButtonList$GuiListEntry[][]{var2, var3, var4, var5});

      for(int var6 = 0; var6 < 4; ++var6) {
         this.r[var6] = I18n.format("createWorld.customize.custom.page" + var6, new Object[0]);
      }

      this.A();
   }

   public String h() {
      return this.T.toString().replace("\n", "");
   }

   public void M(String var1) {
      if (var1 != null && var1.length() != 0) {
         this.T = ChunkProviderSettings$Factory.jsonToFactory(var1);
      } else {
         this.T = new ChunkProviderSettings$Factory();
      }

   }

   public void x(int var1, String var2) {
      float var4 = 0.0F;

      try {
         var4 = Float.parseFloat(var2);
      } catch (NumberFormatException var6) {
      }

      float var5 = 0.0F;
      switch (var1) {
         case 132 -> var5 = this.T.T = MathHelper.clamp_float(var4, 1.0F, 5000.0F);
         case 133 -> var5 = this.T.H = MathHelper.clamp_float(var4, 1.0F, 5000.0F);
         case 134 -> var5 = this.T.V = MathHelper.clamp_float(var4, 1.0F, 5000.0F);
         case 135 -> var5 = this.T.W = MathHelper.clamp_float(var4, 1.0F, 2000.0F);
         case 136 -> var5 = this.T.tu = MathHelper.clamp_float(var4, 1.0F, 2000.0F);
         case 137 -> var5 = this.T.tk = MathHelper.clamp_float(var4, 0.01F, 20.0F);
         case 138 -> var5 = this.T.n = MathHelper.clamp_float(var4, 1.0F, 25.0F);
         case 139 -> var5 = this.T.ty = MathHelper.clamp_float(var4, 1.0F, 6000.0F);
         case 140 -> var5 = this.T.r = MathHelper.clamp_float(var4, 1.0F, 6000.0F);
         case 141 -> var5 = this.T.t0 = MathHelper.clamp_float(var4, 0.01F, 50.0F);
         case 142 -> var5 = this.T.tT = MathHelper.clamp_float(var4, 1.0F, 5000.0F);
         case 143 -> var5 = this.T.l = MathHelper.clamp_float(var4, 1.0F, 5000.0F);
         case 144 -> var5 = this.T.y = MathHelper.clamp_float(var4, 1.0F, 20.0F);
         case 145 -> var5 = this.T.t6 = MathHelper.clamp_float(var4, 0.0F, 20.0F);
         case 146 -> var5 = this.T.F = MathHelper.clamp_float(var4, 1.0F, 20.0F);
         case 147 -> var5 = this.T.E = MathHelper.clamp_float(var4, 0.0F, 20.0F);
      }

      if (var5 != var4 && var4 != 0.0F) {
         ((GuiTextField)this.Y.k(var1)).setText(this.P(var1, var5));
      }

      ((GuiSlider)this.Y.k(var1 - 132 + 100)).W(var5, false);
      if (!this.T.equals(this.C)) {
         this.W(true);
      }

   }

   public void W(boolean var1) {
      this.x = var1;
      this.w.enabled = var1;
   }

   public String getText(int var1, String var2, float var3) {
      return var2 + ": " + this.P(var1, var3);
   }

   public String P(int var1, float var2) {
      switch (var1) {
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 107:
         case 108:
         case 110:
         case 111:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 139:
         case 140:
         case 142:
         case 143:
            return String.format("%5.3f", var2);
         case 105:
         case 106:
         case 109:
         case 112:
         case 113:
         case 114:
         case 115:
         case 137:
         case 138:
         case 141:
         case 144:
         case 145:
         case 146:
         case 147:
            return String.format("%2.3f", var2);
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         case 160:
         case 161:
         default:
            return String.format("%d", (int)var2);
         case 162:
            if (var2 < 0.0F) {
               return I18n.format("gui.all", new Object[0]);
            } else if ((int)var2 >= BiomeGenBase.hell.biomeID) {
               BiomeGenBase var4 = BiomeGenBase.getBiomeGenArray()[(int)var2 + 2];
               return var4 != null ? var4.biomeName : "?";
            } else {
               BiomeGenBase var3 = BiomeGenBase.getBiomeGenArray()[(int)var2];
               return var3 != null ? var3.biomeName : "?";
            }
      }
   }

   public void N(int var1, boolean var2) {
      switch (var1) {
         case 148 -> this.T.tV = var2;
         case 149 -> this.T.P = var2;
         case 150 -> this.T.te = var2;
         case 151 -> this.T.tS = var2;
         case 152 -> this.T.w = var2;
         case 153 -> this.T.L = var2;
         case 154 -> this.T.tW = var2;
         case 155 -> this.T.tL = var2;
         case 156 -> this.T.m = var2;
         case 161 -> this.T.q = var2;
         case 210 -> this.T.tl = var2;
      }

      if (!this.T.equals(this.C)) {
         this.W(true);
      }

   }

   public void onTick(int var1, float var2) {
      switch (var1) {
         case 100:
            this.T.T = var2;
            break;
         case 101:
            this.T.H = var2;
            break;
         case 102:
            this.T.V = var2;
            break;
         case 103:
            this.T.W = var2;
            break;
         case 104:
            this.T.tu = var2;
            break;
         case 105:
            this.T.tk = var2;
            break;
         case 106:
            this.T.n = var2;
            break;
         case 107:
            this.T.ty = var2;
            break;
         case 108:
            this.T.r = var2;
            break;
         case 109:
            this.T.t0 = var2;
            break;
         case 110:
            this.T.tT = var2;
            break;
         case 111:
            this.T.l = var2;
            break;
         case 112:
            this.T.y = var2;
            break;
         case 113:
            this.T.t6 = var2;
            break;
         case 114:
            this.T.F = var2;
            break;
         case 115:
            this.T.E = var2;
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 137:
         case 138:
         case 139:
         case 140:
         case 141:
         case 142:
         case 143:
         case 144:
         case 145:
         case 146:
         case 147:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 161:
         case 188:
         default:
            break;
         case 157:
            this.T.G = (int)var2;
            break;
         case 158:
            this.T.t8 = (int)var2;
            break;
         case 159:
            this.T.U = (int)var2;
            break;
         case 160:
            this.T.c = (int)var2;
            break;
         case 162:
            this.T.p = (int)var2;
            break;
         case 163:
            this.T.Q = (int)var2;
            break;
         case 164:
            this.T.Y = (int)var2;
            break;
         case 165:
            this.T.k = (int)var2;
            break;
         case 166:
            this.T.O = (int)var2;
            break;
         case 167:
            this.T.Z = (int)var2;
            break;
         case 168:
            this.T.g = (int)var2;
            break;
         case 169:
            this.T.A = (int)var2;
            break;
         case 170:
            this.T.d = (int)var2;
            break;
         case 171:
            this.T.tU = (int)var2;
            break;
         case 172:
            this.T.z = (int)var2;
            break;
         case 173:
            this.T.X = (int)var2;
            break;
         case 174:
            this.T.tF = (int)var2;
            break;
         case 175:
            this.T.t2 = (int)var2;
            break;
         case 176:
            this.T.D = (int)var2;
            break;
         case 177:
            this.T.S = (int)var2;
            break;
         case 178:
            this.T.tX = (int)var2;
            break;
         case 179:
            this.T.s = (int)var2;
            break;
         case 180:
            this.T.t1 = (int)var2;
            break;
         case 181:
            this.T.h = (int)var2;
            break;
         case 182:
            this.T.tR = (int)var2;
            break;
         case 183:
            this.T.C = (int)var2;
            break;
         case 184:
            this.T.R = (int)var2;
            break;
         case 185:
            this.T.e = (int)var2;
            break;
         case 186:
            this.T.K = (int)var2;
            break;
         case 187:
            this.T.th = (int)var2;
            break;
         case 189:
            this.T.B = (int)var2;
            break;
         case 190:
            this.T.v = (int)var2;
            break;
         case 191:
            this.T.a = (int)var2;
            break;
         case 192:
            this.T.o = (int)var2;
            break;
         case 193:
            this.T.i = (int)var2;
            break;
         case 194:
            this.T.b = (int)var2;
            break;
         case 195:
            this.T.t5 = (int)var2;
            break;
         case 196:
            this.T.tv = (int)var2;
            break;
         case 197:
            this.T.u = (int)var2;
            break;
         case 198:
            this.T.x = (int)var2;
            break;
         case 199:
            this.T.tQ = (int)var2;
            break;
         case 200:
            this.T.td = (int)var2;
            break;
         case 201:
            this.T.M = (int)var2;
            break;
         case 202:
            this.T.I = (int)var2;
            break;
         case 203:
            this.T.J = (int)var2;
            break;
         case 204:
            this.T.N = (int)var2;
            break;
         case 205:
            this.T.tJ = (int)var2;
            break;
         case 206:
            this.T.t = (int)var2;
            break;
         case 207:
            this.T.j = (int)var2;
            break;
         case 208:
            this.T.tx = (int)var2;
            break;
         case 209:
            this.T.f = (int)var2;
      }

      if (var1 >= 100 && var1 < 116) {
         Gui var4 = this.Y.k(var1 - 100 + 132);
         if (var4 != null) {
            ((GuiTextField)var4).setText(this.P(var1, var2));
         }
      }

      if (!this.T.equals(this.C)) {
         this.W(true);
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         switch (var1.id) {
            case 300:
               this.Z.chunkProviderSettingsJson = this.T.toString();
               this.mc.displayGuiScreen(this.Z);
               break;
            case 301:
               for(int var3 = 0; var3 < this.Y.getSize(); ++var3) {
                  GuiPageButtonList$GuiEntry var4 = this.Y.getListEntry(var3);
                  Gui var5 = var4.O();
                  if (var5 instanceof GuiButton) {
                     GuiButton var6 = (GuiButton)var5;
                     if (var6 instanceof GuiSlider) {
                        float var7 = ((GuiSlider)var6).U() * (0.75F + this.random.nextFloat() * 0.5F) + (this.random.nextFloat() * 0.1F - 0.05F);
                        ((GuiSlider)var6).R(MathHelper.clamp_float(var7, 0.0F, 1.0F));
                     } else if (var6 instanceof GuiListButton) {
                        ((GuiListButton)var6).h(this.random.nextBoolean());
                     }
                  }

                  Gui var9 = var4.h();
                  if (var9 instanceof GuiButton) {
                     GuiButton var10 = (GuiButton)var9;
                     if (var10 instanceof GuiSlider) {
                        float var8 = ((GuiSlider)var10).U() * (0.75F + this.random.nextFloat() * 0.5F) + (this.random.nextFloat() * 0.1F - 0.05F);
                        ((GuiSlider)var10).R(MathHelper.clamp_float(var8, 0.0F, 1.0F));
                     } else if (var10 instanceof GuiListButton) {
                        ((GuiListButton)var10).h(this.random.nextBoolean());
                     }
                  }
               }

               return;
            case 302:
               this.Y.S();
               this.A();
               break;
            case 303:
               this.Y.V();
               this.A();
               break;
            case 304:
               if (this.x) {
                  this.R(304);
               }
               break;
            case 305:
               this.mc.displayGuiScreen(new GuiScreenCustomizePresets(this));
               break;
            case 306:
               this.x();
               break;
            case 307:
               this.f = 0;
               this.x();
         }
      }

   }

   public void i() {
      this.T.I();
      this.C();
      this.W(false);
   }

   public void R(int var1) {
      this.f = var1;
      this.Q(true);
   }

   public void x() throws IOException {
      switch (this.f) {
         case 300 -> this.actionPerformed((GuiListButton)this.Y.k(300));
         case 304 -> this.i();
      }

      this.f = 0;
      this.g = true;
      this.Q(false);
   }

   public void Q(boolean var1) {
      this.S.visible = var1;
      this.V.visible = var1;
      this.I.enabled = !var1;
      this.z.enabled = !var1;
      this.H.enabled = !var1;
      this.F.enabled = !var1;
      this.w.enabled = this.x && !var1;
      this.c.enabled = !var1;
      this.Y.w(!var1);
   }

   public void A() {
      this.H.enabled = this.Y.q() != 0;
      this.F.enabled = this.Y.q() != this.Y.u() - 1;
      this.W = I18n.format("book.pageIndicator", new Object[]{this.Y.q() + 1, this.Y.u()});
      this.s = this.r[this.Y.q()];
      this.I.enabled = this.Y.q() != this.Y.u() - 1;
   }

   public void keyTyped(char var1, int var2) throws IOException {
      super.keyTyped(var1, var2);
      if (this.f == 0) {
         switch (var2) {
            case 200 -> this.o(1.0F);
            case 208 -> this.o(-1.0F);
            default -> this.Y.u(var1, var2);
         }
      }

   }

   public void o(float var1) {
      Gui var3 = this.Y.q2();
      if (var3 instanceof GuiTextField) {
         float var4 = var1;
         if (GuiScreen.isShiftKeyDown()) {
            var4 = var1 * 0.1F;
            if (GuiScreen.isCtrlKeyDown()) {
               var4 *= 0.1F;
            }
         } else if (GuiScreen.isCtrlKeyDown()) {
            var4 = var1 * 10.0F;
            if (GuiScreen.isAltKeyDown()) {
               var4 *= 10.0F;
            }
         }

         GuiTextField var5 = (GuiTextField)var3;
         Float var6 = Floats.tryParse(var5.getText());
         if (var6 != null) {
            var6 = var6 + var4;
            int var7 = var5.getId();
            String var8 = this.P(var5.getId(), var6);
            var5.setText(var8);
            this.x(var7, var8);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      if (this.f == 0 && !this.g) {
         this.Y.mouseClicked(var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (this.g) {
         this.g = false;
      } else if (this.f == 0) {
         this.Y.mouseReleased(var1, var2, var3);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.Y.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.t, this.width / 2, 2, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.W, this.width / 2, 12, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.s, this.width / 2, 22, 16777215);
      super.drawScreen(var1, var2, var3);
      if (this.f != 0) {
         H(0.0F, 0.0F, (float)this.width, (float)this.height, Integer.MIN_VALUE);
         this.l(this.width / 2 - 91, this.width / 2 + 90, 99, -2039584);
         this.l(this.width / 2 - 91, this.width / 2 + 90, 185, -6250336);
         this.q(this.width / 2 - 91, 99, 185, -2039584);
         this.q(this.width / 2 + 90, 99, 185, -6250336);
         float var4 = 85.0F;
         float var5 = 180.0F;
         GlStateManager.disableLighting();
         GlStateManager.disableFog();
         Tessellator var6 = Tessellator.getInstance();
         WorldRenderer var7 = var6.getWorldRenderer();
         this.mc.getTextureManager().bindTexture(optionsBackground);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         float var8 = 32.0F;
         var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         var7.pos((double)(this.width / 2 - 90), (double)185.0F, (double)0.0F).tex((double)0.0F, (double)2.65625F).color(64, 64, 64, 64).w();
         var7.pos((double)(this.width / 2 + 90), (double)185.0F, (double)0.0F).tex((double)5.625F, (double)2.65625F).color(64, 64, 64, 64).w();
         var7.pos((double)(this.width / 2 + 90), (double)100.0F, (double)0.0F).tex((double)5.625F, (double)0.0F).color(64, 64, 64, 64).w();
         var7.pos((double)(this.width / 2 - 90), (double)100.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(64, 64, 64, 64).w();
         var6.draw();
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirmTitle", new Object[0]), this.width / 2, 105, 16777215);
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirm1", new Object[0]), this.width / 2, 125, 16777215);
         this.drawCenteredString(this.fontRendererObj, I18n.format("createWorld.customize.custom.confirm2", new Object[0]), this.width / 2, 135, 16777215);
         this.S.drawButton(this.mc, var1, var2);
         this.V.drawButton(this.mc, var1, var2);
      }

   }
}
