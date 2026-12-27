package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent$Serializer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class GuiScreenBook extends GuiScreen {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation bookGuiTextures = new ResourceLocation("textures/gui/book.png");
   public final EntityPlayer editingPlayer;
   public final ItemStack bookObj;
   public final boolean bookIsUnsigned;
   public boolean bookIsModified;
   public boolean bookGettingSigned;
   public int updateCount;
   public int x = 192;
   public int g = 192;
   public int bookTotalPages = 1;
   public int currPage;
   public NBTTagList bookPages;
   public String bookTitle = "";
   public List K;
   public int L = -1;
   public GuiScreenBook$NextPageButton buttonNextPage;
   public GuiScreenBook$NextPageButton buttonPreviousPage;
   public GuiButton buttonDone;
   public GuiButton buttonSign;
   public GuiButton buttonFinalize;
   public GuiButton buttonCancel;

   public GuiScreenBook(EntityPlayer var1, ItemStack var2, boolean var3) {
      this.editingPlayer = var1;
      this.bookObj = var2;
      this.bookIsUnsigned = var3;
      if (var2.hasTagCompound()) {
         NBTTagCompound var4 = var2.getTagCompound();
         this.bookPages = var4.getTagList("pages", 8);
         if (this.bookPages != null) {
            this.bookPages = (NBTTagList)this.bookPages.copy();
            this.bookTotalPages = this.bookPages.tagCount();
            if (this.bookTotalPages < 1) {
               this.bookTotalPages = 1;
            }
         }
      }

      if (this.bookPages == null && var3) {
         this.bookPages = new NBTTagList();
         this.bookPages.appendTag(new NBTTagString(""));
         this.bookTotalPages = 1;
      }

   }

   public void updateScreen() {
      super.updateScreen();
      ++this.updateCount;
   }

   public void initGui() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      if (this.bookIsUnsigned) {
         this.buttonList.add(this.buttonSign = new GuiButton(3, this.width / 2 - 100, 4 + this.g, 98, 20, I18n.format("book.signButton", new Object[0])));
         this.buttonList.add(this.buttonDone = new GuiButton(0, this.width / 2 + 2, 4 + this.g, 98, 20, I18n.format("gui.done", new Object[0])));
         this.buttonList.add(this.buttonFinalize = new GuiButton(5, this.width / 2 - 100, 4 + this.g, 98, 20, I18n.format("book.finalizeButton", new Object[0])));
         this.buttonList.add(this.buttonCancel = new GuiButton(4, this.width / 2 + 2, 4 + this.g, 98, 20, I18n.format("gui.cancel", new Object[0])));
      } else {
         this.buttonList.add(this.buttonDone = new GuiButton(0, this.width / 2 - 100, 4 + this.g, 200, 20, I18n.format("gui.done", new Object[0])));
      }

      int var2 = (this.width - this.x) / 2;
      byte var3 = 2;
      this.buttonList.add(this.buttonNextPage = new GuiScreenBook$NextPageButton(1, var2 + 120, var3 + 154, true));
      this.buttonList.add(this.buttonPreviousPage = new GuiScreenBook$NextPageButton(2, var2 + 38, var3 + 154, false));
      this.updateButtons();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void updateButtons() {
      this.buttonNextPage.visible = !this.bookGettingSigned && (this.currPage < this.bookTotalPages - 1 || this.bookIsUnsigned);
      this.buttonPreviousPage.visible = !this.bookGettingSigned && this.currPage > 0;
      this.buttonDone.visible = !this.bookIsUnsigned || !this.bookGettingSigned;
      if (this.bookIsUnsigned) {
         this.buttonSign.visible = !this.bookGettingSigned;
         this.buttonCancel.visible = this.bookGettingSigned;
         this.buttonFinalize.visible = this.bookGettingSigned;
         this.buttonFinalize.enabled = this.bookTitle.trim().length() > 0;
      }

   }

   public void sendBookToServer(boolean var1) throws IOException {
      if (this.bookIsUnsigned && this.bookIsModified && this.bookPages != null) {
         while(this.bookPages.tagCount() > 1) {
            String var3 = this.bookPages.getStringTagAt(this.bookPages.tagCount() - 1);
            if (var3.length() != 0) {
               break;
            }

            this.bookPages.removeTag(this.bookPages.tagCount() - 1);
         }

         if (this.bookObj.hasTagCompound()) {
            NBTTagCompound var7 = this.bookObj.getTagCompound();
            var7.setTag("pages", this.bookPages);
         } else {
            this.bookObj.setTagInfo("pages", this.bookPages);
         }

         String var8 = "MC|BEdit";
         if (var1) {
            var8 = "MC|BSign";
            this.bookObj.setTagInfo("author", new NBTTagString(this.editingPlayer.getName()));
            this.bookObj.setTagInfo("title", new NBTTagString(this.bookTitle.trim()));

            for(int var4 = 0; var4 < this.bookPages.tagCount(); ++var4) {
               String var5 = this.bookPages.getStringTagAt(var4);
               ChatComponentText var6 = new ChatComponentText(var5);
               var5 = IChatComponent$Serializer.componentToJson(var6);
               this.bookPages.set(var4, new NBTTagString(var5));
            }

            this.bookObj.setItem(Items.written_book);
         }

         PacketBuffer var9 = new PacketBuffer(Unpooled.buffer());
         var9.writeItemStackToBuffer(this.bookObj);
         this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload(var8, var9));
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 0) {
            this.mc.displayGuiScreen((GuiScreen)null);
            this.sendBookToServer(false);
         } else if (var1.id == 3 && this.bookIsUnsigned) {
            this.bookGettingSigned = true;
         } else if (var1.id == 1) {
            if (this.currPage < this.bookTotalPages - 1) {
               ++this.currPage;
            } else if (this.bookIsUnsigned) {
               this.addNewPage();
               if (this.currPage < this.bookTotalPages - 1) {
                  ++this.currPage;
               }
            }
         } else if (var1.id == 2) {
            if (this.currPage > 0) {
               --this.currPage;
            }
         } else if (var1.id == 5 && this.bookGettingSigned) {
            this.sendBookToServer(true);
            this.mc.displayGuiScreen((GuiScreen)null);
         } else if (var1.id == 4 && this.bookGettingSigned) {
            this.bookGettingSigned = false;
         }

         this.updateButtons();
      }

   }

   public void addNewPage() {
      if (this.bookPages != null && this.bookPages.tagCount() < 50) {
         this.bookPages.appendTag(new NBTTagString(""));
         ++this.bookTotalPages;
         this.bookIsModified = true;
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      super.keyTyped(var1, var2);
      if (this.bookIsUnsigned) {
         if (this.bookGettingSigned) {
            this.keyTypedInTitle(var1, var2);
         } else {
            this.keyTypedInBook(var1, var2);
         }
      }

   }

   public void keyTypedInBook(char var1, int var2) {
      if (GuiScreen.isKeyComboCtrlV(var2)) {
         this.pageInsertIntoCurrent(GuiScreen.getClipboardString());
      } else {
         switch (var2) {
            case 14:
               String var4 = this.pageGetCurrent();
               if (var4.length() > 0) {
                  this.pageSetCurrent(var4.substring(0, var4.length() - 1));
               }

               return;
            case 28:
            case 156:
               this.pageInsertIntoCurrent("\n");
               return;
            default:
               if (ChatAllowedCharacters.isAllowedCharacter(var1)) {
                  this.pageInsertIntoCurrent(Character.toString(var1));
               }
         }
      }

   }

   public void keyTypedInTitle(char var1, int var2) throws IOException {
      switch (var2) {
         case 14:
            if (!this.bookTitle.isEmpty()) {
               this.bookTitle = this.bookTitle.substring(0, this.bookTitle.length() - 1);
               this.updateButtons();
            }

            return;
         case 28:
         case 156:
            if (!this.bookTitle.isEmpty()) {
               this.sendBookToServer(true);
               this.mc.displayGuiScreen((GuiScreen)null);
            }

            return;
         default:
            if (this.bookTitle.length() < 16 && ChatAllowedCharacters.isAllowedCharacter(var1)) {
               String var10001 = this.bookTitle;
               this.bookTitle = var10001 + Character.toString(var1);
               this.updateButtons();
               this.bookIsModified = true;
            }

      }
   }

   public String pageGetCurrent() {
      return this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount() ? this.bookPages.getStringTagAt(this.currPage) : "";
   }

   public void pageSetCurrent(String var1) {
      if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
         this.bookPages.set(this.currPage, new NBTTagString(var1));
         this.bookIsModified = true;
      }

   }

   public void pageInsertIntoCurrent(String var1) {
      String var2 = this.pageGetCurrent();
      String var3 = var2 + var1;
      int var4 = this.fontRendererObj.splitStringWidth(var3 + String.valueOf(EnumChatFormatting.BLACK) + "_", 118);
      if (var4 <= 128 && var3.length() < 256) {
         this.pageSetCurrent(var3);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(bookGuiTextures);
      int var5 = (this.width - this.x) / 2;
      byte var6 = 2;
      this.drawTexturedModalRect(var5, var6, 0, 0, this.x, this.g);
      if (this.bookGettingSigned) {
         String var7 = this.bookTitle;
         if (this.bookIsUnsigned) {
            if (this.updateCount / 6 % 2 == 0) {
               var7 = var7 + String.valueOf(EnumChatFormatting.BLACK) + "_";
            } else {
               var7 = var7 + String.valueOf(EnumChatFormatting.GRAY) + "_";
            }
         }

         String var8 = I18n.format("book.editTitle", new Object[0]);
         int var9 = this.fontRendererObj.getStringWidthCached(var8);
         this.fontRendererObj.drawStringWithShadow(var8, (float)(var5 + 36 + (116 - var9) / 2), (float)(var6 + 16 + 16), 0);
         int var10 = this.fontRendererObj.getStringWidthCached(var7);
         this.fontRendererObj.drawStringWithShadow(var7, (float)(var5 + 36 + (116 - var10) / 2), (float)(var6 + 48), 0);
         String var11 = I18n.format("book.byAuthor", new Object[]{this.editingPlayer.getName()});
         int var12 = this.fontRendererObj.getStringWidthCached(var11);
         this.fontRendererObj.drawStringWithShadow(String.valueOf(EnumChatFormatting.DARK_GRAY) + var11, (float)(var5 + 36 + (116 - var12) / 2), (float)(var6 + 48 + 10), 0);
         String var13 = I18n.format("book.finalizeWarning", new Object[0]);
         this.fontRendererObj.drawSplitString(var13, var5 + 36, var6 + 80, 116, 0);
      } else {
         String var15 = I18n.format("book.pageIndicator", new Object[]{this.currPage + 1, this.bookTotalPages});
         String var16 = "";
         if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
            var16 = this.bookPages.getStringTagAt(this.currPage);
         }

         if (this.bookIsUnsigned) {
            if (this.fontRendererObj.getBidiFlag()) {
               var16 = var16 + "_";
            } else if (this.updateCount / 6 % 2 == 0) {
               var16 = var16 + String.valueOf(EnumChatFormatting.BLACK) + "_";
            } else {
               var16 = var16 + String.valueOf(EnumChatFormatting.GRAY) + "_";
            }
         } else if (this.L != this.currPage) {
            if (ItemEditableBook.validBookTagContents(this.bookObj.getTagCompound())) {
               try {
                  IChatComponent var17 = IChatComponent$Serializer.jsonToComponent(var16);
                  this.K = var17 != null ? GuiUtilRenderComponents.splitText(var17, 116, this.fontRendererObj, true, true) : null;
               } catch (JsonParseException var14) {
                  this.K = null;
               }
            } else {
               String var10002 = EnumChatFormatting.DARK_RED.toString();
               ChatComponentText var18 = new ChatComponentText(var10002 + "* Invalid book tag *");
               this.K = Lists.newArrayList(var18);
            }

            this.L = this.currPage;
         }

         int var19 = this.fontRendererObj.getStringWidthCached(var15);
         this.fontRendererObj.drawStringWithShadow(var15, (float)(var5 - var19 + this.x - 44), (float)(var6 + 16), 0);
         if (this.K == null) {
            this.fontRendererObj.drawSplitString(var16, var5 + 36, var6 + 16 + 16, 116, 0);
         } else {
            int var20 = Math.min(128 / this.fontRendererObj.FONT_HEIGHT, this.K.size());

            for(int var21 = 0; var21 < var20; ++var21) {
               IChatComponent var23 = (IChatComponent)this.K.get(var21);
               this.fontRendererObj.drawStringWithShadow(var23.getUnformattedText(), (float)(var5 + 36), (float)(var6 + 16 + 16 + var21 * this.fontRendererObj.FONT_HEIGHT), 0);
            }

            IChatComponent var22 = this.w(var1, var2);
            if (var22 != null) {
               this.handleComponentHover(var22, var1, var2);
            }
         }
      }

      super.drawScreen(var1, var2, var3);
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      if (var3 == 0) {
         IChatComponent var4 = this.w(var1, var2);
         if (this.handleComponentClick(var4)) {
            return;
         }
      }

      super.mouseClicked(var1, var2, var3);
   }

   public boolean handleComponentClick(IChatComponent var1) {
      ClickEvent var2 = var1 == null ? null : var1.getChatStyle().getChatClickEvent();
      if (var2 == null) {
         return false;
      } else if (var2.getAction() == ClickEvent$Action.CHANGE_PAGE) {
         String var6 = var2.getValue();

         try {
            int var4 = Integer.parseInt(var6) - 1;
            if (var4 >= 0 && var4 < this.bookTotalPages && var4 != this.currPage) {
               this.currPage = var4;
               this.updateButtons();
               return true;
            }
         } catch (Throwable var5) {
         }

         return false;
      } else {
         boolean var3 = super.handleComponentClick(var1);
         if (var3 && var2.getAction() == ClickEvent$Action.RUN_COMMAND) {
            this.mc.displayGuiScreen((GuiScreen)null);
         }

         return var3;
      }
   }

   public IChatComponent w(int var1, int var2) {
      if (this.K == null) {
         return null;
      } else {
         int var4 = var1 - (this.width - this.x) / 2 - 36;
         int var5 = var2 - 2 - 16 - 16;
         if (var4 >= 0 && var5 >= 0) {
            int var6 = Math.min(128 / this.fontRendererObj.FONT_HEIGHT, this.K.size());
            if (var4 <= 116 && var5 < this.mc.fontRendererObj.FONT_HEIGHT * var6 + var6) {
               int var7 = var5 / this.mc.fontRendererObj.FONT_HEIGHT;
               if (var7 >= 0 && var7 < this.K.size()) {
                  IChatComponent var8 = (IChatComponent)this.K.get(var7);
                  int var9 = 0;

                  for(IChatComponent var11 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var8)) {
                     if (var11 instanceof ChatComponentText) {
                        var9 += this.mc.fontRendererObj.getStringWidthCached(((ChatComponentText)var11).e());
                        if (var9 > var4) {
                           return var11;
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }
}
