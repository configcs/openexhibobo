package client.module.player;

import client.event.BlockPlaceEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MouseEvent;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.event.RenderWorldEvent;
import client.event.UpdateEvent;
import client.event.WorldLoadEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.AutoBlockIn;
import client.network.PacketUtil;
import client.util.BlockPlacementTarget;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.util.Timer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBed$EnumPartType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class BedFucker extends Module {
   public final ModeSetting breakMode = new ModeSetting("mode", "NORMAL", new String[]{"NORMAL", "SWAP"});
   public final Setting range = new Setting("RANGE", (double)4.5F, "How close to start breaking the bed.", 0.1, (double)3.0F, (double)6.0F);
   public final Setting speed = new Setting("SPEED", 0, "Break speed percentage (higher = faster).", (double)1.0F, (double)0.0F, (double)100.0F);
   public final Setting groundSpoof = new Setting("GROUND-SPOOF", false, "Ground spoof progress calculation.");
   public Setting whitelist = new Setting("WHITELIST", true, "Whitelist teams bed.");
   public final Setting surroundings = new Setting("SURROUNDINGS", true, "Try breaking surrounding blocks.");
   public final Setting toolCheck = new Setting("TOOL-CHECK", true, "Require proper tool (pickaxe) on hard blocks.");
   public final Setting swing = new Setting("SWING", true, "Show hand animation.");
   public final Setting showTarget = new Setting("show-target", true, "Show breaking progress and current break block.");
   public final Timer timer = new Timer();
   BlockPos blockPos = null;
   public int breakStage = 0;
   public int digTicks = 0;
   public float breakProgress = 0.0F;
   public boolean targetIsBed = false;
   public int previousSlot = -1;
   public boolean targetActive = false;
   public boolean isDigging = false;
   public Vec3 vec3 = null;
   public EnumFacing facing;
   public final ArrayList arrayList;
   public boolean whitelistPending;
   public final ScheduledExecutorService scheduledExecutorService;
   public final SmoothTransition smoothTransition;
   public float barProgress;
   public float displayedBarProgress;
   public static final float BAR_WIDTH = 120.0F;
   public static final float BAR_HEIGHT = 2.0F;
   public static final float BAR_Y_OFFSET = 14.0F;
   public static final float BAR_TEXT_Y_OFFSET = 3.0F;
   public static final long RETRY_DELAY = 500L;

   public BedFucker(ModuleInfo var1) {
      super(var1);
      this.facing = EnumFacing.UP;
      this.arrayList = new ArrayList();
      this.whitelistPending = false;
      this.scheduledExecutorService = Executors.newScheduledThreadPool(1);
      this.smoothTransition = new SmoothTransition(0.0F);
      this.barProgress = 0.0F;
      this.displayedBarProgress = 0.0F;
      this.registerSettings(new Setting[]{this.whitelist, this.range, this.speed, this.groundSpoof, this.surroundings, this.toolCheck, this.swing});
      this.isSetting(new Setting("MODE", this.breakMode, "NORMAL or SWAP breaking mode."));
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class, GameTickEvent.class, MovementInputEvent.class, PacketEvent.class, Render3DEvent.class, RenderGuiEvent.class, WorldLoadEvent.class, UpdateEvent.class, BlockPlaceEvent.class, RenderWorldEvent.class, MouseEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof WorldLoadEvent) {
            this.whitelistPending = false;
            this.resetTarget();
            this.restoreSlot();
         } else if (var1 instanceof GameTickEvent) {
            GameTickEvent var28 = (GameTickEvent)var1;
            if (var28.isPreTick()) {
               if (this.blockPos != null) {
                  if (!mc.theWorld.isAirBlock(this.blockPos) && CombatUtil.isBlockPos(this.blockPos, ((Number)this.range.getValue()).doubleValue())) {
                     if (!this.targetIsBed) {
                        BlockPlacementTarget var31 = this.getBlockPlacementTarget();
                        if (var31 != null && mc.theWorld.getBlockState(var31.blockPos).getBlock() instanceof BlockBed) {
                           this.resetTarget();
                        }
                     }
                  } else {
                     this.restoreSlot();
                     this.resetTarget();
                  }
               }

               if (this.blockPos != null) {
                  IBlockState var32 = mc.theWorld.getBlockState(this.blockPos);
                  int var36 = this.getIntForBlockPos(this.blockPos);
                  if (this.breakMode.getText_2().equalsIgnoreCase("NORMAL") && this.previousSlot == -1) {
                     this.previousSlot = mc.thePlayer.inventory.currentItem;
                     mc.thePlayer.inventory.currentItem = var36;
                     this.syncCurrentSlot();
                  }

                  switch (this.breakStage) {
                     case 0:
                        if (!mc.thePlayer.isUsingItem()) {
                           this.swingHand();
                           PacketUtil.processPacket_2(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.START_DESTROY_BLOCK, this.blockPos, this.facing));
                           this.swingHand();
                           mc.effectRenderer.addBlockHitEffects(this.blockPos, this.facing);
                           this.breakStage = 1;
                        }
                        break;
                     case 1:
                        if (this.breakMode.getText_2().equalsIgnoreCase("SWAP")) {
                           this.targetActive = false;
                        }

                        this.isDigging = true;
                        ++this.digTicks;
                        this.breakProgress += this.computeBlockProgress(var32, this.blockPos, var36, mc.thePlayer.onGround);
                        IBlockState var38 = mc.theWorld.getBlockState(this.blockPos);
                        boolean var40 = mc.thePlayer.onGround && (Boolean)this.groundSpoof.getValue();
                        float var41 = 1.0F - 0.3F * (((Number)this.speed.getValue()).floatValue() / 100.0F);
                        float var42 = (float)this.digTicks * this.computeBlockProgress(var38, this.blockPos, var36, var40);
                        mc.effectRenderer.addBlockHitEffects(this.blockPos, this.facing);
                        if (this.breakProgress >= var41 || var42 >= var41) {
                           if (this.breakMode.getText_2().equalsIgnoreCase("SWAP")) {
                              this.targetActive = true;
                              this.previousSlot = mc.thePlayer.inventory.currentItem;
                              mc.thePlayer.inventory.currentItem = var36;
                              this.syncCurrentSlot();
                              if (mc.thePlayer.isUsingItem()) {
                                 this.previousSlot = mc.thePlayer.inventory.currentItem;
                                 mc.thePlayer.inventory.currentItem = (mc.thePlayer.inventory.currentItem + 1) % 9;
                                 this.syncCurrentSlot();
                              }
                           }

                           this.isDigging = false;
                           PacketUtil.processPacket_2(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.STOP_DESTROY_BLOCK, this.blockPos, this.facing));
                           this.swingHand();
                           Block var43 = mc.theWorld.getBlockState(this.blockPos).getBlock();
                           if (var43.getMaterial() != Material.air) {
                              mc.theWorld.playAuxSFX(2001, this.blockPos, Block.getStateId(mc.theWorld.getBlockState(this.blockPos)));
                              mc.theWorld.setBlockToAir(this.blockPos);
                           }

                           if (var43 instanceof BlockBed) {
                              this.timer.reset();
                           }

                           this.breakStage = 2;
                        }
                        break;
                     case 2:
                        this.restoreSlot();
                        this.resetTarget();
                  }

                  if (this.blockPos != null) {
                     return;
                  }
               }

               if (mc.thePlayer.capabilities.allowEdit && this.timer.matches_3(RETRY_DELAY)) {
                  BlockPlacementTarget var33 = this.getBlockPlacementTarget();
                  this.blockPos = var33 == null ? null : var33.blockPos;
                  this.vec3 = var33 == null ? null : var33.vec3;
                  this.facing = var33 == null ? EnumFacing.UP : var33.facing;
                  this.breakStage = 0;
                  this.digTicks = 0;
                  this.breakProgress = 0.0F;
                  this.targetIsBed = this.blockPos != null && mc.theWorld.getBlockState(this.blockPos).getBlock() instanceof BlockBed;
                  this.restoreSlot();
                  if (this.blockPos != null) {
                     this.targetActive = true;
                  }
               }
            } else if (this.isBreaking() && !Client.packetActionTracker.usedEntity && !Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock && !Client.packetActionTracker.swungArm) {
               this.swingHand();
            }

         } else {
            if (var1 instanceof MotionUpdateEvent) {
               MotionUpdateEvent var3 = (MotionUpdateEvent)var1;
               if (var3.isPre()) {
                  AutoBlockIn var4 = (AutoBlockIn)((AutoBlockIn)Client.getModuleManager().getObjectForClass(AutoBlockIn.class)).getModule();
                  if (var4.isEnabled()) {
                     return;
                  }

                  if (this.isTargeting()) {
                     EnumFacing var5 = this.facing == null ? this.getEnumFacingForBlockPos(this.blockPos) : this.facing;
                     Vec3 var6 = this.vec3 != null ? this.vec3 : this.computeVec3(this.blockPos, var5);
                     float[] var7 = this.computeAmountArray(var6.xCoord - mc.thePlayer.posX, var6.yCoord - mc.thePlayer.posY - (double)mc.thePlayer.getEyeHeight(), var6.zCoord - mc.thePlayer.posZ);
                     if (mc.theWorld.getBlockState(this.blockPos).getBlock() instanceof BlockBed) {
                        var7 = this.computeAmountArray(var6.xCoord - mc.thePlayer.posX, var6.yCoord - mc.thePlayer.posY - (double)mc.thePlayer.getEyeHeight(), var6.zCoord - mc.thePlayer.posZ);
                     }

                     Client.silentRotationHandler.setRotation(new float[]{var7[0], var7[1]});
                  }
               }
            }

            if (var1 instanceof Render3DEvent) {
               if (this.blockPos != null && !mc.theWorld.isAirBlock(this.blockPos) && (Boolean)this.showTarget.getValue()) {
                  IBlockState var27 = mc.theWorld.getBlockState(this.blockPos);
                  Block var30 = var27.getBlock();
                  AxisAlignedBB var35 = var30.getSelectedBoundingBox(mc.theWorld, this.blockPos);
                  RenderUtil.begin3D();
                  this.renderBox(var35.minX, var35.minY, var35.minZ, var35.maxX, var35.maxY, var35.maxZ, (double)100.0F, (double)255.0F, (double)100.0F);
                  RenderUtil.end3D();
               }

            } else if (var1 instanceof RenderGuiEvent) {
               if ((Boolean)this.showTarget.getValue()) {
                  ScaledResolution var26 = new ScaledResolution(mc);
                  TTFFontRenderer var29 = Client.tTFFontRendererArray[2];
                  boolean var34 = this.blockPos != null && !mc.theWorld.isAirBlock(this.blockPos);
                  if (var34) {
                     this.smoothTransition.update(255.0F, 30);
                  } else {
                     this.smoothTransition.update(0.0F, 30);
                  }

                  float var37 = this.smoothTransition.getNormalizedValue();
                  if (var37 <= 0.0F) {
                     this.barProgress = 0.0F;
                     this.displayedBarProgress = 0.0F;
                  } else {
                     float var39 = MathHelper.clamp_float(this.getBreakFraction(), 0.0F, 1.0F);
                     float var8 = 120.0F * var39;
                     this.barProgress += (var8 - this.barProgress) * 0.18F;
                     if (this.displayedBarProgress <= 0.0F) {
                        this.displayedBarProgress = this.barProgress;
                     }

                     this.displayedBarProgress += (this.barProgress - this.displayedBarProgress) * 0.06F;
                     this.displayedBarProgress = MathHelper.clamp_float(this.displayedBarProgress, 0.0F, 120.0F);
                     float var9 = (float)var26.getScaledWidth() / 2.0F;
                     float var10 = (float)var26.getScaledHeight() / 2.0F;
                     float var11 = var9 - 60.0F;
                     float var12 = var10 + 14.0F;
                     int var13 = ColorPalette.colorRGBA_7.toArgb();
                     Color var14 = new Color(var13, true);
                     Color var15 = var14.darker();
                     int var16 = scaleAlpha(-1442840576, var37);
                     int var17 = scaleAlpha(1442840575, var37);
                     int var18 = scaleAlpha(var14.getRGB(), var37);
                     int var19 = scaleAlpha(var15.getRGB(), var37);
                     int var20 = scaleAlpha(-1, var37);
                     GlStateManager.pushMatrix();
                     GlStateManager.enableBlend();
                     GlStateManager.blendFunc(770, 771);
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderUtil.drawBorderedRect((double)(var11 - 1.0F), (double)(var12 - 1.0F), (double)(var11 + 120.0F + 1.0F), (double)(var12 + 2.0F + 1.0F), (double)0.5F, var17, var16);
                     RenderUtil.drawRectImmediate((double)var11, (double)var12, (double)(var11 + 120.0F), (double)(var12 + 2.0F), var16);
                     if (this.displayedBarProgress > this.barProgress) {
                        RenderUtil.drawRectImmediate((double)var11, (double)var12, (double)(var11 + this.displayedBarProgress), (double)(var12 + 2.0F), var19);
                     }

                     if (this.barProgress > 0.0F) {
                        RenderUtil.drawRectImmediate((double)var11, (double)var12, (double)(var11 + this.barProgress), (double)(var12 + 2.0F), var18);
                     }

                     String var21 = Math.round(var39 * 100.0F) + "%";
                     float var22 = var29.getStringWidth(var21);
                     float var23 = var29.getStringHeight(var21);
                     float var24 = var9 - var22 / 2.0F;
                     float var25 = var12 - 3.0F - var23;
                     var29.drawString(var21, (double)(var24 + 0.5F), (double)(var25 + 0.5F), scaleAlpha(-16777216, var37 * 0.6F));
                     var29.drawString(var21, (double)var24, (double)var25, var20);
                     GlStateManager.disableBlend();
                     GlStateManager.popMatrix();
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  }
               }
            } else if (var1 instanceof UpdateEvent) {
               if (this.isTargeting() || this.blockPos != null && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                  var1.setCancelled(true);
               }

            } else if (var1 instanceof BlockPlaceEvent) {
               if (this.isTargeting()) {
                  var1.setCancelled(true);
               }

            } else if (!(var1 instanceof RenderWorldEvent)) {
               if (var1 instanceof MouseEvent && this.previousSlot != -1) {
                  var1.setCancelled(true);
               }

            } else {
               if (this.isTargeting() || this.blockPos != null && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                  var1.setCancelled(true);
               }

            }
         }
      }
   }

   public void onDisable() {
      this.resetTarget();
      this.restoreSlot();
   }

   public boolean isTargeting() {
      return this.blockPos != null && this.targetActive;
   }

   public boolean isBreaking() {
      return this.blockPos != null && this.isDigging;
   }

   public void resetTarget() {
      if (this.blockPos != null && mc.theWorld != null && mc.thePlayer != null) {
         mc.theWorld.sendBlockBreakProgress(mc.thePlayer.getEntityId(), this.blockPos, -1);
      }

      this.blockPos = null;
      this.breakStage = 0;
      this.digTicks = 0;
      this.breakProgress = 0.0F;
      this.targetIsBed = false;
      this.targetActive = false;
      this.isDigging = false;
      this.vec3 = null;
      this.facing = EnumFacing.UP;
   }

   public void restoreSlot() {
      if (this.previousSlot != -1 && mc.thePlayer != null) {
         mc.thePlayer.inventory.currentItem = this.previousSlot;
         this.syncCurrentSlot();
         this.previousSlot = -1;
      }

   }

   public void syncCurrentSlot() {
      PlayerControllerMP var1 = mc.playerController;
      if (var1 != null && mc.thePlayer != null) {
         int var2 = var1.currentPlayerItem;
         if (mc.thePlayer.inventory.currentItem != var2) {
            mc.thePlayer.stopUsingItem();
         }

         var1.syncCurrentPlayItem();
      }
   }

   public void swingHand() {
      if ((Boolean)this.swing.getValue()) {
         mc.thePlayer.swingItem();
      } else {
         PacketUtil.processPacket_2(new C0APacketAnimation());
      }

   }

   public float getBreakFraction() {
      if (this.blockPos == null) {
         return 0.0F;
      } else {
         float var1 = this.breakProgress;
         if ((Boolean)this.groundSpoof.getValue()) {
            IBlockState var2 = mc.theWorld.getBlockState(this.blockPos);
            int var3 = this.getIntForBlockPos(this.blockPos);
            var1 = (float)this.digTicks * this.computeBlockProgress(var2, this.blockPos, var3, true);
         }

         float var4 = 1.0F - 0.3F * (((Number)this.speed.getValue()).floatValue() / 100.0F);
         return var4 <= 0.0F ? 1.0F : Math.min(1.0F, var1 / var4);
      }
   }

   public boolean isBlock(Block var1, int var2) {
      if (var1.getMaterial().isToolNotRequired()) {
         return true;
      } else {
         ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
         return var3 != null && var3.canHarvestBlock(var1);
      }
   }

   public float computeBlockSpeed(IBlockState var1, int var2, boolean var3) {
      ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var2);
      Block var5 = var1.getBlock();
      float var6 = computeDigSpeed(var4, var5, false, var3);
      return var6;
   }

   public float computeBlockProgress(IBlockState var1, BlockPos var2, int var3, boolean var4) {
      Block var5 = var1.getBlock();
      float var6 = var5.getBlockHardness(mc.theWorld, var2);
      if (var6 < 0.0F) {
         return 0.0F;
      } else {
         float var7 = this.isBlock(var5, var3) ? 30.0F : 100.0F;
         return this.computeBlockSpeed(var1, var3, var4) / var6 / var7;
      }
   }

   public BlockPlacementTarget getBlockPlacementTarget() {
      return this.computeBlockPlacementTarget(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);
   }

   public BlockPlacementTarget computeBlockPlacementTarget(double var1, double var3, double var5) {
      List var8 = this.findBeds(var1, var3, var5, ((Number)this.range.getValue()).doubleValue() + (double)1.0F);
      if (var8.isEmpty()) {
         return null;
      } else {
         ArrayList var9 = new ArrayList();
         ArrayList var10 = new ArrayList();

         for(BlockPos[] var12 : client.util.DecompilerRuntime.<BlockPos[]>asIterable(var8)) {
            if (this.matches(var12)) {
               var9.add(var12);
            } else {
               var10.add(var12);
            }
         }

         Comparator var13 = Comparator.comparingDouble(this::computeBedDistance);
         var9.sort(var13);
         var10.sort(var13);
         BlockPlacementTarget var14 = this.getBlockPlacementTargetForList(var9);
         if (var14 != null) {
            return var14;
         } else {
            return this.getBlockPlacementTargetForList(var10);
         }
      }
   }

   public List findBeds(double var1, double var3, double var5, double var7) {
      ArrayList var10 = new ArrayList();
      HashSet var11 = new HashSet();
      int var12 = Math.max(1, (int)Math.ceil(var7));
      int var13 = MathHelper.floorDouble(var1);
      int var14 = MathHelper.floorDouble(var3);
      int var15 = MathHelper.floorDouble(var5);

      for(int var16 = var13 - var12; var16 <= var13 + var12; ++var16) {
         for(int var17 = var14 - var12; var17 <= var14 + var12; ++var17) {
            for(int var18 = var15 - var12; var18 <= var15 + var12; ++var18) {
               BlockPos var19 = new BlockPos(var16, var17, var18);
               if (!(Boolean)this.whitelist.getValue() || !this.arrayList.contains(var19)) {
                  BlockPos[] var20 = this.getBlockPosArrayForBlockPos(var19);
                  if (var20 != null && var11.add(var20[0]) && (CombatUtil.isBlockPos(var20[0], var1, var3, var5, var7) || CombatUtil.isBlockPos(var20[1], var1, var3, var5, var7))) {
                     var10.add(var20);
                  }
               }
            }
         }
      }

      return var10;
   }

   public BlockPlacementTarget getBlockPlacementTargetForList(List var1) {
      for(BlockPos[] var4 : client.util.DecompilerRuntime.<BlockPos[]>asIterable(var1)) {
         List var5 = this.findTargetsForBed(var4);
         if (!var5.isEmpty()) {
            BlockPlacementTarget var6 = null;
            double var7 = Double.POSITIVE_INFINITY;

            for(BlockPlacementTarget var10 : client.util.DecompilerRuntime.<BlockPlacementTarget>asIterable(var5)) {
               double var11 = this.computeTargetCost(var10);
               if (var11 < var7) {
                  var7 = var11;
                  var6 = var10;
               }
            }

            if (var6 != null) {
               return var6;
            }
         }
      }

      return null;
   }

   public List findTargetsForBed(BlockPos[] var1) {
      ArrayList var3 = new ArrayList();
      double var4 = ((Number)this.range.getValue()).doubleValue() * ((Number)this.range.getValue()).doubleValue();
      if ((Boolean)this.surroundings.getValue() && !this.matches(var1)) {
         HashSet var6 = new HashSet();

         for(BlockPos var10 : var1) {
            for(EnumFacing var12 : Arrays.asList(EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST)) {
               BlockPos var13 = var10.offset(var12);
               if (var6.add(var13)) {
                  Block var14 = mc.theWorld.getBlockState(var13).getBlock();
                  if (var14 != null && var14.getMaterial() != Material.air && !(var14 instanceof BlockBed) && !(var14.getBlockHardness(mc.theWorld, var13) < 0.0F) && (!(Boolean)this.toolCheck.getValue() || this.isBlock(var14))) {
                     this.addBlockTarget(var13, var4, var3);
                  }
               }
            }
         }

         return var3;
      } else {
         this.addBlockTarget(var1[0], var4, var3);
         this.addBlockTarget(var1[1], var4, var3);
         return var3;
      }
   }

   public void addBlockTarget(BlockPos var1, double var2, List var4) {
      IBlockState var5 = mc.theWorld.getBlockState(var1);
      Block var6 = var5.getBlock();
      if (var6 != null && var6.getMaterial() != Material.air) {
         if (!(var6.getBlockHardness(mc.theWorld, var1) < 0.0F)) {
            AxisAlignedBB var7 = this.computeAxisAlignedBB(var1, var5);
            if (var7 != null) {
               Vec3 var8 = mc.thePlayer.getPositionEyes(1.0F);
               Vec3 var9 = RotationUtil.computeVec3(var8, var7);
               if (!(var8.b(var9) > var2 + 0.001)) {
                  MovingObjectPosition var10 = var6.collisionRayTrace(mc.theWorld, var1, var8, var9.addVector((var9.xCoord - var8.xCoord) * 0.01, (var9.yCoord - var8.yCoord) * 0.01, (var9.zCoord - var8.zCoord) * 0.01));
                  EnumFacing var11 = this.computeEnumFacing(var1, var9);
                  if (var10 != null && var10.hitVec != null && var10.sideHit != null && var1.equals(var10.getBlockPos())) {
                     var9 = var10.hitVec;
                     var11 = var10.sideHit;
                  }

                  if (!(var6 instanceof BlockBed) || var11 != EnumFacing.DOWN) {
                     var4.add(new BlockPlacementTarget(var1, var9, var11));
                  }
               }
            }
         }
      }
   }

   public double computeTargetCost(BlockPlacementTarget var1) {
      IBlockState var2 = mc.theWorld.getBlockState(var1.blockPos);
      int var3 = this.getIntForBlockPos(var1.blockPos);
      float var4 = this.computeBlockProgress(var2, var1.blockPos, var3, true);
      if (var4 <= 0.0F) {
         return Double.POSITIVE_INFINITY;
      } else {
         double var5 = (double)1.0F / (double)var4;
         if (this.blockPos != null && this.blockPos.equals(var1.blockPos) && this.breakProgress > 0.02F) {
            var5 -= (double)this.breakProgress * (double)12.0F;
         }

         Vec3 var7 = mc.thePlayer.getPositionEyes(1.0F);
         var5 += var7.b(var1.vec3) * 0.002;
         return var5;
      }
   }

   public BlockPos[] getBlockPosArrayForBlockPos(BlockPos var1) {
      IBlockState var2 = mc.theWorld.getBlockState(var1);
      if (!(var2.getBlock() instanceof BlockBed)) {
         return null;
      } else {
         BlockBed$EnumPartType var3 = (BlockBed$EnumPartType)var2.getValue(BlockBed.PART);
         EnumFacing var4 = (EnumFacing)var2.getValue(BlockBed.FACING);
         BlockPos var5 = var3 == BlockBed$EnumPartType.FOOT ? var1 : var1.offset(var4.getOpposite());
         IBlockState var6 = mc.theWorld.getBlockState(var5);
         if (var6.getBlock() instanceof BlockBed && var6.getValue(BlockBed.PART) == BlockBed$EnumPartType.FOOT) {
            EnumFacing var7 = (EnumFacing)var6.getValue(BlockBed.FACING);
            BlockPos var8 = var5.offset(var7);
            IBlockState var9 = mc.theWorld.getBlockState(var8);
            if (var9.getBlock() instanceof BlockBed && var9.getValue(BlockBed.PART) == BlockBed$EnumPartType.HEAD) {
               return var9.getValue(BlockBed.FACING) != var7 ? null : new BlockPos[]{var5, var8};
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public boolean matches(BlockPos[] var1) {
      for(BlockPos var6 : var1) {
         for(EnumFacing var10 : EnumFacing.values()) {
            if (mc.theWorld.getBlockState(var6.offset(var10)).getBlock().getMaterial() == Material.air) {
               return true;
            }
         }
      }

      return false;
   }

   public double computeBedDistance(BlockPos[] var1) {
      Vec3 var2 = mc.thePlayer.getPositionEyes(1.0F);
      double var3 = ((double)var1[0].getX() + (double)var1[1].getX()) * (double)0.5F + (double)0.5F;
      double var5 = ((double)var1[0].getY() + (double)var1[1].getY()) * (double)0.5F + (double)0.5F;
      double var7 = ((double)var1[0].getZ() + (double)var1[1].getZ()) * (double)0.5F + (double)0.5F;
      return var2.b(new Vec3(var3, var5, var7));
   }

   public AxisAlignedBB computeAxisAlignedBB(BlockPos var1, IBlockState var2) {
      Block var3 = var2.getBlock();
      AxisAlignedBB var4 = var3.getSelectedBoundingBox(mc.theWorld, var1);
      return var4 != null ? var4 : new AxisAlignedBB((double)var1.getX() + var3.getBlockBoundsMinX(), (double)var1.getY() + var3.getBlockBoundsMinY(), (double)var1.getZ() + var3.getBlockBoundsMinZ(), (double)var1.getX() + var3.getBlockBoundsMaxX(), (double)var1.getY() + var3.getBlockBoundsMaxY(), (double)var1.getZ() + var3.getBlockBoundsMaxZ());
   }

   public EnumFacing computeEnumFacing(BlockPos var1, Vec3 var2) {
      double var3 = var2.xCoord - (double)var1.getX();
      double var5 = var2.yCoord - (double)var1.getY();
      double var7 = var2.zCoord - (double)var1.getZ();
      double var9 = Math.abs(var3 - (double)0.5F);
      double var11 = Math.abs(var5 - (double)0.5F);
      double var13 = Math.abs(var7 - (double)0.5F);
      if (var11 >= var9 && var11 >= var13) {
         return var5 > (double)0.5F ? EnumFacing.UP : EnumFacing.DOWN;
      } else if (var9 >= var13) {
         return var3 > (double)0.5F ? EnumFacing.EAST : EnumFacing.WEST;
      } else {
         return var7 > (double)0.5F ? EnumFacing.SOUTH : EnumFacing.NORTH;
      }
   }

   public Vec3 computeVec3(BlockPos var1, EnumFacing var2) {
      return new Vec3((double)var1.getX() + (double)0.5F - (double)var2.G() * (double)0.5F, (double)var1.getY() + (double)0.5F - (double)var2.W() * (double)0.5F, (double)var1.getZ() + (double)0.5F - (double)var2.m() * (double)0.5F);
   }

   public boolean isBlock(Block var1) {
      if (var1 == null) {
         return false;
      } else {
         Material var3 = var1.getMaterial();
         if (var3 != Material.iron && var3 != Material.anvil && var3 != Material.rock) {
            return true;
         } else {
            for(int var4 = 0; var4 < 9; ++var4) {
               ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
               if (var5 != null && var5.getItem() instanceof ItemPickaxe) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public int getIntForBlockPos(BlockPos var1) {
      if (var1 == null) {
         return mc.thePlayer.inventory.currentItem;
      } else {
         IBlockState var3 = mc.theWorld.getBlockState(var1);
         Block var4 = var3.getBlock();
         if (var4 == null) {
            return mc.thePlayer.inventory.currentItem;
         } else {
            float var5 = -1.0F;
            int var6 = -1;

            for(int var7 = 0; var7 < 9; ++var7) {
               float var8 = this.computeBlockProgress(var3, var1, var7, mc.thePlayer.onGround);
               if (var8 > var5) {
                  var5 = var8;
                  var6 = var7;
               }
            }

            return var6 == -1 ? mc.thePlayer.inventory.currentItem : var6;
         }
      }
   }

   public EnumFacing getEnumFacingForBlockPos(BlockPos var1) {
      double var2 = (double)var1.getX() + (double)0.5F - mc.thePlayer.posX;
      double var4 = (double)var1.getY() + (double)0.25F - mc.thePlayer.posY - (double)mc.thePlayer.getEyeHeight();
      double var6 = (double)var1.getZ() + (double)0.5F - mc.thePlayer.posZ;
      float[] var8 = this.computeAmountArray(var2, var4, var6);
      MovingObjectPosition var9 = RotationUtil.computeMovingObjectPosition(var8[0], var8[1], (double)8.0F, 1.0F);
      return var9 == null ? EnumFacing.UP : var9.sideHit;
   }

   public float[] computeAmountArray(double var1, double var3, double var5) {
      double var7 = (double)MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      float var9 = (float)(Math.atan2(var5, var1) * (180D / Math.PI)) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var7) * (180D / Math.PI)));
      float var11 = mc.thePlayer.rotationYaw + MathHelper.wrapAngleTo180_float(var9 - mc.thePlayer.rotationYaw);
      float var12 = mc.thePlayer.rotationPitch + MathHelper.wrapAngleTo180_float(var10 - mc.thePlayer.rotationPitch);
      var12 = RotationUtil.clampPitch(var12);
      return new float[]{var11, var12};
   }

   public void renderBox(double var1, double var3, double var5, double var7, double var9, double var11, double var13, double var15, double var17) {
      double var19 = var1 - RenderManager.P;
      double var21 = var3 - RenderManager.g;
      double var23 = var5 - RenderManager.m;
      double var25 = var7 - RenderManager.P;
      double var27 = var9 - RenderManager.g;
      this.renderColoredBox(new AxisAlignedBB(var19, var21, var23, var25, var27, var11 - RenderManager.m), ColorUtil.toArgb((int)var13, (int)var15, (int)var17, 150));
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawBoxOutline(AxisAlignedBB var0) {
      if (var0 != null) {
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glEnd();
         GL11.glBegin(7);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.maxZ);
         GL11.glVertex3d(var0.minX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.minX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.minZ);
         GL11.glVertex3d(var0.maxX, var0.maxY, var0.maxZ);
         GL11.glVertex3d(var0.maxX, var0.minY, var0.maxZ);
         GL11.glEnd();
      }
   }

   public void renderColoredBox(AxisAlignedBB var1, int var2) {
      GL11.glPushMatrix();
      float var3 = (float)(var2 >> 24 & 255) / 255.0F;
      float var4 = (float)(var2 >> 16 & 255) / 255.0F;
      float var5 = (float)(var2 >> 8 & 255) / 255.0F;
      float var6 = (float)(var2 & 255) / 255.0F;
      GL11.glColor4f(var4, var5, var6, var3);
      drawBoxOutline(var1);
      GL11.glPopMatrix();
   }

   public static int scaleAlpha(int var0, float var1) {
      int var2 = var0 >> 24 & 255;
      int var3 = Math.round((float)var2 * var1);
      return var0 & 16777215 | var3 << 24;
   }

   public static float computeDigSpeed(ItemStack var0, Block var1, boolean var2, boolean var3) {
      float var5 = var0 == null ? 1.0F : var0.getItem().getStrVsBlock(var0, var1);
      if (var5 > 1.0F) {
         int var6 = EnchantmentHelper.getEnchantmentLevel(Enchantment.X.effectId, var0);
         if (var6 > 0 && var0 != null) {
            var5 += (float)(var6 * var6 + 1);
         }
      }

      if (mc.thePlayer.isPotionActive(Potion.digSpeed)) {
         var5 *= 1.0F + (float)(mc.thePlayer.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (!var2) {
         if (mc.thePlayer.isPotionActive(Potion.digSlowdown)) {
            float var7;
            switch (mc.thePlayer.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
               case 0 -> var7 = 0.3F;
               case 1 -> var7 = 0.09F;
               case 2 -> var7 = 0.0027F;
               default -> var7 = 8.1E-4F;
            }

            var5 *= var7;
         }

         if (mc.thePlayer.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(mc.thePlayer)) {
            var5 /= 5.0F;
         }

         if (!mc.thePlayer.onGround && !var3) {
            var5 /= 5.0F;
         }
      }

      return var5;
   }
}
