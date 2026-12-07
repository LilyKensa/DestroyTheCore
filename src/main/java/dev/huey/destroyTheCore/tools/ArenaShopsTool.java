package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.PosListTool;
import dev.huey.destroyTheCore.records.Pos;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Material;

public class ArenaShopsTool extends PosListTool {
  
  public ArenaShopsTool() {
    super("arena-shops", Material.VILLAGER_SPAWN_EGG, Color.MAROON);
  }
  
  @Override
  public Set<Pos> getList() {
    return DTC.game.arena.shops;
  }
  
  @Override
  public void setList(Set<Pos> list) {
    DTC.game.arena.shops = list;
  }
}
