package client.misc;

import client.network.HttpResponseCallback;

public class NoOpErrorHandler implements HttpResponseCallback {
   public void onResponse(String var1, byte[] var2, Throwable var3) {
   }
}
