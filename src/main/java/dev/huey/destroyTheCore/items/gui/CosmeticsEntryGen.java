package dev.huey.destroyTheCore.items.gui;

import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;

public class CosmeticsEntryGen extends UsableItemGen {
  
  public CosmeticsEntryGen() {
    super(ItemsManager.ItemKey.COSMETICS_ENTRY, Material.NAUTILUS_SHELL);
    setBound();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setEnchantmentGlintOverride(false);
  }
  
  @Override
  public void use(Player pl, Block block) {
    
  }
}
