package client.network;

import exhibition.util.IPUtil;

public class IpCheckThread extends Thread {
   public static final String THREAD_NAME = "IP Check Thread";

   public IpCheckThread() {
      super("IP Check Thread");
   }

   public void run() {
      IPUtil.checkCurrentIp();
   }
}
