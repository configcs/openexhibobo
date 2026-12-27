package client.gui.component;

public abstract class Component {
   public Object payload;
   public double x;
   public double y;
   public double width;
   public double height;

   public Component(Object var1, double var2, double var4, double var6, double var8) {
      this.payload = var1;
      this.x = var2;
      this.y = var4;
      this.width = var6;
      this.height = var8;
   }

   public abstract void render(int var1, int var2);

   public abstract void mouseClicked(int var1, int var2, int var3);

   public abstract void mouseClickMove(int var1, int var2, int var3);

   public abstract void mouseReleased(int var1, int var2, int var3);

   public abstract void keyTyped(int var1, char var2);

   public boolean matches(int var1, int var2) {
      return (double)var1 > this.getVal() && (double)var1 < this.getVal() + this.getVal_3() && (double)var2 > this.getVal_2() && (double)var2 < this.getVal_2() + this.getVal_4();
   }

   public Object getObj() {
      return this.payload;
   }

   public double getVal() {
      return this.x;
   }

   public double getVal_2() {
      return this.y;
   }

   public double getVal_3() {
      return this.width;
   }

   public double getVal_4() {
      return this.height;
   }

   public void setObj(Object var1) {
      this.payload = var1;
   }

   public void setVal(double var1) {
      this.x = var1;
   }

   public void setVal_2(double var1) {
      this.y = var1;
   }

   public void setVal_3(double var1) {
      this.width = var1;
   }

   public void setVal_4(double var1) {
      this.height = var1;
   }
}
