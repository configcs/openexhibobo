package client.module.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.misc.ListPair;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class NetInfo extends Module {
   public static ResourceLocation resource = new ResourceLocation("textures/lag.png");
   public static ResourceLocation resource_2 = new ResourceLocation("textures/lag2.png");
   public final ArrayBlockingQueue arrayBlockingQueue = new ArrayBlockingQueue(50);
   public List incomingPackets = new ArrayList();
   public List outgoingPackets = new ArrayList();
   public int incomingCount = 0;
   public int outgoingCount = 0;
   public Setting graph = new Setting("GRAPH", true, "Shows Incoming/Outgoing packets.");
   public Setting lag = new Setting("LAG", true, "Shows an icon if the server is lagging.");
   public final Timer timer = new Timer();
   public static final long UNKNOWN_PACKET_COUNT = 1140620361789817407L;

   public NetInfo(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.graph);
      this.isSetting(this.lag);
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1.getEvent();
            Packet var4 = var3.getPacket();
            if (var1.isCancelled() || mc.getIntegratedServer() != null) {
               return;
            }

            if (var3.isInbound()) {
               this.incomingPackets.add(var4);
               ++this.incomingCount;
            } else {
               this.outgoingPackets.add(var4);
               ++this.outgoingCount;
            }
         }

         if (var1 instanceof PlayerTickEvent) {
            if (this.arrayBlockingQueue.remainingCapacity() == 0) {
               this.arrayBlockingQueue.remove();
            }

            this.arrayBlockingQueue.add(new ListPair(this.incomingPackets, this.outgoingPackets));
            this.incomingCount = this.outgoingCount = 0;
            this.incomingPackets = new ArrayList();
            this.outgoingPackets = new ArrayList();
         }

         if (var1 instanceof RenderGuiEvent) {
            RenderGuiEvent var23 = (RenderGuiEvent)var1.getEvent();
            if ((Boolean)this.lag.getValue() && Client.INSTANCE.isLagging() && HypixelUtil.isScoreboardLineContaining("hypixel")) {
               if (this.timer.matches(1000L)) {
                  this.timer.reset();
               }

               GlStateManager.pushMatrix();
               GlStateManager.enableAlpha();
               GlStateManager.enableBlend();
               if (this.timer.getElapsedTime() >= 500L) {
                  mc.getTextureManager().bindTexture(resource);
               } else {
                  mc.getTextureManager().bindTexture(resource_2);
               }

               GL11.glTexParameteri(3553, 10241, 9729);
               GL11.glTexParameteri(3553, 10240, 9729);
               GlStateManager.translate(var23.getScaledResolution().getScaledWidth_double() / (double)2.0F - (double)20.0F, var23.getScaledResolution().getScaledHeight_double() / (double)2.0F - (double)70.0F, (double)0.0F);
               RenderUtil.applyColor(ColorUtil.grayscale(255));
               GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
               RenderUtil.drawTextureRect((double)0.0F, (double)0.0F, 0.0F, 0.0F, (double)80.0F, (double)80.0F, 80.0F, 80.0F);
               GL11.glColor4d((double)1.0F, (double)1.0F, (double)1.0F, (double)1.0F);
               GlStateManager.disableBlend();
               GlStateManager.disableAlpha();
               GlStateManager.popMatrix();
               float var24 = Client.fontRendererWrapper.getFontHeight("§lLag Detected");
               Client.fontRendererWrapper.drawStringWithOutline("§lLag Detected", (float)(var23.getScaledResolution().getScaledWidth_double() / (double)2.0F) - var24 / 2.0F, (float)(var23.getScaledResolution().getScaledHeight_double() / (double)2.0F - (double)28.0F), ColorUtil.toArgb(255, 127, 0), ColorUtil.toArgb(0, 0, 0, 150));
            }

            if (!(Boolean)this.graph.getValue()) {
               return;
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(25.0F, -115.0F, 0.0F);
            GlStateManager.pushMatrix();
            RenderUtil.drawBorderedRect((double)100.5F, (double)124.0F, (double)201.5F, (double)150.5F, (double)0.5F, ColorUtil.grayscale(0, 45), ColorUtil.grayscale(255, 255));
            RenderUtil.drawRectImmediate((double)100.5F, (double)129.5F, (double)201.5F, (double)130.0F, -1);
            int var25 = 1;
            int var5 = 0;
            int var6 = 0;
            HashMap var7 = new HashMap();
            boolean var8 = false;

            for(ListPair var10 : client.util.DecompilerRuntime.<ListPair>asIterable(this.arrayBlockingQueue)) {
               if (var8) {
                  for(Packet var12 : client.util.DecompilerRuntime.<Packet>asIterable(var10.outgoingPackets)) {
                     if (var12 != null) {
                        if (!(var12 instanceof C00PacketKeepAlive) && !(var12 instanceof C0FPacketConfirmTransaction)) {
                           var7.put(var12.getClass().getSimpleName(), (Integer)var7.getOrDefault(var12.getClass().getSimpleName(), 0) + 1);
                        }
                     } else {
                        var7.put(NetInfo.class.getSimpleName(), (int)UNKNOWN_PACKET_COUNT);
                     }
                  }
               }

               if (var10.outgoingPackets.size() > var25) {
                  var25 = var10.outgoingPackets.size();
               }

               if (var10.outgoingPackets.size() > 0) {
                  ++var6;
               }

               var5 += var10.outgoingPackets.size();
            }

            if (var8) {
               GlStateManager.pushMatrix();
               GlStateManager.translate(100.0F, 200.0F, 0.0F);
               GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
               int var31 = 0;

               for(Map.Entry var41 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var7.entrySet())) {
                  mc.fontRendererObj.drawStringWithShadow((String)var41.getKey() + " " + String.valueOf(var41.getValue()), (double)0.0F, (double)var31, -1);
                  var31 += 10;
               }

               GlStateManager.popMatrix();
            }

            float var32 = 20.0F / (float)var25;
            int var37 = Math.round((float)var5 / (float)var6);
            float var42 = 149.5F - (float)var37 * var32;
            GlStateManager.pushMatrix();
            String var46 = var37 + " avg";
            GlStateManager.translate(203.0F, var42, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            mc.fontRendererObj.drawStringWithShadow(var46, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            float var13 = 0.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(100.0F, 118.0F, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            FontRenderer var10000 = mc.fontRendererObj;
            int var10001 = (int)((float)var5 / (float)this.arrayBlockingQueue.size() * 20.0F);
            int var17 = this.arrayBlockingQueue.size();
            int var19 = var10001;
            var10000.drawStringWithShadow("Outgoing Packets | " + var19 + " p/s | " + var6 + "/" + var17, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            String var14 = String.valueOf(var25);
            GlStateManager.translate(99.0F - (float)mc.fontRendererObj.getStringWidthCached(var14) / 2.0F, 127.0F, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            mc.fontRendererObj.drawStringWithShadow(var14, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            RenderUtil.begin2D();
            GL11.glLineWidth(1.25F);
            GL11.glBegin(3);

            for(ListPair var16 : client.util.DecompilerRuntime.<ListPair>asIterable(this.arrayBlockingQueue)) {
               GL11.glVertex2d((double)(200.0F + var13), (double)(150.0F - (float)var16.outgoingPackets.size() * var32));
               var13 -= 2.0F;
            }

            GL11.glEnd();
            RenderUtil.end2D();
            RenderUtil.drawRectImmediate((double)100.5F, (double)var42, (double)201.5F, (double)var42 + (double)0.5F, ColorUtil.toArgb(0, 255, 0, 255));
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.translate(125.0F, 0.0F, 0.0F);
            RenderUtil.drawBorderedRect((double)100.5F, (double)124.0F, (double)201.5F, (double)150.5F, (double)0.5F, ColorUtil.grayscale(0, 45), ColorUtil.grayscale(255, 255));
            RenderUtil.drawRectImmediate((double)100.5F, (double)129.5F, (double)201.5F, (double)130.0F, -1);
            var25 = 0;
            var5 = 0;
            var6 = 0;
            boolean var29 = false;
            HashMap var30 = new HashMap();

            for(ListPair var38 : client.util.DecompilerRuntime.<ListPair>asIterable(this.arrayBlockingQueue)) {
               if (var29) {
                  for(Packet var47 : client.util.DecompilerRuntime.<Packet>asIterable(var38.incomingPackets)) {
                     var30.put(var47.getClass(), (Integer)var30.getOrDefault(var47.getClass(), 0) + 1);
                  }
               }

               if (var38.incomingPackets.size() > var25) {
                  var25 = var38.incomingPackets.size();
               }

               if (var38.incomingPackets.size() > 0) {
                  ++var6;
               }

               var5 += var38.incomingPackets.size();
            }

            if (var29) {
               GlStateManager.pushMatrix();
               GlStateManager.translate(100.0F, 200.0F, 0.0F);
               GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
               int var34 = 0;

               for(Map.Entry var44 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var30.entrySet())) {
                  mc.fontRendererObj.drawStringWithShadow(((Class)var44.getKey()).getSimpleName() + " " + String.valueOf(var44.getValue()), (double)0.0F, (double)var34, -1);
                  var34 += 10;
               }

               GlStateManager.popMatrix();
            }

            var32 = 20.0F / (float)var25;
            var37 = Math.round((float)var5 / (float)var6);
            var42 = 149.5F - (float)var37 * var32;
            GlStateManager.pushMatrix();
            var46 = var37 + " avg";
            GlStateManager.translate(203.0F, var42, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            mc.fontRendererObj.drawStringWithShadow(var46, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            var13 = 0.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(100.0F, 118.0F, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            var10000 = mc.fontRendererObj;
            var10001 = (int)((float)var5 / (float)this.arrayBlockingQueue.size() * 20.0F);
            int var20 = this.arrayBlockingQueue.size();
            int var22 = var10001;
            var10000.drawStringWithShadow("Incoming Packets | " + var22 + " p/s | " + var6 + "/" + var20, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            var14 = String.valueOf(var25);
            GlStateManager.translate(99.0F - (float)mc.fontRendererObj.getStringWidthCached(var14) / 2.0F, 127.0F, 0.0F);
            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            mc.fontRendererObj.drawStringWithShadow(var14, (double)0.0F, (double)0.0F, -1);
            GlStateManager.popMatrix();
            RenderUtil.begin2D();
            GL11.glLineWidth(1.25F);
            GL11.glBegin(3);

            for(ListPair var52 : client.util.DecompilerRuntime.<ListPair>asIterable(this.arrayBlockingQueue)) {
               GL11.glVertex2d((double)(200.0F + var13), (double)(150.0F - (float)var52.incomingPackets.size() * var32));
               var13 -= 2.0F;
            }

            GL11.glEnd();
            RenderUtil.end2D();
            RenderUtil.drawRectImmediate((double)100.5F, (double)var42, (double)201.5F, (double)var42 + (double)0.5F, ColorUtil.toArgb(0, 255, 0, 255));
            GlStateManager.popMatrix();
            GlStateManager.popMatrix();
         }

      }
   }
}
