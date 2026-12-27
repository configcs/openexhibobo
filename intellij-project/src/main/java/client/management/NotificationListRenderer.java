package client.management;

import client.util.ColorUtil;
import client.util.ListCallback;
import exhibition.Client;
import java.util.List;

public class NotificationListRenderer implements ListCallback {
   public void onList(List var1) {
      int var3 = 3;

      for(Notification var5 : client.util.DecompilerRuntime.<Notification>asIterable(var1)) {
         var5.smoothTransition.update((float)var5.targetAlpha);
         var5.smoothValue.transitionTo((double)60.0F, (double)var3, 0.35F);
         Client.tTFFontRenderer_7.drawStringWithShadow(var5.getText(), (double)60.0F, (double)var5.smoothValue.getSecondaryValue(), ColorUtil.grayscale(255, (int)var5.smoothTransition.getIntValue()));
         var3 += 5;
         if (var5.getCurrentTimeMillis() >= var5.getTime_2() + var5.getTime()) {
            var5.targetAlpha = 0;
            if (var5.smoothTransition.getIntValue() <= 0.0F) {
               var1.remove(var5);
            }
         }
      }

   }
}
