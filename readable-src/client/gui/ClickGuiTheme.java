package client.gui;

import client.gui.click.component.CategoryPanel;
import client.gui.click.component.ColorModeButton;
import client.gui.click.component.ColorPresetButton;
import client.gui.click.component.SliderSetting;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.gui.component.ClickGuiModuleButton;
import client.gui.component.DropdownBox;
import client.gui.component.DropdownButton;
import client.gui.component.GuiSlider;
import client.gui.component.OptionPanel;
import client.gui.component.Panel;
import client.gui.component.PanelEntry;
import client.gui.component.SettingItem;
import client.gui.component.ToggleOption;
import client.gui.component.WindowActionMenu;
import exhibition.gui.click.ClickGui;

public abstract class ClickGuiTheme {
   public abstract void processClickGui(ClickGui var1);

   public abstract void renderPanel(Panel var1, int var2, int var3);

   public abstract void onPanelKeyPressed(Panel var1, int var2);

   public abstract void initPanel(Panel var1, float var2, float var3);

   public abstract void onPanelMouseClicked(Panel var1, int var2, int var3, int var4);

   public abstract void onPanelMouseReleased(Panel var1, int var2, int var3, int var4);

   public abstract void initCategoryButton(CategoryButton var1, Panel var2);

   public abstract void onCategoryButtonMouseClicked(CategoryButton var1, Panel var2, int var3, int var4, int var5);

   public abstract void renderCategoryButton(CategoryButton var1, float var2, float var3);

   public abstract void initCategoryPanel(CategoryPanel var1, CategoryButton var2, float var3, float var4);

   public abstract void onCategoryPanelMouseClicked(CategoryPanel var1, int var2, int var3, int var4);

   public abstract void renderCategoryPanel(CategoryPanel var1, float var2, float var3);

   public abstract void onCategoryPanelMouseReleased(CategoryPanel var1, int var2, int var3, int var4);

   public abstract void initGuiSlider(GuiSlider var1, float var2, float var3);

   public abstract void onGuiSliderMouseReleased(GuiSlider var1, int var2, int var3, int var4);

   public abstract void renderGuiSlider(GuiSlider var1, float var2, float var3);

   public abstract void onGuiSliderMouseClicked(GuiSlider var1, int var2, int var3, int var4);

   public abstract void initModuleButton(ClickGuiModuleButton var1, CategoryPanel var2);

   public abstract void onModuleButtonMouseClicked(ClickGuiModuleButton var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void renderModuleButton(ClickGuiModuleButton var1, float var2, float var3, CategoryPanel var4);

   public abstract void onModuleButtonKeyPressed(ClickGuiModuleButton var1, int var2);

   public abstract void onSettingItemMouseClicked(SettingItem var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void renderSettingItem(SettingItem var1, float var2, float var3, CategoryPanel var4);

   public abstract void initDropdownBox(DropdownBox var1, float var2, float var3, CategoryPanel var4);

   public abstract void onDropdownBoxMouseClicked(DropdownBox var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void renderDropdownBox(DropdownBox var1, float var2, float var3, CategoryPanel var4);

   public abstract void onDropdownButtonMouseClicked(DropdownButton var1, DropdownBox var2, int var3, int var4, int var5);

   public abstract void renderDropdownButton(DropdownButton var1, DropdownBox var2, float var3, float var4);

   public abstract void initOptionPanel(OptionPanel var1, float var2, float var3, CategoryPanel var4);

   public abstract void onOptionPanelMouseClicked(OptionPanel var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void renderOptionPanel(OptionPanel var1, float var2, float var3, CategoryPanel var4);

   public abstract void onToggleOptionMouseClicked(ToggleOption var1, OptionPanel var2, int var3, int var4, int var5);

   public abstract void renderToggleOption(ToggleOption var1, OptionPanel var2, float var3, float var4);

   public abstract void initSliderSetting(SliderSetting var1, CategoryPanel var2);

   public abstract void onSliderSettingMouseClicked(SliderSetting var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void onSliderSettingMouseReleased(SliderSetting var1, int var2, int var3, int var4, CategoryPanel var5);

   public abstract void renderSliderSetting(SliderSetting var1, float var2, float var3, CategoryPanel var4);

   public abstract void onCategoryButtonMouseReleased(CategoryButton var1, int var2, int var3, int var4);

   public abstract void renderPanelItem(PanelItem var1, float var2, float var3, Panel var4);

   public abstract void onPanelItemMouseClicked(PanelItem var1, float var2, float var3, int var4, Panel var5);

   public abstract void initColorPresetButton(ColorPresetButton var1, float var2, float var3);

   public abstract void renderColorPresetButton(ColorPresetButton var1, float var2, float var3);

   public abstract void initPanelEntry(PanelEntry var1, float var2, float var3);

   public abstract void renderPanelEntry(PanelEntry var1, float var2, float var3);

   public abstract void onPanelEntryMouseClicked(PanelEntry var1, float var2, float var3, int var4);

   public abstract void onPanelEntryMouseReleased(PanelEntry var1, float var2, float var3, int var4);

   public abstract void renderColorModeButton(ColorModeButton var1, float var2, float var3);

   public abstract void processFile(ColorModeButton var1, float var2, float var3, int var4);

   public abstract void renderWindowActionMenu(WindowActionMenu var1, float var2, float var3);

   public abstract void onWindowActionMenuMouseClicked(WindowActionMenu var1, float var2, float var3, int var4);

   public abstract void renderStringSettingField(StringSettingField var1, float var2, float var3);

   public abstract void onStringSettingFieldMouseClicked(StringSettingField var1, int var2, int var3, int var4);

   public abstract void onStringSettingFieldKeyPressed(StringSettingField var1, int var2);

   public abstract void processPanel(Panel var1);

   public abstract void processWindowActionMenu(WindowActionMenu var1);
}
