package net.minecraft.client.gui.spectator;

import net.minecraft.util.IChatComponent;

public interface ISpectatorMenuObject {
   void r(SpectatorMenu var1);

   IChatComponent getSpectatorName();

   void a(float var1, int var2);

   boolean r();
}
