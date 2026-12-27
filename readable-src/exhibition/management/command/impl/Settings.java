package exhibition.management.command.impl;

import client.command.Command;
import client.management.SettingGroup;
import client.module.Module;
import client.module.data.ItemList;
import client.util.BlockList;
import client.util.ChatUtil;
import client.util.Setting;
import client.util.SettingMap;
import client.util.ValueParser;
import exhibition.Client;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class Settings extends Command {
   public Settings(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         Module var3 = null;
         if (var1.length > 0) {
            var3 = Client.getModuleManager().computeModule(var1[0]);
         }

         if (var3 == null) {
            this.showUsage();
         } else {
            if (var1.length == 1) {
               SettingMap var4 = var3.getSettingMap();
               String var10000 = String.valueOf(EnumChatFormatting.DARK_RED);
               String var10001 = var3.getMain();
               String var10002 = String.valueOf(EnumChatFormatting.DARK_GRAY);
               String var10003 = String.valueOf(EnumChatFormatting.DARK_RED);
               int var10 = var4.size();
               String var11 = var10003;
               String var12 = var10002;
               String var13 = var10001;
               String var14 = var10000;
               ChatUtil.sendClientMessage("§4[§cE§4]§7 [" + var14 + var13 + var12 + "] - Settings: " + var11 + var10);

               for(Setting var6 : client.util.DecompilerRuntime.<Setting>asIterable(var4.values())) {
                  if (var6 != null) {
                     this.processSetting(var6);
                  }
               }
            } else if (var1.length >= 2) {
               Setting var31 = this.computeSetting(var3.getSettingMap(), var1[1]);
               if (var31 == null) {
                  this.showUsage();
                  return;
               }

               if (var1.length == 2) {
                  this.processSetting(var31);
               } else if (var1.length >= 3) {
                  String var32 = var1[2];

                  try {
                     if (var31.getValue() instanceof Number) {
                        Object var33 = ValueParser.parseValue(var32, var31.getValue());
                        if (var33 != null) {
                           String var43 = var3.getMain();
                           String var47 = var31.getText().toLowerCase();
                           String var51 = String.valueOf(EnumChatFormatting.DARK_AQUA);
                           String var15 = String.valueOf(var33);
                           String var16 = var51;
                           String var17 = var47;
                           String var18 = var43;
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var18 + "'s " + var17 + " has been changed to: " + var16 + var15);
                           var31.setValue(var33);
                           var3.getSettingMap();
                           var3.save();
                           return;
                        }
                     } else {
                        if (var31.getValue().getClass().equals(String.class)) {
                           String var38 = var32.toString().replace("_", " ");
                           String var46 = var3.getMain();
                           String var50 = var31.getText().toLowerCase();
                           String var20 = String.valueOf(EnumChatFormatting.DARK_RED);
                           String var21 = var50;
                           String var22 = var46;
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var22 + "'s " + var21 + " has been changed to: " + var20 + var38);
                           var31.setValue(var38);
                           var3.getSettingMap();
                           var3.save();
                           return;
                        }

                        if (var31.getValue().getClass().equals(Boolean.class)) {
                           String var45 = var3.getMain();
                           String var49 = var31.getText().toLowerCase();
                           String var24 = String.valueOf(EnumChatFormatting.DARK_RED);
                           String var25 = var49;
                           String var26 = var45;
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var26 + "'s " + var25 + " has been changed to: " + var24 + var32);
                           var31.setValue(Boolean.parseBoolean(var32));
                           var3.getSettingMap();
                           var3.save();
                           return;
                        }

                        if (var31.getValue().getClass().equals(SettingGroup.class)) {
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 not supported.");
                           return;
                        }

                        if (var31.getValue().getClass().equals(BlockList.class)) {
                           if (var1.length == 4) {
                              if (!var32.equalsIgnoreCase("add") && !var32.equalsIgnoreCase("a")) {
                                 if (var32.equalsIgnoreCase("remove") || var32.equalsIgnoreCase("del") || var32.equalsIgnoreCase("d")) {
                                    String var37 = var1[3];
                                    BlockList var41 = (BlockList)var31.getValue();
                                    if (var41.removeBlock(var37)) {
                                       ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var37 + "§7\"§8 has been removed from §4" + var31.getText().toLowerCase());
                                    } else {
                                       ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var37 + "§7\"§8 is not in §4" + var31.getText().toLowerCase());
                                    }
                                 }
                              } else {
                                 String var36 = var1[3];
                                 BlockList var40 = (BlockList)var31.getValue();
                                 Block var42 = var40.computeBlock(var36);
                                 if (var42 == null) {
                                    ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var36 + "§7\"§8 is not a valid block.");
                                 } else {
                                    ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var42.getLocalizedName() + " has been added to §4" + var31.getText().toLowerCase());
                                 }
                              }
                           } else {
                              ChatUtil.sendClientMessage("§4[§cE§4]§7 You must enter a block name/ID.");
                           }

                           return;
                        }

                        if (var31.getValue().getClass().equals(ItemList.class)) {
                           if (var1.length == 4) {
                              if (!var32.equalsIgnoreCase("add") && !var32.equalsIgnoreCase("a")) {
                                 if (var32.equalsIgnoreCase("remove") || var32.equalsIgnoreCase("del") || var32.equalsIgnoreCase("d")) {
                                    String var35 = var1[3];
                                    ItemList var39 = (ItemList)var31.getValue();
                                    if (var39.removeItem(var35)) {
                                       ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var35 + "§7\"§8 has been removed from §4" + var31.getText().toLowerCase());
                                    } else {
                                       ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var35 + "§7\"§8 is not in §4" + var31.getText().toLowerCase());
                                    }
                                 }
                              } else {
                                 String var34 = var1[3];
                                 ItemList var7 = (ItemList)var31.getValue();
                                 Item var8 = var7.computeItem(var34);
                                 if (var8 == null) {
                                    ChatUtil.sendClientMessage("§4[§cE§4]§7 §7\"§c" + var34 + "§7\"§8 is not a valid item.");
                                 } else {
                                    String var44 = var8.getUnlocalizedName();
                                    String var9 = StatCollector.translateToLocal(var44 + ".name");
                                    ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var9 + " has been added to §4" + var31.getText().toLowerCase());
                                 }
                              }
                           } else {
                              ChatUtil.sendClientMessage("§4[§cE§4]§7 You must enter an item name/ID.");
                           }

                           return;
                        }
                     }
                  } catch (Exception var30) {
                  }

                  String var48 = var3.getMain();
                  String var27 = var31.getText();
                  String var28 = var48;
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 ERROR: Could not apply the value '" + var32 + "' to " + var28 + "'s " + var27);
               }
            }

         }
      }
   }

   public Setting computeSetting(SettingMap var1, String var2) {
      var2 = var2.toUpperCase();
      if (var1.containsKey(var2)) {
         return (Setting)var1.get(var2);
      } else {
         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(var1.keySet())) {
            if (var5.startsWith(var2)) {
               return (Setting)var1.get(var5);
            }
         }

         return null;
      }
   }

   public void processSetting(Setting var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         String var2 = var1.getType() == null ? var1.getValue().getClass().getSimpleName() : var1.getType().getTypeName();
         if (var2.contains(".")) {
            var2.substring(var2.lastIndexOf(".") + 1);
         }

         String var10000 = String.valueOf(EnumChatFormatting.GRAY);
         String var10001 = var1.getText().toLowerCase();
         String var10002 = String.valueOf(EnumChatFormatting.RESET);
         String var10003 = String.valueOf(EnumChatFormatting.DARK_RED);
         String var4 = String.valueOf(var1.getValue());
         String var5 = var10003;
         String var6 = var10002;
         String var7 = var10001;
         String var3 = var10000 + var7 + ": " + var6 + var5 + var4;
         ChatUtil.sendClientMessage(var3);
      }
   }

   public String getHow() {
      String var10000 = String.valueOf(EnumChatFormatting.ITALIC);
      String var10001 = String.valueOf(EnumChatFormatting.RESET);
      String var10002 = String.valueOf(EnumChatFormatting.ITALIC);
      String var1 = String.valueOf(EnumChatFormatting.RESET);
      String var2 = var10002;
      String var3 = var10001;
      String var4 = var10000;
      return "set <Module> " + var4 + "[optional]" + var3 + "<Option> " + var2 + "[optional]" + var1 + "<Value>";
   }
}
