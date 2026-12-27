package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.MoveHelperUtil;
import client.util.PathNode;
import client.util.PathResult;
import client.util.Pathfinder;
import client.util.RenderUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class Trajectory extends Module {
   public final List trajectoryPoints = new ArrayList();
   public EntityPlayer entityPlayer;
   public static final long TRAJECTORY_COLOR = 3278569065286681668L;

   public Trajectory(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render3DEvent.class, PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
         if (var3.isPost()) {
            return;
         }

         this.trajectoryPoints.clear();
         this.entityPlayer = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
         this.entityPlayer.setPositionAndRotation(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
         this.entityPlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
         this.entityPlayer.rotationYawHead = mc.thePlayer.rotationYawHead;
         this.entityPlayer.onGround = mc.thePlayer.onGround;
         this.entityPlayer.motionX = mc.thePlayer.motionX;
         this.entityPlayer.motionY = mc.thePlayer.motionY;
         this.entityPlayer.motionZ = mc.thePlayer.motionZ;
         NBTTagCompound var4 = new NBTTagCompound();
         mc.thePlayer.capabilities.writeCapabilitiesToNBT(var4);
         this.entityPlayer.capabilities.readCapabilitiesFromNBT(var4);
         this.entityPlayer.stepHeight = mc.thePlayer.stepHeight;
         this.entityPlayer.moveForward = mc.thePlayer.moveForward;
         this.entityPlayer.moveStrafing = mc.thePlayer.moveStrafing;
         this.entityPlayer.worldObj = mc.thePlayer.worldObj;
         this.entityPlayer.noClip = false;
         this.entityPlayer.rotationYaw = -351.24377F;
         this.entityPlayer.rotationPitch = 24.723082F;
         this.entityPlayer.onGround = false;
         this.entityPlayer.motionX = 0.5316325048357249;
         this.entityPlayer.motionY = (double)0.5F;
         this.entityPlayer.motionZ = 0.3184545369893313;
         this.entityPlayer.moveForward = 0.0F;
         this.entityPlayer.moveStrafing = 0.0F;
         double var5 = (double)MathHelper.sqrt_double(this.entityPlayer.motionX * this.entityPlayer.motionX + this.entityPlayer.motionZ * this.entityPlayer.motionZ);
         float var7 = 120.0F;
         double var8 = var5 * Math.sin(Math.toRadians((double)var7));
         double var10 = var5 * Math.cos(Math.toRadians((double)var7));
         this.entityPlayer.motionX = var8;
         this.entityPlayer.motionZ = var10;

         for(int var12 = 0; var12 < 11; ++var12) {
            MoveHelperUtil.processEntityPlayer(this.entityPlayer);
            Vec3 var13 = this.entityPlayer.getPositionVector().subtract(mc.thePlayer.getPositionVector());
            if (this.entityPlayer.motionY <= (double)0.0F) {
               this.trajectoryPoints.add(var13);
            }
         }
      } else {
         if (this.trajectoryPoints.isEmpty()) {
            return;
         }

         GL11.glPushMatrix();
         RenderUtil.begin3D();
         GL11.glLineWidth(1.5F);
         Object var17 = null;
         BlockPos var18 = null;
         Vec3 var19 = null;
         Object var6 = null;

         for(Vec3 var22 : client.util.DecompilerRuntime.<Vec3>asIterable(this.trajectoryPoints)) {
            AxisAlignedBB var9 = mc.thePlayer.getEntityBoundingBox().offset(var22.k(), var22.u(), var22.j());
            BlockPos var28 = new BlockPos(mc.thePlayer.posX + var22.k(), mc.thePlayer.posY + var22.u() - (double)0.5F, mc.thePlayer.posZ + var22.j());
            IBlockState var11 = mc.theWorld.getBlockState(var28);
            AxisAlignedBB var35 = new AxisAlignedBB((double)var28.getX(), (double)var28.getY(), (double)var28.getZ(), (double)(var28.getX() + 1), (double)(var28.getY() + 1), (double)(var28.getZ() + 1));
            if (!var35.intersectsWith(var9) && var11.O().L()) {
               var18 = var28;
               var19 = var22.add(mc.thePlayer.getPositionVector());
            }

            RenderUtil.applyColor(var18 == null ? (int)TRAJECTORY_COLOR : -1);
            RenderUtil.drawBoundingBoxOutline(var9.offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
         }

         if (var18 != null) {
            BlockPos var21 = null;

            for(int var23 = -3; var23 <= 3; ++var23) {
               for(int var25 = -3; var25 <= 3; ++var25) {
                  for(int var29 = 0; var29 > -3; --var29) {
                     int var32 = MathHelper.floorDouble(var19.k() + (double)var23);
                     int var36 = MathHelper.floorDouble(var19.u() + (double)var29);
                     int var37 = MathHelper.floorDouble(var19.j() + (double)var25);
                     BlockPos var14 = new BlockPos(var32, var36, var37);
                     boolean var15 = mc.theWorld.getBlockState(var14).O().L();
                     if (!var15 && (var21 == null || this.entityPlayer.getDistance((double)var14.getX() + (double)0.5F, (double)var14.getY() + (double)0.5F, (double)var14.getZ() + (double)0.5F) < this.entityPlayer.getDistance((double)var21.getX() + (double)0.5F, (double)var21.getY() + (double)0.5F, (double)var21.getZ() + (double)0.5F))) {
                        var21 = var14;
                     }

                     RenderUtil.applyColor(ColorUtil.toArgb(0, 160, 255, var15 ? 50 : 255));
                     RenderUtil.drawBoundingBoxOutline((new AxisAlignedBB((double)var32, (double)var36, (double)var37, (double)(var32 + 1), (double)(var36 + 1), (double)(var37 + 1))).offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
                  }
               }
            }

            if (var21 != null) {
               RenderUtil.applyColor(ColorUtil.toArgb(0, 255, 0));
               RenderUtil.drawBoundingBoxOutline((new AxisAlignedBB((double)var21.getX(), (double)var21.getY(), (double)var21.getZ(), (double)(var21.getX() + 1), (double)(var21.getY() + 1), (double)(var21.getZ() + 1))).offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
               PathResult var24 = Pathfinder.computePathResult(new Vec3(var18), new Vec3(var21));
               if (var24.hasPath) {
                  RenderUtil.applyColor(ColorUtil.toArgb(0, 255, 0, 150));
                  GL11.glLineWidth(3.0F);
                  GL11.glBegin(3);

                  for(Vec3 var30 : client.util.DecompilerRuntime.<Vec3>asIterable(var24.arrayList)) {
                     double var33 = var30.k() - RenderManager.P;
                     double var38 = var30.u() - RenderManager.g - (double)0.5F;
                     double var39 = var30.j() - RenderManager.m;
                     GL11.glVertex3d(var33, var38, var39);
                  }

                  GL11.glEnd();
                  GL11.glLineWidth(1.5F);

                  for(PathNode var31 : client.util.DecompilerRuntime.<PathNode>asIterable(var24.arrayList_3)) {
                     RenderUtil.applyColor(ColorUtil.toArgb(255, 255, 160));
                     Vec3 var34 = new Vec3(var31.getBlockPos());
                     RenderUtil.drawBoundingBoxOutline((new AxisAlignedBB(var34.k() + 0.45, var34.u() + 0.45 - (double)1.0F, var34.j() + 0.45, var34.k() + 0.55, var34.u() + 0.55 - (double)1.0F, var34.j() + 0.55)).offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
                  }
               }
            }

            GL11.glLineWidth(1.5F);
            RenderUtil.applyColor(ColorUtil.toArgb(255, 255, 160));
            RenderUtil.drawBoundingBoxOutline((new AxisAlignedBB((double)var18.getX(), (double)var18.getY(), (double)var18.getZ(), (double)(var18.getX() + 1), (double)(var18.getY() + 1), (double)(var18.getZ() + 1))).offset(-RenderManager.P, -RenderManager.g, -RenderManager.m));
         }

         RenderUtil.end3D();
         GL11.glPopMatrix();
      }

   }
}
