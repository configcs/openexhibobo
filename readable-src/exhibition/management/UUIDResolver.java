package exhibition.management;

import client.management.NickDetectorManager;
import client.management.NotificationType;
import client.util.HttpUtil;
import client.util.ItemStackEntry;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.other.NickDetector;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import exhibition.util.security.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class UUIDResolver extends Thread {
   public final HashMap hashMap;
   final NickDetectorManager nickDetectorManager;

   public UUIDResolver(final NickDetectorManager var1, HashMap var2) {
      this.nickDetectorManager = var1;
      this.hashMap = var2;
   }

   public void run() {
      this.resolve();
   }

   public void resolve() {
      this.nickDetectorManager.isResolving = true;

      try {
         NickDetector var2 = (NickDetector)Client.getModuleManager().getObjectForClass(NickDetector.class);

         try {
            Iterator var3 = var2.equipmentEntries.iterator();
            if (var3.hasNext()) {
               ItemStackEntry var4 = (ItemStackEntry)var3.next();
               if (this.nickDetectorManager.hashMap_2.containsKey(var4.getText())) {
               }

               ItemStack var5 = var4.getItemStack();
               if (var5 != null && var5.hasTagCompound() && var5.getTagCompound().hasKey("ExtraAttributes", 10)) {
                  NBTTagCompound var6 = var5.getTagCompound().getCompoundTag("ExtraAttributes");
                  if (var6.hasKey("Nonce", 3)) {
                     try {
                        long var7 = var6.getLong("Nonce");
                        if (var7 <= 100L) {
                        }

                        String var9 = String.valueOf(var7);
                        Connection var10 = new Connection("https://pitpanda.rocks/api/itemsearch/nonce" + var9);
                        HttpUtil.processConnection(var10);
                        JsonObject var11 = (JsonObject)JsonParser.parseString(var10.getText_3());
                        boolean var12 = var11.get("success").getAsBoolean();
                        if (var12) {
                           boolean var13 = var11.get("items").isJsonNull();
                           if (!var13) {
                              JsonArray var14 = var11.get("items").getAsJsonArray();
                              if (var14.size() > 0) {
                                 JsonObject var15 = var14.get(0).getAsJsonObject();
                                 if (var15.has("owner")) {
                                    String var16 = var15.get("owner").getAsString();
                                    Connection var17 = new Connection("https://sessionserver.mojang.com/session/minecraft/profile/" + var16);
                                    HttpUtil.processConnection(var17);
                                    JsonObject var18 = (JsonObject)JsonParser.parseString(var17.getText_3());
                                    this.nickDetectorManager.hashMap_4.put(var17.getText_3().hashCode(), System.currentTimeMillis());
                                    if (var18.has("name")) {
                                       String var19 = var18.get("name").getAsString();
                                       if (var19 != null) {
                                          this.nickDetectorManager.hashMap_2.put(var4.getText(), var19);
                                          NotificationManager.getInstance().postNotification("Nick Detector", var4.getText() + " may be " + var19 + "! (N1)", 2500L, NotificationType.notificationType);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     } catch (Exception var29) {
                     }

                     var3.remove();
                  }
               }
            }
         } catch (Exception var30) {
         }

         ArrayList var36 = new ArrayList();
         HashMap var37 = new HashMap();
         Iterator var38 = this.hashMap.entrySet().iterator();
         if (var38.hasNext()) {
            Map.Entry var41 = (Map.Entry)var38.next();
            if (!this.nickDetectorManager.isResolving || Minecraft.getMinecraft().thePlayer == null) {
               return;
            }

            if (this.nickDetectorManager.hashMap_3.containsKey(var41.getKey())) {
            }

            var37.put((String)var41.getKey(), (UUID)var41.getValue());
            var36.add((String)var41.getKey());
            if (var37.size() == 10) {
               this.nickDetectorManager.processHashMap_2(var37);
               var37.clear();
            }
         }

         if (!var37.isEmpty() && var37.size() <= 10) {
            this.nickDetectorManager.processHashMap_2(var37);
         }

         try {
            if (this.nickDetectorManager.isResolving && HypixelUtil.isScoreboardTitleContaining("PIT") && (Boolean)var2.denick.getValue()) {
               for(String var42 : client.util.DecompilerRuntime.<String>asIterable(this.hashMap.keySet())) {
                  if (this.nickDetectorManager.hashMap.containsKey(var42) || !this.nickDetectorManager.hashMap_3.containsKey(var42) || this.nickDetectorManager.hashMap_2.containsKey(var42)) {
                     break;
                  }

                  if (this.nickDetectorManager.isResolving && (Boolean)var2.denick.getValue() && Minecraft.getMinecraft().thePlayer != null) {
                     if (Minecraft.getMinecraft().theWorld == null) {
                     }

                     Minecraft var44 = Minecraft.getMinecraft();
                     EntityPlayer var8 = var44.theWorld.getPlayerEntityByName(var42);
                     if (var8 == null) {
                     }

                     int var49 = 0;
                     if (var49 < 45) {
                        ItemStack var53 = var8.inventoryContainer.getSlot(var49).getStack();
                        if (var53 != null && var53.hasTagCompound() && var53.getTagCompound().hasKey("ExtraAttributes", 10)) {
                           NBTTagCompound var56 = var53.getTagCompound().getCompoundTag("ExtraAttributes");
                           if (var56.hasKey("Nonce", 3)) {
                              try {
                                 long var60 = var56.getLong("Nonce");
                                 if (var60 <= 100L) {
                                 }

                                 String var65 = String.valueOf(var60);
                                 Connection var67 = new Connection("https://pitpanda.rocks/api/itemsearch/nonce" + var65);
                                 HttpUtil.processConnection(var67);
                                 JsonObject var68 = (JsonObject)JsonParser.parseString(var67.getText_3());
                                 boolean var70 = var68.get("success").getAsBoolean();
                                 if (var70) {
                                    boolean var72 = var68.get("items").isJsonNull();
                                    if (!var72) {
                                       JsonArray var74 = var68.get("items").getAsJsonArray();
                                       if (var74.size() > 0) {
                                          JsonObject var20 = var74.get(0).getAsJsonObject();
                                          if (var20.has("owner")) {
                                             String var21 = var20.get("owner").getAsString();
                                             Connection var22 = new Connection("https://sessionserver.mojang.com/session/minecraft/profile/" + var21);
                                             HttpUtil.processConnection(var22);
                                             JsonObject var23 = (JsonObject)JsonParser.parseString(var22.getText_3());
                                             this.nickDetectorManager.hashMap_4.put(var22.getText_3().hashCode(), System.currentTimeMillis());
                                             if (var23.has("name")) {
                                                String var24 = var23.get("name").getAsString();
                                                if (var24 != null && !var42.equals(var24)) {
                                                   this.nickDetectorManager.hashMap_2.put(var42, var24);
                                                   NotificationManager.getInstance().postNotification("Nick Detector", var42 + " may be " + var24 + "! (N2)", 2500L, NotificationType.notificationType);
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              } catch (Exception var28) {
                                 var28.printStackTrace();
                              }
                           }
                        }

                        ++var49;
                     }
                     break;
                  }
               }
            }
         } catch (Exception var32) {
            var32.printStackTrace();
         }

         ArrayList var40 = new ArrayList();
         Timer var43 = new Timer();

         try {
            if (this.nickDetectorManager.isResolving && Client.INSTANCE.hypixelApiKey != null && !Client.INSTANCE.hypixelApiKey.equals("") && this.nickDetectorManager.hashMap_5.size() <= 120) {
               Iterator var45 = this.hashMap.keySet().iterator();
               if (var45.hasNext()) {
                  String var47 = (String)var45.next();
                  String var51 = "";

                  try {
                     if (!this.nickDetectorManager.isResolving || Minecraft.getMinecraft().thePlayer == null) {
                        return;
                     }

                     if (this.nickDetectorManager.hashMap.containsKey(var47) && this.nickDetectorManager.hashMap_3.containsKey(var47)) {
                        Connection var54 = new Connection("https://api.hypixel.net/player");
                        var54.computeConnection_2(new String[]{"key", Client.INSTANCE.hypixelApiKey});
                        var54.computeConnection_2(new String[]{"uuid", ((UUID)this.hashMap.get(var47)).toString()});
                        HttpUtil.processConnection(var54);
                        JsonObject var57 = (JsonObject)JsonParser.parseString(var54.getText_3());
                        boolean var61 = var57.get("success").getAsBoolean();
                        if (var61) {
                           boolean var63 = var57.get("player").isJsonNull();
                           if (var63) {
                              NotificationManager.getInstance().postNotification("Nick Detector", var47 + " is in /nick! (Valid Name)", 2500L, NotificationType.notificationType);
                              this.nickDetectorManager.hashMap.remove(var47);
                              var40.add(var47);
                           }
                        }

                        this.nickDetectorManager.hashMap_5.put(var47.hashCode(), System.currentTimeMillis());
                     }
                  } catch (Exception var33) {
                     System.out.println(var51);
                     var33.printStackTrace();
                  }

                  Thread.sleep(Math.min(Math.max(1000L - var43.getElapsedTime(), 0L), 1000L) + 100L);
                  var43.reset();
               }
            }
         } catch (Exception var34) {
            var34.printStackTrace();
         }

         try {
            if (this.nickDetectorManager.isResolving && HypixelUtil.isScoreboardTitleContaining("PIT") && (Boolean)var2.denick.getValue()) {
               for(String var48 : client.util.DecompilerRuntime.<String>asIterable(var40)) {
                  if (this.nickDetectorManager.hashMap.containsKey(var48) || this.nickDetectorManager.hashMap_2.containsKey(var48)) {
                     break;
                  }

                  if (this.nickDetectorManager.isResolving && (Boolean)var2.denick.getValue() && Minecraft.getMinecraft().thePlayer != null) {
                     if (Minecraft.getMinecraft().theWorld == null) {
                     }

                     Minecraft var52 = Minecraft.getMinecraft();
                     EntityPlayer var55 = var52.theWorld.getPlayerEntityByName(var48);
                     if (var55 == null) {
                     }

                     int var58 = 0;
                     if (var58 < 45) {
                        ItemStack var62 = var55.inventoryContainer.getSlot(var58).getStack();
                        if (var62 != null && var62.hasTagCompound() && var62.getTagCompound().hasKey("ExtraAttributes", 10)) {
                           NBTTagCompound var64 = var62.getTagCompound().getCompoundTag("ExtraAttributes");
                           if (var64.hasKey("Nonce", 3)) {
                              try {
                                 long var66 = var64.getLong("Nonce");
                                 if (var66 <= 100L) {
                                 }

                                 String var69 = String.valueOf(var66);
                                 Connection var71 = new Connection("https://pitpanda.rocks/api/itemsearch/nonce" + var69);
                                 HttpUtil.processConnection(var71);
                                 JsonObject var73 = (JsonObject)JsonParser.parseString(var71.getText_3());
                                 boolean var75 = var73.get("success").getAsBoolean();
                                 if (var75) {
                                    boolean var76 = var73.get("items").isJsonNull();
                                    if (!var76) {
                                       JsonArray var77 = var73.get("items").getAsJsonArray();
                                       if (var77.size() > 0) {
                                          JsonObject var78 = var77.get(0).getAsJsonObject();
                                          if (var78.has("owner")) {
                                             String var79 = var78.get("owner").getAsString();
                                             Connection var80 = new Connection("https://sessionserver.mojang.com/session/minecraft/profile/" + var79);
                                             HttpUtil.processConnection(var80);
                                             JsonObject var25 = (JsonObject)JsonParser.parseString(var80.getText_3());
                                             this.nickDetectorManager.hashMap_4.put(var48.hashCode(), System.currentTimeMillis());
                                             if (var25.has("name")) {
                                                String var26 = var25.get("name").getAsString();
                                                if (var26 != null) {
                                                   this.nickDetectorManager.hashMap_2.put(var48, var26);
                                                   NotificationManager.getInstance().postNotification("Nick Detector", var48 + " may be " + var26 + "! (N3)", 2500L, NotificationType.notificationType);
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              } catch (Exception var27) {
                                 var27.printStackTrace();
                              }
                           }
                        }

                        ++var58;
                     }
                     break;
                  }
               }
            }
         } catch (Exception var31) {
            var31.printStackTrace();
         }
      } catch (Exception var35) {
         var35.printStackTrace();
         this.nickDetectorManager.isResolving = false;
      }

      this.nickDetectorManager.isResolving = false;
   }
}
