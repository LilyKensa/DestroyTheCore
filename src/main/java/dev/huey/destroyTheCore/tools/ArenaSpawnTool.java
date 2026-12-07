package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.PosTool;
import dev.huey.destroyTheCore.records.Pos;
import org.bukkit.Color;
import org.bukkit.Material;

public class ArenaSpawnTool extends PosTool {
  
  public ArenaSpawnTool() {
    super("arena-spawn", Material.BREEZE_ROD, Color.AQUA);
  }
  
  @Override
  public Pos getPos() {
    return DTC.game.arena.spawn;
  }
  
  @Override
  public void setPos(Pos pos) {
    DTC.game.arena.spawn = pos.spawnPoint();
  }
}
