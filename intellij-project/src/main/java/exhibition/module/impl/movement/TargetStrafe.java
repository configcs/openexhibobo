package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.Scaffold;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.module.impl.render.TargetESP;
import exhibition.util.TeamUtils;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.block.BlockAir;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class TargetStrafe extends Module {
   public Vec3 vec3;
   public EntityLivingBase entityLivingBase;
   public Setting behind = new Setting("BEHIND", false, "Attempts to move behind the target if possible.");
   public Setting teams = new Setting("TEAMS", false, "Ignores enemies on the same team.");
   public Setting antiStuck = new Setting("ANTI-STUCK", true, "Attempts to stop you from getting stuck.");
   public Setting antiVoid = new Setting("ANTI-VOID", false, "Attempts to stop you from jumping into the void. (Requires Anti-Stuck)");
   public ModeSetting modeSetting = new ModeSetting("Target Mode", "Nearby", new String[]{"Nearby", "Priority", "Aura Only"});
   public ModeSetting pathMode = new ModeSetting("Path Mode", "Normal", new String[]{"Normal", "Adaptive"});
   public Setting range = new Setting("RANGE", 5, "Range to select targets.", 0.1, (double)1.0F, (double)10.0F);
   public Setting radius = new Setting("RADIUS", 2, "Radius of circle strafe.", 0.1, 0.1, (double)5.0F);
   public Setting steps = new Setting("STEPS", 60, "Like speed Steps but for target strafe.", (double)1.0F, (double)15.0F, (double)180.0F);
   public Setting offset = new Setting("OFFSET", 0, "Angle offset for Behind", (double)5.0F, (double)-180.0F, (double)180.0F);
   public Setting jitterDist = new Setting("JITTER-DIST", 0, "The amount that TargetStrafe should Jitter.", 0.1, (double)0.0F, (double)2.0F);
   public Setting jitterFreq = new Setting("JITTER-FREQ", (double)0.5F, "The frequency that Jitter goes in/out.", 0.1, (double)0.0F, (double)2.0F);
   public boolean reverseDirection = false;
   public Timer timer = new Timer();
   public static final long STUCK_TIMEOUT_MS = 450L;

   public TargetStrafe(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.antiStuck);
      this.isSetting(this.behind);
      this.isSetting(this.teams);
      this.isSetting(this.offset);
      this.isSetting(this.steps);
      this.isSetting(this.range);
      this.isSetting(this.radius);
      this.isSetting(this.antiVoid);
      this.registerSettings(new Setting[]{this.jitterDist, this.jitterFreq});
      this.registerNamedSetting("PATHMODE", new Setting("PATHMODE", this.pathMode, "The path-finding mode for TargetStrafe."));
      this.registerNamedSetting("TARGETMODE", new Setting("TARGETMODE", this.modeSetting, "The targeting mode for TargetStrafe. Aura Only is suggested against legits."));
   }

   public void onEnable() {
      this.reverseDirection = false;
   }

   public Category getCategory() {
      return Category.category;
   }

   public boolean isAdaptivePath() {
      return this.pathMode.getText_2().equalsIgnoreCase("Adaptive");
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class, MoveEvent.class}
   )
   public void onEvent(Event var1) {
      double var3 = ((Number)this.radius.getValue()).doubleValue();
      if (((Number)this.jitterDist.getValue()).doubleValue() > (double)0.0F) {
         double var5 = ((Number)this.jitterDist.getValue()).doubleValue();
         double var7 = ((Number)this.jitterFreq.getValue()).doubleValue();
         double var9 = ((double)1.0F + var7) * (double)mc.thePlayer.ticksExisted / (double)5.0F;
         double var11 = Math.sin(var9) * var5;
         var3 += var11;
      }

      double var35 = ((Number)this.range.getValue()).doubleValue();
      boolean var36 = Client.getModuleManager().isClass(Speed.class) || ((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isFastMovementActive() || ((Fly)Client.getModuleManager().getObjectForClass(Fly.class)).isTargetStrafeActive();
      if (var1 instanceof Render3DEvent) {
         Render3DEvent var8 = (Render3DEvent)var1.getEvent();
         float var39 = var8.partialTicks;
         boolean var10 = false;
         if (!var10 && this.entityLivingBase != null) {
            double var45 = this.entityLivingBase.prevPosX + (this.entityLivingBase.posX - this.entityLivingBase.prevPosX) * (double)var39 - RenderManager.P;
            double var13 = this.entityLivingBase.prevPosY + (this.entityLivingBase.posY - this.entityLivingBase.prevPosY) * (double)var39 - RenderManager.g;
            double var15 = this.entityLivingBase.prevPosZ + (this.entityLivingBase.posZ - this.entityLivingBase.prevPosZ) * (double)var39 - RenderManager.m;
            float var17 = 30.0F;
            GlStateManager.pushMatrix();

            for(float var18 = 0.0F; var18 < 360.0F / var17; ++var18) {
               double var19 = Math.cos((double)(var18 * var17) * (Math.PI / 180D));
               double var21 = Math.sin((double)(var18 * var17) * (Math.PI / 180D));
               double var23 = var3 * var19;
               double var25 = var3 * var21;
               double var27 = Math.cos((double)((var18 + 1.0F) * var17) * (Math.PI / 180D));
               double var29 = Math.sin((double)((var18 + 1.0F) * var17) * (Math.PI / 180D));
               double var31 = var3 * var27;
               double var33 = var3 * var29;
               GL11.glLineWidth(8.0F);
               RenderUtil.drawLine3D(var45 + var23, var13, var15 + var25, var45 + var31, var13, var15 + var33, ColorUtil.grayscale(0, 150));
               GL11.glLineWidth(5.0F);
               RenderUtil.drawLine3D(var45 + var23, var13, var15 + var25, var45 + var31, var13, var15 + var33, var36 ? ColorPalette.colorRGBA_12.toArgb() : ColorUtil.grayscale(255, 255));
            }

            GlStateManager.popMatrix();
         }
      }

      if (var1 instanceof MoveEvent && (Boolean)this.antiStuck.getValue() && this.timer.matches(STUCK_TIMEOUT_MS)) {
         boolean var37 = (Boolean)this.antiVoid.getValue();
         boolean var40 = false;
         if (var37) {
            var40 = true;
            double[][] var42 = new double[][]{{0.4, 0.4}, {-0.4, 0.4}, {0.4, -0.4}, {-0.4, -0.4}};
            if (CombatUtil.isMoving()) {
               for(double[] var14 : var42) {
                  int var50 = (int)mc.thePlayer.posY;

                  for(int var16 = var50; var16 >= 0; --var16) {
                     if (!(mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX + var14[0], (double)var16, mc.thePlayer.posZ + var14[1])).getBlock() instanceof BlockAir)) {
                        var40 = false;
                        break;
                     }
                  }
               }
            }
         }

         boolean var43 = mc.thePlayer.isCollidedHorizontally || var40;
         if (var43) {
            this.reverseDirection = !this.reverseDirection;
            this.timer.reset();
         }
      }

      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var38 = (PlayerMotionEvent)var1.getEvent();
         if (var38.isPre()) {
            this.setText(this.pathMode.getText_2());
            this.entityLivingBase = null;
            if (this.modeSetting.getText_2().equals("Aura Only")) {
               this.entityLivingBase = KillAura.getEntityLivingBase_2();
            } else {
               for(Entity var44 : client.util.DecompilerRuntime.<Entity>asIterable((List)mc.theWorld.T().stream().filter((java.lang.Object p0) -> Entity.isNonLocalPlayer(((net.minecraft.entity.Entity) p0))).sorted(Comparator.comparingDouble((java.lang.Object p0) -> TargetStrafe.lambda$onEvent$0(((net.minecraft.entity.player.EntityPlayer) p0)))).collect(Collectors.toList()))) {
                  if (!AntiBot.isEntity(var44) && !FriendManager.isFriend(var44.getName())) {
                     EntityPlayer var47 = (EntityPlayer)var44;
                     boolean var48 = this.modeSetting.getText_2().equalsIgnoreCase("Nearby");
                     if ((var48 || this.modeSetting.getText_2().equals("Priority") && TargetESP.isEntityPlayer(var47) || this.modeSetting.getText_2().equals("Aura Only") && KillAura.getEntityLivingBase_2() == var47) && (double)mc.thePlayer.getDistanceToEntity(var47) <= var35 && (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityLivingBase(mc.thePlayer, var47))) {
                        this.entityLivingBase = var47;
                     }
                  }
               }
            }
         }
      }

   }

   public float getAngleToTarget(EntityLivingBase var1, double var2, double var4) {
      double var7;
      if (var4 < (double)0.0F && var2 < (double)0.0F) {
         var7 = (double)90.0F + Math.toDegrees(Math.atan(var4 / var2));
      } else if (var4 < (double)0.0F && var2 > (double)0.0F) {
         var7 = (double)-90.0F + Math.toDegrees(Math.atan(var4 / var2));
      } else {
         var7 = Math.toDegrees(-Math.atan(var2 / var4));
      }

      float var9 = MathHelper.clamp_float((var1.rotationYaw - var1.prevRotationYaw) * 6.0F, -90.0F, 90.0F);
      return MathHelper.wrapAngleTo180_float(-(var1.rotationYaw + var9 + ((Number)this.offset.getValue()).floatValue() - (float)var7));
   }

   public boolean isFastMovementActive() {
      return Client.getModuleManager().isClass(Speed.class) || ((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isFastMovementActive() || ((Fly)Client.getModuleManager().getObjectForClass(Fly.class)).isTargetStrafeActive();
   }

   public float getStrafeYaw(float var1, double var2) {
      float var5 = var1;
      if (this.entityLivingBase != null && this.isEnabled() && !Client.getModuleManager().isClass(Scaffold.class)) {
         double var6 = ((Number)this.radius.getValue()).doubleValue();
         if (((Number)this.jitterDist.getValue()).doubleValue() > (double)0.0F) {
            double var8 = ((Number)this.jitterDist.getValue()).doubleValue();
            double var10 = ((Number)this.jitterFreq.getValue()).doubleValue();
            double var12 = ((double)1.0F + var10) * (double)mc.thePlayer.ticksExisted / (double)5.0F;
            double var14 = Math.sin(var12) * var8;
            var6 += var14;
         }

         double var73 = this.entityLivingBase.posX;
         double var74 = this.entityLivingBase.posY;
         double var75 = this.entityLivingBase.posZ;
         byte var76 = 10;
         int var15 = -1;
         double var16 = 0.4;
         double var18 = Double.MAX_VALUE;
         double var20 = var6;
         ArrayList var22 = new ArrayList();
         double var23 = MathUtil.roundToMultiple((double)MathHelper.wrapAngleTo180_float(RotationUtil.getAmountArrayForEntityLivingBase(this.entityLivingBase)[0] - 90.0F), (double)10.0F);

         for(int var25 = 0; var25 < 360 / var76; ++var25) {
            int var26 = var25 * (this.reverseDirection ? -1 : 1);
            if (var25 > ((Boolean)this.behind.getValue() ? 10 : 2)) {
               break;
            }

            double var27 = Math.cos(((double)(var26 * var76) + var23) * (Math.PI / 180D));
            double var29 = Math.sin(((double)(var26 * var76) + var23) * (Math.PI / 180D));
            double var31 = var6 * var27;
            double var33 = var6 * var29;
            double var35 = this.entityLivingBase.posX + var31 - mc.thePlayer.posX;
            double var37 = this.entityLivingBase.posZ + var33 - mc.thePlayer.posZ;
            double var39 = this.entityLivingBase.posY - mc.thePlayer.posY;
            boolean var41 = !Client.getModuleManager().isClass(LongJump.class) && !Client.getModuleManager().isClass(Fly.class);

            for(int var42 = (int)this.entityLivingBase.posY; var42 >= 0; --var42) {
               if (!(mc.theWorld.getBlockState(new BlockPos(this.entityLivingBase.posX + var31, (double)var42, this.entityLivingBase.posZ + var33)).getBlock() instanceof BlockAir)) {
                  var41 = false;
                  break;
               }
            }

            double var84 = var2;
            AxisAlignedBB var44 = mc.thePlayer.getEntityBoundingBox();
            AxisAlignedBB var45 = (new AxisAlignedBB(var44.minX, var44.minY, var44.minZ, var44.maxX, var44.maxY, var44.maxZ)).offset(var35, (double)0.0F, var37);

            for(AxisAlignedBB var48 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var45.addCoord((double)0.0F, var2, (double)0.0F)))) {
               var84 = var48.X(var45, var84);
            }

            if (var84 != var2) {
               var84 += 0.1;
            }

            boolean var85 = !this.isAdaptivePath() || mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.boundingBox.offset(var35, var84, var37).p(var16, (double)0.0F, var16)).isEmpty() && !var41 && var20 == (double)-1.0F;
            double var86 = 0.1;
            if (!var85 || var20 != var6) {
               ArrayList var50 = new ArrayList();

               for(int var51 = 1; var51 < 30; ++var51) {
                  double var52 = var6 + var86 * (double)var51;
                  double var56 = var52 * var27;
                  double var58 = var52 * var29;
                  double var60 = this.entityLivingBase.posX + var56 - mc.thePlayer.posX;
                  double var62 = this.entityLivingBase.posZ + var58 - mc.thePlayer.posZ;
                  double var64 = var2;
                  AxisAlignedBB var66 = (new AxisAlignedBB(var44.minX, var44.minY, var44.minZ, var44.maxX, var44.maxY, var44.maxZ)).offset(var60, (double)0.0F, var62);

                  for(AxisAlignedBB var69 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var66.addCoord((double)0.0F, var2, (double)0.0F)))) {
                     var64 = var69.X(var66, var64);
                  }

                  if (var64 != var2) {
                     var64 += 0.1;
                  }

                  boolean var97 = mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.boundingBox.offset(var60, var64, var62).p(var16, (double)0.0F, var16)).isEmpty();
                  boolean var99 = !Client.getModuleManager().isClass(LongJump.class) && !Client.getModuleManager().isClass(Fly.class);

                  for(int var70 = (int)this.entityLivingBase.posY; var70 >= 0; --var70) {
                     if (!(mc.theWorld.getBlockState(new BlockPos(this.entityLivingBase.posX + var56, (double)var70, this.entityLivingBase.posZ + var58)).getBlock() instanceof BlockAir)) {
                        var99 = false;
                        break;
                     }
                  }

                  boolean var102 = var97 && !var99;
                  if (var102) {
                     var31 = var56;
                     var33 = var58;
                     var50.add(new Vec3(var56, (double)0.0F, var58));
                  }
               }

               int var88 = (int)(var6 / var86);

               for(int var89 = 1; var89 < var88; ++var89) {
                  double var53 = var6 - var86 * (double)var89;
                  double var57 = var53 * var27;
                  double var59 = var53 * var29;
                  double var61 = this.entityLivingBase.posX + var57 - mc.thePlayer.posX;
                  double var63 = this.entityLivingBase.posZ + var59 - mc.thePlayer.posZ;
                  double var65 = var2;
                  AxisAlignedBB var96 = (new AxisAlignedBB(var44.minX, var44.minY, var44.minZ, var44.maxX, var44.maxY, var44.maxZ)).offset(var61, (double)0.0F, var63);

                  for(AxisAlignedBB var103 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var96.addCoord((double)0.0F, var2, (double)0.0F)))) {
                     var65 = var103.X(var96, var65);
                  }

                  if (var65 != var2) {
                     var65 += 0.1;
                  }

                  boolean var101 = mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.boundingBox.offset(var61, var65, var63).p(var16, (double)0.0F, var16)).isEmpty();
                  boolean var104 = !Client.getModuleManager().isClass(LongJump.class) && !Client.getModuleManager().isClass(Fly.class);

                  for(int var71 = (int)this.entityLivingBase.posY; var71 >= 0; --var71) {
                     if (!(mc.theWorld.getBlockState(new BlockPos(this.entityLivingBase.posX + var57, (double)var71, this.entityLivingBase.posZ + var59)).getBlock() instanceof BlockAir)) {
                        var104 = false;
                        break;
                     }
                  }

                  boolean var105 = var101 && !var104;
                  if (var105) {
                     var31 = var57;
                     var33 = var59;
                     var50.add(new Vec3(var57, (double)0.0F, var59));
                  }
               }

               Vec3 var90 = null;
               double var91 = Double.MAX_VALUE;
               double var55 = var20;

               for(Vec3 var93 : client.util.DecompilerRuntime.<Vec3>asIterable(var50)) {
                  double var94 = Math.sqrt(var93.k() * var93.k() + var93.j() * var93.j());
                  double var95 = Math.abs(var55 - var94);
                  if (var20 == (double)-1.0F || var95 < var91) {
                     var91 = var95;
                     var20 = var94;
                     var90 = var93;
                  }
               }

               if (var90 != null) {
                  var31 = var90.k();
                  var33 = var90.j();
               }
            }

            var22.add(new Vec3(var31, (double)0.0F, var33));
            double var87 = mc.thePlayer.getDistance(var73 + var31, mc.thePlayer.posY, var75 + var33) + this.entityLivingBase.getDistance(var73 + var31, this.entityLivingBase.posY, var75 + var33);
            if (var87 < var18) {
               var18 = var87;
               var15 = var25;
            }
         }

         if ((Boolean)this.behind.getValue()) {
            Vec3 var77 = null;

            for(Vec3 var81 : client.util.DecompilerRuntime.<Vec3>asIterable(var22)) {
               float var28 = this.getAngleToTarget(this.entityLivingBase, var81.k(), var81.j());
               float var83 = var77 == null ? 0.0F : this.getAngleToTarget(this.entityLivingBase, var77.k(), var77.j());
               double var30 = (double)Math.abs(MathHelper.wrapAngleTo180_float(var83));
               double var32 = (double)Math.abs(MathHelper.wrapAngleTo180_float(var28));
               if (var32 >= var30 && var32 > (double)150.0F) {
                  var77 = var81;
               }
            }

            if (var77 != null) {
               var5 = var1 + RotationUtil.getYawDeltaTo(var73 + var77.k(), var75 + var77.j(), var1);
               return var5;
            }
         }

         byte var78 = 1;
         if (var15 == 0) {
            var15 = var22.size();
         }

         int var80 = (36 + var15 + var78) % var22.size();
         Vec3 var82 = (Vec3)var22.get(Math.max(var80, var22.size() - 1));
         var5 = var1 + RotationUtil.getYawDeltaTo(var73 + var82.k(), var75 + var82.j(), var1);
      }

      return var5;
   }

   public static double lambda$onEvent$0(EntityPlayer var0) {
      return (double)(-var0.getDistanceToEntity(mc.thePlayer));
   }
}
