package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MouseEvent;
import client.event.RenderGuiEvent;
import client.management.NotificationType;
import client.misc.PlacementCandidate;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.FacingSwitchTable;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class AutoBlockIn extends Module {
   public final Setting range = new Setting("RANGE", 4.5, "Raytrace and target search range.", 0.1, 3.0, 6.0);
   public final Setting speed = new Setting("SPEED", 20.0, "Max yaw/pitch change per tick.", 1.0, 5.0, 100.0);
   public final Setting placeDelay = new Setting("PLACE-DELAY", 50.0, "Block place delay (ms).", 1.0, 0.0, 200.0);
   public final Setting rotTolerance = new Setting("ROT-TOLERANCE", 25.0, "Allowed diff before placing.", 1.0, 5.0, 100.0);
   public final Setting progress = new Setting("PROGRESS", true, "Show block-in completion percentage.");
   public final Setting toggle = new Setting("TOGGLE", true, "auto toggle off when its finish.");
   public Setting spoof = new Setting("SPOOF", true, "spoof held item.");
   public final Map blockPriorityMap = new HashMap();
   public static final int[][] valueMatrix = new int[][]{{1, 0, 0}, {0, 0, 1}, {-1, 0, 0}, {0, 0, -1}};
   public static final int[][] valueMatrix_2 = new int[][]{{0, 1, 0}, {0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
   public static final double FACE_OFFSET = 0.05;
   public static final double SAMPLE_STEP = 0.2;
   public static final double RANDOM_JITTER = 0.020000000000000004;
   public long lastPlaceTime;
   public long unusedTimer;
   public int previousSlot = -1;
   public float currentYaw;
   public float currentPitch;
   public float targetYaw;
   public float targetPitch;
   public float blockInProgress;
   public BlockPos blockPos;
   public EnumFacing facing;
   public Vec3 vec3;
   public static final long NO_BLOCK_PRIORITY = -1316354113402830849L;
   public static final long FINISH_NOTIFICATION_DURATION = 1000L;

   public AutoBlockIn(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.speed, this.placeDelay, this.rotTolerance, this.progress, this.spoof, this.toggle});
      this.blockPriorityMap.put("obsidian", 0);
      this.blockPriorityMap.put("end_stone", 1);
      this.blockPriorityMap.put("planks", 2);
      this.blockPriorityMap.put("log", 2);
      this.blockPriorityMap.put("glass", 3);
      this.blockPriorityMap.put("stained_glass", 3);
      this.blockPriorityMap.put("hardened_clay", 4);
      this.blockPriorityMap.put("stained_hardened_clay", 4);
      this.blockPriorityMap.put("cloth", 5);
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer != null) {
         this.currentYaw = mc.thePlayer.rotationYaw;
         this.currentPitch = mc.thePlayer.rotationPitch;
         this.targetYaw = this.currentYaw;
         this.targetPitch = this.currentPitch;
         this.blockInProgress = 0.0F;
         this.lastPlaceTime = 0L;
         this.previousSlot = mc.thePlayer.inventory.currentItem;
         this.clearTarget();
      }
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null && this.previousSlot >= 0 && mc.thePlayer.inventory.currentItem != this.previousSlot) {
         mc.thePlayer.inventory.currentItem = this.previousSlot;
         this.previousSlot = -1;
      }

      this.clearTarget();
      this.blockInProgress = 0.0F;
   }

   @EventSubscribe(x = {MotionUpdateEvent.class, GameTickEvent.class, MouseEvent.class, RenderGuiEvent.class})
   @Override
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof MouseEvent var2) {
            this.previousSlot = var2.computeSlot(this.previousSlot);
            var1.setCancelled(true);
         }

         if (var1 instanceof RenderGuiEvent) {
            if (!(Boolean)this.progress.getValue()) {
               return;
            }

            this.renderProgress();
         }

         if (var1 instanceof MotionUpdateEvent var21 && var21.isPre()) {
            this.currentYaw = Client.silentRotationHandler.amountArray[0];
            this.currentPitch = Client.silentRotationHandler.amountArray[1];
            this.updateProgress();
            if ((Boolean)this.toggle.getValue() && this.blockInProgress == 1.0) {
               this.toggle();
               NotificationManager.getInstance()
                  .postNotification("Autoblockin", "Finish Autoblockin!", FINISH_NOTIFICATION_DURATION, NotificationType.notificationType_3);
            }

            int var3 = this.findBestBlockSlot();
            if (var3 != -1 && mc.thePlayer.inventory.currentItem != var3) {
               mc.thePlayer.inventory.currentItem = var3;
            }

            ItemStack var4 = mc.thePlayer.inventory.getCurrentItem();
            if (var4 == null || !(var4.getItem() instanceof ItemBlock)) {
               this.clearTarget();
               return;
            }

            this.findBestPlacement();
            if (this.blockPos != null && this.facing != null && this.vec3 != null) {
               Vec3 var5 = mc.thePlayer.getPositionEyes(1.0F);
               double var6 = this.vec3.xCoord - var5.xCoord;
               double var8 = this.vec3.yCoord - var5.yCoord;
               double var10 = this.vec3.zCoord - var5.zCoord;
               double var12 = Math.sqrt(var6 * var6 + var10 * var10);
               float var14 = MathHelper.wrapAngleTo180_float((float)Math.toDegrees(Math.atan2(var10, var6)) - 90.0F);
               float var15 = (float)(-Math.toDegrees(Math.atan2(var8, var12)));
               float var16 = MathHelper.wrapAngleTo180_float(var14 - this.currentYaw);
               float var17 = var15 - this.currentPitch;
               float var18 = ((Number)this.speed.getValue()).floatValue();
               float var19 = MathHelper.clamp_float(var16, -var18, var18);
               float var20 = MathHelper.clamp_float(var17, -var18, var18);
               this.targetYaw = this.currentYaw + var19;
               this.targetPitch = MathHelper.clamp_float(this.currentPitch + var20, -90.0F, 90.0F);
               Client.silentRotationHandler.setRotation(new float[]{this.targetYaw, this.targetPitch});
            }
         }

         if (var1 instanceof GameTickEvent var22 && var22.isPreTick()) {
            if (mc.currentScreen != null) {
               return;
            }

            if (this.blockPos != null && this.facing != null && this.vec3 != null) {
               if (!this.matches(this.targetYaw, this.targetPitch)) {
                  return;
               }

               long var23 = System.currentTimeMillis();
               if (var23 - this.lastPlaceTime >= ((Number)this.placeDelay.getValue()).longValue()) {
                  MovingObjectPosition var24 = this.computeMovingObjectPosition(this.targetYaw, this.targetPitch, ((Number)this.range.getValue()).doubleValue());
                  if (var24 != null
                     && var24.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
                     && var24.getBlockPos().equals(this.blockPos)
                     && var24.sideHit == this.facing) {
                     ItemStack var25 = mc.thePlayer.inventory.getCurrentItem();
                     if (var25 != null && var25.getItem() instanceof ItemBlock) {
                        this.lastPlaceTime = var23;
                        mc.playerController.processRightClickBlockMainHand(mc.thePlayer, mc.theWorld, var25, this.blockPos, this.facing, var24.hitVec);
                        mc.thePlayer.swingItem();
                        this.clearTarget();
                     }
                  }
               }
            }
         }
      }
   }

   public int getPreviousSlot() {
      return this.previousSlot;
   }

   public void renderProgress() {
      String var1 = "Blocking: " + (int)(this.blockInProgress * 100.0F) + "%";
      ScaledResolution var2 = new ScaledResolution(mc);
      int var3 = var2.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidthCached(var1) / 2;
      int var4 = (int)(var2.getScaledHeight() * 0.4F);
      int var5 = this.getProgressColor();
      GlStateManager.enableBlend();
      GL11.glPushMatrix();
      mc.fontRendererObj.drawStringWithShadow(var1, var3 + 1, var4, ColorUtil.grayscale(0, 150));
      mc.fontRendererObj.drawStringWithShadow(var1, var3 - 1, var4, ColorUtil.grayscale(0, 150));
      mc.fontRendererObj.drawStringWithShadow(var1, var3, var4 + 1, ColorUtil.grayscale(0, 150));
      mc.fontRendererObj.drawStringWithShadow(var1, var3, var4 - 1, ColorUtil.grayscale(0, 150));
      mc.fontRendererObj.drawStringWithShadow(var1, var3, var4, var5);
      GL11.glPopMatrix();
      GlStateManager.disableBlend();
   }

   public int findBestBlockSlot() {
      int var2 = -1;
      int var3 = (int)NO_BLOCK_PRIORITY;
      int var4 = -1;
      int var5 = -1;

      for (int var6 = 0; var6 <= 8; var6++) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (var7 != null && var7.stackSize != 0 && var7.getItem() instanceof ItemBlock) {
            Block var8 = ((ItemBlock)var7.getItem()).getBlock();
            String var9 = var8.getUnlocalizedName().replace("tile.", "");
            if (var7.stackSize > var5) {
               var5 = var7.stackSize;
               var4 = var6;
            }

            Integer var10 = (Integer)this.blockPriorityMap.get(var9);
            if (var10 != null && var10 < var3) {
               var3 = var10;
               var2 = var6;
               if (var10 == 0) {
                  break;
               }
            }
         }
      }

      return var2 != -1 ? var2 : var4;
   }

   public void findBestPlacement() {
      Vec3 var2 = mc.thePlayer.getPositionVector();
      BlockPos var3 = new BlockPos(var2.xCoord, var2.yCoord, var2.zCoord);
      Vec3 var4 = mc.thePlayer.getPositionEyes(1.0F);
      double var5 = ((Number)this.range.getValue()).doubleValue();
      double var7 = var5 * var5;
      double var9 = (var5 + 1.0) * (var5 + 1.0);
      BlockPos var11 = var3.up(2);
      if (!this.isBlockPos(var11)) {
         this.findPlacementAround(var4, var5, var3);
      } else if (!this.isBlockPos(var11, var4, var5)) {
         ArrayList var12 = new ArrayList();
         int var13 = (int)Math.floor(var4.xCoord - var5);
         int var14 = (int)Math.floor(var4.xCoord + var5);
         int var15 = (int)Math.floor(var4.yCoord - 1.0);
         int var16 = (int)Math.floor(var4.yCoord + var5);
         int var17 = (int)Math.floor(var4.zCoord - var5);
         int var18 = (int)Math.floor(var4.zCoord + var5);

         for (int var19 = var13; var19 <= var14; var19++) {
            for (int var20 = var15; var20 <= var16; var20++) {
               for (int var21 = var17; var21 <= var18; var21++) {
                  BlockPos var22 = new BlockPos(var19, var20, var21);
                  if (!this.isBlockPos(var22)) {
                     double var23 = var19 + 0.5 - var4.xCoord;
                     double var25 = var20 + 0.5 - var4.yCoord;
                     double var27 = var21 + 0.5 - var4.zCoord;
                     if (!(var23 * var23 + var25 * var25 + var27 * var27 > var9)) {
                        double var29 = this.distanceSqToBlock(var4, var19, var20, var21);
                        if (!(var29 > var7)) {
                           Vec3 var31 = new Vec3(var19 + 0.5, var20 + 0.5, var21 + 0.5);
                           MovingObjectPosition var32 = mc.theWorld.rayTraceBlocks(var4, var31, false, false, false);
                           if (var32 != null && var22.equals(var32.getBlockPos())) {
                              var12.add(new PlacementCandidate(var22, var29));
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var12.isEmpty()) {
            this.findPlacementAround(var4, var5, var3);
         } else {
            var12.sort(Comparator.comparingDouble(AutoBlockIn::lambda$findBestPlacement$0));

            for (PlacementCandidate var35 : client.util.DecompilerRuntime.<PlacementCandidate>asIterable(var12)) {
               if (this.isBlockPos(var35.blockPos, var4, var5, var11)) {
                  return;
               }
            }

            LinkedList var34 = new LinkedList();
            HashMap var36 = new HashMap();
            HashSet var37 = new HashSet();

            for (PlacementCandidate var40 : client.util.DecompilerRuntime.<PlacementCandidate>asIterable(var12)) {
               BlockPos var24 = var40.blockPos;

               for (EnumFacing var28 : EnumFacing.values()) {
                  BlockPos var57 = var24.offset(var28);
                  if (this.isBlockPos(var57) && !var37.contains(var57)) {
                     var37.add(var57);
                     var36.put(var57, null);
                     var34.add(var57);
                  }
               }
            }

            BlockPos var39 = null;
            int var41 = 0;

            while (!var34.isEmpty() && var41 < 8964) {
               BlockPos var42 = (BlockPos)var34.poll();
               var41++;
               if (var42.distanceSq(var11) <= 1.5) {
                  var39 = var42;
                  break;
               }

               for (EnumFacing var54 : EnumFacing.values()) {
                  BlockPos var58 = var42.offset(var54);
                  if (!var37.contains(var58) && this.isBlockPos(var58)) {
                     var37.add(var58);
                     var36.put(var58, var42);
                     var34.add(var58);
                  }
               }
            }

            if (var39 == null) {
               this.findPlacementAround(var4, var5, var3);
            } else {
               ArrayList var43 = new ArrayList();

               for (BlockPos var46 = var39; var46 != null; var46 = (BlockPos)var36.get(var46)) {
                  var43.add(var46);
               }

               Collections.reverse(var43);

               for (BlockPos var49 : client.util.DecompilerRuntime.<BlockPos>asIterable(var43)) {
                  if (this.isBlockPos(var49)) {
                     for (PlacementCandidate var55 : client.util.DecompilerRuntime.<PlacementCandidate>asIterable(var12)) {
                        if (this.isBlockPos(var55.blockPos, var49) && this.isBlockPos(var55.blockPos, var4, var5, var49)) {
                           return;
                        }
                     }

                     for (EnumFacing var30 : EnumFacing.values()) {
                        BlockPos var60 = var49.offset(var30);
                        if (!this.isBlockPos(var60) && this.isBlockPos(var60, var4, var5, var49)) {
                           return;
                        }
                     }
                  }
               }

               this.findPlacementAround(var4, var5, var3);
            }
         }
      }
   }

   public boolean isBlockPos(BlockPos var1, Vec3 var2, double var3) {
      int[][] var6 = valueMatrix_2;
      int var7 = var6.length;
      int var8 = 0;
      if (var8 < var7) {
         int[] var9 = var6[var8];
         BlockPos var10 = var1.add(var9[0], var9[1], var9[2]);
         if (this.isBlockPos(var10)) {
         }

         if (this.isBlockPos(var10, var2, var3, var1)) {
            return true;
         }

         var8++;
      }

      return false;
   }

   public boolean isBlockPos(BlockPos var1, BlockPos var2) {
      int var3 = Math.abs(var1.getX() - var2.getX());
      int var4 = Math.abs(var1.getY() - var2.getY());
      int var5 = Math.abs(var1.getZ() - var2.getZ());
      return var3 + var4 + var5 == 1;
   }

   public boolean isBlockPos(BlockPos var1, Vec3 var2, double var3, BlockPos var5) {
      int var7 = (int)Math.round(5.0);
      EnumFacing[] var8 = EnumFacing.values();
      int var9 = var8.length;
      int var10 = 0;
      if (var10 < var9) {
         EnumFacing var11 = var8[var10];
         BlockPos var12 = var1.offset(var11);
         if (!var12.equals(var5)) {
         }

         if (!this.isBlockPos_2(var12)) {
         }

         if (this.isBlockPos_3(var12)) {
         }

         int var13 = 0;
         if (var13 <= var7) {
            double var14 = this.clamp(var13 * 0.2 + this.randomJitter(), 0.0, 1.0);
            int var16 = 0;
            if (var16 <= var7) {
               double var17 = this.clamp(var16 * 0.2 + this.randomJitter(), 0.0, 1.0);
               Vec3 var19 = this.computeVec3(var1, var11, var17, var14);
               float[] var20 = this.computeAmountArray(var2, var19.xCoord, var19.yCoord, var19.zCoord);
               MovingObjectPosition var21 = this.computeMovingObjectPosition(var20[0], var20[1], var3);
               if (var21 != null
                  && var21.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
                  && var1.equals(var21.getBlockPos())
                  && var21.sideHit == var11) {
                  this.blockPos = var1;
                  this.facing = var11;
                  this.vec3 = var21.hitVec;
                  this.targetYaw = var20[0];
                  this.targetPitch = var20[1];
                  return true;
               }

               var16++;
            }

            var13++;
         }

         var10++;
      }

      return false;
   }

   public void findPlacementAround(Vec3 var1, double var2, BlockPos var4) {
      ArrayList var6 = new ArrayList();
      int[][] var7 = valueMatrix;
      int var8 = var7.length;
      int var9 = 0;
      if (var9 < var8) {
         int[] var10 = var7[var9];
         BlockPos var11 = var4.add(var10[0], 1, var10[2]);
         if (this.isBlockPos(var11)) {
            var6.add(var11);
         }

         var9++;
      }

      var7 = valueMatrix;
      var8 = var7.length;
      var9 = 0;
      if (var9 < var8) {
         int[] var17 = var7[var9];
         BlockPos var18 = var4.add(var17[0], 0, var17[2]);
         if (this.isBlockPos(var18)) {
            var6.add(var18);
         }

         var9++;
      }

      this.findPlacementFromList(var6, var1, var2);
   }

   public void findPlacementFromList(List var1, Vec3 var2, double var3) {
      int var6 = (int)Math.round(5.0);

      for (BlockPos var8 : client.util.DecompilerRuntime.<BlockPos>asIterable(var1)) {
         for (EnumFacing var12 : EnumFacing.values()) {
            BlockPos var13 = var8.offset(var12);
            if (!this.isBlockPos(var13)) {
               Vec3 var14 = new Vec3(var13.getX() + 0.5, var13.getY() + 0.5, var13.getZ() + 0.5);
               if (!(var2.distanceTo(var14) > var3)) {
                  for (int var15 = 0; var15 <= var6; var15++) {
                     double var16 = this.clamp(var15 * 0.2 + this.randomJitter(), 0.0, 1.0);

                     for (int var18 = 0; var18 <= var6; var18++) {
                        double var19 = this.clamp(var18 * 0.2 + this.randomJitter(), 0.0, 1.0);
                        Vec3 var21 = this.computeVec3(var13, var12.getOpposite(), var19, var16);
                        float[] var22 = this.computeAmountArray(var2, var21.xCoord, var21.yCoord, var21.zCoord);
                        MovingObjectPosition var23 = this.computeMovingObjectPosition(var22[0], var22[1], var3);
                        if (var23 != null
                           && var23.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
                           && var13.equals(var23.getBlockPos())
                           && var23.sideHit == var12.getOpposite()) {
                           this.blockPos = var13;
                           this.facing = var12.getOpposite();
                           this.vec3 = var23.hitVec;
                           this.targetYaw = var22[0];
                           this.targetPitch = var22[1];
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public Vec3 computeVec3(BlockPos var1, EnumFacing var2, double var3, double var5) {
      double var8 = var1.getX() + 0.5;
      double var10 = var1.getY() + 0.5;
      double var12 = var1.getZ() + 0.5;
      switch (FacingSwitchTable.valueArray[var2.ordinal()]) {
         case 1:
            var10 = var1.getY() + 0.05;
            var8 = var1.getX() + var3;
            var12 = var1.getZ() + var5;
         case 2:
            var10 = var1.getY() + 1.0 - 0.05;
            var8 = var1.getX() + var3;
            var12 = var1.getZ() + var5;
         case 3:
            var12 = var1.getZ() + 0.05;
            var8 = var1.getX() + var3;
            var10 = var1.getY() + var5;
         case 4:
            var12 = var1.getZ() + 1.0 - 0.05;
            var8 = var1.getX() + var3;
            var10 = var1.getY() + var5;
         case 5:
            var8 = var1.getX() + 0.05;
            var12 = var1.getZ() + var3;
            var10 = var1.getY() + var5;
         case 6:
            var8 = var1.getX() + 1.0 - 0.05;
            var12 = var1.getZ() + var3;
            var10 = var1.getY() + var5;
         default:
            return new Vec3(var8, var10, var12);
      }
   }

   public boolean isBlockPos(BlockPos var1) {
      Block var2 = mc.theWorld.getBlockState(var1).getBlock();
      return var2 == Blocks.air
         || var2 == Blocks.water
         || var2 == Blocks.flowing_water
         || var2 == Blocks.lava
         || var2 == Blocks.flowing_lava
         || var2 == Blocks.fire;
   }

   public boolean isBlockPos_2(BlockPos var1) {
      Block var2 = mc.theWorld.getBlockState(var1).getBlock();
      return this.isBlockPos(var1) || var2.isReplaceable(mc.theWorld, var1);
   }

   public boolean isBlockPos_3(BlockPos var1) {
      AxisAlignedBB var2 = new AxisAlignedBB(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1.0, var1.getY() + 1.0, var1.getZ() + 1.0);
      return mc.thePlayer.getEntityBoundingBox().intersectsWith(var2);
   }

   public void updateProgress() {
      Vec3 var2 = mc.thePlayer.getPositionVector();
      BlockPos var3 = new BlockPos(var2.xCoord, var2.yCoord, var2.zCoord);
      int var4 = 0;
      byte var5 = 9;
      if (!this.isBlockPos(var3.up(2))) {
         var4++;
      }

      int[][] var6 = valueMatrix;
      int var7 = var6.length;
      int var8 = 0;
      if (var8 < var7) {
         int[] var9 = var6[var8];
         if (!this.isBlockPos(var3.add(var9[0], 0, var9[2]))) {
            var4++;
         }

         if (!this.isBlockPos(var3.add(var9[0], 1, var9[2]))) {
            var4++;
         }

         var8++;
      }

      this.blockInProgress = (float)var4 / var5;
   }

   public int getProgressColor() {
      if (this.blockInProgress <= 0.33F) {
         return ColorUtil.toArgb(255, 85, 85, 255);
      } else {
         return this.blockInProgress <= 0.66F ? ColorUtil.toArgb(255, 255, 85, 255) : ColorUtil.toArgb(85, 255, 85, 255);
      }
   }

   public MovingObjectPosition computeMovingObjectPosition(float var1, float var2, double var3) {
      float var5 = (float)Math.toRadians(var1);
      float var6 = (float)Math.toRadians(var2);
      double var7 = -Math.sin(var5) * Math.cos(var6);
      double var9 = -Math.sin(var6);
      double var11 = Math.cos(var5) * Math.cos(var6);
      Vec3 var13 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var14 = var13.addVector(var7 * var3, var9 * var3, var11 * var3);
      return mc.theWorld.rayTraceBlocks(var13, var14);
   }

   public boolean matches(float var1, float var2) {
      float var3 = Math.abs(MathHelper.wrapAngleTo180_float(var1 - this.currentYaw));
      float var4 = Math.abs(MathHelper.wrapAngleTo180_float(var2 - this.currentPitch));
      float var5 = ((Number)this.rotTolerance.getValue()).floatValue();
      return var3 <= var5 && var4 <= var5;
   }

   public double distanceSqToBlock(Vec3 var1, int var2, int var3, int var4) {
      double var5 = this.clamp(var1.xCoord, var2, var2 + 1.0);
      double var7 = this.clamp(var1.yCoord, var3, var3 + 1.0);
      double var9 = this.clamp(var1.zCoord, var4, var4 + 1.0);
      double var11 = var1.xCoord - var5;
      double var13 = var1.yCoord - var7;
      double var15 = var1.zCoord - var9;
      return var11 * var11 + var13 * var13 + var15 * var15;
   }

   public float[] computeAmountArray(Vec3 var1, double var2, double var4, double var6) {
      double var8 = var2 - var1.xCoord;
      double var10 = var4 - var1.yCoord;
      double var12 = var6 - var1.zCoord;
      double var14 = Math.sqrt(var8 * var8 + var12 * var12);
      float var16 = this.wrapAngle((float)Math.toDegrees(Math.atan2(var12, var8)) - 90.0F);
      float var17 = (float)Math.toDegrees(-Math.atan2(var10, var14));
      return new float[]{var16, var17};
   }

   public float wrapAngle(float var1) {
      var1 = (var1 % 360.0F + 360.0F) % 360.0F;
      return var1 > 180.0F ? var1 - 360.0F : var1;
   }

   public void clearTarget() {
      this.blockPos = null;
      this.facing = null;
      this.vec3 = null;
   }

   public double clamp(double var1, double var3, double var5) {
      return var1 < var3 ? var3 : Math.min(var1, var5);
   }

   public double randomJitter() {
      return Math.random() * 0.020000000000000004 * 2.0 - 0.020000000000000004;
   }

   public static double lambda$findBestPlacement$0(PlacementCandidate var0) {
      return var0.distanceSq;
   }
}
