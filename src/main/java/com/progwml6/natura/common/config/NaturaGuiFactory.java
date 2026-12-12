package com.progwml6.natura.common.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.progwml6.natura.Natura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;

public class NaturaGuiFactory implements IModGuiFactory
{
    private static final String OTHER = "Other";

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
        for (String categoryName : Config.configFile.getCategoryNames())
        {
            elements.add(createCategoryElement(Config.configFile.getCategory(categoryName)));
        }
        return new GuiConfig(parentScreen, elements, Natura.modID, false, false, Natura.modName, Config.configFile.getConfigFile().getName());
    }

    // The large categories are split into groups in the GUI only, so the config file keeps its layout
    private static IConfigElement createCategoryElement(ConfigCategory category)
    {
        Map<String, List<IConfigElement>> groups = new LinkedHashMap<>();
        for (Property property : category.getOrderedValues())
        {
            groups.computeIfAbsent(getGroup(category.getName(), property.getName()), k -> new ArrayList<>()).add(new LabeledConfigElement(property));
        }

        if (groups.size() == 1)
        {
            return new DummyCategoryElement(category.getName(), category.getLanguagekey(), groups.values().iterator().next());
        }

        List<IConfigElement> children = new ArrayList<>();
        groups.forEach((group, groupElements) -> {
            if (!group.equals(OTHER))
            {
                children.add(new DummyCategoryElement(group, group, groupElements));
            }
        });
        if (groups.containsKey(OTHER))
        {
            children.addAll(groups.get(OTHER));
        }
        return new DummyCategoryElement(category.getName(), category.getLanguagekey(), children);
    }

    private static String getGroup(String category, String name)
    {
        switch (category.toLowerCase(Locale.ROOT))
        {
            case "enable-disable":
                if (name.contains("Cloud")) return "Clouds";
                if (name.endsWith("Bushes")) return "Berry Bushes";
                if (name.contains("Tree") || name.contains("Saguaro")) return "Trees";
                if (name.contains("Glowshroom") || name.contains("Crops") || name.contains("Bluebell") || name.contains("Thornvines") || name.contains("seeds")) return "Plants";
                return OTHER;
            case "worldgen":
                if (name.contains(" Tree ") || name.contains("Saguaro")) return "Trees";
                if (name.contains("berry")) return "Berry Bushes";
                if (name.contains("Cloud")) return "Clouds";
                return OTHER;
            case "entities":
                if (name.contains("Heatscar")) return "Heatscar Spiders";
                if (name.contains("Imp")) return "Imps";
                if (name.contains("Nitro")) return "Nitro Creepers";
                return OTHER;
            default:
                return OTHER;
        }
    }

    // GuiConfig only shows the language key when it has a translation, so the short label is given as the name instead
    private static class LabeledConfigElement extends ConfigElement
    {
        private final Property property;

        LabeledConfigElement(Property property)
        {
            super(property);
            this.property = property;
        }

        @Override
        public String getName()
        {
            return property.getLanguageKey();
        }
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories()
    {
        return null;
    }
}
