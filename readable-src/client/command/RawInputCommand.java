package client.command;

import client.minecraft.RawInputMouseHelper;
import client.util.ChatUtil;
import client.util.RawInputManager;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MouseHelper;

public class RawInputCommand extends Command {
   public RawInputCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "rawinput toggle : Toggle Mouse Raw input , rawinput rescan : Rescan your Current mouse.";
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else if (var1.length != 1) {
         this.showUsage();
      } else {
         if (var1[0].equalsIgnoreCase("toggle")) {
            if (Client.isArmLinux()) {
               ChatUtil.sendClientMessage("Raw Input is not supported on Linux ARM64.");
               return;
            }

            if (Minecraft.getMinecraft().mouseHelper instanceof RawInputMouseHelper) {
               Minecraft.getMinecraft().mouseHelper = new MouseHelper();
               ChatUtil.sendClientMessage("Raw Input toggle has been successfully disabled.");
            } else {
               Minecraft.getMinecraft().mouseHelper = new RawInputMouseHelper();
               ChatUtil.sendClientMessage("Raw Input toggle has been successfully enabled.");
               if (this.mc.thePlayer != null && this.mc.theWorld != null) {
                  NotificationManager.getInstance().post("Raw Input", "Make sure your mouse refresh rate is equals to 500 or lower");
               }
            }
         }

         if (var1[0].equalsIgnoreCase("rescan")) {
            RawInputManager.resetMouse();
            ChatUtil.sendClientMessage("Rescanning input devices...");
         }

         if (var1[0].equalsIgnoreCase("clear")) {
            RawInputManager.resetCounters();
            ChatUtil.sendClientMessage("clear");
         }

      }
   }
}
