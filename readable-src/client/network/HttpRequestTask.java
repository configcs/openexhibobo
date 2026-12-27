package client.network;

public class HttpRequestTask {
   public OptiFineHttpRequest optiFineHttpRequest = null;
   public ViaPlatformLoadListener viaPlatformLoadListener = null;
   public boolean completed = false;

   public HttpRequestTask(OptiFineHttpRequest var1, ViaPlatformLoadListener var2) {
      this.optiFineHttpRequest = var1;
      this.viaPlatformLoadListener = var2;
   }

   public OptiFineHttpRequest getOptiFineHttpRequest() {
      return this.optiFineHttpRequest;
   }

   public ViaPlatformLoadListener getViaPlatformLoadListener() {
      return this.viaPlatformLoadListener;
   }

   public boolean isCompleted() {
      return this.completed;
   }

   public void setCompleted(boolean var1) {
      this.completed = var1;
   }
}
