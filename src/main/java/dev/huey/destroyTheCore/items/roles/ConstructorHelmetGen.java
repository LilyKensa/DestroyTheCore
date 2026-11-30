package dev.huey.destroyTheCore.items.roles;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

public class ConstructorHelmetGen extends ItemGen {
  
  public ConstructorHelmetGen() {
    super(ItemsManager.ItemKey.CONSTRUCTOR_HELMET, Material.LEATHER_HELMET);
    setNeverDrop();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta uncastedMeta) {
    LeatherArmorMeta meta = (LeatherArmorMeta) uncastedMeta;
    
    meta.setColor(Color.YELLOW);
    meta.addItemFlags(ItemFlag.HIDE_DYE);
    
    meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
    meta.addEnchant(Enchantment.AQUA_AFFINITY, 1, true);
  }
}
