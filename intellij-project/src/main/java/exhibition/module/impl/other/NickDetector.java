package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.management.NickDetectorManager;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.HttpUtil;
import client.util.ItemStackEntry;
import client.util.Setting;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.security.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.network.play.server.S38PacketPlayerListItem$AddPlayerData;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.StringUtils;

public class NickDetector extends Module {
   public final Setting disconnect = new Setting("DISCONNECT", false, "Notifies you if a nicked player disconnects. §e(May help identify Staff)");
   public final Setting denick = new Setting("DENICK", true, "Attempts to reveal the name of nicked players.");
   public final Setting vanish = new Setting("VANISH", true, "Attempts to reveal vanished players.");
   public final List equipmentEntries = new CopyOnWriteArrayList();
   public final exhibition.util.Timer timer = new exhibition.util.Timer();
   public final exhibition.util.Timer timer_2 = new exhibition.util.Timer();
   public final exhibition.util.Timer timer_3 = new exhibition.util.Timer();
   public int vanishCycleTicks = 0;
   List confirmedVanished = new ArrayList();
   List knownVanished = new ArrayList();
   List trackedNames = new ArrayList();
   List previousMissing = new ArrayList();
   List missingNames = new ArrayList();
   List scoreboardMembers = new ArrayList();
   boolean playerVisible = false;
   public int scoreboardMemberCount = 0;
   boolean vanishCooldownActive = false;
   int vanishCooldownTicks = 0;
   boolean includeTabNames = false;

