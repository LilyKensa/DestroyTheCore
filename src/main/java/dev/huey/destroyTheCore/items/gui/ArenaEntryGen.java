package dev.huey.destroyTheCore.items.gui;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

public class ArenaEntryGen extends UsableItemGen {
  
  public ArenaEntryGen() {
    super(ItemsManager.ItemKey.ARENA_ENTRY, Material.STONE_AXE);
    setBound();
    setTrash();
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setEnchantmentGlintOverride(false);
    
    meta.addItemFlags(
      ItemFlag.HIDE_ATTRIBUTES,
      ItemFlag.HIDE_UNBREAKABLE
    );
  }
  
  @Override
  public void use(Player pl, Block block) {
    if (DTC.game.arena.spawn == null) return;
    
    if (!PlayerUtils.checkHandCooldown(pl)) return;
    
    PlayerData data = DTC.game.getPlayerData(pl);
    data.alive = true;
    
    PlayerUtils.teleportToArena(pl);
    
    if (PlayerUtils.shouldHandle(pl)) {
      PlayerInventory inv = pl.getInventory();
      inv.clear();
      PlayerUtils.giveEssentials(pl);
      inv.setHeldItemSlot(0);
    }
  }
}
