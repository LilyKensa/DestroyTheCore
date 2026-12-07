package dev.huey.destroyTheCore.items.roles;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.ItemMeta;

public class LightbringerHelmetGen extends ItemGen {
  
  public LightbringerHelmetGen() {
    super(
      ItemsManager.ItemKey.LIGHTBRINGER_HELMET,
      Material.IRON_NAUTILUS_ARMOR
    );
    setNeverDrop();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
  }
}
