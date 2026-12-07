package dev.huey.destroyTheCore.bases.editorTools;

import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.Region;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public abstract class FilteredPosSetTool extends RegionTool {
  
  private final Supplier<World> world;
  private final Predicate<Block> filter;
  
  public FilteredPosSetTool(
    String id, Material icon, Color primaryColor, Color secondaryColor, Supplier<World> world, Predicate<Block> filter
  ) {
    super(id, icon, primaryColor, secondaryColor);
    this.world = world;
    this.filter = filter;
  }
  
  /** @implNote Required - To load the current pos list */
  abstract public Set<Pos> getList();
  
  /** @implNote Required - To update the current pos list */
  abstract public void setList(Set<Pos> list);
  
  @Override
  public Region getRegion() {
    Set<Pos> set = getList();
    if (set == null || set.isEmpty()) return null;
    
    double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY,
      minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY,
      maxZ = Double.NEGATIVE_INFINITY;
    
    for (Pos pos : set) {
      double x = pos.getX();
      double y = pos.getY();
      double z = pos.getZ();
      
      if (x < minX) minX = x;
      if (y < minY) minY = y;
      if (z < minZ) minZ = z;
      if (x > maxX) maxX = x;
      if (y > maxY) maxY = y;
      if (z > maxZ) maxZ = z;
    }
    
    return new Region(
      new Pos(minX, minY, minZ),
      new Pos(maxX, maxY, maxZ)
    );
  }
  
  @Override
  public void setRegion(Region region) {
    if (region == null) {
      setList(new HashSet<>());
      return;
    }
    
    Set<Pos> set = new HashSet<>();
    region.forEachBlock(world.get(), block -> {
      if (filter.test(block)) {
        set.add(Pos.of(block));
      }
    });
    setList(set);
  }
}
