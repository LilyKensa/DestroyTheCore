package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.PosTool;
import dev.huey.destroyTheCore.records.Pos;
import org.bukkit.Color;
import org.bukkit.Material;

public class ArenaCoreTool extends PosTool {
  
  public ArenaCoreTool() {
    super("arena-core", Material.GOLDEN_SWORD, Color.YELLOW);
  }
  
  @Override
  public Pos getPos() {
    return DTC.game.arena.core;
  }
  
  @Override
  public void setPos(Pos pos) {
    DTC.game.arena.core = pos;
  }
}
