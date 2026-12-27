package client.network;

public interface IrcEventListener {
   void onMessage(String var1, String var2, String var3, String var4);

   void onSuccess();

   void onError(String var1);
}
