package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.gui.spectator.categories.TeleportToPlayer;
import net.minecraft.client.gui.spectator.categories.TeleportToTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class BaseSpectatorGroup implements ISpectatorMenuView {
   public final List O = Lists.newArrayList();
   public static final String a = "Press a key to select a command, and again to use it.";

   public BaseSpectatorGroup() {
      this.O.add(new TeleportToPlayer());
      this.O.add(new TeleportToTeam());
   }

   public List s() {
      return this.O;
   }

   public IChatComponent b() {
      return new ChatComponentText("Press a key to select a command, and again to use it.");
   }
}
