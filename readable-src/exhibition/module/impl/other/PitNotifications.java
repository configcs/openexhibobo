package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.management.NotificationType;
import client.management.SettingGroup;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import org.lwjgl.opengl.GL11;

public class PitNotifications extends Module {
   public final SettingGroup settingGroup;
   public final Setting sewerChest = new Setting("SEWER CHEST", true);
   public final List trackedItems = new CopyOnWriteArrayList();
   public final List droppedItems = new CopyOnWriteArrayList();

   public PitNotifications(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("SELFISH", new Setting("SELF-ONLY", true, "Only notifies you of messages that pertain to you."));
      Setting[] var2 = new Setting[]{new Setting("MAJOR EVENT", true), new Setting("MINOR EVENT", true), new Setting("MEGASTREAK", true), new Setting("STREAK", true), new Setting("BOUNTY", true), new Setting("TRADE REQUEST", true), new Setting("NIGHT QUEST", true), new Setting("DRAGON EGG", true), new Setting("MYSTIC DROP", true), this.sewerChest};
      this.settingMap.put("OPTIONS", new Setting("OPTIONS", this.settingGroup = new SettingGroup("Notifications", var2), "Things to notify"));
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render3DEvent && this.settingGroup.isSettingEnabled("MYSTIC DROP")) {
         if (this.droppedItems.size() == 0) {
            return;
         }

         Render3DEvent var3 = (Render3DEvent)var1.getEvent();
         boolean var4 = mc.gameSettings.viewBobbing;
         GL11.glLoadIdentity();
         mc.gameSettings.viewBobbing = false;
         mc.entityRenderer.orientCamera(var3.partialTicks);
         GlStateManager.pushMatrix();

         for(EntityItem var6 : client.util.DecompilerRuntime.<EntityItem>asIterable(this.droppedItems)) {
            double var7 = var6.lastTickPosX + (var6.posX - var6.lastTickPosX) * (double)var3.partialTicks - RenderManager.P;
            double var9 = var6.lastTickPosY + (var6.posY - var6.lastTickPosY) * (double)var3.partialTicks - RenderManager.g;
            double var11 = var6.lastTickPosZ + (var6.posZ - var6.lastTickPosZ) * (double)var3.partialTicks - RenderManager.m;
            RenderUtil.drawLineFromPlayer(var7, var9, var11, ColorUtil.toArgb(255, 156, 0));
         }

         GlStateManager.popMatrix();
         mc.gameSettings.viewBobbing = var4;
      }

      if (var1 instanceof PlayerTickEvent) {
         this.droppedItems.removeIf((java.lang.Object p0) -> PitNotifications.lambda$onEvent$0(((net.minecraft.entity.item.EntityItem) p0)));

         for(EntityItem var28 : client.util.DecompilerRuntime.<EntityItem>asIterable(new ArrayList(this.trackedItems))) {
            if (mc.theWorld.getLoadedEntityList().contains(var28)) {
               ItemStack var30 = var28.getEntityItem();
               if (var30.hasTagCompound() && var30.getTagCompound().hasKey("ExtraAttributes", 10)) {
                  long var34 = -1L;
                  NBTTagCompound var8 = var30.getTagCompound().getCompoundTag("ExtraAttributes");
                  if (var8.hasKey("Nonce", 3)) {
                     try {
                        var34 = var8.getLong("Nonce");
                     } catch (Exception var25) {
                     }

                     List var40 = HypixelUtil.getListForItemStack(var30);
                     String var10 = var40.size() == 0 ? "" : Arrays.toString(var40.toArray());
                     NotificationManager var10000 = NotificationManager.getInstance();
                     String var10001 = var30.getDisplayName();
                     var10000.postNotification(var10001 + " §rhas dropped! (" + (int)mc.thePlayer.getDistanceToEntity(var28) + "m)", var10 + (var34 > 1000L ? " (" + var34 + ")" : ""), 5000L, NotificationType.notificationType);
                     System.out.println(var10);
                     this.droppedItems.add(var28);
                  }
               }

               this.trackedItems.remove(var28);
            } else {
               this.trackedItems.remove(var28);
            }
         }
      }

