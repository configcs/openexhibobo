package client.network;

public interface ViaPlatformLoadListener {
   void onResponse(OptiFineHttpRequest var1, HttpResponse var2);

   void onFailure(OptiFineHttpRequest var1, Exception var2);
}
