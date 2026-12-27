package client.minecraft;

import client.util.RawInputManager;
import net.minecraft.util.MouseHelper;

public class RawInputMouseHelper extends MouseHelper {
   public void mouseXYChange() {
      this.deltaX = RawInputManager.counter.getAndSet(0);
      this.deltaY = -RawInputManager.counter_2.getAndSet(0);
   }
}
