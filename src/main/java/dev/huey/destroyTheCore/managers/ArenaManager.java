package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.helpers.TopThree;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.Region;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.ParticleUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ArenaManager {
  
  static public final int autoRefreshInterval = 30 * 60 * 20;
  static public final int autoRefreshTimePerPollution = 3 * 20;
  
  static World world() {
    return DTC.worldsManager.arena;
  }
  
  static Region source() {
    return DTC.game.arena.cloneSource;
  }
  
  static Region destin() {
    return DTC.game.arena.cloneDestin;
  }
  
  static boolean ok() {
    return world() != null && source() != null && destin() != null;
  }
  
  int autoRefreshTime = 0;
  
  public void init() {
    refresh(true);
  }
  
  public Pos posToDelta(Pos pos, Region region) {
    return new Pos(
      pos.floorX() - region.getMin().floorX(),
      pos.floorY() - region.getMin().floorY(),
      pos.floorZ() - region.getMin().floorZ()
    );
  }
  
  public Pos sourceToDestin(Pos pos) {
    if (!ok()) return pos;
    
    Pos delta = posToDelta(pos, source());
    
    return destin().getMin().add(
      delta.floorX(),
      delta.floorY(),
      delta.floorZ()
    ).yaw(pos.getYaw()).pitch(pos.getPitch());
  }
  
  public Map<UUID, Integer> coreAttacks = new HashMap<>();
  
  public TopThree getTopThreeCoreAttackers() {
    TopThree top = new TopThree();
    
    for (UUID id : coreAttacks.keySet()) {
      Player p = Bukkit.getPlayer(id);
      if (p == null || !p.isOnline() || p.getWorld() != world()) continue;
      
      top.add(p, coreAttacks.get(id));
    }
    
    return top;
  }
  
  public void handleCoreAttack(Player pl) {
    PlayerUtils.applyCoreAttackEffect(pl);
    
    for (Player p : world().getPlayers()) {
      p.playSound(
        sourceToDestin(DTC.game.arena.core).center().toLoc(world()),
        Sound.BLOCK_ANVIL_LAND,
        1,
        1
      );
    }
    
    coreAttacks.put(
      pl.getUniqueId(),
      coreAttacks.getOrDefault(pl.getUniqueId(), 0) + 1
    );
    
    DTC.boardsManager.refresh();
  }
  
  public boolean refreshing;
  
  public void refreshOneLayer(int dy) {
    if (!ok()) return;
    
    int sourceDx = source().getMax().floorX() - source().getMin().floorX();
    int sourceDy = source().getMax().floorY() - source().getMin().floorY();
    int sourceDz = source().getMax().floorZ() - source().getMin().floorZ();
    int destinDx = destin().getMax().floorX() - destin().getMin().floorX();
    int destinDy = destin().getMax().floorY() - destin().getMin().floorY();
    int destinDz = destin().getMax().floorZ() - destin().getMin().floorZ();
    
    int maxDx = Math.min(sourceDx, destinDx);
    int maxDy = Math.min(sourceDy, destinDy);
    int maxDz = Math.min(sourceDz, destinDz);
    
    if (dy < 0 || dy >= maxDy) return;
    
    for (int dx = 0; dx < maxDx; ++dx) {
      for (int dz = 0; dz < maxDz; ++dz) {
        Block sourceBlock = source().getMin().add(dx, dy, dz)
          .toLoc(world())
          .getBlock();
        Block destinBlock = destin().getMin().add(dx, dy, dz)
          .center()
          .toLoc(world())
          .getBlock();
        
        if (
          !sourceBlock.isPassable() ||
            !destinBlock.isPassable()
        ) {
          ParticleUtils.cloud(destinBlock.getLocation().toCenterLocation());
        }
        
        CoreUtils.copyBlock(sourceBlock, destinBlock);
      }
    }
  }
  
  public void killAllEntities() {
    for (Entity e : world().getEntitiesByClass(Entity.class)) {
      if (e instanceof Player) continue;
      
      if (destin().contains(Pos.of(e))) {
        ParticleUtils.cloud(e.getLocation());
        e.remove();
      }
    }
  }
  
  List<ShopsManager.VillagerData> villagers = new ArrayList<>();
  
  public void refreshShops() {
    villagers.clear();
    
    Map<ShopsManager.Shop, Pos> shopPos = DTC.shopsManager
      .scheduleShopVillagers(DTC.game.arena.shops, DTC.worldsManager.arena);
    
    for (Map.Entry<ShopsManager.Shop, Pos> entry : shopPos.entrySet()) {
      villagers.add(
        DTC.shopsManager.summonOneVillager(
          sourceToDestin(entry.getValue()).spawnPoint().toLoc(world()),
          entry.getKey(),
          Game.Side.SPECTATOR
        )
      );
    }
  }
  
  void finalizeRefresh() {
    coreAttacks.clear();
    
    killAllEntities();
    refreshShops();
    
    refreshing = false;
    autoRefreshTime = 0;
  }
  
  public void refresh(boolean instant) {
    if (!ok() || refreshing) return;
    refreshing = true;
    
    int sourceDy = source().getMax().floorY() - source().getMin().floorY();
    int destinDy = destin().getMax().floorY() - destin().getMin().floorY();
    int maxDy = Math.min(sourceDy, destinDy);
    
    if (instant) {
      for (int dy = 0; dy < maxDy; ++dy) {
        refreshOneLayer(dy);
      }
      
      finalizeRefresh();
    }
    else {
      new BukkitRunnable() {
        
        int dy = 0;
        
        @Override
        public void run() {
          refreshOneLayer(dy);
          dy++;
          
          if (dy >= maxDy) {
            finalizeRefresh();
            cancel();
          }
        }
      }.runTaskTimer(DTC.instance, 0, 2);
    }
  }
  
  public void addPollution() {
    autoRefreshTime += autoRefreshTimePerPollution;
    
    for (Player p : world().getPlayers()) {
      DTC.boardsManager.refresh(p);
    }
  }
  
  public void onTick() {
    if (!ok()) return;
    
    DTC.shopsManager.updateVillagers(villagers);
    
    if (world().getPlayerCount() > 0 && !refreshing) {
      autoRefreshTime++;
      
      if (autoRefreshTime >= autoRefreshInterval) {
        refresh(false);
      }
    }
  }
}
