package dev.huey.destroyTheCore.items.gadgets;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

public class GlueGen extends UsableItemGen {
  
  static final double maxBlocks = 24;
  static final double maxRadius = 4.6;
  static final Material blockType = Material.HONEY_BLOCK;
  static public final Particle particle = Particle.WAX_ON;
  
  static final double maxRadiusSq = Math.pow(maxRadius, 2);
  
  static public Set<Location> blockSet = new HashSet<>();
  
  static public void clearArenaRecords() {
    blockSet.removeIf(loc -> loc.getWorld() == DTC.worldsManager.arena);
  }
  
  static Set<Projectile> projs = new HashSet<>();
  
  static public boolean checkProj(Projectile proj) {
    return projs.contains(proj);
  }
  
  static public boolean isGoodBlock(Block block) {
    return block.isPassable() &&
      !LocUtils.inArenaSafeArea(block.getLocation());
  }
  
  public static void onProjectileHit(ProjectileHitEvent ev) {
    Projectile proj = ev.getEntity();
    if (!checkProj(proj)) return;
    
    Block center;
    if (ev.getHitBlock() != null && ev.getHitBlockFace() != null) {
      center = ev.getHitBlock().getRelative(ev.getHitBlockFace());
    }
    else {
      center = proj.getLocation().getBlock();
    }
    
    proj.remove();
    
    new BukkitRunnable() {
      private final Queue<Block> queue = new ArrayDeque<>();
      private final Set<Block> visited = new HashSet<>();
      private int placedCount = 0;
      private boolean initialized = false;
      private Location originLoc;
      
      private final BlockFace[] faces = {
        BlockFace.UP, BlockFace.DOWN,
        BlockFace.NORTH, BlockFace.SOUTH,
        BlockFace.EAST, BlockFace.WEST
      };
      
      private Block findNearestPassable(Block start, double searchRadiusSq) {
        if (isGoodBlock(start)) {
          return start;
        }
        
        Queue<Block> searchQueue = new ArrayDeque<>();
        Set<Block> searchVisited = new HashSet<>();
        Location startLoc = start.getLocation();
        
        searchQueue.add(start);
        searchVisited.add(start);
        
        while (!searchQueue.isEmpty()) {
          Block current = searchQueue.poll();
          
          for (BlockFace face : faces) {
            Block neighbor = current.getRelative(face);
            if (searchVisited.contains(neighbor)) {
              continue;
            }
            searchVisited.add(neighbor);
            
            if (
              neighbor.getLocation().distanceSquared(startLoc) > searchRadiusSq
            ) {
              continue;
            }
            
            if (isGoodBlock(neighbor)) {
              return neighbor;
            }
            
            searchQueue.add(neighbor);
          }
        }
        return null;
      }
      
      @Override
      public void run() {
        if (!initialized) {
          // Half the radius -> (0.5 * r)^2 = 0.25 * r^2
          Block validStart = findNearestPassable(center, maxRadiusSq * 0.25);
          
          if (validStart != null) {
            originLoc = validStart.getLocation();
            queue.add(validStart);
            visited.add(validStart);
          }
          else {
            this.cancel();
            return;
          }
          initialized = true;
        }
        
        if (queue.isEmpty() || placedCount >= maxBlocks) {
          this.cancel();
          return;
        }
        
        int layerSize = queue.size();
        for (int i = 0; i < layerSize; i++) {
          if (placedCount >= maxBlocks) {
            this.cancel();
            return;
          }
          
          Block current = queue.poll();
          Location loc = current.getLocation();
          
          // Use 'continue' instead of 'cancel()' so one edge hitting maxRadiusSq
          // doesn't abort other valid directions in the queue
          if (loc.distanceSquared(originLoc) >= maxRadiusSq) {
            continue;
          }
          
          if (isGoodBlock(current) && !LocUtils.inArenaSafeArea(loc)) {
            current.setType(blockType);
            blockSet.add(loc);
            placedCount++;
            
            for (BlockFace face : faces) {
              Block neighbor = current.getRelative(face);
              if (!visited.contains(neighbor) && isGoodBlock(neighbor)) {
                visited.add(neighbor);
                queue.add(neighbor);
              }
            }
          }
        }
      }
    }.runTaskTimer(DTC.instance, 0L, 1L);
  }
  
  public static void onBlockDropItems(BlockDropItemEvent ev) {
    Block block = ev.getBlock();
    Location loc = block.getLocation();
    
    boolean contained = blockSet.remove(loc);
    if (contained) {
      ev.getItems().removeIf(
        itemEntity -> itemEntity.getItemStack().getType() == blockType
      );
    }
  }
  
  public static void onTick() {
    projs.removeIf((proj) -> {
      if (!proj.isValid()) return true;
      
      if (DTC.ticksManager.ticksCount % 2 == 0) {
        new ParticleBuilder(particle)
          .allPlayers()
          .location(proj.getLocation())
          .offset(0, 0, 0)
          .count(1)
          .extra(0)
          .spawn();
      }
      
      return false;
    });
  }
  
  public GlueGen() {
    super(ItemsManager.ItemKey.GLUE, Material.HONEY_BOTTLE);
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setMaxStackSize(16);
  }
  
  @Override
  public void use(Player pl, Block block) {
    if (!PlayerUtils.checkHandCooldown(pl)) return;
    PlayerUtils.setHandCooldown(pl, 2 * 20);
    
    PlayerUtils.takeOneItemFromHand(pl);
    
    ThrowableProjectile proj = pl.launchProjectile(
      Snowball.class,
      pl.getLocation().getDirection()
    );
    proj.setItem(new ItemStack(iconType));
    projs.add(proj);
  }
}
