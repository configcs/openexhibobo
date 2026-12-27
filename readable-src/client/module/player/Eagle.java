package client.module.player;

import client.event.AimEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.RenderGuiEvent;
import client.minecraft.BlockPosFacing;
import client.minecraft.PlacementData;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.BlockUtils;
import client.util.ColorUtil;
import client.util.KeyboardUtil;
import client.util.RotationUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.opengl.GL11;

public class Eagle extends Module {
   public static final EnumFacing[] facingArray = new EnumFacing[]{EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST};
   public final Setting offset = new Setting("OFFSET", 0.0, "Edge distance before sneaking (blocks).", 0.01, 0.0, 0.3);
   public final Setting delay = new Setting("DELAY", 50, "Safe ground time before releasing sneak (ms).", 5.0, 50.0, 300.0);
   public final Setting jumpsneak = new Setting("JUMPSNEAK", 0, "Hold sneak after jump while moving (ms, 0=off).", 5.0, 0.0, 500.0);
   public final Setting shift = new Setting("SHIFT", false, "Only run while sneak key is physically held.");
   public final Setting blocks = new Setting("BLOCKS", false, "Only when holding a placeable block.");
   public final Setting lookdown = new Setting("LOOKDOWN", false, "Only when pitch >= 70.");
   public final Setting noForward = new Setting("NO-FORWARD", false, "Only when not going forward.");
   public final Setting blockcount = new Setting("BLOCKCOUNT", false, "Show how many blocks do you have.");
   public final Setting pre = new Setting("PRE", false, "Smoothly aim at the next bridge placement.");
   public boolean sneakApplied;
   public boolean blockPlaced;
   public boolean pendingSneakPress;
   public int jumpSneakTicks = -1;
   public int jumpStartTick = -1;
   public int delayTicks = -1;
   public int delayStartTick = -1;
   public final SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public SmoothValue smoothValue = new SmoothValue(0.0, 0.0);

   public Eagle(ModuleInfo var1) {
      super(var1);
      this.registerSettings(
         new Setting[]{this.offset, this.delay, this.jumpsneak, this.shift, this.blocks, this.lookdown, this.noForward, this.pre, this.blockcount}
      );
   }

   @Override
   public Category getCategory() {
      return Category.category_8;
   }

   @Override
   public void onDisable() {
      this.sneakApplied = false;
      this.resetTimers();
   }

   @EventSubscribe(x = {MovementInputEvent.class, PacketEvent.class, GameTickEvent.class, AimEvent.class, RenderGuiEvent.class})
   @Override
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         this.setText(formatOffset(((Number)this.offset.getValue()).doubleValue()));
         if (var1 instanceof GameTickEvent var3 && var3.isPreTick()) {
            if (!(Boolean)this.pre.getValue()) {
               return;
            }

            if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null || mc.thePlayer.capabilities.isFlying) {
               return;
            }

            BedFucker var4 = (BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class);
            if (var4.isEnabled() && (var4.isTargeting() || var4.isBreaking())) {
               return;
            }

            ItemStack var5 = mc.thePlayer.getHeldItem();
            if (var5 == null || !(var5.getItem() instanceof ItemBlock)) {
               return;
            }

            if ((Boolean)this.lookdown.getValue() && mc.thePlayer.rotationPitch < 70.0F) {
               return;
            }

            if ((Boolean)this.noForward.getValue() && mc.thePlayer.movementInput.moveForward > 0.0F) {
               return;
            }

            float var6 = Client.silentRotationHandler.amountArray[1];
            double var7 = mc.playerController.getBlockReachDistance();
            PlacementData var9 = this.computePlacementData(var6, (float)var7);
            if (var9 == null) {
               return;
            }

