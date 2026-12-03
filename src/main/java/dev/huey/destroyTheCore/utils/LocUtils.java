package dev.huey.destroyTheCore.utils;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.BlockPosition;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.Region;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class LocUtils {
  static public boolean isSameWorld(World world1, World world2) {
    return world1.equals(world2);
  }
  
  static public boolean isSameWorld(Location loc1, Location loc2) {
    return isSameWorld(loc1.getWorld(), loc2.getWorld());
  }
  
  static public boolean isSameWorld(Entity e1, Entity e2) {
    return e1.getWorld().equals(e2.getWorld());
  }
  
  static public boolean isSameBlock(Location loc1, Location loc2) {
    return (isSameWorld(
      loc1,
      loc2
    ) &&
      loc1.getBlockX() == loc2.getBlockX() &&
      loc1.getBlockY() == loc2
        .getBlockY() &&
      loc1.getBlockZ() == loc2.getBlockZ());
  }
  
  static public Location lobby(Pos pos) {
    return pos.toLoc(DTC.worldsManager.lobby);
  }
  
  static public Location live(Pos pos) {
    return pos.toLoc(DTC.worldsManager.live);
  }
  
  static public boolean inLobby(Location loc) {
    return isSameWorld(loc.getWorld(), DTC.worldsManager.lobby);
  }
  
  static public boolean inLobby(Entity e) {
    return inLobby(e.getLocation());
  }
  
  static public boolean inArenaWorld(Location loc) {
    return isSameWorld(loc.getWorld(), DTC.worldsManager.arena);
  }
  
  static public boolean inArenaWorld(Entity e) {
    return inArenaWorld(e.getLocation());
  }
  
  static public boolean inArena(Location loc) {
    Region reg = DTC.game.arena.cloneDestin;
    if (reg == null) return false;
    return inArenaWorld(loc) && reg.contains(Pos.of(loc));
  }
  
  static public boolean inArena(Entity e) {
    return inArena(e.getLocation());
  }
  
  static public boolean inArenaSafeArea(Location loc) {
    return inArenaWorld(loc) && !inArena(loc);
  }
  
  static public boolean inArenaSafeArea(Entity e) {
    return inArenaSafeArea(e.getLocation());
  }
  
  static public boolean inTemplate(Location loc) {
    return isSameWorld(loc.getWorld(), DTC.worldsManager.template);
  }
  
  static public boolean inTemplate(Entity e) {
    return inTemplate(e.getLocation());
  }
  
  static public boolean inLive(Location loc) {
    return isSameWorld(loc.getWorld(), DTC.worldsManager.live);
  }
  
  static public boolean inLive(Entity e) {
    return inLive(e.getLocation());
  }
  
  static Pos compareEachAxis(
    Pos loc1, Pos loc2, BiFunction<Double, Double, Double> func
  ) {
    return new Pos(
      func.apply(loc1.getX(), loc2.getX()),
      func.apply(loc1.getY(), loc2.getY()),
      func.apply(loc1.getZ(), loc2.getZ())
    );
  }
  
  static public Pos min(Pos first, Pos second) {
    return compareEachAxis(first, second, Math::min);
  }
  
  static public Pos max(Pos first, Pos second) {
    return compareEachAxis(first, second, Math::max);
  }
  
  static public Location toBlockCenter(Location loc) {
    return new Location(
      loc.getWorld(),
      loc.getBlockX() + 0.5,
      loc.getBlockY() + 0.5,
      loc.getBlockZ() + 0.5,
      loc.getYaw(),
      loc.getPitch()
    );
  }
  
  static public boolean closeEnough(Location target, Location source) {
    return isSameWorld(target, source) &&
      Math.abs(
        target.getX() - source.getX()
      ) < 0.6 &&
      Math.abs(target.getY() - source.getY()) < 0.6 &&
      Math.abs(
        target.getZ() - source.getZ()
      ) < 0.6;
  }
  
  static public Location hitboxCenter(Entity e) {
    return e.getBoundingBox().clone().getCenter().toLocation(e.getWorld());
  }
  
  static public boolean onGround(Location loc) {
    return loc.add(0, -1, 0).getBlock().isCollidable();
  }
  
  static public boolean onGround(Entity e) {
    return onGround(e.getLocation());
  }
  
  /** Ender chest animation, as we use custom ender chests */
  static public void playChestAnimation(Location loc, boolean open) {
    Block block = loc.getBlock();
    
    PacketContainer packet = ProtocolLibrary.getProtocolManager().createPacket(
      PacketType.Play.Server.BLOCK_ACTION
    );
    
    // 1. Block Position (Location)
    packet.getBlockPositionModifier().write(
      0,
      new BlockPosition(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ())
    );
    
    // 2. Action ID (1 for chest, door, etc.)
    packet.getIntegers().write(0, 1);
    
    // 3. Action Parameter (1 for open, 0 for close)
    packet.getIntegers().write(1, open ? 1 : 0);
    
    // 4. Block Type (Material enum) - ProtocolLib handles conversion to NMS Block
    packet.getBlocks().write(0, block.getType());
    
    // Send the packet to all players in the world who are near the block
    for (Player p : loc.getWorld().getPlayers()) {
      if (near(Pos.of(p), Pos.of(loc).center(), 64)) {
        ProtocolLibrary.getProtocolManager().sendServerPacket(p, packet);
        p.playSound(
          loc,
          open ? Sound.BLOCK_ENDER_CHEST_OPEN : Sound.BLOCK_ENDER_CHEST_CLOSE,
          SoundCategory.BLOCKS,
          1,
          1
        );
      }
    }
  }
  
  /** Do something several times in a circle */
  static public void ring(
    Location centerLoc, double radius, int count, Consumer<Location> task
  ) {
    double step = (2 * Math.PI) / count;
    
    for (int i = 0; i < count; i++) {
      double angle = centerLoc.getYaw() * Math.PI / 180 + i * step;
      
      double x = Math.cos(angle) * radius;
      double z = Math.sin(angle) * radius;
      
      Location loc = centerLoc.clone().add(x, 0, z);
      task.accept(loc);
    }
  }
  
  static public void ring(
    Location centerLoc, double radius, Consumer<Location> task
  ) {
    ring(centerLoc, radius, 16, task);
  }
  
  /** Set a block at specific location, but in live world */
  static public void setLiveBlock(Pos pos, Material type) {
    Location loc = live(pos.center());
    
    loc.getBlock().setType(type);
    
    ParticleUtils.cloud(
      loc
    );
  }
  
  static public boolean near(Pos a, Pos b, double dist) {
    return a.distSq(b) <= dist * dist;
  }
  
  static public boolean near(Location a, Location b, double dist) {
    return near(Pos.of(a), Pos.of(b), dist);
  }
  
  static public boolean near(Entity a, Entity b, double dist) {
    return near(Pos.of(a), Pos.of(b), dist);
  }
  
  static public boolean centerNear(Pos a, Pos b, double dist) {
    return near(a.center(), b.center(), dist);
  }
  
  static public boolean centerNearCore(Location loc, int dist) {
    if (!isSameWorld(loc.getWorld(), DTC.worldsManager.live))
      return false;
    
    Pos posRed = DTC.game.map.core;
    if (posRed == null) return false;
    
    for (
      Pos pos : new Pos[]{
        posRed,
        LocUtils.flip(posRed)
      }
    ) {
      if (near(Pos.of(loc), pos.center(), dist)) return true;
    }
    
    return false;
  }
  
  static public void breakNearbyBlocks(
    Location feet, int horizontalRadius, int height
  ) {
    for (int dx = -horizontalRadius; dx <= horizontalRadius; ++dx) {
      for (int dz = -horizontalRadius; dz <= horizontalRadius; ++dz) {
        for (int dy = 0; dy < height; ++dy) {
          Location loc = feet.clone().add(dx, dy, dz);
          Block block = loc.getBlock();
          
          if (block.isCollidable()) {
            CoreUtils.breakBlock(block);
          }
        }
      }
    }
  }
  
  /** Flip X & Z, useful for red / green locations conversion */
  static public Pos flip(Pos oldPos, boolean flip) {
    Pos pos = oldPos.clone();
    
    if (flip) {
      pos.setYaw(pos.getYaw() + 180);
      pos.setX(-pos.getX() + (pos.getX() % 1 == 0 ? 0 : 1));
      pos.setZ(-pos.getZ() + (pos.getZ() % 1 == 0 ? 0 : 1));
    }
    
    return pos;
  }
  
  static public Pos flip(Pos pos) {
    return flip(pos, true);
  }
  
  /** Flip if {@code side} is green */
  static public Pos selfSide(Pos pos, Game.Side side) {
    return flip(pos, side.equals(Game.Side.GREEN));
  }
  
  static public Pos selfSide(Pos pos, Player pl) {
    return selfSide(pos, DTC.game.getPlayerData(pl).side);
  }
  
  /** Flip if {@code side} is red */
  static public Pos enemySide(Pos pos, Game.Side side) {
    return flip(pos, !side.equals(Game.Side.GREEN));
  }
  
  static public Pos enemySide(Pos pos, Player pl) {
    return enemySide(pos, DTC.game.getPlayerData(pl).side);
  }
  
  static public boolean canAccess(Game.Side side, Location loc) {
    if (DTC.game.map.core == null) return true;
    if (!LocUtils.inLive(loc)) return true;
    
    double selfDistSq = loc.distanceSquared(
      LocUtils.live(
        LocUtils.selfSide(DTC.game.map.core, side).center()
      )
    );
    double enemyDistSq = loc.distanceSquared(
      LocUtils.live(
        LocUtils.enemySide(DTC.game.map.core, side).center()
      )
    );
    
    return selfDistSq <= enemyDistSq;
  }
  
  /** If a block is in their own half of the map */
  static public boolean canAccess(Player pl, Block block) {
    return canAccess(
      DTC.game.getPlayerData(pl).side,
      LocUtils.toBlockCenter(
        block.getLocation()
      )
    );
  }
}
