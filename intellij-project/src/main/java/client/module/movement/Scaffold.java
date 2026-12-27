package client.module.movement;

import client.event.BlockPlaceEvent;
import client.event.BooleanEvent;
import client.event.BooleanValueEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.MouseEvent;
import client.event.MovementInputEvent;
import client.event.RenderGuiEvent;
import client.event.RenderWorldEvent;
import client.event.RotationEvent;
import client.event.StrafeEvent;
import client.event.UpdateEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.player.BedFucker;
import client.network.PacketUtil;
import client.util.BlockPositionFace;
import client.util.BlockUtils;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.DirectionSwitchTable;
import client.util.KeyboardUtil;
import client.util.ModeSetting;
import client.util.MoveHelperUtil;
import client.util.RandomUtil;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import exhibition.module.impl.movement.TargetStrafe;
import exhibition.util.Timer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.util.Vec3i;
import net.minecraft.world.WorldSettings$GameType;
import org.apache.commons.lang3.RandomUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class Scaffold extends Module {
   public static final List nonSolidBlocks = Arrays.asList(
      Blocks.rail,
      Blocks.activator_rail,
      Blocks.detector_rail,
      Blocks.golden_rail,
      Blocks.air,
      Blocks.water,
      Blocks.flowing_water,
      Blocks.lava,
      Blocks.flowing_lava,
      Blocks.enchanting_table,
      Blocks.carpet,
      Blocks.mob_spawner,
      Blocks.glass_pane,
      Blocks.stained_glass_pane,
      Blocks.iron_bars,
      Blocks.web,
      Blocks.snow_layer,
      Blocks.ice,
      Blocks.packed_ice,
      Blocks.double_plant,
      Blocks.coal_ore,
      Blocks.diamond_ore,
      Blocks.emerald_ore,
      Blocks.ender_chest,
      Blocks.chest,
      Blocks.torch,
      Blocks.anvil,
      Blocks.trapped_chest,
      Blocks.noteblock,
      Blocks.jukebox,
      Blocks.tnt,
      Blocks.cobblestone_wall,
      Blocks.gold_ore,
      Blocks.iron_ore,
      Blocks.lapis_ore,
      Blocks.lit_redstone_ore,
      Blocks.quartz_ore,
      Blocks.redstone_ore,
      Blocks.wall_sign,
      Blocks.wooden_pressure_plate,
      Blocks.stone_pressure_plate,
      Blocks.light_weighted_pressure_plate,
      Blocks.heavy_weighted_pressure_plate,
      Blocks.stone_button,
      Blocks.wooden_button,
      Blocks.lever,
      Blocks.beacon,
      Blocks.ladder,
      Blocks.sapling,
      Blocks.oak_fence,
      Blocks.red_flower,
      Blocks.yellow_flower,
      Blocks.flower_pot,
      Blocks.red_mushroom,
      Blocks.brown_mushroom,
      Blocks.sand,
      Blocks.tallgrass,
      Blocks.tripwire_hook,
      Blocks.tripwire,
      Blocks.gravel,
      Blocks.dispenser,
      Blocks.dropper,
      Blocks.crafting_table,
      Blocks.furnace,
      Blocks.redstone_torch,
      Blocks.standing_sign,
      Blocks.pumpkin,
      Blocks.lit_pumpkin,
      Blocks.cactus,
      Blocks.stone_slab,
      Blocks.wooden_slab,
      Blocks.double_stone_slab,
      Blocks.double_wooden_slab,
      Blocks.stone_slab2,
      Blocks.double_stone_slab2,
      Blocks.slime_block,
      Blocks.nether_brick_fence
   );
   public static final double[] valArray = new double[]{
      0.03125, 0.09375, 0.15625, 0.21875, 0.28125, 0.34375, 0.40625, 0.46875, 0.53125, 0.59375, 0.65625, 0.71875, 0.78125, 0.84375, 0.90625, 0.96875
   };
   public int rotationTicks = 0;
   public int originalSlot = -1;
   public int heldStackSize = -1;
   public float targetYaw = -180.0F;
   public float targetPitch = 0.0F;
   public boolean hasRotationTarget = false;
   public int towerState = 0;
   public int towerCounter = 0;
   public int keepYTicks = 0;
   public int keepYLevel = 256;
   public boolean atKeepYTop = false;
   public boolean towerRotationActive = false;
   public EnumFacing facing = null;
   public int groundTicks = 0;
   public int airTicks = 0;
   public int towerResetTicks = 0;
   public Timer timer = new Timer();
   public float smoothYaw = 0.0F;
   public float smoothPitch = 0.0F;
   public final Random random = new Random();
   public static final double[] valArray_2 = new double[]{0.1, 0.25};
   public static final double EPSILON = 1.0E-10;
   public float smoothedYaw = 0.0F;
   public boolean hypixelTowerToggle = false;
   public final SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public float barProgress = 0.0F;
   public float displayedBarProgress = 0.0F;
   public int maxBlockCount = 0;
   public static final float BAR_WIDTH = 120.0F;
   public static final float BAR_HEIGHT = 2.0F;
   public static final float BAR_Y_OFFSET = 14.0F;
   public static final float BAR_TEXT_Y_OFFSET = 3.0F;
   public ModeSetting modeSetting = new ModeSetting("Rotations", "None", new String[]{"None", "Default", "Backwards", "Sideways", "Vanilla", "Accurate"});
   public ModeSetting sprint = new ModeSetting("Sprint", "None", new String[]{"None", "Vanilla"});
   public ModeSetting modeSetting_2 = new ModeSetting("Tower", "None", new String[]{"None", "Vanilla", "Extra", "Telly", "Hypixel", "ONCP"});
   public ModeSetting modeSetting_3 = new ModeSetting("Keep Y", "None", new String[]{"None", "Vanilla", "Extra", "Telly", "Hypixel"});
   public Setting firstRotate = new Setting("FIRST-ROTATE", 30, "Max first rotate angle for telly mode.", 0.1, 30.0, 135.0);
   public Setting stopticks = new Setting("STOPTICKS", 1, "Max first rotate angle for telly mode.", 1.0, 0.0, 5.0);
   public Setting keepYOnPress = new Setting("KEEP-Y-ON-PRESS", true, "Only keep y on pressing right click.");
   public Setting safewalk = new Setting("SAFEWALK", true, "Prevent failing on edge.");
   public Setting swing = new Setting("SWING", true, "Show client side swing or not.");
   public Setting itemSpoof = new Setting("ITEM-SPOOF", true, "spoof held item.");
   public Setting multiPlace = new Setting("MULTI-PLACE", true, "Place more than one blocks on 1 ticks.");
   public Setting slow = new Setting("SLOW", true, "Slow down for 2 ticks.");
   public ModeSetting colorMode = new ModeSetting("Color Mode", "Custom", new String[]{"Custom", "Default"});
   public ModeSetting modeSetting_4 = new ModeSetting("Block Count Mode", "None", new String[]{"None", "Classic", "Bar"});

   public Scaffold(ModuleInfo var1) {
      super(var1);
      this.registerSettings(
         new Setting[]{this.keepYOnPress, this.safewalk, this.swing, this.itemSpoof, this.firstRotate, this.multiPlace, this.slow, this.stopticks}
      );
      this.isSetting(new Setting("ROTATIONS", this.modeSetting, "how to rotate when scaffolding."));
      this.registerSettings(new Setting[]{new Setting("SPRINT", this.sprint, "how you sprint.")});
      this.registerSettings(new Setting[]{new Setting("TOWER", this.modeSetting_2, "vertical tower or tower move methods.")});
      this.registerSettings(new Setting[]{new Setting("KEEP-Y", this.modeSetting_3, "Keep y methods for scaffolding.")});
      this.registerSettings(new Setting[]{new Setting("COLORMODE", this.colorMode, "Color for block counts.")});
      this.registerSettings(new Setting[]{new Setting("COUNTMODE", this.modeSetting_4, "Block count visual modes.")});
   }

   @Override
   public Category getCategory() {
      return Category.category_2;
   }

   @EventSubscribe(
      x = {
            RenderGuiEvent.class,
            UpdateEvent.class,
            BlockPlaceEvent.class,
            RenderWorldEvent.class,
            MouseEvent.class,
            MotionUpdateEvent.class,
            StrafeEvent.class,
            MovementInputEvent.class,
            BooleanValueEvent.class,
            RotationEvent.class
      }
   )
   @Override
   public void onEvent(Event var1) {
      if (KeyboardUtil.matches(mc.gameSettings.keyBindJump.getKeyCode())) {
         this.setText(this.modeSetting_2.getText_2());
      } else if (this.modeSetting_3.getText_2().equalsIgnoreCase("None")) {
         this.setText(this.sprint.getText_2());
      } else {
         this.setText(this.modeSetting_3.getText_2());
      }

      if (var1 instanceof MovementInputEvent var3 && (Boolean)this.slow.getValue() && mc.thePlayer.motionY <= -0.3) {
         var3.setAmount(0.0F);
         var3.setAmount_2(0.0F);
      }

      if (var1 instanceof RenderGuiEvent) {
         if (this.modeSetting_4.getText_2().equalsIgnoreCase("Classic")) {
            ScaledResolution var43 = new ScaledResolution(mc);
            int var4 = ColorUtil.toArgb(255, 0, 0, 255);
            if (this.getTotalBlocks() >= 64 && 128 > this.getTotalBlocks()) {
               var4 = ColorUtil.toArgb(255, 255, 0, 255);
            } else if (this.getTotalBlocks() >= 128) {
               var4 = ColorUtil.toArgb(0, 255, 0, 255);
            }

            if (this.colorMode.getText_2().equalsIgnoreCase("Custom")) {
               var4 = ColorPalette.colorRGBA_7.toArgb();
            }

            GlStateManager.enableBlend();
            ScissorUtil.clearDepthIfEmpty();
            ScissorUtil.beginScissor();
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F,
                  var4
               );
            ScissorUtil.applyDepthFunc(513);
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F + 1.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F,
                  ColorUtil.grayscale(0, 150)
               );
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F + 1.0F,
                  ColorUtil.grayscale(0, 150)
               );
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F - 1.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F,
                  ColorUtil.grayscale(0, 150)
               );
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F - 1.0F,
                  ColorUtil.grayscale(0, 150)
               );
            ScissorUtil.endScissor();
            mc.fontRendererObj
               .drawStringWithShadow(
                  this.getTotalBlocks() + "",
                  var43.getScaledWidth() / 2.0F - mc.fontRendererObj.getStringWidthCached(this.getTotalBlocks() + "") / 2.0F,
                  var43.getScaledHeight() / 2.0F - 25.0F,
                  var4
               );
            GlStateManager.disableBlend();
         } else if (this.modeSetting_4.getText_2().equalsIgnoreCase("Bar")) {
            ScaledResolution var44 = new ScaledResolution(mc);
            TTFFontRenderer var50 = Client.tTFFontRendererArray[2];
            int var5 = this.getTotalBlocks();
            this.smoothTransition.update(255.0F, 30);
            float var6 = this.smoothTransition.getNormalizedValue();
            if (var6 <= 0.0F) {
               this.barProgress = 0.0F;
               this.displayedBarProgress = 0.0F;
               return;
            }

            float var7 = this.maxBlockCount <= 0 ? 0.0F : MathHelper.clamp_float((float)var5 / this.maxBlockCount, 0.0F, 1.0F);
            float var8 = 120.0F * var7;
            this.barProgress = this.barProgress + (var8 - this.barProgress) * 0.18F;
            if (this.displayedBarProgress <= 0.0F) {
               this.displayedBarProgress = this.barProgress;
            }

            this.displayedBarProgress = this.displayedBarProgress + (this.barProgress - this.displayedBarProgress) * 0.06F;
            this.displayedBarProgress = MathHelper.clamp_float(this.displayedBarProgress, 0.0F, 120.0F);
            float var9 = var44.getScaledWidth() / 2.0F;
            float var10 = var44.getScaledHeight() / 2.0F;
            float var11 = var9 - 60.0F;
            float var12 = var10 + 14.0F;
            int var13 = ColorPalette.colorRGBA_7.toArgb();
            if (this.colorMode.getText_2().equalsIgnoreCase("Default")) {
               if (var5 >= 128) {
                  var13 = ColorUtil.toArgb(0, 255, 0, 255);
               } else if (var5 >= 64) {
                  var13 = ColorUtil.toArgb(255, 255, 0, 255);
               } else {
                  var13 = ColorUtil.toArgb(255, 0, 0, 255);
               }
            }

            Color var14 = new Color(var13, true);
            Color var15 = var14.darker();
            int var16 = scaleAlpha(-1442840576, var6);
            int var17 = scaleAlpha(1442840575, var6);
            int var18 = scaleAlpha(var14.getRGB(), var6);
            int var19 = scaleAlpha(var15.getRGB(), var6);
            int var20 = scaleAlpha(-1, var6);
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderUtil.drawBorderedRect(var11 - 1.0F, var12 - 1.0F, var11 + 120.0F + 1.0F, var12 + 2.0F + 1.0F, 0.5, var17, var16);
            RenderUtil.drawRectImmediate(var11, var12, var11 + 120.0F, var12 + 2.0F, var16);
            if (this.displayedBarProgress > this.barProgress) {
               RenderUtil.drawRectImmediate(var11, var12, var11 + this.displayedBarProgress, var12 + 2.0F, var19);
            }

            if (this.barProgress > 0.0F) {
               RenderUtil.drawRectImmediate(var11, var12, var11 + this.barProgress, var12 + 2.0F, var18);
            }

            String var21 = var5 + " Blocks";
            float var22 = var50.getStringWidth(var21);
            float var23 = var50.getStringHeight(var21);
            float var24 = var9 - var22 / 2.0F;
            float var25 = var12 - 3.0F - var23;
            var50.drawString(var21, var24 + 0.5F, var25 + 0.5F, scaleAlpha(-16777216, var6 * 0.6F));
            var50.drawString(var21, var24, var25, var20);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }

      if (var1 instanceof MouseEvent var45) {
         this.originalSlot = var45.computeSlot(this.originalSlot);
         var1.setCancelled(true);
      }

      if (var1 instanceof UpdateEvent || var1 instanceof BlockPlaceEvent || var1 instanceof RenderWorldEvent) {
         var1.setCancelled(true);
      }

      if (var1 instanceof MotionUpdateEvent var46 && var46.isPre()) {
         if (this.rotationTicks > 0) {
            this.rotationTicks--;
         }

         if (!mc.thePlayer.onGround) {
            this.groundTicks = 0;
            this.airTicks++;
         } else {
            if (this.keepYTicks > 0) {
               this.keepYTicks--;
            }

            if (this.keepYTicks < 0) {
               this.keepYTicks++;
            }

            if (this.keepYTicks == 0
               && !this.modeSetting_3.getText_2().equalsIgnoreCase("None")
               && (
                  !(Boolean)this.keepYOnPress.getValue()
                     || CombatUtil.isUseKeyPressed()
                     || ((Speed)Client.getModuleManager().getObjectForClass(Speed.class)).isEnabled()
               )
               && !mc.gameSettings.keyBindJump.isKeyDown()) {
               this.keepYTicks = 1;
            }

            this.keepYLevel = this.atKeepYTop ? this.keepYLevel : MathHelper.floorDouble(mc.thePlayer.posY);
            this.atKeepYTop = false;
            this.towerRotationActive = false;
            this.groundTicks++;
            this.airTicks = 0;
            this.smoothedYaw = 0.0F;
            this.hypixelTowerToggle = !this.hypixelTowerToggle;
         }

         if (this.canPlaceBlocks()) {
            ItemStack var51 = mc.thePlayer.getHeldItem();
            int var53 = BlockUtils.isItemStack(var51) ? var51.stackSize : 0;
            this.heldStackSize = Math.min(this.heldStackSize, var53);
            if (this.heldStackSize <= 0) {
               int var55 = mc.thePlayer.inventory.currentItem;
               if (this.heldStackSize == 0) {
                  var55--;
               }

               for (int var58 = var55; var58 > var55 - 9; var58--) {
                  int var61 = (var58 % 9 + 9) % 9;
                  ItemStack var64 = mc.thePlayer.inventory.getStackInSlot(var61);
                  if (BlockUtils.isItemStack(var64)) {
                     mc.thePlayer.inventory.currentItem = var61;
                     this.heldStackSize = var64.stackSize;
                     break;
                  }
               }
            }

            float var56 = this.getTargetYaw();
            float var59 = RotationUtil.alignToReference(var56 - 180.0F, Client.silentRotationHandler.amountArray[0]);
            float var62 = this.matches(var56)
               ? var59
               : RotationUtil.alignToReference(var56 - 135.0F * ((var56 + 180.0F) % 90.0F < 45.0F ? 1.0F : -1.0F), Client.silentRotationHandler.amountArray[0]);
            float var65 = RotationUtil.alignToReference(
               var56 - 135.0F * ((var56 + 180.0F) % 90.0F < 45.0F ? 1.0F : -1.0F), Client.silentRotationHandler.amountArray[0]
            );
            if (!this.hasRotationTarget) {
               switch (this.modeSetting.getText_2()) {
                  case "Accurate":
                  case "Backwards":
                     if (this.targetYaw == -180.0F && this.targetPitch == 0.0F) {
                        this.targetYaw = RotationUtil.quantizeToMouseStep(var59);
                        this.targetPitch = RotationUtil.quantizeToMouseStep(85.0F);
                     } else {
                        this.targetYaw = RotationUtil.quantizeToMouseStep(var59);
                     }
                     break;
                  case "Default":
                  case "Sideways":
                     if (this.targetYaw == -180.0F && this.targetPitch == 0.0F) {
                        this.targetYaw = RotationUtil.quantizeToMouseStep(var62);
                        this.targetPitch = RotationUtil.quantizeToMouseStep(85.0F);
                     } else {
                        this.targetYaw = RotationUtil.quantizeToMouseStep(var62);
                     }
                     break;
                  case "Vanilla":
                     if (this.targetYaw == -180.0F && this.targetPitch == 0.0F) {
                        this.targetYaw = RotationUtil.quantizeToMouseStep(var62);
                        this.targetPitch = RotationUtil.quantizeToMouseStep(85.0F);
                     }
               }
            }

            BlockPositionFace var67 = this.getBlockPositionFace();
            Vec3 var72 = null;
            if (var67 != null) {
               double[] var77 = valArray;
               double[] var81 = valArray;
               double[] var86 = valArray;
               switch (DirectionSwitchTable.valueArray[var67.getFacing().ordinal()]) {
                  case 1:
                     var86 = new double[]{0.0};
                     break;
                  case 2:
                     var77 = new double[]{1.0};
                     break;
                  case 3:
                     var86 = new double[]{1.0};
                     break;
                  case 4:
                     var77 = new double[]{0.0};
                     break;
                  case 5:
                     var81 = new double[]{0.0};
                     break;
                  case 6:
                     var81 = new double[]{1.0};
               }

               float var91 = -180.0F;
               float var97 = 0.0F;
               float var102 = 0.0F;

               for (double var109 : var77) {
                  for (double var26 : var81) {
                     for (double var31 : var86) {
                        double var33 = var67.getBlockPos().getX() + var109 - mc.thePlayer.posX;
                        double var35 = var67.getBlockPos().getY() + var26 - mc.thePlayer.posY - mc.thePlayer.getEyeHeight();
                        double var37 = var67.getBlockPos().getZ() + var31 - mc.thePlayer.posZ;
                        float var39 = RotationUtil.alignToReference(this.targetYaw, Client.silentRotationHandler.amountArray[0]);
                        float[] var40 = RotationUtil.computeAmountArray(var33, var35, var37, var39, this.targetPitch);
                        MovingObjectPosition var41 = RotationUtil.computeMovingObjectPosition(
                           var40[0], var40[1], mc.playerController.getBlockReachDistance(), 1.0F
                        );
                        if (var41 != null
                           && var41.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
                           && var41.getBlockPos().equals(var67.getBlockPos())
                           && var41.sideHit == var67.getFacing()) {
                           float var42 = Math.abs(var40[0] - var39) + Math.abs(var40[1] - this.targetPitch);
                           if (var91 == -180.0F && var97 == 0.0F || var42 < var102) {
                              var91 = var40[0];
                              var97 = var40[1];
                              var102 = var42;
                              var72 = var41.hitVec;
                           }
                        }
                     }
                  }
               }

               if (var91 != -180.0F || var97 != 0.0F) {
                  this.targetYaw = var91;
                  this.targetPitch = var97;
                  this.hasRotationTarget = true;
               }
            }

            if (this.hasRotationTarget && MoveHelperUtil.hasMovementInput() && Math.abs(MathHelper.wrapAngleTo180_float(var59 - this.targetYaw)) < 90.0F) {
               switch (this.modeSetting.getText_2()) {
                  case "Backwards":
                     this.targetYaw = RotationUtil.quantizeToMouseStep(var59);
                     break;
                  case "Sideways":
                     this.targetYaw = RotationUtil.quantizeToMouseStep(var65);
               }
            }

            if (!this.modeSetting.getText_2().equalsIgnoreCase("None")) {
               float var79 = this.targetYaw;
               float var83 = this.targetPitch;
               if (this.towerRotationActive && (mc.thePlayer.motionY > 0.0 || mc.thePlayer.posY > this.keepYLevel + 1)) {
                  float var87 = MathHelper.wrapAngleTo180_float(this.targetYaw - Client.silentRotationHandler.amountArray[0]);
                  float var92 = this.getRotationStep();
                  if (!this.modeSetting.getText_2().equalsIgnoreCase("Accurate")) {
                     if (Math.abs(var87) > var92) {
                        float var98 = RotationUtil.clampAngle(var87, var92);
                        var79 = RotationUtil.quantizeToMouseStep(Client.silentRotationHandler.amountArray[0] + var98);
                        this.rotationTicks = Math.max(this.rotationTicks, 1);
                     }
                  } else {
                     float var99 = this.airTicks == 1 ? 125.0F : 35.0F;
                     this.smoothedYaw = RotationUtil.approachAngle(this.smoothedYaw, this.targetYaw, var99);
                     var79 = RotationUtil.quantizeToMouseStep(this.smoothedYaw);
                  }
               }

               if (this.shouldRandomizeRotation()) {
                  float var88 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw - Client.silentRotationHandler.amountArray[0]);
                  var79 = Client.silentRotationHandler.amountArray[0] + var88 * RandomUtil.randomFloat(0.98F, 0.99F);
                  var83 = RotationUtil.quantizeToMouseStep(RandomUtil.randomFloat(30.0F, 89.0F));
                  if (this.modeSetting.getText_2().equalsIgnoreCase("Accurate")) {
                     var83 = 20.0F + RandomUtils.nextFloat(20.0F, 50.0F);
                  }

                  this.rotationTicks = 3;
                  this.smoothedYaw = mc.thePlayer.rotationYaw;
                  this.towerRotationActive = true;
               }

               Client.silentRotationHandler.setRotation(new float[]{var79, var83});
            }

            boolean var80 = this.isKeepYDescending();
            boolean var84 = false;
            if (var67 != null && var72 != null && this.rotationTicks <= 1 && !var80) {
               var84 = this.isBlockPos(var67.getBlockPos(), var67.getFacing(), var72);
               if ((Boolean)this.multiPlace.getValue()) {
                  for (int var89 = 0; var89 < 3; var89++) {
                     var67 = this.getBlockPositionFace();
                     if (var67 == null) {
                        break;
                     }

                     MovingObjectPosition var93 = RotationUtil.computeMovingObjectPosition(
                        this.targetYaw, this.targetPitch, mc.playerController.getBlockReachDistance(), 1.0F
                     );
                     if (var93 != null
                        && var93.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK
                        && var93.getBlockPos().equals(var67.getBlockPos())
                        && var93.sideHit == var67.getFacing()) {
                        this.isBlockPos(var67.getBlockPos(), var67.getFacing(), var93.hitVec);
                     } else {
                        var72 = BlockUtils.computeVec3(var67.getBlockPos(), var67.getFacing());
                        double var100 = var72.xCoord - mc.thePlayer.posX;
                        double var105 = var72.yCoord - mc.thePlayer.posY - mc.thePlayer.getEyeHeight();
                        double var108 = var72.zCoord - mc.thePlayer.posZ;
                        float[] var110 = RotationUtil.computeAmountArray(
                           var100, var105, var108, Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1]
                        );
                        if (!(Math.abs(var110[0] - this.targetYaw) < 120.0F) || !(Math.abs(var110[1] - this.targetPitch) < 60.0F)) {
                           break;
                        }

                        var93 = RotationUtil.computeMovingObjectPosition(var110[0], var110[1], mc.playerController.getBlockReachDistance(), 1.0F);
                        if (var93 == null
                           || var93.typeOfHit != MovingObjectPosition$MovingObjectType.BLOCK
                           || !var93.getBlockPos().equals(var67.getBlockPos())
                           || var93.sideHit != var67.getFacing()) {
                           break;
                        }

                        this.isBlockPos(var67.getBlockPos(), var67.getFacing(), var93.hitVec);
                     }
                  }
               }
            }

            if (this.facing != null) {
               if (this.rotationTicks <= 1) {
                  int var90 = MathHelper.floorDouble(mc.thePlayer.posX);
                  int var95 = MathHelper.floorDouble(mc.thePlayer.posY);
                  int var101 = MathHelper.floorDouble(mc.thePlayer.posZ);
                  BlockPos var103 = new BlockPos(var90, var95 - 1, var101);
                  var72 = BlockUtils.computeVec3(var103, this.facing, this.targetYaw, this.targetPitch);
                  this.isBlockPos(var103, this.facing, var72);
               }

               this.facing = null;
            } else if (var80) {
               this.atKeepYTop = true;
               var67 = this.getBlockPositionFace();
               if (var67 != null && this.rotationTicks <= 2) {
                  var72 = BlockUtils.computeVec3(var67.getBlockPos(), var67.getFacing(), this.targetYaw, this.targetPitch);
                  if (!var84) {
                     if (this.modeSetting_3.getText_2().equalsIgnoreCase("Hypixel") && !this.hypixelTowerToggle) {
                        return;
                     }

                     this.isBlockPos(var67.getBlockPos(), var67.getFacing(), var72);
                  }
               }
            }
         }

         if (!mc.thePlayer.isCollidedHorizontally
            && mc.thePlayer.hurtTime <= 5
            && !mc.thePlayer.isPotionActive(Potion.jump)
            && mc.gameSettings.keyBindJump.isKeyDown()
            && this.isHoldingBlock()
            && this.modeSetting_2.getText_2().equals("Hypixel")
            && MoveHelperUtil.getHorizontalSpeed() <= 0.02) {
            if (mc.thePlayer.onGround) {
               mc.thePlayer.motionY = 0.42F;
            } else if (mc.thePlayer.motionY <= 0.0 && mc.thePlayer.motionY >= -0.09) {
               mc.thePlayer.motionY = -0.38;
            }
         }
      }

      if (var1 instanceof BooleanEvent var47
         && (Boolean)this.safewalk.getValue()
         && mc.thePlayer.onGround
         && mc.thePlayer.motionY <= 0.0
         && CombatUtil.matches(mc.thePlayer.motionX, mc.thePlayer.motionZ, -1.0)) {
         var47.setValue(true);
      }

      if (var1 instanceof BooleanValueEvent var48 && var48.isValue() && this.shouldResetSprint()) {
         mc.thePlayer.setSprinting(false);
      }

      if (var1 instanceof StrafeEvent var49 && this.isEnabled()) {
         if (!mc.thePlayer.isCollidedHorizontally
            && mc.thePlayer.hurtTime <= 5
            && !mc.thePlayer.isPotionActive(Potion.jump)
            && mc.gameSettings.keyBindJump.isKeyDown()
            && this.isHoldingBlock()) {
            int var52 = (int)(mc.thePlayer.posY % 1.0 * 100.0);
            switch (this.modeSetting_2.getText_2()) {
               case "Vanilla":
                  switch (this.towerState) {
                     case 0:
                        if (mc.thePlayer.onGround) {
                           this.towerState = 1;
                           mc.thePlayer.motionY = -0.0784000015258789;
                        }

                        return;
                     case 1:
                        if (var52 == 0 && CombatUtil.hasBlockBelow()) {
                           this.keepYLevel = MathHelper.floorDouble(mc.thePlayer.posY);
                           this.towerState = 2;
                           mc.thePlayer.motionY = 0.42F;
                           if (MoveHelperUtil.hasMovementInput()) {
                              MoveHelperUtil.setMotion(MoveHelperUtil.getHorizontalSpeed(), (float)MoveHelperUtil.getMovementYaw());
                           } else {
                              MoveHelperUtil.setMotion(0.0);
                              var49.setAmount_2(0.0F);
                              var49.setAmount(0.0F);
                           }

                           return;
                        }

                        this.towerState = 0;
                        return;
                     case 2:
                        this.towerState = 3;
                        mc.thePlayer.motionY = 0.75 - mc.thePlayer.posY % 1.0;
                        return;
                     case 3:
                        this.towerState = 1;
                        mc.thePlayer.motionY = 1.0 - mc.thePlayer.posY % 1.0;
                        return;
                     default:
                        this.towerState = 0;
                        return;
                  }
               case "Extra":
                  switch (this.towerState) {
                     case 0:
                        if (mc.thePlayer.onGround) {
                           this.towerState = 1;
                           mc.thePlayer.motionY = -0.0784000015258789;
                        }

                        return;
                     case 1:
                        if (var52 == 0 && CombatUtil.hasBlockBelow()) {
                           this.keepYLevel = MathHelper.floorDouble(mc.thePlayer.posY);
                           if (!MoveHelperUtil.hasMovementInput()) {
                              this.towerCounter = 2;
                              MoveHelperUtil.setMotion(0.0);
                              var49.setAmount_2(0.0F);
                              var49.setAmount(0.0F);
                              EnumFacing var60 = this.computeEnumFacing(MathHelper.wrapAngleTo180_float(this.targetYaw - 180.0F));
                              double var63 = this.getDoubleForEnumFacing(var60);
                              if (var63 > 0.1) {
                                 if (mc.thePlayer.onGround) {
                                    Vec3i var70 = var60.getDirectionVec();
                                    double var76 = Math.min(this.getExtraOffset(), var63 - 0.05);
                                    double var85 = RandomUtil.randomDouble(0.02, 0.03);
                                    AxisAlignedBB var96 = mc.thePlayer
                                       .getEntityBoundingBox()
                                       .offset(var70.getX() * (var76 - var85), 0.0, var70.getZ() * (var76 - var85));
                                    if (mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var96).isEmpty()) {
                                       mc.thePlayer.motionY = -0.0784000015258789;
                                       mc.thePlayer
                                          .setPosition(var96.minX + (var96.maxX - var96.minX) / 2.0, var96.minY, var96.minZ + (var96.maxZ - var96.minZ) / 2.0);
                                    }

                                    return;
                                 }
                              } else {
                                 this.towerState = 2;
                                 this.facing = var60;
                                 mc.thePlayer.motionY = 0.42F;
                              }

                              return;
                           }

                           this.towerState = 2;
                           this.towerCounter++;
                           mc.thePlayer.motionY = 0.42F;
                           MoveHelperUtil.setMotion(MoveHelperUtil.getHorizontalSpeed(), (float)MoveHelperUtil.getStrafeYawRadians());
                           return;
                        }

                        this.towerState = 0;
                        this.towerCounter = 0;
                        return;
                     case 2:
                        this.towerState = 3;
                        mc.thePlayer.motionY = mc.thePlayer.motionY - RandomUtil.randomDouble(0.00101, 0.00109);
                        return;
                     case 3:
                        if (this.towerCounter >= 4) {
                           this.towerState = 4;
                           this.towerCounter = 0;
                        } else {
                           this.towerState = 1;
                           mc.thePlayer.motionY = 1.0 - mc.thePlayer.posY % 1.0;
                        }

                        return;
                     case 4:
                        this.towerState = 5;
                        return;
                     case 5:
                        if (!CombatUtil.hasBlockBelow()) {
                           this.towerState = 0;
                        } else {
                           this.towerState = 1;
                           mc.thePlayer.motionY -= 0.08;
                           mc.thePlayer.motionY *= 0.98F;
                           mc.thePlayer.motionY -= 0.08;
                           mc.thePlayer.motionY *= 0.98F;
                        }

                        return;
                     default:
                        this.towerState = 0;
                        this.towerCounter = 0;
                        return;
                  }
               case "ONCP":
                  if (!CombatUtil.isMoving()) {
                     switch (this.towerState) {
                        case 0:
                           if (mc.thePlayer.onGround) {
                              this.towerState = 1;
                              mc.thePlayer.motionY = -0.0784000015258789;
                           }
                           break;
                        case 1:
                           MoveHelperUtil.setMotion(0.0);
                           var49.setAmount_2(0.0F);
                           var49.setAmount(0.0F);
                           if (var52 == 0 && CombatUtil.hasBlockBelow()) {
                              this.keepYLevel = MathHelper.floorDouble(mc.thePlayer.posY);
                              this.towerState = 2;
                              mc.thePlayer.motionY = 0.42F;
                              break;
                           }

                           this.towerState = 0;
                           break;
                        case 2:
                           this.towerState = 3;
                           mc.thePlayer.motionY = 0.75 - mc.thePlayer.posY % 1.0;
                           break;
                        case 3:
                           this.towerState = 1;
                           mc.thePlayer.motionY = 1.0 - mc.thePlayer.posY % 1.0;
                           break;
                        default:
                           this.towerState = 0;
                     }

                     if (this.timer.matches(600L)) {
                        mc.timer.timerSpeed = 2.23F + (float)(0.223F * Math.random());
                        this.timer.reset();
                     }

                     if (this.timer.matches(500L)) {
                        mc.timer.timerSpeed = 1.0F;
                        this.timer.reset();
                     }
                  }
                  break;
               default:
                  this.towerResetTicks = 0;
                  this.towerState = 0;
                  this.towerCounter = 0;
            }
         } else {
            this.towerResetTicks = 0;
            this.towerState = 0;
            this.towerCounter = 0;
         }

         if (this.shouldJump()) {
            mc.thePlayer.jump();
         }
      }

      if (var1 instanceof RotationEvent && this.shouldLockRotation()) {
         var1.setCancelled(true);
      }
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer != null) {
         this.originalSlot = mc.thePlayer.inventory.currentItem;
      } else {
         this.originalSlot = -1;
      }

      this.heldStackSize = -1;
      this.rotationTicks = 3;
      this.targetYaw = -180.0F;
      this.targetPitch = 0.0F;
      this.hasRotationTarget = false;
      this.towerResetTicks = 0;
      this.towerState = 0;
      this.towerCounter = 0;
      this.towerRotationActive = false;
      if (this.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel") || this.modeSetting_3.getText_2().equalsIgnoreCase("Hypixel")) {
         this.towerRotationActive = true;
      }

      this.keepYLevel = MathHelper.floorDouble(mc.thePlayer.posY);
      this.keepYTicks = 0;
      this.groundTicks = 0;
      this.airTicks = 0;
      this.smoothYaw = 0.0F;
      this.smoothPitch = 0.0F;
      this.smoothedYaw = 0.0F;
      this.barProgress = 0.0F;
      this.displayedBarProgress = 0.0F;
      this.maxBlockCount = mc.thePlayer != null ? this.getTotalBlocks() : 0;
      mc.timer.timerSpeed = 1.0F;
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null && this.originalSlot != -1) {
         mc.thePlayer.inventory.currentItem = this.originalSlot;
      }

      this.groundTicks = 0;
      this.airTicks = 0;
      this.smoothYaw = 0.0F;
      this.smoothPitch = 0.0F;
      mc.timer.timerSpeed = 1.0F;
      this.hypixelTowerToggle = false;
      this.barProgress = 0.0F;
      this.displayedBarProgress = 0.0F;
      this.maxBlockCount = 0;
   }

   public static int scaleAlpha(int var0, float var1) {
      int var2 = var0 >> 24 & 0xFF;
      int var3 = Math.round(var2 * var1);
      return var0 & 16777215 | var3 << 24;
   }

   public float getRotationStep() {
      if (Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
         switch (this.modeSetting_2.getText_2()) {
            case "Hypixel":
               switch (this.rotationTicks) {
                  case 0:
                     return RandomUtil.randomFloat(30.0F, 35.0F);
                  case 1:
                     return RandomUtil.randomFloat(30.0F, 35.0F);
                  case 2:
                     return RandomUtil.randomFloat(90.0F, 95.0F);
               }
         }
      } else {
         switch (this.modeSetting_3.getText_2()) {
            case "Hypixel":
               switch (this.rotationTicks) {
                  case 0:
                     return RandomUtil.randomFloat(30.0F, 35.0F);
                  case 1:
                     return RandomUtil.randomFloat(30.0F, 35.0F);
                  case 2:
                     return RandomUtil.randomFloat(90.0F, 95.0F);
               }
         }
      }

      return this.rotationTicks >= 2
         ? RandomUtil.randomFloat(((Number)this.firstRotate.getValue()).floatValue(), ((Number)this.firstRotate.getValue()).floatValue() + 5.0F)
         : RandomUtil.randomFloat(30.0F, 35.0F);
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

   public float wrapAngle(float var1) {
      while (var1 > 180.0F) {
         var1 -= 360.0F;
      }

      while (var1 < -180.0F) {
         var1 += 360.0F;
      }

      return var1;
   }

   public boolean shouldRandomizeRotation() {
      boolean var1 = this.modeSetting_3.getText_2().equalsIgnoreCase("Telly")
         || this.modeSetting_3.getText_2().equalsIgnoreCase("Hypixel")
         || this.modeSetting_3.getText_2().equalsIgnoreCase("Test");
      boolean var2 = this.modeSetting_2.getText_2().equalsIgnoreCase("Telly")
         || this.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel")
         || this.modeSetting_2.getText_2().equalsIgnoreCase("Test");
      if (!this.isForwardPressed() || CombatUtil.hasBlockAbove()) {
         return false;
      } else {
         return mc.thePlayer.isPotionActive(Potion.jump)
            ? false
            : this.groundTicks >= ((Number)this.stopticks.getValue()).intValue() + 1
               && (var1 && this.keepYTicks > 0 || var2 && mc.gameSettings.keyBindJump.isKeyDown());
      }
   }

   public boolean shouldResetSprint() {
      if (this.shouldRandomizeRotation()) {
         return false;
      }

      boolean var1 = this.modeSetting_3.getText_2().equalsIgnoreCase("Vanilla") || this.modeSetting_3.getText_2().equalsIgnoreCase("Extra");
      return (!var1 || this.keepYTicks <= 0) && this.sprint.getText_2().equalsIgnoreCase("None");
   }

   public EnumFacing computeEnumFacing(BlockPos var1, BlockPos var2) {
      double var4 = 0.0;
      EnumFacing var6 = null;

      for (EnumFacing var10 : EnumFacing.VALUES) {
         if (var10 != EnumFacing.DOWN) {
            BlockPos var11 = var1.offset(var10);
            if (var11.getY() <= var2.getY()) {
               double var12 = var11.distanceSqToCenter(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5);
               if (var6 == null || var12 < var4 || var12 == var4 && var10 == EnumFacing.UP) {
                  var4 = var12;
                  var6 = var10;
               }
            }
         }
      }

      return var6;
   }

   public BlockPositionFace getBlockPositionFace() {
      int var2 = MathHelper.floorDouble(mc.thePlayer.posY);
      BlockPos var3 = new BlockPos(
         MathHelper.floorDouble(mc.thePlayer.posX),
         (this.keepYTicks != 0 && !this.atKeepYTop ? Math.min(var2, this.keepYLevel) : var2) - 1,
         MathHelper.floorDouble(mc.thePlayer.posZ)
      );
      if (!BlockUtils.isBlockPos(var3)) {
         return null;
      }

      ArrayList var4 = new ArrayList();

      for (int var5 = -4; var5 <= 4; var5++) {
         for (int var6 = -4; var6 <= 0; var6++) {
            for (int var7 = -4; var7 <= 4; var7++) {
               BlockPos var8 = var3.add(var5, var6, var7);
               if (!BlockUtils.isBlockPos(var8)
                  && !BlockUtils.isBlockPos_2(var8)
                  && !(mc.thePlayer.getDistance(var8.getX() + 0.5, var8.getY() + 0.5, var8.getZ() + 0.5) > mc.playerController.getBlockReachDistance())
                  && (this.keepYTicks == 0 || this.atKeepYTop || var8.getY() < this.keepYLevel)) {
                  for (EnumFacing var12 : EnumFacing.VALUES) {
                     if (var12 != EnumFacing.DOWN) {
                        BlockPos var13 = var8.offset(var12);
                        if (BlockUtils.isBlockPos(var13)) {
                           var4.add(var8);
                        }
                     }
                  }
               }
            }
         }
      }

      if (var4.isEmpty()) {
         return null;
      }

      var4.sort(Comparator.comparingDouble((java.lang.Object p0) -> Scaffold.lambda$getBlockData$0((net.minecraft.util.BlockPos)null, ((net.minecraft.util.BlockPos) p0))));
      BlockPos var14 = (BlockPos)var4.get(0);
      EnumFacing var15 = this.computeEnumFacing(var14, var3);
      return var15 == null ? null : new BlockPositionFace(var14, var15);
   }

   public boolean canPlaceBlocks() {
      BedFucker var1 = (BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class);
      if (!var1.isEnabled() || !var1.isTargeting() && !var1.isBreaking()) {
         LongJump var2 = (LongJump)Client.getModuleManager().getObjectForClass(LongJump.class);
         return !var2.isEnabled();
      } else {
         return false;
      }
   }

   public boolean isForwardPressed() {
      return KeyboardUtil.matches(mc.gameSettings.keyBindForward.getKeyCode());
   }

   public boolean isBlockPos(BlockPos var1, EnumFacing var2, Vec3 var3) {
      if (this.isHoldingBlock()
         && this.heldStackSize > 0
         && mc.playerController.processRightClickBlockMainHand(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem(), var1, var2, var3)) {
         if (mc.playerController.getCurrentGameType() != WorldSettings$GameType.CREATIVE) {
            this.heldStackSize--;
         }

         if ((Boolean)this.swing.getValue()) {
            mc.thePlayer.swingItem();
         } else {
            PacketUtil.processPacket_2(new C0APacketAnimation());
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isHoldingBlock() {
      return BlockUtils.isItemStack(mc.thePlayer.getHeldItem());
   }

   public EnumFacing computeEnumFacing(float var1) {
      if (var1 < -135.0F || var1 > 135.0F) {
         return EnumFacing.NORTH;
      } else if (var1 < -45.0F) {
         return EnumFacing.EAST;
      } else {
         return var1 < 45.0F ? EnumFacing.SOUTH : EnumFacing.WEST;
      }
   }

   public double getDoubleForEnumFacing(EnumFacing var1) {
      switch (DirectionSwitchTable.valueArray[var1.ordinal()]) {
         case 1:
            return mc.thePlayer.posZ - Math.floor(mc.thePlayer.posZ);
         case 2:
            return Math.ceil(mc.thePlayer.posX) - mc.thePlayer.posX;
         case 3:
            return Math.ceil(mc.thePlayer.posZ) - mc.thePlayer.posZ;
         case 4:
         default:
            return mc.thePlayer.posX - Math.floor(mc.thePlayer.posX);
      }
   }

   public double getExtraOffset() {
      return 0.2155 - RandomUtil.randomDouble(1.0E-4, 9.0E-4);
   }

   public boolean matches(float var1) {
      float var2 = Math.abs(var1 % 90.0F);
      return var2 > 20.0F && var2 < 70.0F;
   }

   public float computeStrafeYaw(float var1, float var2, float var3) {
      TargetStrafe var4 = (TargetStrafe)((TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class)).getModule();
      if (var4.isEnabled() && !Float.isNaN(var4.getStrafeYaw(mc.thePlayer.rotationYaw, mc.thePlayer.motionY))) {
         return var4.getStrafeYaw(mc.thePlayer.rotationYaw, mc.thePlayer.motionY);
      }

      if (var2 < 0.0F) {
         var1 += 180.0F;
      }

      if (var3 != 0.0F) {
         float var5 = var2 == 0.0F ? 1.0F : 0.5F * Math.signum(var2);
         var1 += -90.0F * var5 * Math.signum(var3);
      }

      return MathHelper.wrapAngleTo180_float(var1);
   }

   public float getTargetYaw() {
      return this.computeStrafeYaw(mc.thePlayer.rotationYaw, MoveHelperUtil.getForwardKey(), MoveHelperUtil.getStrafeKey());
   }

   public int getOriginalSlot() {
      return this.originalSlot;
   }

   public boolean isKeepYDescending() {
      if (!this.modeSetting_3.getText_2().equalsIgnoreCase("Extra") && !this.modeSetting_3.getText_2().equalsIgnoreCase("Hypixel")) {
         return false;
      }

      if (this.keepYTicks <= 0 || mc.thePlayer.onGround) {
         return false;
      }

      if (mc.thePlayer.motionY > 0.0) {
         return false;
      }

      int var1 = MathHelper.floorDouble(mc.thePlayer.posY + mc.thePlayer.motionY);
      double var2 = mc.thePlayer.posY;
      return var1 <= this.keepYLevel + 1 && var2 > this.keepYLevel + 0.85 && var2 <= this.keepYLevel + 1.15;
   }

   public boolean shouldJump() {
      ChatOutput.getInstance().print(this.keepYTicks + " " + MoveHelperUtil.hasMovementInput());
      if (this.keepYTicks <= 0
         || !MoveHelperUtil.hasMovementInput()
         || ((Speed)Client.getModuleManager().getObjectForClass(Speed.class)).isEnabled()
         || Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
         return false;
      } else {
         return mc.thePlayer.isPotionActive(Potion.jump) ? false : this.groundTicks >= ((Number)this.stopticks.getValue()).intValue() + 1;
      }
   }

   public boolean shouldLockRotation() {
      if (!Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())
         || !this.isForwardPressed()
         || !this.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel")) {
         return false;
      } else {
         return mc.thePlayer.isPotionActive(Potion.jump) ? false : this.groundTicks < ((Number)this.stopticks.getValue()).intValue() + 1;
      }
   }

   public static double lambda$getBlockData$0(BlockPos var0, BlockPos var1) {
      return var1.distanceSqToCenter(var0.getX() + 0.5, var0.getY() + 0.5, var0.getZ() + 0.5);
   }
}
