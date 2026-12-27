package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.management.TargetManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketSendThread;
import client.network.PacketUtil;
import client.util.ColorUtil;
import client.util.EntityHealthComparator;
import client.util.PathResult;
import client.util.Pathfinder;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0BPacketEntityAction$Action;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class TPAura extends Module {
   Timer timer = new Timer();
   public static EntityLivingBase entityLivingBase;
   public boolean pendingAttack = false;
   public boolean initialSneakSent = false;
   ArrayList arrayList = new ArrayList();
   ArrayList arrayList_2 = new ArrayList();
   ArrayList arrayList_3 = new ArrayList();
   public static final double TARGET_DISTANCE = (double)9.5F;
   public static final int DEFAULT_TARGET_COUNT = 9;
   public final PacketSendThread packetSendThread = new PacketSendThread();
   public final Setting aps = new Setting("APS", 10, "Attacks per second.", (double)1.0F, (double)1.0F, (double)20.0F);
   public boolean sneaking = false;

   public TPAura(ModuleInfo var1) {
      super(var1);
      this.packetSendThread.start();
   }

   public void onToggle() {
      entityLivingBase = null;
      this.pendingAttack = false;
      this.initialSneakSent = false;
   }

   public List findTargets(float var1) {
      ArrayList var3 = new ArrayList();

      for(Object var5 : mc.theWorld.getLoadedEntityList()) {
         if (var5 instanceof EntityLivingBase var6) {
            if (this.isEntityLivingBase(var6) && var6 instanceof EntityPlayer && TargetManager.isEntityPlayer((EntityPlayer)var6)) {
               var3.add(var6);
            }
         }
      }

      return var3;
   }

   public EntityLivingBase computeEntityLivingBase(float var1) {
      List var2 = this.findTargets(var1);
      return var2.size() == 0 ? null : (EntityLivingBase)var2.get(0);
   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      if ((mc.thePlayer.getHealth() > 0.0F && var1.getHealth() > 0.0F && !var1.isDead && var1.deathTime <= 0 || Float.isNaN(var1.getHealth())) && var1 instanceof EntityPlayer) {
         if (!AntiBot.isEntity(var1) && !var1.isPlayerSleeping()) {
            return !var1.isInvisible() && !FriendManager.isFriend(var1.getName());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void onToggleHook() {
   }

   public void teleportAttack() {
      List var2 = this.findTargets(500.0F);
      var2.sort(new EntityHealthComparator(this));
      int var3 = 0;
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         EntityLivingBase var5 = (EntityLivingBase)var4.next();
         PathResult var6 = Pathfinder.computePathResult(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), new Vec3(var5.posX, var5.posY, var5.posZ));
         boolean var7 = false;
         if (!var6.hasPath && this.arrayList.size() > 0) {
            PathResult var8 = Pathfinder.computePathResult((Vec3)this.arrayList.get(this.arrayList.size() - 1), new Vec3(var5.posX, var5.posY, var5.posZ));
            if (var8.hasPath) {
               this.arrayList.addAll(var8.arrayList);
               var6 = var8;
               var8.arrayList = this.arrayList;
               var7 = true;
            }
         }

         if (!var7) {
            this.arrayList.clear();
            this.arrayList_2.clear();
            this.arrayList_3.clear();
            this.arrayList_3 = var6.arrayList_3;
            if (!var6.hasPath) {
            }
         }

         ArrayList var13 = new ArrayList();
         Iterator var9 = var6.arrayList.iterator();
         if (var9.hasNext()) {
            Vec3 var10 = (Vec3)var9.next();
            var13.add(new C03PacketPlayer$C04PacketPlayerPosition(var10.k(), var10.u(), var10.j(), false));
         }

         var13.add(new C02PacketUseEntity(var5, C02PacketUseEntity$Action.ATTACK));
         this.arrayList = var6.arrayList;
         PathResult var14 = Pathfinder.getPathResultForArrayList(this.arrayList);
         this.arrayList_2 = var14.arrayList_2;
         Iterator var15 = var14.arrayList.iterator();
         if (var15.hasNext()) {
            Vec3 var11 = (Vec3)var15.next();
            var13.add(new C03PacketPlayer$C04PacketPlayerPosition(var11.k(), var11.u(), var11.j(), false));
         }

         var15 = var13.iterator();
         if (var15.hasNext()) {
            Packet var17 = (Packet)var15.next();
            PacketUtil.processPacket_2(var17);
         }

         ++var3;
      }

   }

   public void renderPathPoint(float var1, float var2, float var3, float var4, double var5, double var7, double var9) {
      mc.getRenderManager();
      double var11 = var5 - RenderManager.P;
      mc.getRenderManager();
      double var13 = var7 - RenderManager.g;
      mc.getRenderManager();
      double var15 = var9 - RenderManager.m;
   }

   public void onDisable() {
      if (this.sneaking) {
         PacketUtil.processPacket_2(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction$Action.STOP_SNEAKING));
         this.sneaking = false;
      }

   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
         if (!this.initialSneakSent && var3.isPre()) {
            if (mc.thePlayer.isRiding()) {
               PacketUtil.processPacket_2(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction$Action.START_SNEAKING));
               this.sneaking = true;
               this.initialSneakSent = true;
               this.timer.resetWithDelay(-1000L);
            }

            return;
         }

         if (var3.isPre()) {
            if (this.sneaking) {
               PacketUtil.processPacket_2(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction$Action.STOP_SNEAKING));
               this.sneaking = false;
            } else {
               PacketUtil.processPacket_2(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction$Action.START_SNEAKING));
               this.sneaking = true;
            }

            if (!this.timer.matches(2000L)) {
               return;
            }

            entityLivingBase = this.computeEntityLivingBase(500.0F);
            if (entityLivingBase == null) {
               return;
            }

            this.teleportAttack();
            if (this.arrayList.size() != 0) {
               var3.setCancelled(true);
               EntityPlayerSP var10000 = mc.thePlayer;
               var10000.posY += (double)0.5F;
            }

            this.timer.reset();
         } else {
            if (!this.pendingAttack) {
               return;
            }

            this.pendingAttack = false;
         }
      } else if (var1 instanceof Render3DEvent) {
         for(Vec3 var4 : client.util.DecompilerRuntime.<Vec3>asIterable(this.arrayList)) {
            double var5 = var4.k() - RenderManager.P;
            double var7 = var4.u() - RenderManager.g;
            double var9 = var4.j() - RenderManager.m;
            GlStateManager.pushMatrix();
            RenderUtil.begin3D();
            GlStateManager.translate(var5, var7, var9);
            AxisAlignedBB var11 = new AxisAlignedBB(-0.15, -0.01, -0.15, 0.15, 0.01, 0.15);
            RenderUtil.applyColor(ColorUtil.toArgb(255, 60, 60));
            GL11.glLineWidth(1.0F);
            RenderUtil.drawFilledBox(var11);
            RenderUtil.end3D();
            GlStateManager.popMatrix();
         }

         RenderUtil.begin3D();
         RenderUtil.applyColor(ColorUtil.toArgb(0, 255, 0, 150));
         GL11.glLineWidth(5.0F);
         GL11.glBegin(3);

         for(Vec3 var14 : client.util.DecompilerRuntime.<Vec3>asIterable(this.arrayList)) {
            double var15 = var14.k() - RenderManager.P;
            double var16 = var14.u() - RenderManager.g;
            double var17 = var14.j() - RenderManager.m;
            GL11.glVertex3d(var15, var16, var17);
         }

         GL11.glEnd();
         RenderUtil.end3D();
      }

   }
}
