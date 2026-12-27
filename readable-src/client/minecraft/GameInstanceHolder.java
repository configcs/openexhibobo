package client.minecraft;

import net.minecraft.client.Minecraft;

public interface GameInstanceHolder {
   Minecraft mc = Minecraft.getMinecraft();
}
