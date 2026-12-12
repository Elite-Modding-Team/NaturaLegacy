package com.progwml6.natura.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.progwml6.natura.Natura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;

public class NaturaGuiFactory implements IModGuiFactory
{
    @Override
    public void initialize(Minecraft minecraftInstance)
    {
    }

    @Override
    public boolean hasConfigGui()
    {
        return true;
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parentScreen)
    {
        List<IConfigElement> elements = new ArrayList<>();
        for (String category : Config.configFile.getCategoryNames())
        {
            elements.add(new ConfigElement(Config.configFile.getCategory(category)));
        }
        return new GuiConfig(parentScreen, elements, Natura.modID, false, false, Natura.modName, Config.configFile.getConfigFile().getName());
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories()
    {
        return null;
    }
}
