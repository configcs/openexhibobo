package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.management.NotificationType;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.command.impl.Teleport;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.gta.Aimbot;
import exhibition.util.Timer;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class Blink extends Module {
   public Deque deque = new ConcurrentLinkedDeque();
   public final Queue queue = new ConcurrentLinkedQueue();
   public final List trailPositions = new CopyOnWriteArrayList();
   public int packetCounter;
   public Timer timer = new Timer();
   public Setting inbound = new Setting("INBOUND", false, "Blink incoming packets");
   public Setting outbound = new Setting("OUTBOUND", false, "Blink outgoing packets");

   public Blink(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.inbound, this.outbound});
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {PacketEvent.class, Render3DEvent.class, PlayerTickEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick() && (Boolean)this.inbound.getValue()) {
            }

            if (Keyboard.isKeyDown(23)) {
               while(true) {
                  Packet var4 = (Packet)this.deque.poll();
                  if (var4 == null) {
                     this.deque.clear();
                     break;
                  }

                  var4.processPacket(Minecraft.getMinecraft().getNetHandler());
                  if (var4 instanceof S12PacketEntityVelocity) {
                     S12PacketEntityVelocity var5 = (S12PacketEntityVelocity)var4;
                     if (var5.getEntityID() == mc.thePlayer.getEntityId()) {
                        break;
                     }
                  }
               }
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var12 = (PacketEvent)var1.getEvent();
            Packet var14 = var12.getPacket();
            if (var14 instanceof S08PacketPlayerPosLook && !(Boolean)this.inbound.getValue()) {
               this.resetState();
               this.toggle();
            }

            if (var14 instanceof C03PacketPlayer && CombatUtil.isMoving()) {
               ++this.packetCounter;
               if (this.packetCounter >= 2) {
                  this.trailPositions.add(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ));
                  this.packetCounter = 0;
               }
            }

            if ((Boolean)this.inbound.getValue() && !var14.getClass().getName().startsWith("net.minecraft.network.play.client")) {
               if (var14 instanceof S00PacketKeepAlive) {
                  return;
               }

               if (var14 instanceof S19PacketEntityStatus) {
                  S19PacketEntityStatus var16 = (S19PacketEntityStatus)var14;
                  Entity var6 = var16.getEntity(mc.theWorld);
                  if (var6 != null && (!var6.equals(mc.thePlayer) || var16.getOpCode() != 2)) {
                     return;
                  }
               }

               if (!(var14 instanceof S01PacketJoinGame) && !(var14 instanceof S07PacketRespawn)) {
                  var12.setCancelled(true);
                  this.deque.offer(var14);
               }
            }

            if ((Boolean)this.outbound.getValue() && var14.getClass().getName().startsWith("net.minecraft.network.play.client")) {
               if (var14 instanceof C00PacketKeepAlive) {
                  return;
               }

               var12.setCancelled(true);
               this.queue.add(var14);
            }
         }

         if (var1 instanceof Render3DEvent) {
            for(Vec3 var15 : client.util.DecompilerRuntime.<Vec3>asIterable(this.trailPositions)) {
               double var17 = var15.k() - RenderManager.P;
               double var7 = var15.u() - RenderManager.g;
               double var9 = var15.j() - RenderManager.m;
               GlStateManager.pushMatrix();
               RenderUtil.begin3D();
               GlStateManager.translate(var17, var7, var9);
               AxisAlignedBB var11 = new AxisAlignedBB(-0.15, -0.01, -0.15, 0.15, 0.01, 0.15);
               RenderUtil.applyColor(ColorUtil.toArgb(255, 60, 60));
               GL11.glLineWidth(1.0F);
               RenderUtil.drawFilledBox(var11);
               RenderUtil.end3D();
               GlStateManager.popMatrix();
            }
         }

      }
   }

   public void flushPackets() {
      while(this.queue.peek() != null) {
         PacketUtil.processPacket((Packet)this.queue.poll());
      }

      while(true) {
         Packet var2 = (Packet)this.deque.poll();
         if (var2 == null) {
            this.deque.clear();
            this.resetState();
            return;
         }

         var2.processPacket(Minecraft.getMinecraft().getNetHandler());
      }
   }

   public void resetState() {
      this.packetCounter = 0;
      this.queue.clear();
      this.trailPositions.clear();
   }

   public void onEnable() {
      this.resetState();
      if (mc.thePlayer != null && mc.theWorld != null) {
         Fly var1 = (Fly)Client.getModuleManager().getObjectForClass(Fly.class);
         if (var1.isEnabled() && (Boolean)var1.computeSetting("CHOKE").getValue()) {
            NotificationManager.getInstance().postTyped("Already Blinking", "Disabled due to Fly already blinking.", NotificationType.notificationType);
            this.toggle();
         } else {
            if (Client.getModuleManager().isClass(Aimbot.class)) {
               Aimbot var2 = (Aimbot)((Aimbot)Client.getModuleManager().getObjectForClass(Aimbot.class)).getModule();
               if ((Boolean)var2.computeSetting("FAKELAG").getValue()) {
                  NotificationManager.getInstance().postTyped("Already Blinking", "Disabled due to Aimbot already blinking.", NotificationType.notificationType);
                  this.toggle();
                  return;
               }
            }

            if (Teleport.teleportActive) {
               NotificationManager.getInstance().postTyped("Teleporting", "Disabled due to Teleport exploit running.", NotificationType.notificationType);
               this.toggle();
            }

         }
      } else {
         this.toggle();
      }
   }

   public void onDisable() {
      this.flushPackets();
      this.timer.reset();
   }
}
