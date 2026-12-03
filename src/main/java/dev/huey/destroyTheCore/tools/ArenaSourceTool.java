package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.RegionTool;
import dev.huey.destroyTheCore.records.Region;
import org.bukkit.Color;
import org.bukkit.Material;

public class ArenaSourceTool extends RegionTool {
  
  public ArenaSourceTool() {
    super("arena-source", Material.SUGAR, Color.WHITE, Color.SILVER);
  }
  
  @Override
  public Region getRegion() {
    return DTC.game.arena.cloneSource;
  }
  
  @Override
  public void setRegion(Region region) {
    DTC.game.arena.cloneSource = region;
  }
}
