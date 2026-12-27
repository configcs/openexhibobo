package exhibition.management.command.impl;

import client.command.Command;
import client.util.ChatUtil;
import client.util.ValueParser;
import java.util.List;

public class VClip extends Command {
   public VClip(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         if (var1.length == 1) {
            if (var1[0].equalsIgnoreCase("down")) {
               for(double var3 = (double)2.0F; var3 <= (double)10.0F; var3 += (double)0.5F) {
                  List var5 = this.mc.theWorld.t(this.mc.thePlayer, this.mc.thePlayer.boundingBox.offset((double)0.0F, -var3, (double)0.0F));
                  if (var5.size() == 0) {
                     this.mc.thePlayer.setPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY - var3, this.mc.thePlayer.posZ);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §aTeleported " + String.valueOf(var3).replace(".0", "") + " blocks downwards.");
                     return;
                  }
               }

               ChatUtil.sendClientMessage("§4[§cE§4]§7 §cCould not find suitable spot within 10 blocks.");
               return;
            }

            if (ValueParser.isInteger(var1[0].replace(".", ""))) {
               this.mc.thePlayer.setPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + Double.parseDouble(var1[0]), this.mc.thePlayer.posZ);
               return;
            }
         }

         this.showUsage();
      }
   }

   public String getHow() {
      return "<Distance>";
   }
}
