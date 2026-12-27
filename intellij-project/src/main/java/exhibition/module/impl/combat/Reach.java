package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.ReachEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Random;

public class Reach extends Module {
   public Setting distance = new Setting("DISTANCE", 3.1, "Extra Distance to target", 0.01, (double)3.0F, (double)6.0F);
   public Setting chance = new Setting("CHANCE", 100, "Extra Distance to target", (double)1.0F, (double)0.0F, (double)100.0F);
   public static final DecimalFormat decimalFormat;
   public final Random random = new Random();
   public boolean chancePassed = true;

   public Reach(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.distance, this.chance});
   }

   @EventSubscribe(
      x = {ReachEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null || mc.theWorld != null) {
         this.setText(decimalFormat.format(this.distance.getValue()));
         if (var1 instanceof ReachEvent) {
            ReachEvent var2 = (ReachEvent)var1;
            if (this.chancePassed) {
               var2.setVal(Math.max(var2.getVal(), ((Number)this.distance.getValue()).doubleValue() + (double)0.5F));
            }
         }

         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick()) {
               this.chancePassed = this.random.nextDouble() <= ((Number)this.chance.getValue()).doubleValue() / (double)100.0F;
            }
         }

      }
   }

   static {
      decimalFormat = new DecimalFormat("0.0#", new DecimalFormatSymbols(Locale.US));
   }
}
