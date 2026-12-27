package client.management.spotify;

import client.network.HttpRequest;
import exhibition.module.impl.other.Spotify;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

public class SpotifyLocalServer {
   public static int port = 8888;
   public static boolean isListening = false;
   public static String callbackPath = "/callback";
   public static String authCode = "";
   public static ServerSocket serverSocket;

   public static void performRequest() throws IOException {
      if (serverSocket == null) {
         serverSocket = new ServerSocket();
         serverSocket.bind(new InetSocketAddress("127.0.0.1", port));
      }

   }

   public static void startListening() {
      if (!isListening) {
         isListening = true;
         (new Thread(SpotifyLocalServer::lambda$listen$0)).start();
      }

      throw new RuntimeException("Local Spotify server is already listening!");
   }

   public static void stopListening() {
      isListening = false;
   }

   public static void performRequest_2() {
      isListening = false;
      if (serverSocket != null && !serverSocket.isClosed()) {
         try {
            serverSocket.close();
            System.out.println("Spotify LocalServer shutdown completed");
         } catch (IOException var5) {
            System.err.println("Error closing Spotify LocalServer: " + var5.getMessage());
         } finally {
            serverSocket = null;
         }
      }

      authCode = "";
   }

   public static void lambda$listen$0() {
      while(isListening && Spotify.isSpotifySelected()) {
         try (HttpRequest var1 = new HttpRequest(serverSocket.accept())) {
            if (var1.path.startsWith(callbackPath)) {
               if (var1.query.startsWith("code=")) {
                  authCode = var1.query.substring(5);
                  stopListening();
                  var1.sendResponse("HTTP/1.1 200 OK\n\nSpotify is now linked!\nYou may now close this tab.");
               } else {
                  var1.sendResponse("HTTP/1.1 400 Bad Request\n\nNo authentication code.");
               }
            } else {
               var1.sendResponse("HTTP/1.1 401 Forbidden\n\nNon-callback resource access attempt.");
            }
         } catch (Exception var6) {
         }
      }

   }
}
