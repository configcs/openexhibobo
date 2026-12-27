package exhibition.management.command;

import client.command.ApiCommand;
import client.command.ColorPaletteDebug;
import client.command.Command;
import client.command.CopyName;
import client.command.Ign;
import client.command.InspectCommand;
import client.command.IrcChatCommand;
import client.command.LoadCommand;
import client.command.MouseDebug;
import client.command.Plugins;
import client.command.RawInputCommand;
import client.command.SaveCommand;
import client.command.Say;
import client.command.SpotifyCommand;
import client.command.WaypointCommand;
import exhibition.management.command.impl.Bind;
import exhibition.management.command.impl.Clear;
import exhibition.management.command.impl.Config;
import exhibition.management.command.impl.Damage;
import exhibition.management.command.impl.FixEvents;
import exhibition.management.command.impl.Friend;
import exhibition.management.command.impl.Help;
import exhibition.management.command.impl.HelpIAmmUsingABlatantClientAndNeedToPanic;
import exhibition.management.command.impl.Hide;
import exhibition.management.command.impl.Macro;
import exhibition.management.command.impl.Nicks;
import exhibition.management.command.impl.NotificationTest;
import exhibition.management.command.impl.Settings;
import exhibition.management.command.impl.Target;
import exhibition.management.command.impl.Teleport;
import exhibition.management.command.impl.Toggle;
import exhibition.management.command.impl.VClip;
import java.util.Collection;
import java.util.HashMap;

public class CommandManager {
   public static final HashMap hashMap = new HashMap();

   public void registerCommand(String var1, Command var2) {
      hashMap.put(var1, var2);
   }

   public Collection getCollection() {
      return hashMap.values();
   }

   public Command computeCommand(String var1) {
      return (Command)hashMap.get(var1.toLowerCase());
   }

   public void registerCommands() {
      (new ColorPaletteDebug(new String[]{"Color", "c"}, "Saves colors and shit.")).processCommandManager(this);
      (new Damage(new String[]{"Damage", "d", "dmg", "kys", "suicide", "amandatodd"}, "Damages the player")).processCommandManager(this);
      (new LoadCommand(new String[]{"Load", "l"}, "Loads your settings from settings.txt")).processCommandManager(this);
      (new SaveCommand(new String[]{"Save", "s"}, "Save your settings from settings.txt")).processCommandManager(this);
      (new Toggle(new String[]{"Toggle", "t"}, "Toggles the module or changes toggle mode.")).processCommandManager(this);
      (new Settings(new String[]{"Setting", "set", "s"}, "Changing and listing settings for modules.")).processCommandManager(this);
      (new Help(new String[]{"Help", "halp", "h"}, "Help for commands.")).processCommandManager(this);
      (new Say(new String[]{"Sudo", "ssay"}, "Forge messages with color codes that only appear in your chat.")).processCommandManager(this);
      (new Bind(new String[]{"Bind", "key", "b"}, "Bind a key to a module.")).processCommandManager(this);
      (new Friend(new String[]{"Friend", "fr", "f"}, "Add and remove friends.")).processCommandManager(this);
      (new Target(new String[]{"Target", "focus", "tar", "vip", "priority"}, "Set the target for the Aura.")).processCommandManager(this);
      (new Clear(new String[]{"Clear", "cl", "clr"}, "Clears chat for you.")).processCommandManager(this);
      (new ApiCommand(new String[]{"Api", "api"}, "Replace Hypixel Api Keys to do some Hypixel stuff.")).processCommandManager(this);
      (new NotificationTest(new String[]{"Test", "nt"}, "Notifications test.")).processCommandManager(this);
      (new VClip(new String[]{"Vclip", "vc", "clip"}, "Clips you vertically.")).processCommandManager(this);
      (new WaypointCommand(new String[]{"Waypoint", "waypoints", "wp", "marker"}, "Waypoint command.")).processCommandManager(this);
      (new Config(new String[]{"Config", "configs", "cfg", "cfgs"}, "Config management.")).processCommandManager(this);
      (new Hide(new String[]{"Hide", "hidden", "visible", "vis", "hi"}, "Hide/Show modules.")).processCommandManager(this);
      (new Plugins(new String[]{"Plugins", "plugin", "pluginscanner", "scanner"}, "Scans for server plugins.")).processCommandManager(this);
      (new HelpIAmmUsingABlatantClientAndNeedToPanic(new String[]{"Panic", "imgettingscreenshared", "panick", "codered"}, "Does what a GHOST client does?")).processCommandManager(this);
      new FixEvents(new String[]{"FixEvents", "fix", "events"}, "Resets Event Registry to fix bugged modules.");
      (new Teleport(new String[]{"Teleport", "tp", "tpto"}, "Teleports you to a certain player/position.")).processCommandManager(this);
      (new CopyName(new String[]{"Name", "username", "copy"}, "Copies your name to your clipboard.")).processCommandManager(this);
      (new InspectCommand(new String[]{"View", "inspect", "v"}, "Lets you view information on a players armor/held item.")).processCommandManager(this);
      (new Nicks(new String[]{"Nicks", "nick", "n"}, "Lists all nicked players in your lobby + denicked names.")).processCommandManager(this);
      (new Macro(new String[]{"Macro", "macros"}, "Binds a chat message/command to a key.")).processCommandManager(this);
      (new RawInputCommand(new String[]{"RawInput", "rawinput"}, "Raw Mouse Input Relative Stuff , toggle: Toggle Raw Mouse Input State , rescan: Rescan Your Mouse Device.")).processCommandManager(this);
      (new Ign(new String[]{"ign", "IGN"}, "Copy your in-game-name")).processCommandManager(this);
      (new MouseDebug(new String[]{"mousedebug", "mde"}, "Copy your in-game-name")).processCommandManager(this);
      (new IrcChatCommand()).processCommandManager(this);
      (new SpotifyCommand(new String[]{"spotify", "spot"}, "set secret id and client id.")).processCommandManager(this);
   }
}
