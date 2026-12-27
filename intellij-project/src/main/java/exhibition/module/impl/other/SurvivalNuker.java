package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.player.AutoToolModule;
import client.util.BlockList;
import client.util.BlockUtils;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import com.google.common.collect.Lists;
import exhibition.Client;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class SurvivalNuker extends Module {
   public BlockPos blockPos;
   public List blocksToMine;
   public ModeSetting modeSetting = new ModeSetting("Sorting", "Range", new String[]{"Range", "FOV", "Angle"});
   public BlockList blockList;

   public SurvivalNuker(ModuleInfo var1) {
      super(var1);
      this.blockList = new BlockList(Arrays.asList(Blocks.redstone_ore, Blocks.diamond_ore, Blocks.lapis_ore, Blocks.coal_ore, Blocks.emerald_ore, Blocks.iron_ore, Blocks.gold_ore, Blocks.quartz_ore));
      this.settingMap.put("SORT", new Setting("SORT", this.modeSetting, "Sorting mode for nuker."));
      this.settingMap.put("ALL", new Setting("ALL", false, "Breaks any blocks within range. (Ignores blocklist)"));
      this.settingMap.put("X", new Setting("X", 5, "X range to scan for blocks.", (double)1.0F, (double)0.0F, (double)5.0F));
      this.settingMap.put("Y", new Setting("Y", 3, "Y range to scan for blocks.", (double)1.0F, (double)0.0F, (double)5.0F));
      this.settingMap.put("Z", new Setting("Z", 5, "Z range to scan for blocks.", (double)1.0F, (double)0.0F, (double)5.0F));
      this.settingMap.put("BLOCKLIST", new Setting("BLOCKLIST", this.blockList, "List of blocks to nuke."));
      this.blocksToMine = Lists.newArrayList();
   }

   public Category getCategory() {
      return Category.category_5;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
         if (var3.isPre()) {
            if (!this.blocksToMine.isEmpty()) {
               this.blocksToMine.clear();
            }

            int var4 = ((Number)((Setting)this.settingMap.get("X")).getValue()).intValue();
            int var5 = ((Number)((Setting)this.settingMap.get("Y")).getValue()).intValue();
            int var6 = ((Number)((Setting)this.settingMap.get("Z")).getValue()).intValue();

            for(int var7 = var5; var7 >= (mc.thePlayer.isSneaking() ? -var5 : 0); --var7) {
               for(int var8 = 0; var8 <= var4; ++var8) {
                  for(int var9 = 0; var9 < 2; ++var9) {
                     boolean var10 = var9 == 0;
                     int var11 = var10 ? -1 : 1;

                     for(int var12 = 0; var12 <= var6; ++var12) {
                        for(int var13 = 0; var13 < 2; ++var13) {
                           boolean var14 = var13 == 0;
                           int var15 = var14 ? -1 : 1;
                           BlockPos var16 = new BlockPos(mc.thePlayer.posX + (double)(var8 * var11), mc.thePlayer.posY + (double)var7, mc.thePlayer.posZ + (double)(var12 * var15));
                           MovingObjectPosition var17 = mc.theWorld.rayTraceBlocks(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), new Vec3((double)var16.getX() + (double)0.5F, (double)var16.getY(), (double)var16.getZ() + (double)0.5F), false, true, true);
                           if (var17 != null && var17.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && var17.getBlockPos() != null && var17.getBlockPos().equals(var16) && this.getEnumFacingForBlockPos(var16) != null && ((Boolean)((Setting)this.settingMap.get("ALL")).getValue() && mc.theWorld.getBlockState(var16).getBlock().getMaterial() != Material.air || this.isBlock(mc.theWorld.getBlockState(var16).getBlock())) && mc.thePlayer.getDistance(mc.thePlayer.posX + (double)(var8 * var11), mc.thePlayer.posY + (double)var7, mc.thePlayer.posZ + (double)(var12 * var15)) <= (double)mc.playerController.getBlockReachDistance()) {
                              float[] var18 = this.computeAmountArray(mc.thePlayer.posX + (double)(var8 * var11), mc.thePlayer.posY + (double)var7, mc.thePlayer.posZ + (double)(var12 * var15));
                              float var19 = var3.getAmount() + RotationUtil.getYawDeltaTo(mc.thePlayer.posX + (double)(var8 * var11), mc.thePlayer.posZ + (double)(var12 * var15));
                              float var20 = var18[1];
                              if (!Float.isNaN(var19) && !Float.isNaN(var20)) {
                                 var3.computePlayerMotionEvent_2(var19);
                                 var3.computePlayerMotionEvent(var18[1]);
                              }

                              if (mc.theWorld.getBlockState(var16).getBlock() != Blocks.bedrock) {
                                 this.blocksToMine.add(var16);
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (this.blocksToMine.size() > 0) {
               this.sortBlocks(this.blocksToMine);
               this.blockPos = (BlockPos)this.blocksToMine.get(0);
            } else {
               this.blockPos = null;
            }
         } else if (this.blockPos != null) {
            if (mc.playerController.blockHitDelay > 1) {
               mc.playerController.blockHitDelay = 0;
            }

            mc.thePlayer.swingItem();
            EnumFacing var21 = this.getEnumFacingForBlockPos(this.blockPos);
            if (var21 != null) {
               if (Client.getModuleManager().isClass(AutoToolModule.class)) {
                  BlockUtils.processBlockPos(this.blockPos);
               }

               mc.playerController.onPlayerDamageBlock(this.blockPos, var21);
            }
         }
      }

      if (var1 instanceof Render3DEvent) {
         if (this.blocksToMine.isEmpty()) {
            return;
         }

         GlStateManager.pushMatrix();
         RenderUtil.begin3D();
         mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
         this.blocksToMine.forEach((java.lang.Object p0) -> this.lambda$onEvent$0(((net.minecraft.util.BlockPos) p0)));
         RenderUtil.end3D();
         GlStateManager.popMatrix();
      }

   }

   public void sortBlocks(List var1) {
      String var3 = this.modeSetting.getText_2();
      if (var3.equalsIgnoreCase("Range")) {
         var1.sort(Comparator.comparingDouble(SurvivalNuker::lambda$sortList$1));
      } else if (var3.equalsIgnoreCase("FOV")) {
         var1.sort(Comparator.comparingDouble(SurvivalNuker::lambda$sortList$2));
      } else if (var3.equalsIgnoreCase("Angle")) {
         var1.sort(Comparator.comparingDouble(SurvivalNuker::lambda$sortList$3));
      }

   }

   public boolean isBlock(Block var1) {
      return this.blockList.isBlock(var1);
   }

   public float[] computeAmountArray(double var1, double var3, double var5) {
      double var7 = var1 - mc.thePlayer.posX + (double)0.5F;
      double var9 = var5 - mc.thePlayer.posZ + (double)0.5F;
      double var11 = var3 - (mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight() - (double)1.0F);
      double var13 = (double)MathHelper.sqrt_double(var7 * var7 + var9 * var9);
      float var15 = (float)(Math.atan2(var9, var7) * (double)180.0F / Math.PI) - 90.0F;
      return new float[]{var15, (float)(-(Math.atan2(var11, var13) * (double)180.0F / Math.PI))};
   }

   public EnumFacing getEnumFacingForBlockPos(BlockPos var1) {
      EnumFacing var2 = null;
      if (!mc.theWorld.getBlockState(var1.add(0, 1, 0)).getBlock().h()) {
         var2 = EnumFacing.UP;
      } else if (!mc.theWorld.getBlockState(var1.add(0, -1, 0)).getBlock().h()) {
         var2 = EnumFacing.DOWN;
      } else if (!mc.theWorld.getBlockState(var1.add(1, 0, 0)).getBlock().h()) {
         var2 = EnumFacing.EAST;
      } else if (!mc.theWorld.getBlockState(var1.add(-1, 0, 0)).getBlock().h()) {
         var2 = EnumFacing.WEST;
      } else if (!mc.theWorld.getBlockState(var1.add(0, 0, 1)).getBlock().h()) {
         var2 = EnumFacing.SOUTH;
      } else if (!mc.theWorld.getBlockState(var1.add(0, 0, 1)).getBlock().h()) {
         var2 = EnumFacing.NORTH;
      }

      MovingObjectPosition var3 = mc.theWorld.rayTraceBlocks(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), new Vec3((double)var1.getX() + (double)0.5F, (double)var1.getY() + (double)0.5F, (double)var1.getZ() + (double)0.5F));
      return var3 != null && var3.getBlockPos().equals(var1) ? var3.sideHit : var2;
   }

   public static double lambda$sortList$3(BlockPos var0) {
      return (double)(-RotationUtil.computeAmountArray_2((double)var0.getX() + (double)0.5F, (double)var0.getY() + (double)0.5F, (double)var0.getZ() + (double)0.5F)[0]);
   }

   public static double lambda$sortList$2(BlockPos var0) {
      return (double)Math.abs(RotationUtil.getYawDeltaTo((double)var0.getX() + (double)0.5F, (double)var0.getZ() + (double)0.5F));
   }

   public static double lambda$sortList$1(BlockPos var0) {
      return mc.thePlayer.getDistance((double)var0.getX() + (double)0.5F, (double)var0.getY() + (double)0.5F + (double)(mc.thePlayer.isSneaking() ? 0.0F : mc.thePlayer.getEyeHeight()), (double)var0.getZ() + (double)0.5F);
   }

   public void lambda$onEvent$0(BlockPos var1) {
      double var3 = (double)var1.getX() - RenderManager.P;
      double var5 = (double)var1.getY() - RenderManager.g;
      double var7 = (double)var1.getZ() - RenderManager.m;
      if (var1.equals(this.blockPos)) {
         RenderUtil.applyColor(ColorPalette.colorRGBA_7.toArgb());
      } else {
         RenderUtil.applyColor(ColorUtil.grayscale(255, 70));
      }

      RenderUtil.drawBoundingBoxOutline(new AxisAlignedBB(var3, var5, var7, var3 + (double)1.0F, var5 + (double)1.0F, var7 + (double)1.0F));
   }
}
