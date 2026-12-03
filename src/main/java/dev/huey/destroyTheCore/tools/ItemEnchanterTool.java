package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.PosTool;
import dev.huey.destroyTheCore.records.Pos;
import org.bukkit.Color;
import org.bukkit.Material;

public class ItemEnchanterTool extends PosTool {
  
  public ItemEnchanterTool() {
    super("item-enchanter", Material.ENCHANTED_BOOK, Color.RED);
  }
  
  @Override
  public Pos getPos() {
    return DTC.game.arena.itemEnchanter;
  }
  
  @Override
  public void setPos(Pos pos) {
    DTC.game.arena.itemEnchanter = pos;
  }
}
