package dev.huey.destroyTheCore.tools;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.editorTools.RegionTool;
import dev.huey.destroyTheCore.records.Region;
import org.bukkit.Color;
import org.bukkit.Material;

public class ArenaDestinTool extends RegionTool {
  
  public ArenaDestinTool() {
    super("arena-destin", Material.GLOWSTONE_DUST, Color.YELLOW, Color.ORANGE);
  }
  
  @Override
  public Region getRegion() {
    return DTC.game.arena.cloneDestin;
  }
  
  @Override
  public void setRegion(Region region) {
    DTC.game.arena.cloneDestin = region;
  }
}
