package exhibition.management.command.impl;

import client.command.Command;
import client.module.LegacyCategory;
import client.module.Module;
import client.util.ChatUtil;
import exhibition.Client;
import exhibition.management.ModuleManager;

public class Hide extends Command {
   public boolean combatHidden = false;
   public boolean visualsHidden = false;
   public boolean playerHidden = false;
   public boolean movementHidden = false;
   public boolean otherHidden = false;
   public boolean minigamesHidden = false;

   public Hide(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         Module var3 = null;
         if (var1.length > 0) {
            if (var1[0].equalsIgnoreCase("clear")) {
               for(Module var7 : (Module[])Client.getModuleManager().getObjArray()) {
                  if (var7.getLegacyCategory() != LegacyCategory.legacyCategory_4) {
                     var7.setHidden(false);
                  }
               }
            }

            if (var1[0].equalsIgnoreCase("bind")) {
               for(Module var29 : (Module[])Client.getModuleManager().getObjArray()) {
                  if (var29.getKeybind().getKeyCode() == 0) {
                     var29.setHidden(true);
                  }
               }
            }

            var3 = Client.getModuleManager().computeModule(var1[0]);
         }

         if (var3 == null && !var1[0].equalsIgnoreCase("Visuals") && !var1[0].equalsIgnoreCase("Combat") && !var1[0].equalsIgnoreCase("Player") && !var1[0].equalsIgnoreCase("Movement") && !var1[0].equalsIgnoreCase("Other") && !var1[0].equalsIgnoreCase("Minigames / Fun")) {
            this.showUsage();
         } else {
            if (var1.length == 1) {
               if (var3 != null) {
                  var3.setHidden(!var3.isHidden());
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 " + var3.getMain() + " is now " + (!var3.isHidden() ? "§aShown" : "§cHidden") + "§8.");
                  ModuleManager.saveModules();
               }

               if (var1[0].equalsIgnoreCase("Visuals")) {
                  for(Module var30 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var30.getLegacyCategory() == LegacyCategory.legacyCategory_4) {
                        var30.setHidden(this.visualsHidden);
                     }
                  }

                  this.visualsHidden = !this.visualsHidden;
               }

               if (var1[0].equalsIgnoreCase("Combat")) {
                  for(Module var31 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var31.getLegacyCategory() == LegacyCategory.legacyCategory) {
                        var31.setHidden(this.combatHidden);
                     }
                  }

                  this.combatHidden = !this.combatHidden;
               }

               if (var1[0].equalsIgnoreCase("Player")) {
                  for(Module var32 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var32.getLegacyCategory() == LegacyCategory.legacyCategory_2) {
                        var32.setHidden(this.playerHidden);
                     }
                  }

                  this.playerHidden = !this.playerHidden;
               }

               if (var1[0].equalsIgnoreCase("Movement")) {
                  for(Module var33 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var33.getLegacyCategory() == LegacyCategory.legacyCategory_3) {
                        var33.setHidden(this.movementHidden);
                     }
                  }

                  this.movementHidden = !this.movementHidden;
               }

               if (var1[0].equalsIgnoreCase("Other")) {
                  for(Module var34 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var34.getLegacyCategory() == LegacyCategory.legacyCategory_5) {
                        var34.setHidden(this.otherHidden);
                     }
                  }

                  this.otherHidden = !this.otherHidden;
               }

               if (var1[0].equalsIgnoreCase("Minigames") || var1[0].equalsIgnoreCase("Fun")) {
                  for(Module var35 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var35.getLegacyCategory() == LegacyCategory.legacyCategory_6) {
                        var35.setHidden(this.minigamesHidden);
                     }
                  }

                  this.minigamesHidden = !this.minigamesHidden;
               }
            }

         }
      }
   }

   public String getHow() {
      return "hide <module name>";
   }
}
