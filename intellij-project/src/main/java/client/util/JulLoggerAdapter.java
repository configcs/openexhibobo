package client.util;

import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class JulLoggerAdapter extends Logger {
   public final org.apache.logging.log4j.Logger logger;
   public static final String LOGGER = "logger";

   public JulLoggerAdapter(org.apache.logging.log4j.Logger var1) {
      super("logger", (String)null);
      this.logger = var1;
   }

   public void log(LogRecord var1) {
      this.log(var1.getLevel(), var1.getMessage());
   }

   public void log(Level var1, String var2) {
      if (var1 == Level.FINE) {
         this.logger.debug(var2);
      } else if (var1 == Level.WARNING) {
         this.logger.warn(var2);
      } else if (var1 == Level.SEVERE) {
         this.logger.error(var2);
      } else if (var1 == Level.INFO) {
         this.logger.info(var2);
      } else {
         this.logger.trace(var2);
      }

   }

   public void log(Level var1, String var2, Object var3) {
      if (var1 == Level.FINE) {
         this.logger.debug(var2, new Object[]{var3});
      } else if (var1 == Level.WARNING) {
         this.logger.warn(var2, new Object[]{var3});
      } else if (var1 == Level.SEVERE) {
         this.logger.error(var2, new Object[]{var3});
      } else if (var1 == Level.INFO) {
         this.logger.info(var2, new Object[]{var3});
      } else {
         this.logger.trace(var2, new Object[]{var3});
      }

   }

   public void log(Level var1, String var2, Object[] var3) {
      this.log(var1, MessageFormat.format(var2, var3));
   }

   public void log(Level var1, String var2, Throwable var3) {
      if (var1 == Level.FINE) {
         this.logger.debug(var2, var3);
      } else if (var1 == Level.WARNING) {
         this.logger.warn(var2, var3);
      } else if (var1 == Level.SEVERE) {
         this.logger.error(var2, var3);
      } else if (var1 == Level.INFO) {
         this.logger.info(var2, var3);
      } else {
         this.logger.trace(var2, var3);
      }

   }
}
