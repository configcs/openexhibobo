package net.minecraft.client.gui;

import client.minecraft.Reflector;
import client.minecraft.RenderBitsets;
import client.util.DirectMemoryAccess;
import client.util.MemoryMonitor;
import client.util.TextureAnimation;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class GuiOverlayDebug extends Gui {
   public final Minecraft mc;
   public final FontRenderer fontRenderer;
   public String D = null;
   public List K = null;
   public List E = null;
   public long r = 0L;
   public long B = 0L;

   public GuiOverlayDebug(Minecraft var1) {
      this.mc = var1;
      this.fontRenderer = var1.fontRendererObj;
   }

   public void renderDebugInfo(ScaledResolution var1) {
      this.mc.mcProfiler.startSection("debug");
      GlStateManager.pushMatrix();
      this.renderDebugInfoLeft();
      this.renderDebugInfoRight(var1);
      GlStateManager.popMatrix();
      if (this.mc.gameSettings.showLagometer) {
         this.q();
      }

      this.mc.mcProfiler.endSection();
   }

   public boolean isReducedDebug() {
      return this.mc.thePlayer.hasReducedDebug() || this.mc.gameSettings.reducedDebugInfo;
   }

   public void renderDebugInfoLeft() {
      List var2 = this.K;
      if (var2 == null || System.currentTimeMillis() > this.r) {
         var2 = this.call();
         this.K = var2;
         this.r = System.currentTimeMillis() + 100L;
      }

      for (int var3 = 0; var3 < var2.size(); var3++) {
         String var4 = (String)var2.get(var3);
         if (!Strings.isNullOrEmpty(var4)) {
            int var5 = this.fontRenderer.FONT_HEIGHT;
            int var6 = this.fontRenderer.getStringWidthCached(var4);
            byte var7 = 2;
            int var8 = 2 + var5 * var3;
            H(1.0F, var8 - 1, 2 + var6 + 1, var8 + var5 - 1, -1873784752);
            this.fontRenderer.drawStringWithShadow(var4, 2.0F, var8, 14737632);
         }
      }
   }

   public void renderDebugInfoRight(ScaledResolution var1) {
      List var3 = this.E;
      if (var3 == null || System.currentTimeMillis() > this.B) {
         var3 = this.getDebugInfoRight();
         this.E = var3;
         this.B = System.currentTimeMillis() + 100L;
      }

      for (int var4 = 0; var4 < var3.size(); var4++) {
         String var5 = (String)var3.get(var4);
         if (!Strings.isNullOrEmpty(var5)) {
            int var6 = this.fontRenderer.FONT_HEIGHT;
            int var7 = this.fontRenderer.getStringWidthCached(var5);
            int var8 = var1.getScaledWidth() - 2 - var7;
            int var9 = 2 + var6 * var4;
            H(var8 - 1, var9 - 1, var8 + var7 + 1, var9 + var6 - 1, -1873784752);
            this.fontRenderer.drawStringWithShadow(var5, var8, var9, 14737632);
         }
      }
   }

   public List call() {
      BlockPos var2 = new BlockPos(
         this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().getEntityBoundingBox().minY, this.mc.getRenderViewEntity().posZ
      );
      if (this.mc.debug != this.D) {
         StringBuffer var3 = new StringBuffer(this.mc.debug);
         int var4 = Config.getMaxFps();
         int var5 = this.mc.debug.indexOf(" fps ");
         if (var5 >= 0) {
            var3.insert(var5, "/" + var4);
         }

         if (Config.isSmoothFps()) {
            var3.append(" sf");
         }

         if (Config.isFastRender()) {
            var3.append(" fr");
         }

         if (Config.isAnisotropicFiltering()) {
            var3.append(" af");
         }

         if (Config.hasFsaa()) {
            var3.append(" aa");
         }

         if (Config.isRenderRegions()) {
            var3.append(" reg");
         }

         if (Config.isShaders()) {
            var3.append(" sh");
         }

         this.mc.debug = var3.toString();
         this.D = this.mc.debug;
      }

      StringBuilder var23 = new StringBuilder();
      TextureMap var24 = Config.getTextureMapBlocks();
      var23.append(", A: ");
      if (RenderBitsets.isEnabled()) {
         var23.append(var24.getActiveAnimationCount() + TextureAnimation.getActiveAnimationCount());
         var23.append("/");
      }

      var23.append(var24.getAnimatedSpriteCount() + TextureAnimation.getAnimationCount());
      String var25 = var23.toString();
      if (this.isReducedDebug()) {
         String[] var27 = new String[]{
            "Minecraft 1.8.9 (" + this.mc.getVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
            this.mc.debug,
            this.mc.renderGlobal.getDebugInfoRenders(),
            this.mc.renderGlobal.getDebugInfoEntities(),
            null,
            null,
            null,
            null
         };
         String var28 = this.mc.effectRenderer.getStatistics();
         String var29 = this.mc.theWorld.getDebugLoadedEntities();
         String var14 = var25;
         String var15 = var29;
         String var16 = var28;
         var27[4] = "P: " + var16 + ". T: " + var15 + var14;
         var27[5] = this.mc.theWorld.getProviderName();
         var27[6] = "";
         var27[7] = String.format("Chunk-relative: %d %d %d", var2.getX() & 15, var2.getY() & 15, var2.getZ() & 15);
         return Lists.newArrayList(var27);
      }

      Entity var6 = this.mc.getRenderViewEntity();
      EnumFacing var7 = var6.getHorizontalFacing();
      String var8 = "Invalid";
      switch (GuiOverlayDebug$1.$SwitchMap$net$minecraft$util$EnumFacing[var7.ordinal()]) {
         case 1:
            var8 = "Towards negative Z";
            break;
         case 2:
            var8 = "Towards positive Z";
            break;
         case 3:
            var8 = "Towards negative X";
            break;
         case 4:
            var8 = "Towards positive X";
      }

      String[] var10000 = new String[]{
         "Minecraft 1.8.9 (" + this.mc.getVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
         this.mc.debug,
         this.mc.renderGlobal.getDebugInfoRenders(),
         this.mc.renderGlobal.getDebugInfoEntities(),
         null,
         null,
         null,
         null,
         null,
         null,
         null
      };
      String var10003 = this.mc.effectRenderer.getStatistics();
      String var10004 = this.mc.theWorld.getDebugLoadedEntities();
      String var17 = var25;
      String var18 = var10004;
      String var19 = var10003;
      var10000[4] = "P: " + var19 + ". T: " + var18 + var17;
      var10000[5] = this.mc.theWorld.getProviderName();
      var10000[6] = "";
      var10000[7] = String.format(
         "XYZ: %.3f / %.5f / %.3f",
         this.mc.getRenderViewEntity().posX,
         this.mc.getRenderViewEntity().getEntityBoundingBox().minY,
         this.mc.getRenderViewEntity().posZ
      );
      var10000[8] = String.format("Block: %d %d %d", var2.getX(), var2.getY(), var2.getZ());
      var10000[9] = String.format(
         "Chunk: %d %d %d in %d %d %d", var2.getX() & 15, var2.getY() & 15, var2.getZ() & 15, var2.getX() >> 4, var2.getY() >> 4, var2.getZ() >> 4
      );
      var10000[10] = String.format(
         "Facing: %s (%s) (%.1f / %.1f)", var7, var8, MathHelper.wrapAngleTo180_float(var6.rotationYaw), MathHelper.wrapAngleTo180_float(var6.rotationPitch)
      );
      ArrayList var9 = Lists.newArrayList(var10000);
      if (this.mc.theWorld != null && this.mc.theWorld.isBlockLoaded(var2)) {
         Chunk var10 = this.mc.theWorld.getChunkFromBlockCoords(var2);
         var9.add("Biome: " + var10.getBiome(var2, this.mc.theWorld.getWorldChunkManager()).biomeName);
         int var10001 = var10.getLightSubtracted(var2, 0);
         int var10002 = var10.getLightFor(EnumSkyBlock.SKY, var2);
         int var20 = var10.getLightFor(EnumSkyBlock.BLOCK, var2);
         int var21 = var10002;
         int var22 = var10001;
         var9.add("Light: " + var22 + " (" + var21 + " sky, " + var20 + " block)");
         DifficultyInstance var11 = this.mc.theWorld.getDifficultyForLocation(var2);
         if (this.mc.isIntegratedServerRunning() && this.mc.getIntegratedServer() != null) {
            EntityPlayerMP var12 = this.mc.getIntegratedServer().getConfigurationManager().getPlayerByUUID(this.mc.thePlayer.getUniqueID());
            if (var12 != null) {
               DifficultyInstance var13 = this.mc.getIntegratedServer().t(var12.worldObj, new BlockPos(var12));
               if (var13 != null) {
                  var11 = var13;
               }
            }
         }

         var9.add(String.format("Local Difficulty: %.2f (Day %d)", var11.getAdditionalDifficulty(), this.mc.theWorld.z() / 24000L));
      }

      if (this.mc.entityRenderer != null && this.mc.entityRenderer.isShaderActive()) {
         var9.add("Shader: " + this.mc.entityRenderer.getShaderGroup().getShaderGroupName());
      }

      if (this.mc.objectMouseOver != null
         && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
         && this.mc.objectMouseOver.getBlockPos() != null) {
         BlockPos var26 = this.mc.objectMouseOver.getBlockPos();
         var9.add(String.format("Looking at: %d %d %d", var26.getX(), var26.getY(), var26.getZ()));
      }

      return var9;
   }

   public List getDebugInfoRight() {
      long var2 = Runtime.getRuntime().maxMemory();
      long var4 = Runtime.getRuntime().totalMemory();
      long var6 = Runtime.getRuntime().freeMemory();
      long var8 = var4 - var6;
      ArrayList var10 = Lists.newArrayList(
         new String[]{
            String.format("Java: %s %dbit", System.getProperty("java.version"), this.mc.x2() ? 64 : 32),
            String.format("Mem: % 2d%% %03d/%03dMB", var8 * 100L / var2, bytesToMb(var8), bytesToMb(var2)),
            String.format("Allocated: % 2d%% %03dMB", var4 * 100L / var2, bytesToMb(var4)),
            "",
            String.format("CPU: %s", OpenGlHelper.getCpu()),
            "",
            String.format("Display: %dx%d (%s)", Display.getWidth(), Display.getHeight(), GL11.glGetString(7936)),
            GL11.glGetString(7937),
            GL11.glGetString(7938)
         }
      );
      long var11 = DirectMemoryAccess.getUsedDirectMemory();
      long var13 = DirectMemoryAccess.getMaxDirectMemory();
      long var10000 = bytesToMb(var11);
      long var21 = bytesToMb(var13);
      long var23 = var10000;
      String var15 = "Native: " + var23 + "/" + var21 + "MB";
      var10.add(4, var15);
      var10.set(5, "GC: " + MemoryMonitor.getMemoryRateMb() + "MB/s");
      if (Reflector.reflectorMethod_14.exists()) {
         Object var16 = Reflector.invokeStaticObject(Reflector.reflectorMethod_17, new Object[0]);
         var10.add("");
         var10.addAll((Collection)Reflector.invokeObject(var16, Reflector.reflectorMethod_14, new Object[]{false}));
      }

      if (this.isReducedDebug()) {
         return var10;
      }

      if (this.mc.objectMouseOver != null
         && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
         && this.mc.objectMouseOver.getBlockPos() != null) {
         BlockPos var25 = this.mc.objectMouseOver.getBlockPos();
         IBlockState var17 = this.mc.theWorld.getBlockState(var25);
         if (this.mc.theWorld.getWorldType() != WorldType.DEBUG_WORLD) {
            var17 = var17.getBlock().getActualState(var17, this.mc.theWorld, var25);
         }

         var10.add("");
         var10.add(String.valueOf(Block.blockRegistry.getNameForObject(var17.getBlock())));
         UnmodifiableIterator var18 = var17.getProperties().entrySet().iterator();

         while (var18.hasNext()) {
            Entry var19 = (Entry)var18.next();
            Serializable var20 = ((Comparable)var19.getValue()).toString();
            if (var19.getValue() == Boolean.TRUE) {
               var20 = "" + EnumChatFormatting.GREEN + var20;
            } else if (var19.getValue() == Boolean.FALSE) {
               var20 = "" + EnumChatFormatting.RED + var20;
            }

            var10.add(((IProperty)var19.getKey()).getName() + ": " + var20);
         }
      }

      return var10;
   }

   public void q() {
   }

   public int getFrameColor(int var1, int var2, int var3, int var4) {
      return var1 < var3 ? this.blendColors(-16711936, -256, (float)var1 / var3) : this.blendColors(-256, -65536, (float)(var1 - var3) / (var4 - var3));
   }

   public int blendColors(int var1, int var2, float var3) {
      int var4 = var1 >> 24 & 0xFF;
      int var5 = var1 >> 16 & 0xFF;
      int var6 = var1 >> 8 & 0xFF;
      int var7 = var1 & 0xFF;
      int var8 = var2 >> 24 & 0xFF;
      int var9 = var2 >> 16 & 0xFF;
      int var10 = var2 >> 8 & 0xFF;
      int var11 = var2 & 0xFF;
      int var12 = MathHelper.clamp_int((int)(var4 + (var8 - var4) * var3), 0, 255);
      int var13 = MathHelper.clamp_int((int)(var5 + (var9 - var5) * var3), 0, 255);
      int var14 = MathHelper.clamp_int((int)(var6 + (var10 - var6) * var3), 0, 255);
      int var15 = MathHelper.clamp_int((int)(var7 + (var11 - var7) * var3), 0, 255);
      return var12 << 24 | var13 << 16 | var14 << 8 | var15;
   }

   public static long bytesToMb(long var0) {
      return var0 / 1024L / 1024L;
   }
}