            float var10 = Client.silentRotationHandler.amountArray[0];
            float[] var11 = computeAmountArray(var10, var6, var9.targetYaw, var9.targetPitch, 15, 20.0F);
            Client.silentRotationHandler.setRotation(var11, 1);
         }

         if (var1 instanceof AimEvent var12) {
            if (!(Boolean)this.pre.getValue()) {
               return;
            }

            if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null || mc.thePlayer.capabilities.isFlying) {
               return;
            }

            BedFucker var16 = (BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class);
            if (var16.isEnabled() && (var16.isTargeting() || var16.isBreaking())) {
               return;
            }

            ItemStack var20 = mc.thePlayer.getHeldItem();
            if (var20 == null || !(var20.getItem() instanceof ItemBlock)) {
               return;
            }

            if ((Boolean)this.lookdown.getValue() && mc.thePlayer.rotationPitch < 70.0F) {
               return;
            }

            if ((Boolean)this.noForward.getValue() && mc.thePlayer.movementInput.moveForward > 0.0F) {
               return;
            }

            float var23 = var12.getAmount_2();
            double var28 = mc.playerController.getBlockReachDistance();
            PlacementData var31 = this.computePlacementData(var23, var28);
            if (var31 == null) {
               return;
            }

            float var33 = var12.getAmount();
            float[] var35 = computeAmountArray(var33, var23, var31.targetYaw, var31.targetPitch, 15, 20.0F);
            var12.setAmount(var35[0]);
            var12.setAmount_2(var35[1]);
         }

         if (var1 instanceof PacketEvent var13 && var13.getPacket() instanceof C08PacketPlayerBlockPlacement) {
            C08PacketPlayerBlockPlacement var17 = (C08PacketPlayerBlockPlacement)var13.getPacket();
            if (var17.getPlacedBlockDirection() != 255 && this.sneakApplied && (Boolean)this.shift.getValue()) {
               this.blockPlaced = true;
            }
         }

         if (var1 instanceof MovementInputEvent var14) {
            if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null || mc.thePlayer.capabilities.isFlying) {
               return;
            }

            boolean var18 = this.isSneakKeyDown();
            boolean var21 = (Boolean)this.shift.getValue();
            if (var18 && !var21) {
               this.resetTimers();
               return;
            }

            if (var21 && (!var18 || var14.getAmount() == 0.0F && var14.getAmount_2() == 0.0F)) {
               if (!var18) {
                  this.resetTimers();
               }

               this.handleMovementInput(var14);
               return;
            }

            if ((Boolean)this.noForward.getValue() && var14.getAmount() > 0.0F) {
               this.handleMovementInput_2(var14);
               return;
            }

            if ((Boolean)this.lookdown.getValue() && mc.thePlayer.rotationPitch < 70.0F) {
               this.handleMovementInput_2(var14);
               return;
            }

            if ((Boolean)this.blocks.getValue()) {
               ItemStack var24 = mc.thePlayer.getHeldItem();
               if (var24 == null || !(var24.getItem() instanceof ItemBlock)) {
                  this.handleMovementInput_2(var14);
                  return;
               }
            }

            if (var14.isJump()
               && mc.thePlayer.onGround
               && (var14.getAmount() != 0.0F || var14.getAmount_2() != 0.0F)
               && ((Number)this.jumpsneak.getValue()).doubleValue() > 0.0
               && (!var21 || this.pendingSneakPress)) {
               this.jumpStartTick = mc.thePlayer.ticksExisted;
               double var27 = ((Number)this.jumpsneak.getValue()).doubleValue() / 50.0;
               int var8 = (int)var27;
               this.jumpSneakTicks = var8 + (Math.random() < var27 - var8 ? 1 : 0);
               this.applySneak(var14, true);
               return;
            }

            AxisAlignedBB var25 = this.computeAxisAlignedBB(var14);
            double var29 = this.getDoubleForAxisAlignedBB(var25);
            if (Double.isNaN(var29)) {
               if (var14.isJump() && (((Number)this.jumpsneak.getValue()).doubleValue() <= 0.0 || var14.getAmount() == 0.0F && var14.getAmount_2() == 0.0F)) {
                  if (this.sneakApplied) {
                     this.updateSneakDelay(var14, true);
                  }
               } else if (mc.thePlayer.onGround) {
                  this.applySneak(var14, true);
               } else if (this.sneakApplied) {
                  this.updateSneakDelay(var14, true);
               }

               return;
            }

            if (var29 > ((Number)this.offset.getValue()).doubleValue()) {
               this.applySneak(var14, true);
            } else if (this.sneakApplied) {
               this.updateSneakDelay(var14, true);
            }
         }

         if (var1 instanceof RenderGuiEvent var15) {
            if (!(Boolean)this.blockcount.getValue()) {
               return;
            }

            ScaledResolution var19 = new ScaledResolution(mc);
            TTFFontRenderer var22 = Client.tTFFontRendererArray[2];
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            float var26 = 0.0F;
            double var30 = 0.0;
            if (this.getCurrentBlockCount() != 0) {
               var26 = 255.0F;
               var30 = 20.0;
            }

            this.smoothTransition.update(var26, 50);
            this.smoothValue.transitionTo(0.0, var30, 0.35F);
            int var32 = -1;
            int var34 = -1;
            if (this.getCurrentBlockCount() <= 32) {
               var32 = -4823;
            }

            if (this.getCurrentBlockCount() <= 16) {
               var32 = -54742;
            }

            if (this.getTotalBlocks() <= 64) {
               var34 = -4823;
            }

            if (this.getTotalBlocks() <= 32) {
               var34 = -54742;
            }

            var22.drawStringWithShadow(
               String.valueOf(this.getCurrentBlockCount()),
               var19.getScaledWidth() / 2.0F - var22.getStringWidth(String.valueOf(this.getCurrentBlockCount())) * 2.0F,
               var19.getScaledHeight() / 2.0F
                  + 14.0F
                  - 3.0F
                  - var22.getStringHeight(String.valueOf(this.getCurrentBlockCount()))
                  + 20.0F
                  - this.smoothValue.getSecondaryValue(),
               ColorUtil.withAlpha(var32, (int)this.smoothTransition.getIntValue())
            );
            var22.drawStringWithShadow(
               " : ",
               var19.getScaledWidth() / 2.0F - var22.getStringWidth(" : ") / 2.0F,
               var19.getScaledHeight() / 2.0F + 14.0F - 3.0F - var22.getStringHeight(" : ") + 20.0F - this.smoothValue.getSecondaryValue(),
               ColorUtil.withAlpha(-1, (int)this.smoothTransition.getIntValue())
            );
            var22.drawStringWithShadow(
               String.valueOf(this.getTotalBlocks()),
               var19.getScaledWidth() / 2.0F + var22.getStringWidth(String.valueOf(this.getTotalBlocks())),
               var19.getScaledHeight() / 2.0F
                  + 14.0F
                  - 3.0F
                  - var22.getStringHeight(String.valueOf(this.getTotalBlocks()))
                  + 20.0F
                  - this.smoothValue.getSecondaryValue(),
               ColorUtil.withAlpha(var34, (int)this.smoothTransition.getIntValue())
            );
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   public void applySneak(MovementInputEvent var1, boolean var2) {
      var1.setSneak(true);
      this.sneakApplied = true;
      if (var2) {
         this.delayStartTick = -1;
      }

      this.handleMovementInput(var1);
   }

   public void updateSneakDelay(MovementInputEvent var1, boolean var2) {
      int var3 = mc.thePlayer.ticksExisted;
      if (this.delayStartTick == -1 && this.jumpStartTick == -1) {
         this.delayStartTick = var3;
         double var4 = (((Number)this.delay.getValue()).doubleValue() - 50.0) / 50.0;
         int var6 = (int)var4;
         this.delayTicks = var6 + (Math.random() < var4 - var6 ? 1 : 0);
      }

      if (this.jumpStartTick != -1 && var3 - this.jumpStartTick < this.jumpSneakTicks) {
         this.applySneak(var1, false);
      } else if (this.delayStartTick != -1 && var3 - this.delayStartTick < this.delayTicks) {
         this.applySneak(var1, false);
      } else {
         this.releaseSneak(var1, var2);
      }
   }

   public void releaseSneak(MovementInputEvent var1, boolean var2) {
      if (!(Boolean)this.shift.getValue()) {
         var1.setSneak(false);
      } else if (!this.sneakApplied || !this.isSneakKeyDown() || !this.blockPlaced && mc.thePlayer.onGround) {
         if (this.pendingSneakPress) {
            var1.setSneak(false);
         }
      } else {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
         var1.setSneak(false);
         this.pendingSneakPress = true;
      }

      this.sneakApplied = false;
      this.blockPlaced = false;
      if (var2) {
         this.resetTimers();
      }
   }

   public void handleMovementInput(MovementInputEvent var1) {
      if (this.pendingSneakPress && this.isSneakKeyDown()) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
         var1.setSneak(true);
      }

      this.pendingSneakPress = false;
   }

   public void handleMovementInput_2(MovementInputEvent var1) {
      this.sneakApplied = false;
      this.resetTimers();
      if ((Boolean)this.shift.getValue()) {
         this.handleMovementInput(var1);
      }
   }

   public void resetTimers() {
      this.delayStartTick = -1;
      this.jumpStartTick = -1;
      this.jumpSneakTicks = -1;
      this.delayTicks = -1;
   }

   public boolean isSneakKeyDown() {
      return KeyboardUtil.matches(mc.gameSettings.keyBindSneak.getKeyCode());
   }

   public AxisAlignedBB computeAxisAlignedBB(MovementInputEvent var1) {
      float var2 = var1.getAmount();
      float var3 = var1.getAmount_2();
      float var4 = 0.91F;
      if (mc.thePlayer.onGround) {
         BlockPos var5 = new BlockPos(
            MathHelper.floorDouble(mc.thePlayer.posX),
            MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minY) - 1,
            MathHelper.floorDouble(mc.thePlayer.posZ)
         );
         var4 = mc.theWorld.getBlockState(var5).getBlock().slipperiness * 0.91F;
      }

      float var14 = 0.16277136F / (var4 * var4 * var4);
      float var6 = mc.thePlayer.getAIMoveSpeed() * var14;
      double var7 = mc.thePlayer.motionX;
      double var9 = mc.thePlayer.motionZ;
      if (var2 != 0.0F || var3 != 0.0F) {
         float var11 = mc.thePlayer.rotationYaw;
         float var12 = MathHelper.sin(var11 * (float) Math.PI / 180.0F);
         float var13 = MathHelper.cos(var11 * (float) Math.PI / 180.0F);
         var7 += var3 * var6 * var13 - var2 * var6 * var12;
         var9 += var2 * var6 * var13 + var3 * var6 * var12;
      }

      if (mc.thePlayer.onGround) {
         var7 *= var4;
         var9 *= var4;
      }

      return mc.thePlayer.getEntityBoundingBox().offset(var7, 0.0, var9);
   }

   public double getDoubleForAxisAlignedBB(AxisAlignedBB var1) {
      AxisAlignedBB var3 = new AxisAlignedBB(var1.minX, var1.minY - 0.01, var1.minZ, var1.maxX, var1.minY, var1.maxZ);
      List var4 = mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var3);
      if (var4.isEmpty()) {
         return Double.NaN;
      }

      double var5 = (var1.minX + var1.maxX) / 2.0;
      double var7 = (var1.minZ + var1.maxZ) / 2.0;
      double var9 = Double.MAX_VALUE;

      for (AxisAlignedBB var12 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var4)) {
         double var13 = Math.max(var12.minX, Math.min(var5, var12.maxX));
         double var15 = Math.max(var12.minZ, Math.min(var7, var12.maxZ));
         double var17 = Math.abs(var5 - var13);
         double var19 = Math.abs(var7 - var15);
         double var21 = Math.max(var17, var19);
         var9 = Math.min(var9, var21);
      }

      return var9;
   }

   public PlacementData computePlacementData(float var1, double var2) {
      float var5 = mc.thePlayer.rotationYaw;
      AxisAlignedBB var6 = mc.thePlayer.getEntityBoundingBox();
      int var7 = MathHelper.floorDouble(var6.minY) - 1;
      int var8 = MathHelper.floorDouble(var6.minX);
      int var9 = MathHelper.floorDouble(var6.maxX);
      int var10 = MathHelper.floorDouble(var6.minZ);
      int var11 = MathHelper.floorDouble(var6.maxZ);
      ArrayList var12 = new ArrayList();

      for (int var13 = var8; var13 <= var9; var13++) {
         for (int var14 = var10; var14 <= var11; var14++) {
            BlockPos var15 = new BlockPos(var13, var7, var14);
            if (!this.isBlockPos(var15)) {
               for (EnumFacing var19 : facingArray) {
                  BlockPos var20 = var15.offset(var19);
                  if (this.isBlockPos(var20)) {
                     var12.add(new BlockPosFacing(var15, var19));
                  }
               }
            }
         }
      }

      if (var12.isEmpty()) {
         return null;
      }

      float var27 = Float.MAX_VALUE;
      float var28 = Float.NaN;
      BlockPos var29 = null;
      EnumFacing var30 = null;
      float var31 = 0.2F;
      float var32 = 60.0F;

      while (var32 <= 90.0F) {
         float var33 = 1.0F + (float)(Math.random() * 2.0 - 1.0) * (0.3F + var31 * 0.4F);
         if (var33 < 0.4F) {
            var33 = 0.4F;
         }

         if (var33 > 1.8F) {
            var33 = 1.8F;
         }

         var32 += var33;
         float var34 = Math.min(var32, 90.0F);
         MovingObjectPosition var21 = RotationUtil.computeMovingObjectPosition(var2, var5, var34);
         if (var21 != null) {
            EnumFacing var22 = var21.sideHit;
            if (var22 != EnumFacing.UP && var22 != EnumFacing.DOWN) {
               BlockPos var23 = var21.getBlockPos();
               Iterator var24 = var12.iterator();

               while (true) {
                  if (var24.hasNext()) {
                     BlockPosFacing var25 = (BlockPosFacing)var24.next();
                     if (!var23.equals(var25.blockPos) || var22 != var25.facing) {
                        continue;
                     }

                     float var26 = Math.abs(var34 - var1);
                     if (var26 < var27) {
                        var27 = var26;
                        var28 = var34;
                        var29 = var25.blockPos;
                        var30 = var25.facing;
                     }
                  }

                  if (var32 >= 90.0F) {
                     return var29 != null && var30 != null && !Float.isNaN(var28) ? new PlacementData(var5, var28, var29, var30) : null;
                  }
                  break;
               }
            }
         }
      }

      return var29 != null && var30 != null && !Float.isNaN(var28) ? new PlacementData(var5, var28, var29, var30) : null;
   }

   public static float[] computeAmountArray(float var0, float var1, float var2, float var3, int var4, float var5) {
      if (var4 <= 0) {
         return new float[]{var0, RotationUtil.clampPitch(var1)};
      }

      if (var4 >= 30) {
         return new float[]{var2, RotationUtil.clampPitch(var3)};
      }

      float var6 = MathHelper.wrapAngleTo180_float(var2 - var0);
      float var7 = var3 - var1;
      float var8 = MathHelper.sqrt_double(var6 * var6 + var7 * var7);
      if (var8 < 0.001F) {
         return new float[]{var2, RotationUtil.clampPitch(var3)};
      }

      float var9 = var4 / 30.0F;
      float var10 = var9 * var9 * 180.0F;
      float var11 = 0.6F * (float)(var5 / 100.0);
      float var12 = var11 <= 0.001F ? 1.0F : 1.0F - var11 / 2.0F + (float)(Math.random() * var11);
      var10 *= var12;
      float var13 = Math.min(1.0F, var8 / 180.0F);
      var13 = (float)Math.pow(var13, 0.7);
      float var14 = (float)(var5 / 100.0);
      float var15 = Math.max(0.8F, 1.0F - var14 * (1.0F - var13));
      var10 *= var15;
      float var16 = Math.min(var10, var8);
      float var17 = var16 / var8;
      float var18 = var6 * var17;
      float var19 = var7 * var17;
      float var20 = var0 + var18;
      float var21 = var1 + var19;
      return new float[]{var20, RotationUtil.clampPitch(var21)};
   }

   public boolean isBlockPos(BlockPos var1) {
      IBlockState var2 = mc.theWorld.getBlockState(var1);
      return var2.getBlock().getMaterial().L();
   }

   public int getTotalBlocks() {
      int var2 = 0;

      for (int var3 = 0; var3 < 9; var3++) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
         if (var4 != null && var4.stackSize > 0) {
            Item var5 = var4.getItem();
            if (var5 instanceof ItemBlock) {
               Block var6 = ((ItemBlock)var5).getBlock();
               if (!BlockUtils.isBlock_2(var6) && BlockUtils.isBlock_3(var6)) {
                  var2 += var4.stackSize;
               }
            }
         }
      }

      return var2;
   }

   public int getCurrentBlockCount() {
      int var1 = 0;
      ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem);
      if (var2 != null && var2.stackSize > 0) {
         Item var3 = var2.getItem();
         if (var3 instanceof ItemBlock) {
            Block var4 = ((ItemBlock)var3).getBlock();
            if (!BlockUtils.isBlock_2(var4) && BlockUtils.isBlock_3(var4)) {
               var1 += var2.stackSize;
            }
         }
      }

      return var1;
   }

   public static String formatOffset(double var0) {
      return var0 == Math.rint(var0) ? Integer.toString((int)var0) : Double.toString(Math.round(var0 * 100.0) / 100.0);
   }
}
