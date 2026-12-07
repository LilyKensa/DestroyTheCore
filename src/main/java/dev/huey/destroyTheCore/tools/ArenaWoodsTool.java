package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.FilteredPosSetTool;
import dev.huey.destroyTheCore.records.Pos;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Tag;

public class ArenaWoodsTool extends FilteredPosSetTool {
  
  public ArenaWoodsTool() {
    super(
      "arena-woods",
      Material.WOODEN_AXE,
      Color.ORANGE,
      Color.MAROON,
      () -> DTC.worldsManager.arena,
      block -> Tag.LOGS.isTagged(block.getType())
    );
  }
  
  @Override
  public Set<Pos> getList() {
    return DTC.game.arena.woods;
  }
  
  @Override
  public void setList(Set<Pos> set) {
    DTC.game.arena.woods = set;
  }
}