   public NickDetector(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.disconnect);
      this.isSetting(this.denick);
      this.isSetting(this.vanish);
   }

   public void toggle() {
      super.toggle();
      NickDetectorManager.INSTANCE.hashMap_3.clear();
      NickDetectorManager.INSTANCE.hashMap_2.clear();
      NickDetectorManager.INSTANCE.hashMap.clear();
   }

   public void onWorldJoin() {
      this.confirmedVanished.clear();
      this.vanishCooldownActive = true;
      this.trackedNames.clear();
      this.includeTabNames = true;
      this.timer_3.reset();
   }

   public void scanVanishedPlayers() {
      if ((Boolean)this.vanish.getValue() && HypixelUtil.isScoreboardTitleContaining("PIT") && this.timer_2.matches(330L)) {
         this.timer_2.reset();
         this.scoreboardMemberCount = 0;
         this.scoreboardMembers.clear();

         try {
            if (this.vanishCycleTicks != 20) {
               ++this.vanishCycleTicks;
            } else {
               this.missingNames.clear();
               this.vanishCycleTicks = 0;

               for(String var3 : client.util.DecompilerRuntime.<String>asIterable(this.trackedNames)) {
                  this.playerVisible = false;

                  for(NetworkPlayerInfo var5 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(mc.getNetHandler().getPlayerInfoMap())) {
                     if (var5.getGameProfile().getName().contains(var3)) {
                        this.playerVisible = true;
                        break;
                     }
                  }

                  for(EntityPlayer var22 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
                     if (var22.getName().contains(var3)) {
                        this.playerVisible = true;
                        break;
                     }
                  }

                  if (!this.playerVisible && var3.length() != 10) {
                     this.missingNames.add(var3);
                  }
               }

               for(String var10 : client.util.DecompilerRuntime.<String>asIterable(this.previousMissing)) {
                  this.trackedNames.remove(var10);
               }

               this.previousMissing.clear();
               this.previousMissing.addAll(this.missingNames);
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }

         for(ScorePlayerTeam var17 : client.util.DecompilerRuntime.<ScorePlayerTeam>asIterable(mc.theWorld.getScoreboard().getTeams())) {
            for(String var6 : client.util.DecompilerRuntime.<String>asIterable(var17.getMembershipCollection())) {
               if (!var17.getTeamName().contains("team")) {
                  ++this.scoreboardMemberCount;
                  this.scoreboardMembers.add(var6);
               }
            }
         }

         for(EntityPlayer var18 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
            String var24 = var18.getName();
            if (!this.trackedNames.contains(var24) && !AntiBot.isEntity(var18)) {
               this.trackedNames.add(var24);
            }
         }

         if (this.timer_3.getElapsedTime() < 2000L) {
            this.includeTabNames = false;

            for(NetworkPlayerInfo var19 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(mc.getNetHandler().getPlayerInfoMap())) {
               int var25 = this.trackedNames.indexOf(var19.getGameProfile().getName());
               if (var25 == -1) {
                  this.trackedNames.add(var19.getGameProfile().getName());
               }
            }
         }

         for(String var20 : client.util.DecompilerRuntime.<String>asIterable(this.trackedNames)) {
            int var26 = this.scoreboardMembers.indexOf(var20);
            if (var26 != -1) {
               this.scoreboardMembers.remove(var26);
            }
         }

         if (this.vanishCooldownActive) {
            if (this.vanishCooldownTicks == 5) {
               this.vanishCooldownActive = false;
               this.vanishCooldownTicks = 0;
               return;
            }

            ++this.vanishCooldownTicks;
            return;
         }

         this.confirmedVanished.clear();

         for(String var21 : client.util.DecompilerRuntime.<String>asIterable(this.scoreboardMembers)) {
            if (this.knownVanished.contains(var21)) {
               this.confirmedVanished.add(var21);
               NotificationManager.getInstance().postNotification("Vanished Player", var21 + "§r may be vanished!", 5000L, NotificationType.notificationType_2);
            } else {
               this.knownVanished.add(var21);
            }
         }
      }

   }

   @EventSubscribe(
      x = {PlayerTickEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var18 = (PacketEvent)var1.getEvent();
            Packet var20 = var18.getPacket();
            if (var20 instanceof S38PacketPlayerListItem && (Boolean)this.disconnect.getValue()) {
               S38PacketPlayerListItem var23 = (S38PacketPlayerListItem)var20;

               for(S38PacketPlayerListItem$AddPlayerData var29 : client.util.DecompilerRuntime.<S38PacketPlayerListItem$AddPlayerData>asIterable(var23.getEntries())) {
                  if (var23.getAction() == S38PacketPlayerListItem$Action.REMOVE_PLAYER && NickDetectorManager.INSTANCE.isUUID(var29.getProfile().getId())) {
                     try {
                        NotificationManager.getInstance().postTyped("Nick Detector", mc.getNetHandler().getPlayerInfo(var29.getProfile().getId()).getGameProfile().getName() + " has left your game.", NotificationType.notificationType_3);
                     } catch (Exception var13) {
                     }
                  }
               }

            } else {
               if (var20 instanceof S04PacketEntityEquipment) {
                  S04PacketEntityEquipment var22 = (S04PacketEntityEquipment)var20;
                  Entity var25 = mc.theWorld.getEntityByID(var22.getEntityID());
                  if (var25 instanceof EntityPlayer) {
                     EntityPlayer var28 = (EntityPlayer)var25;
                     if (NickDetectorManager.INSTANCE.isNickname(var28.getName()) && !NickDetectorManager.INSTANCE.hashMap_2.containsKey(var28.getName())) {
                        ItemStack var32 = var22.getItemStack();
                        if (var32 != null && var32.hasTagCompound() && var32.getTagCompound().hasKey("ExtraAttributes", 10)) {
                           NBTTagCompound var34 = var32.getTagCompound().getCompoundTag("ExtraAttributes");
                           if (var34.hasKey("Nonce", 3)) {
                              try {
                                 long var36 = var34.getLong("Nonce");
                                 if (var36 <= 100L) {
                                    return;
                                 }

                                 this.equipmentEntries.add(new ItemStackEntry(var28.getName(), var32));
                              } catch (Exception var14) {
                              }
                           }
                        }
                     }
                  }
               }

            }
         } else {
            if (var1 instanceof PlayerTickEvent) {
               if (mc.currentScreen instanceof GuiChest && this.timer.matches(1000L)) {
                  this.timer.reset();
                  GuiChest var3 = (GuiChest)mc.currentScreen;
                  String var4 = var3.lowerChestInventory.getDisplayName().getUnformattedText();
                  if (var3.lowerChestInventory.hasCustomName() && var4.contains("Profile Viewer")) {
                     ItemStack var5 = var3.lowerChestInventory.getStackInSlot(11);
                     if (var5 != null && var5.getItem() == Items.skull && var5.getMetadata() == 3) {
                        String var6 = var5.getDisplayName();
                        if (var6.contains(" ") && var6.endsWith("§f")) {
                           var6 = StringUtils.stripControlCodes(var6.split(" ")[1].replace("§f", ""));
                        }

                        if (NickDetectorManager.INSTANCE.hashMap_3.containsKey(StringUtils.stripControlCodes(var6)) && NickDetectorManager.INSTANCE.isNickname(StringUtils.stripControlCodes(var6)) && !NickDetectorManager.INSTANCE.hashMap_2.containsKey(StringUtils.stripControlCodes(var6))) {
                           GameProfile var7 = null;
                           if (var5.hasTagCompound()) {
                              NBTTagCompound var8 = var5.getTagCompound();
                              if (var8.hasKey("SkullOwner", 10)) {
                                 var7 = NBTUtil.readGameProfileFromNBT(var8.getCompoundTag("SkullOwner"));
                              } else if (var8.hasKey("SkullOwner", 8) && var8.getString("SkullOwner").length() > 0) {
                                 var7 = new GameProfile((UUID)null, var8.getString("SkullOwner"));
                              }
                           }

                           if (var7 != null && var7.getId() != null) {
                              String var30 = String.valueOf(var7.getId());
                              Connection var9 = new Connection("https://sessionserver.mojang.com/session/minecraft/profile/" + var30);
                              HttpUtil.processConnection(var9);
                              JsonObject var10 = (JsonObject)JsonParser.parseString(var9.getText_3());
                              if (var10.has("name")) {
                                 String var11 = var10.get("name").getAsString();
                                 if (var11 != null) {
                                    NickDetectorManager.INSTANCE.hashMap_2.put(var6, var11);
                                    NotificationManager.getInstance().postNotification("Nick Detector", var6 + " may be " + var11 + "!*", 2500L, NotificationType.notificationType);
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               HashMap var17 = new HashMap();
               if (NickDetectorManager.INSTANCE.isResolving || mc.thePlayer == null || !mc.thePlayer.isAllowEdit() || mc.thePlayer.ticksExisted < 100) {
                  return;
               }

               try {
                  NetHandlerPlayClient var19 = mc.thePlayer.sendQueue;

                  for(NetworkPlayerInfo var27 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(GuiPlayerTabOverlay.C.sortedCopy(var19.getPlayerInfoMap()))) {
                     GameProfile var31 = var27.getGameProfile();
                     if (var31 != null && !var31.equals(mc.thePlayer.getGameProfile())) {
                        ChatComponentText var33 = new ChatComponentText(ScorePlayerTeam.formatPlayerName(var27.getPlayerTeam(), var31.getName()));
                        String var35 = var33.getFormattedText();
                        String var37 = var31.getName();
                        if (!var35.equals("§r" + var37) && !var35.equals(var37) && !var35.equals("§r" + var37 + "§r") && !var35.equals(var37 + "§r")) {
                           try {
                              if (!NickDetectorManager.INSTANCE.hashMap_3.containsKey(var37) && var31.getId().version() == 1 && !NickDetectorManager.INSTANCE.isGameProfile(var31)) {
                                 if (NickDetectorManager.INSTANCE.hashMap_2.containsKey(var37)) {
                                    NotificationManager.getInstance().postNotification("Nick Detector", var37 + " may be " + (String)NickDetectorManager.INSTANCE.hashMap_2.get(var37) + "! (S)", 2500L, NotificationType.notificationType);
                                 } else {
                                    NotificationManager.getInstance().postNotification("Nick Detector", var37 + " is in /nick!", 2500L, NotificationType.notificationType);
                                 }

                                 NickDetectorManager.INSTANCE.hashMap_3.put(var37, var31.getId());
                              }
                           } catch (Exception var15) {
                              var15.printStackTrace();
                           }

                           if (!NickDetectorManager.INSTANCE.hashMap_3.containsKey(var37) || (Boolean)this.denick.getValue() && (NickDetectorManager.INSTANCE.isNickname(var37) || NickDetectorManager.INSTANCE.hashMap_2.containsKey(var37))) {
                              var17.put(var37, var31.getId());
                           }
                        }
                     }
                  }
               } catch (Exception var16) {
                  var16.printStackTrace();
               }

               if (!var17.isEmpty()) {
                  NickDetectorManager.INSTANCE.processHashMap(var17);
               }
            }

         }
      }
   }
}
