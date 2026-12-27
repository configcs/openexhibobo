package client.misc;

import com.viaversion.viaversion.api.platform.PlatformTask;
import com.viaversion.viaversion.api.scheduler.Task;
import com.viaversion.viaversion.api.scheduler.TaskStatus;

public class PlatformTaskWrapper implements PlatformTask {
   public final Task task;

   public PlatformTaskWrapper(Task var1) {
      this.task = var1;
   }

   /** @deprecated */
   @Deprecated
   public Task getTask() {
      return this.task;
   }

   public void cancel() {
      this.task.cancel();
   }

   /** @deprecated */
   @Deprecated
   public TaskStatus getStatus() {
      return this.getTask().status();
   }
}
