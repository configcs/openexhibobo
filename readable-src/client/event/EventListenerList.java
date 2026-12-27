package client.event;

import client.gui.click.ClickGuiSettings;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;

public class EventListenerList {
   public final Minecraft mc = Minecraft.getMinecraft();
   public final List listeners = new CopyOnWriteArrayList();

   public void dispatchEvent(Event var1) {
      boolean var3 = var1 instanceof ScreenOpenEvent || var1 instanceof PacketEvent;
      if (this.mc.thePlayer != null || var3) {
         boolean var4 = (Boolean)ClickGuiSettings.debug.getValue() && !var3;

         for(EventListener var6 : client.util.DecompilerRuntime.<EventListener>asIterable(this.listeners)) {
            if (var4) {
               this.mc.mcProfiler.startSection(var6.getMain());
            }

            var6.onEvent(var1);
            if (var4) {
               this.mc.mcProfiler.endSection();
            }
         }

      }
   }

   public void processEventListener(EventListener var1) {
      this.listeners.add(var1);
      this.listeners.sort(Comparator.comparing(EventListener::getPriority));
   }

   public void processEventListener_2(EventListener var1) {
      this.listeners.remove(var1);
   }

   public List getListeners() {
      return this.listeners;
   }
}
