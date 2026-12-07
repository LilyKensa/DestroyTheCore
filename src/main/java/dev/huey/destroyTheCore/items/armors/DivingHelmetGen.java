package dev.huey.destroyTheCore.items.armors;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.AttrUtils;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;

public class DivingHelmetGen extends ItemGen {
  
  public DivingHelmetGen() {
    super(ItemsManager.ItemKey.DIVING_HELMET, Material.GLASS);
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    EquippableComponent eq = meta.getEquippable();
    eq.setSlot(EquipmentSlot.HEAD);
    eq.setSwappable(true);
    eq.setDispensable(true);
    eq.setEquipSound(Sound.ITEM_ARMOR_EQUIP_GENERIC);
    meta.setEquippable(eq);
    
    meta.setUnbreakable(false);
    
    meta.addAttributeModifier(
      Attribute.OXYGEN_BONUS,
      AttrUtils.addition("oxygen_bonus", EquipmentSlotGroup.HEAD, 5)
    );
    meta.addAttributeModifier(
      Attribute.SUBMERGED_MINING_SPEED,
      AttrUtils.multiply("submerged_mining_speed", EquipmentSlotGroup.HEAD, 1.5)
    );
  }
}