      if (var1 instanceof PacketEvent) {
         PacketEvent var27 = (PacketEvent)var1.getEvent();
         if (mc.thePlayer == null || mc.theWorld == null) {
            return;
         }

         Packet var29 = var27.getPacket();
         if (var29 instanceof S1CPacketEntityMetadata) {
            S1CPacketEntityMetadata var31 = (S1CPacketEntityMetadata)var29;
            Entity var35 = mc.theWorld.getEntityByID(var31.getEntityId());
            if (var35 instanceof EntityItem && !this.trackedItems.contains(var35)) {
               this.trackedItems.add((EntityItem)var35);
            }
         }

         if (var29 instanceof S0DPacketCollectItem) {
            S0DPacketCollectItem var32 = (S0DPacketCollectItem)var29;
            Entity var36 = mc.theWorld.getEntityByID(var32.getCollectedItemEntityID());
            EntityLivingBase var39 = (EntityLivingBase)mc.theWorld.getEntityByID(var32.getEntityID());
            if (var36 instanceof EntityItem && this.droppedItems.contains(var36) && var39 != null) {
               NotificationManager.getInstance().postNotification(((EntityItem)var36).getEntityItem().getDisplayName(), "Item was picked up by " + var39.getName(), 5000L, NotificationType.notificationType);
               this.droppedItems.remove(var36);
            }
         }

         if (var29 instanceof S02PacketChat) {
            S02PacketChat var33 = (S02PacketChat)var29;
            String var37 = var33.getChatComponent().getFormattedText();
            if (var37.contains("§r§d§lMINOR EVENT!") && this.settingGroup.isSettingEnabled("MINOR EVENT")) {
               try {
                  var37 = var37.replace("§r§d§lMINOR EVENT! ", "");
                  NotificationManager.getInstance().postNotification("§r§d§lMINOR EVENT!", var37, 5000L, NotificationType.notificationType);
               } catch (Exception var24) {
               }
            }

            if ((Boolean)this.sewerChest.getValue() && var37.contains("SEWERS!") && var37.toLowerCase().contains("spawned")) {
               try {
                  NotificationManager.getInstance().postNotification("§3§lSEWERS!", "A sewers chest has spawned!", 2000L, NotificationType.notificationType_4);
               } catch (Exception var23) {
               }
            }

            if (var37.contains("§5§lMAJOR EVENT!") && this.settingGroup.isSettingEnabled("MAJOR EVENT")) {
               try {
                  var37 = var37.replace("§5§lMAJOR EVENT! ", "");
                  NotificationManager.getInstance().postNotification("§5§lMAJOR EVENT!", var37, 5000L, NotificationType.notificationType);
               } catch (Exception var22) {
               }
            }

            if (var37.contains("§9§lNIGHT QUEST!") && this.settingGroup.isSettingEnabled("NIGHT QUEST")) {
               try {
                  var37 = var37.replace("§9§lNIGHT QUEST! ", "");
                  NotificationManager.getInstance().postNotification("§9§lNIGHT QUEST!", var37, 5000L, NotificationType.notificationType);
               } catch (Exception var21) {
               }
            }

            if (var37.contains("§6§lTRADE REQUEST!") && this.settingGroup.isSettingEnabled("TRADE REQUEST")) {
               try {
                  var37 = var37.replace("§6§lTRADE REQUEST! ", "");
                  NotificationManager.getInstance().postNotification("§6§lTRADE REQUEST!", var37, 5000L, NotificationType.notificationType);
               } catch (Exception var20) {
               }
            }

            if (var37.contains("§r§5§lDRAGON EGG!") && this.settingGroup.isSettingEnabled("DRAGON EGG")) {
               try {
                  var37 = var37.replace("§r§5§lDRAGON EGG! ", "");
                  NotificationManager.getInstance().postNotification("§r§5§lDRAGON EGG!", var37, 5000L, NotificationType.notificationType);
               } catch (Exception var19) {
               }
            }

            if ((Boolean)((Setting)this.settingMap.get("SELFISH")).getValue() && var37.contains(mc.thePlayer.getName())) {
               if (var37.contains("§r§c§lSTREAK!") && this.settingGroup.isSettingEnabled("STREAK")) {
                  try {
                     var37 = var37.replace("§r§c§lSTREAK! ", "");
                     NotificationManager.getInstance().postNotification("§r§c§lSTREAK!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var18) {
                  }
               }

               if (var37.contains("§r§6§lBOUNTY!") && this.settingGroup.isSettingEnabled("BOUNTY")) {
                  try {
                     var37 = var37.replace("§r§6§lBOUNTY! ", "");
                     NotificationManager.getInstance().postNotification("§r§6§lBOUNTY!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var17) {
                  }
               }

               if (var37.contains("§r§c§lMEGASTREAK!") && this.settingGroup.isSettingEnabled("MEGASTREAK")) {
                  try {
                     var37 = var37.replace("§r§c§lMEGASTREAK! ", "");
                     NotificationManager.getInstance().postNotification("§r§c§lMEGASTREAK!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var16) {
                  }
               }
            }

            if (!(Boolean)((Setting)this.settingMap.get("SELFISH")).getValue()) {
               if (var37.contains("§r§c§lSTREAK!") && this.settingGroup.isSettingEnabled("STREAK")) {
                  try {
                     var37 = var37.replace("§r§c§lSTREAK! ", "");
                     NotificationManager.getInstance().postNotification("§r§c§lSTREAK!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var15) {
                  }
               }

               if (var37.contains("§r§6§lBOUNTY!") && this.settingGroup.isSettingEnabled("BOUNTY")) {
                  try {
                     var37 = var37.replace("§r§6§lBOUNTY! ", "");
                     NotificationManager.getInstance().postNotification("§r§6§lBOUNTY!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var14) {
                  }
               }

               if (var37.contains("§r§c§lMEGASTREAK!") && this.settingGroup.isSettingEnabled("MEGASTREAK")) {
                  try {
                     var37 = var37.replace("§r§c§lMEGASTREAK! ", "");
                     NotificationManager.getInstance().postNotification("§r§c§lMEGASTREAK!", var37, 5000L, NotificationType.notificationType);
                  } catch (Exception var13) {
                  }
               }
            }
         }
      }

   }

   public static boolean lambda$onEvent$0(EntityItem var0) {
      return !mc.theWorld.getLoadedEntityList().contains(var0);
   }
}
