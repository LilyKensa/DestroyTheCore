package dev.huey.destroyTheCore.items.gadgets;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;


public class ChooseRoleGen extends UsableItemGen {
  
  public ChooseRoleGen() {
    super(ItemsManager.ItemKey.CHOOSE_ROLE, Material.ENCHANTED_BOOK);
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setItemModel(Material.WRITABLE_BOOK.getKey());
  }
  
  @Override
  public void use(Player pl, Block block) {
    if (!pl.isSneaking()) {
      pl.sendActionBar(TextUtils.$("items.choose-role.confirm"));
      return;
    }
    
    PlayerUtils.takeOneItemFromHand(pl);
    
    DTC.guiManager.openRoleSelection(pl);
  }
}
