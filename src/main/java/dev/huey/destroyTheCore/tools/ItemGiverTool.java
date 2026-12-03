package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.PosTool;
import dev.huey.destroyTheCore.records.Pos;
import org.bukkit.Color;
import org.bukkit.Material;

public class ItemGiverTool extends PosTool {
  
  public ItemGiverTool() {
    super("item-giver", Material.ENDER_EYE, Color.AQUA);
  }
  
  @Override
  public Pos getPos() {
    return DTC.game.arena.itemGiver;
  }
  
  @Override
  public void setPos(Pos pos) {
    DTC.game.arena.itemGiver = pos;
  }
}
