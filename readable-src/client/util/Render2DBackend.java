package client.util;

public interface Render2DBackend {
   void bindTexture(int var1, boolean var2);

   void setColor(float var1, float var2, float var3, float var4);

   void drawTexturedRect(double var1, double var3, float var5, float var6, float var7, float var8, float var9, float var10);

   void drawLine(double var1, double var3, double var5, double var7);

   void flush();
}
