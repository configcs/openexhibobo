package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import exhibition.management.notifications.NotificationManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.network.play.server.S38PacketPlayerListItem$AddPlayerData;

public class AntiVanish extends Module {
   public List vanishedPlayers = new CopyOnWriteArrayList();
   public int vanishTimer = -3200;
   public String resolvedName = "Failed Check?";

   public AntiVanish(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, PacketEvent.class, RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var3 = (PlayerMotionEvent)var1;
            if (var3.isPre()) {
               if (!this.vanishedPlayers.isEmpty()) {
                  if (this.vanishTimer > 3200) {
                     this.vanishedPlayers.clear();
                     NotificationManager.getInstance().postNotification("Vanish Cleared", "§fVanish List has been §6Cleared.", 2500L, NotificationType.notificationType);
                     this.vanishTimer = -3200;
                  } else {
                     ++this.vanishTimer;
                  }
               }

               try {
                  for(UUID var5 : client.util.DecompilerRuntime.<UUID>asIterable(this.vanishedPlayers)) {
                     if (mc.getNetHandler().getPlayerInfo(var5) != null && this.vanishedPlayers.contains(var5)) {
                        NotificationManager.getInstance().postNotification("Vanish Warning", "§b" + String.valueOf(mc.getNetHandler().getPlayerInfo(var5).getDisplayName()), 2500L, NotificationType.notificationType);
                        SimpleDateFormat var6 = new SimpleDateFormat("hh:mm a");
                        Date var7 = new Date();
                        ChatUtil.sendClientMessage("[" + ((DateFormat)var6).format(var7) + "] §b" + String.valueOf(mc.getNetHandler().getPlayerInfo(var5).getDisplayName()) + "is no longer §6Vanished");
                     }

                     this.vanishedPlayers.remove(var5);
                  }
               } catch (Exception var8) {
                  NotificationManager.getInstance().post("Vanish Error", "§cSomething happened.");
               }
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var9 = (PacketEvent)var1;
            Packet var10 = var9.getPacket();
            if (mc.theWorld != null && var10 instanceof S38PacketPlayerListItem) {
               S38PacketPlayerListItem var11 = (S38PacketPlayerListItem)var10;
               if (var11.getAction() == S38PacketPlayerListItem$Action.UPDATE_LATENCY) {
                  for(S38PacketPlayerListItem$AddPlayerData var13 : client.util.DecompilerRuntime.<S38PacketPlayerListItem$AddPlayerData>asIterable(var11.f())) {
                     if (mc.getNetHandler().getPlayerInfo(var13.profile.getId()) == null && !this.isUUID(var13.profile.getId())) {
                        this.getStringForUUID(var13.profile.getId());
                     }
                  }
               }
            }
         }

      }
   }

   public String getStringForUUID(UUID var1) {
      Thread var2 = new Thread(() -> this.lambda$getName$0((java.util.UUID)null));
      var2.start();
      return this.resolvedName;
   }

   public boolean isUUID(UUID var1) {
      if (this.vanishedPlayers.contains(var1)) {
         return true;
      } else {
         for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
            if (var4 instanceof EntityPlayerSP && var4.getUniqueID().equals(var1)) {
               return true;
            }
         }

         this.vanishedPlayers.add(var1);
         return false;
      }
   }

   public void lambda$getName$0(UUID var1) {
      try {
         URL var3 = new URL("https://namemc.com/profile/" + var1.toString());
         URLConnection var4 = var3.openConnection();
         var4.setRequestProperty("User-Agent", "Mozilla/5.0 (Macintosh; U; Intel Mac OS X 10.7; en-US; rv:1.9.2.2) Gecko/20100316 Firefox/3.6.2");
         BufferedReader var5 = new BufferedReader(new InputStreamReader(var4.getInputStream()));
         Thread.sleep(500L);

         String var6;
         while((var6 = var5.readLine()) != null) {
            if (var6.contains("Error:") || var6.contains("404 (Not Found)")) {
               var5.close();
               throw new Exception();
            }

            if (var6.contains("<title>")) {
               this.resolvedName = var6.split("§")[0].trim().replaceAll("<title>", "").replaceAll("</title>", "").replaceAll("– Minecraft Profile – NameMC", "").replaceAll("â€“ Minecraft Profile â€“ NameMC", "").replaceAll(" - Minecraft Profile | NameMC", "");
            }
         }

         var5.close();
      } catch (Exception var7) {
         var7.printStackTrace();
         this.resolvedName = "(Failed) " + String.valueOf(var1);
         NotificationManager.getInstance().postNotification("Failed Name Check", this.resolvedName, 2500L, NotificationType.notificationType_2);
      }

      String var8 = " ";
      if (this.resolvedName.contains(var8)) {
         this.resolvedName = this.resolvedName.split(var8)[0];
      }

      if (!this.resolvedName.contains("(Failed) ")) {
         NotificationManager.getInstance().postNotification("Vanish Warning", "§b" + this.resolvedName + " is §6Vanished!", 2500L, NotificationType.notificationType_2);
         this.vanishTimer = -3200;
      }

   }
}
