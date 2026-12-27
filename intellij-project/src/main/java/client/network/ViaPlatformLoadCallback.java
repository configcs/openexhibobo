package client.network;

import java.util.Map;

public class ViaPlatformLoadCallback implements ViaPlatformLoadListener {
   final Map resultMap;

   ViaPlatformLoadCallback(Map var1) {
      this.resultMap = var1;
   }

   public void onResponse(OptiFineHttpRequest var1, HttpResponse var2) {
      synchronized(this.resultMap) {
         this.resultMap.put("Response", var2);
         this.resultMap.notifyAll();
      }
   }

   public void onFailure(OptiFineHttpRequest var1, Exception var2) {
      synchronized(this.resultMap) {
         this.resultMap.put("Exception", var2);
         this.resultMap.notifyAll();
      }
   }
}
