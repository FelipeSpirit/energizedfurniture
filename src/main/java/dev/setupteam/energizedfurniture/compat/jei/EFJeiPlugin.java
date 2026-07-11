package dev.setupteam.energizedfurniture.compat.jei;

import dev.setupteam.energizedfurniture.util.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import net.minecraft.resources.Identifier;

@JeiPlugin
public class EFJeiPlugin implements IModPlugin {
  @Override
  public Identifier getPluginUid() {
    return Utils.id("jei_plugin");
  }
}