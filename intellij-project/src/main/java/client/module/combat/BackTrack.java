package client.module.combat;

import client.event.AttackEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.event.Render3DEvent;
import client.event.WorldLoadEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketDirection;
import client.network.PendingPacket;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class BackTrack extends Module {
   public static final double UNUSED_DISTANCE = 0.2;
   public final Setting latencyMin = new Setting("LATENCY-MIN", 50, "Minimum packet delay (ms).", (double)5.0F, (double)10.0F, (double)500.0F);
   public final Setting latencyMax = new Setting("LATENCY-MAX", 200, "Maximum packet delay (ms).", (double)5.0F, (double)50.0F, (double)1000.0F);
   public final Setting distanceMin = new Setting("DISTANCE-MIN", (double)0.0F, "Minimum target distance.", 0.1, (double)0.0F, (double)6.0F);
   public final Setting distanceMax = new Setting("DISTANCE-MAX", (double)6.0F, "Maximum target distance.", 0.1, (double)0.5F, (double)6.0F);
   public final Setting maxTick = new Setting("MAX-TICK", 10, "Stop backtracking after this many ticks.", (double)1.0F, (double)0.0F, (double)30.0F);
   public final Setting indicator = new Setting("INDICATOR", true, "Renders an indicator on target.");
   public final Setting smart = new Setting("SMART", true, "Release early when real position is closer than backtrack position.");
   public final Random random = new Random();
   public final Queue queue = new ConcurrentLinkedQueue();
   public final Deque deque = new ArrayDeque();
   public final Deque deque_2 = new ArrayDeque();
   public Vec3 vec3;
   public Vec3 vec3_2;
   public EntityPlayer entityPlayer;
   public int trackedTicks;
   public int latencyMs;

   public BackTrack(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.latencyMin, this.latencyMax, this.distanceMin, this.distanceMax, this.maxTick, this.indicator, this.smart});
   }

   public void onEnable() {
      this.resetAll();
   }

   public void onDisable() {
      this.flushQueue();
      this.resetAll();
   }

   @EventSubscribe(
      x = {GameTickEvent.class, PacketEvent.class, AttackEvent.class, Render3DEvent.class, WorldLoadEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof WorldLoadEvent) {
         this.flushQueue();
         this.resetAll();
      } else if (var1 instanceof GameTickEvent) {
         GameTickEvent var17 = (GameTickEvent)var1;
         if (var17.isPreTick() && mc.thePlayer != null) {
            if (this.entityPlayer != null) {
               ++this.trackedTicks;
            }

            if (this.entityPlayer != null && this.vec3 != null) {
               try {
                  Vec3 var20 = this.entityPlayer.getPositionVector();
                  this.deque_2.addLast(var20);
                  if (this.deque_2.size() > 5) {
                     this.deque_2.removeFirst();
                  }

                  if (this.deque_2.size() == 5) {
                     Vec3 var25 = (Vec3)this.deque_2.getFirst();
                     if (var25.distanceTo(var20) > (double)5.0F) {
                        this.resetTracking();
                        return;
                     }
                  }

                  this.deque.addLast(var20);
                  if (this.deque.size() > 10) {
                     this.deque.removeFirst();
                  }

                  double var26 = mc.thePlayer.getDistance(this.vec3.xCoord, this.vec3.yCoord, this.vec3.zCoord);
                  boolean var31 = var26 > ((Number)this.distanceMax.getValue()).doubleValue() || var26 < ((Number)this.distanceMin.getValue()).doubleValue();
                  boolean var34 = this.trackedTicks > ((Number)this.maxTick.getValue()).intValue();
                  if (var34 || var31) {
                     this.resetTracking();
                     return;
                  }

                  if ((Boolean)this.smart.getValue() && !this.deque.isEmpty()) {
                     Vec3 var36 = (Vec3)this.deque.getFirst();
                     double var10 = this.vec3.distanceTo(mc.thePlayer.getPositionVector());
                     double var37 = var36.distanceTo(mc.thePlayer.getPositionVector());
                     if (var10 <= var37) {
                        this.resetTracking();
                        return;
                     }
                  }

                  this.vec3_2 = this.vec3;
               } catch (Exception var14) {
                  this.resetTracking();
               }

               long var21 = (long)this.latencyMs;
               if (!this.queue.isEmpty()) {
                  PendingPacket var28 = (PendingPacket)this.queue.peek();
                  if (var28 == null) {
                  }

                  if (System.currentTimeMillis() - var28.timestamp >= var21) {
                     this.queue.poll();
                     PacketDirection.INBOUND.processPacket(var28.packet);
                  }
               }

               if (this.queue.isEmpty() && this.entityPlayer != null) {
                  this.vec3 = this.entityPlayer.getPositionVector();
               }

               if (this.entityPlayer != null) {
                  this.setText(this.latencyMs + "ms");
               }

               this.setText((String)null);
            }
         }
      } else {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1;
            if (!var3.isInbound() || mc.thePlayer == null || mc.thePlayer.ticksExisted < 20) {
               return;
            }

            if (var3.getPacket() instanceof S08PacketPlayerPosLook || var3.getPacket() instanceof S40PacketDisconnect) {
               this.resetTracking();
               return;
            }

            if (this.entityPlayer == null || this.vec3 == null) {
               return;
            }

            Packet var4 = var3.getPacket();
            if (var4 instanceof S13PacketDestroyEntities) {
               S13PacketDestroyEntities var5 = (S13PacketDestroyEntities)var4;
               int[] var6 = var5.getEntityIDs();
               int var7 = var6.length;
               int var8 = 0;
               if (var8 < var7) {
                  int var9 = var6[var8];
                  if (var9 == this.entityPlayer.getEntityId()) {
                     this.resetTracking();
                     return;
                  }

                  ++var8;
               }
            }

            boolean var22 = false;
            if (var4 instanceof S14PacketEntity) {
               S14PacketEntity var27 = (S14PacketEntity)var4;
               Entity var33 = var27.getEntity(mc.theWorld);
               if (var33 != null && var33.getEntityId() == this.entityPlayer.getEntityId()) {
                  this.vec3 = this.vec3.addVector((double)var27.t() / (double)32.0F, (double)var27.o() / (double)32.0F, (double)var27.L() / (double)32.0F);
                  var22 = true;
               }
            }

            if (var4 instanceof S18PacketEntityTeleport) {
               S18PacketEntityTeleport var29 = (S18PacketEntityTeleport)var4;
               if (var29.getEntityId() == this.entityPlayer.getEntityId()) {
                  this.vec3 = new Vec3((double)var29.getX() / (double)32.0F, (double)var29.getY() / (double)32.0F, (double)var29.getZ() / (double)32.0F);
                  var22 = true;
               }
            }

            if (var22) {
               this.queue.add(new PendingPacket(var4));
               var3.setCancelled(true);
            }
         }

         if (var1 instanceof AttackEvent) {
            AttackEvent var16 = (AttackEvent)var1;
            if (var16.isPreAttack() && mc.thePlayer != null) {
               Entity var19 = var16.getEntity();
               if (var19 instanceof EntityPlayer) {
                  EntityPlayer var24 = (EntityPlayer)var19;
               }

            }
         } else {
            if (var1 instanceof Render3DEvent) {
               Render3DEvent var15 = (Render3DEvent)var1;
               if (!(Boolean)this.indicator.getValue() || this.entityPlayer == null || this.vec3 == null || this.vec3_2 == null || this.entityPlayer.isDead) {
                  return;
               }

               if (this.queue.isEmpty()) {
                  return;
               }

               float var18 = var15.partialTicks;
               GL11.glPushMatrix();
               RenderUtil.begin3D();
               mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
               GlStateManager.pushMatrix();
               double var23 = this.vec3_2.xCoord + (this.vec3.xCoord - this.vec3_2.xCoord) * (double)var18 - RenderManager.P;
               double var30 = this.vec3_2.yCoord + (this.vec3.yCoord - this.vec3_2.yCoord) * (double)var18 - RenderManager.g;
               double var35 = this.vec3_2.zCoord + (this.vec3.zCoord - this.vec3_2.zCoord) * (double)var18 - RenderManager.m;
               GlStateManager.translate(var23, var30, var35);
               GlStateManager.rotate(-(this.entityPlayer.prevRotationYawHead + (this.entityPlayer.rotationYawHead - this.entityPlayer.prevRotationYawHead) * var18), 0.0F, 1.0F, 0.0F);
               float var11 = this.entityPlayer.getCollisionBorderSize();
               AxisAlignedBB var12 = this.entityPlayer.getEntityBoundingBox().p((double)var11, (double)var11, (double)var11);
               AxisAlignedBB var13 = new AxisAlignedBB(var12.minX - this.entityPlayer.posX, var12.minY - this.entityPlayer.posY, var12.minZ - this.entityPlayer.posZ, var12.maxX - this.entityPlayer.posX, var12.maxY - this.entityPlayer.posY, var12.maxZ - this.entityPlayer.posZ);
               RenderUtil.applyColor(this.entityPlayer.hurtTime > 0 ? ColorUtil.withAlpha(1186128252, 75) : ColorUtil.toArgb(255, 41, 41, 75));
               RenderUtil.drawFilledBox(var13);
               RenderUtil.applyColor(this.entityPlayer.hurtTime > 0 ? ColorUtil.withAlpha(-5054084, 200) : ColorUtil.toArgb(255, 41, 41, 200));
               GL11.glLineWidth(1.0F);
               RenderUtil.drawBoundingBoxOutline(var13);
               GlStateManager.popMatrix();
               RenderUtil.end3D();
               GL11.glPopMatrix();
            }

         }
      }
   }

   public void resetTracking() {
      this.entityPlayer = null;
      this.vec3 = null;
      this.vec3_2 = null;
      this.deque.clear();
      this.deque_2.clear();
      this.flushQueue();
   }

   public void flushQueue() {
      PendingPacket var2;
      while((var2 = (PendingPacket)this.queue.poll()) != null) {
         PacketDirection.INBOUND.processPacket(var2.packet);
      }

   }

   public void resetAll() {
      this.queue.clear();
      this.deque.clear();
      this.deque_2.clear();
      this.vec3 = null;
      this.vec3_2 = null;
      this.entityPlayer = null;
      this.trackedTicks = 0;
      this.latencyMs = 0;
   }
}
