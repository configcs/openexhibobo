package client.gui.click;

import client.util.MouseGrabSetting;
import client.util.Setting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClickGuiSettings {
   public static List settings = new ArrayList();
   public static Setting loadBinds = new Setting("Load Binds", false, "Load binds from configs.");
   public static Setting loadVisuals = new Setting("Load Visuals", false, "Load visuals from configs.");
   public static Setting scaleFix = new Setting("Scale Fix", true, "Forces the ClickGUI to be the same size regardless of scale.");
   public static Setting debug = new Setting("Debug", false, "Enables some debug features in the client.");
   public static Setting showCape = new Setting("Show Cape", true, "Renders a custom cape on your player.");
   public static Setting keepPriority = new Setting("Keep Priority", true, "Prioritized players are not reset each match.");
   public static Setting showFlags = new Setting("Show Flags", false, "Shows predicted NCP flags in chat.");
   public static Setting centerNotifs = new Setting("Center Notifs", false, "Centers Notifications under your crosshair.");
   public static Setting showCursor = new MouseGrabSetting("Show Cursor", true, "Shows your real cursor in ClickGUI.");
   public static Setting thudwidth = new Setting("THUDWIDTH", (double)0.5078125F, "", 0.01, (double)0.0F, (double)1.0F);
   public static Setting thudheight = new Setting("THUDHEIGHT", 0.569444444, "", 0.01, (double)0.0F, (double)1.0F);
   public static Setting khudwidth = new Setting("KHUDWIDTH", 0.569444444, "", 0.01, (double)0.0F, (double)1.0F);
   public static Setting khudheight = new Setting("KHUDHEIGHT", 0.569444444, "", 0.01, (double)0.0F, (double)1.0F);

   static {
      settings.addAll(Arrays.asList(loadBinds, loadVisuals, centerNotifs, showCursor, scaleFix, debug, showCape, keepPriority, showFlags, thudwidth, thudheight, khudwidth, khudheight));
   }
}
