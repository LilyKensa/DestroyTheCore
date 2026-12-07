package dev.huey.destroyTheCore.items.roles;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.AttrUtils;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class IllusionistChestplateGen extends ItemGen {
  
  public IllusionistChestplateGen() {
    super(
      ItemsManager.ItemKey.ILLUSIONIST_CHESTPLATE,
      Material.LEATHER_CHESTPLATE
    );
    setNeverDrop();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    if (meta instanceof LeatherArmorMeta laMeta) {
      laMeta.setColor(Color.BLACK);
      laMeta.addItemFlags(ItemFlag.HIDE_DYE);
    }
    
    if (meta instanceof ArmorMeta armMeta) {
      armMeta.setTrim(new ArmorTrim(TrimMaterial.DIAMOND, TrimPattern.BOLT));
      armMeta.addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
    }
    
    meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
    meta.addAttributeModifier(
      Attribute.ARMOR,
      AttrUtils.addition("protection", EquipmentSlotGroup.CHEST, 3)
    );
  }
}
