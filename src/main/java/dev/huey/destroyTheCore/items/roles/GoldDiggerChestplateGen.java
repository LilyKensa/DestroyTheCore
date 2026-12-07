package dev.huey.destroyTheCore.items.roles;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class GoldDiggerChestplateGen extends ItemGen {
  
  public GoldDiggerChestplateGen() {
    super(
      ItemsManager.ItemKey.GOLD_DIGGER_CHESTPLATE,
      Material.IRON_CHESTPLATE
    );
    setNeverDrop();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta uncastedMeta) {
    ArmorMeta meta = (ArmorMeta) uncastedMeta;
    
    meta.setTrim(new ArmorTrim(TrimMaterial.GOLD, TrimPattern.SPIRE));
    meta.addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
    
    meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
    meta.addEnchant(Enchantment.THORNS, 1, true);
  }
}
