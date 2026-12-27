package client.util;

import net.minecraft.util.ResourceLocation;

public interface ResourceProvider {
   Object getRegisteredObject();

   ResourceLocation getResourceLocation();

   Class getTargetClass();
}
