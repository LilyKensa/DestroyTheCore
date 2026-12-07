package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.FilteredPosSetTool;
import dev.huey.destroyTheCore.records.Pos;
import java.util.Set;
import org.bukkit.*;

public class MapWoodsTool extends FilteredPosSetTool {
  
  public MapWoodsTool() {
    super(
      "map-woods",
      Material.WOODEN_AXE,
      Color.ORANGE,
      Color.MAROON,
      () -> DTC.worldsManager.arena,
      block -> Tag.LOGS.isTagged(block.getType())
    );
  }
  
  @Override
  public Set<Pos> getList() {
    return DTC.game.map.woods;
  }
  
  @Override
  public void setList(Set<Pos> set) {
    DTC.game.map.woods = set;
  }
}
