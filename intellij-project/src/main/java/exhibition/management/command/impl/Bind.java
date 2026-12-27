package exhibition.management.command.impl;

import client.command.Command;
import client.module.Module;
import client.util.ChatUtil;
import client.util.KeyModifier;
import client.util.Keybind;
import exhibition.Client;
import exhibition.management.ModuleManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

public class Bind extends Command {
   public Bind(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else if (var1.length > 0 && var1[0].equalsIgnoreCase("list")) {
         int var18 = 0;

         for(Module var33 : (Module[])Client.getModuleManager().getObjArray()) {
            if (var33.getKeybind().getKeyCode() != 0) {
               ++var18;
            }
         }

         this.sendMessage("Binds [§b" + var18 + "§7]");

         for(Module var34 : (Module[])Client.getModuleManager().getObjArray()) {
            Keybind var37 = var34.getKeybind();
            if (var37.getKeyCode() != 0) {
               String var40 = var34.getMain();
               String var10002 = var37.getKeyModifier() == KeyModifier.None ? "" : var37.getKeyModifier().name() + " + ";
               String var9 = var37.getText();
               String var10 = var10002;
               String var11 = var40;
               this.sendMessage("§7- §b" + var11 + " §7=> " + var10 + var9);
            }
         }

      } else {
         Module var3 = var1.length > 0 ? Client.getModuleManager().computeModule(var1[0]) : null;
         if (var3 == null) {
            this.showUsage();
         } else {
            if (var1.length == 1) {
               Keybind var4 = var3.getKeybind();
               String var10000 = var3.getMain();
               String var10001 = var4.getKeyModifier() == KeyModifier.None ? "" : var4.getKeyModifier().name() + " + ";
               String var12 = var4.getText();
               String var13 = var10001;
               String var14 = var10000;
               ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var14 + ": " + var13 + var12);
            } else if (var1.length == 2) {
               String var19 = var1[1];
               boolean var5 = var19.equalsIgnoreCase("mouse3") || var19.equalsIgnoreCase("mouse4") || var19.equalsIgnoreCase("mouse5");
               if (!var5) {
                  int var6 = Keyboard.getKeyIndex(var19.toUpperCase());
                  if (var6 == 0 && !var19.equalsIgnoreCase("none")) {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 \"" + var19 + "\" is not a valid bind.");
                  } else {
                     Keybind var7 = new Keybind(var3, var6);
                     var3.processKeybind(var7);
                     Keybind var8 = var3.getKeybind();
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Set " + var3.getMain() + " to " + var8.getText());
                  }
               } else {
                  byte var26 = 100;
                  switch (var19.toLowerCase()) {
                     case "mouse3" -> var26 = 2;
                     case "mouse4" -> var26 = 3;
                     case "mouse5" -> var26 = 4;
                  }

                  if (var26 != 100) {
                     Keybind var31 = new Keybind(var3, var26, KeyModifier.None, true);
                     var3.processKeybind(var31);
                     Keybind var36 = var3.getKeybind();
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Set " + var3.getMain() + " to " + var36.getText());
                  }
               }
            } else if (var1.length == 3) {
               int var20 = Keyboard.getKeyIndex(var1[1].toUpperCase());
               if (var20 != 0) {
                  KeyModifier var23 = KeyModifier.computeKeyModifier(var1[2]);
                  Keybind var27 = new Keybind(var3, var20, var23, false);
                  var3.processKeybind(var27);
                  Keybind var32 = var3.getKeybind();
                  String var38 = var3.getMain();
                  String var39 = var32.getKeyModifier() == KeyModifier.None ? "" : var32.getKeyModifier().name() + " + ";
                  String var15 = var32.getText();
                  String var16 = var39;
                  String var17 = var38;
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Set " + var17 + " to " + var16 + var15);
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 \"" + var1[1] + "\" is not a valid bind.");
               }
            }

            ModuleManager.saveModules();
         }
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
      return "bind <Module/list> " + var4 + "[optional]" + var3 + "<Key> " + var2 + "[optional]" + var1 + "<Mask>";
   }
}
