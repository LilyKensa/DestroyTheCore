package dev.huey.destroyTheCore.records;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.Role;
import dev.huey.destroyTheCore.managers.RolesManager;
import dev.huey.destroyTheCore.utils.LocUtils;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class PlayerData implements HasStats {
  
  /** Constants */
  static public int minRespawnTime = 5, maxRespawnTime = 180,
    respawnTimeIncrement = 3;
  static public int killPunishment = 2, corePunishment = 5;
  static public int respawnInvulnDuration = 10 * 20;
  static public int shoutCooldownDuration = 10 * 20;
  static public int rrtDuration = 5 * 20; // Reduce respawn time
  
  public Player owner;
  public Game.Side side = Game.Side.SPECTATOR;
  public Role role = DTC.rolesManager.roles.get(
    RolesManager.RoleKey.DEFAULT
  );
  public boolean alive = false;
  
  public int respawnTime = minRespawnTime;
  public int extraSkillReload = 0;
  public int rrtProgress = -20;
  public int shoutCooldown = 0;
  public int quizQuota = 10;
  public int lotteryShift = 0;
  public int killStreak = 0;
  public int diedAt = -1;
  public int respawnAt = -1;
  public int attackedCoreAt = -1;
  public int rightClickedAt = -1;
  public boolean clearedInv = false;
  public boolean skillReloadedMessage = true;
  public boolean previewing = false;
  
  public int kills = 0, deaths = 0;
  public int coreAttacks = 0;
  public int skills = 0;
  public int extraExp = 0;
  public Map<Material, Integer> ores = new HashMap<>();
  
  public PlayerData(Player owner) {
    this.owner = owner;
  }
  
  public PlayerData(Player owner, Game.Side side, Role role) {
    this(owner);
    this.side = side;
    this.role = role;
  }
  
  public void join(Game.Side side) {
    this.side = side;
  }
  
  public void setRole(Role role) {
    this.role = role;
  }
  
  public void setRespawnTime(int time) {
    this.respawnTime = Math.min(Math.max(minRespawnTime, time), maxRespawnTime);
    DTC.game.enforceRTScore(owner);
  }
  
  public void addRespawnTime(int plus) {
    setRespawnTime(respawnTime + plus);
  }
  
  public void revive() {
    alive = true;
    respawnAt = DTC.ticksManager.ticksCount;
    
    if (DTC.game.phase != null) {
      setRespawnTime(
        DTC.game.phase.minRespawnTime()
      );
    }
  }
  
  public boolean isPostRespawn() {
    return respawnAt >= 0 &&
      DTC.ticksManager.ticksCount - respawnAt <= respawnInvulnDuration;
  }
  
  public void removePostRespawn() {
    respawnAt = -1;
  }
  
  public void kill() {
    alive = false;
    diedAt = DTC.ticksManager.ticksCount;
    addDeath();
  }
  
  public void addKill() {
    kills++;
    killStreak++;
    addRespawnTime(killPunishment);
  }
  
  public void addDeath() {
    deaths++;
    killStreak = 0;
  }
  
  public void addCoreAttack() {
    coreAttacks++;
    attackedCoreAt = DTC.ticksManager.ticksCount;
    addRespawnTime(corePunishment);
  }
  
  public void addExtraExp(int amount) {
    extraExp += amount;
  }
  
  public void addOre(Material type) {
    ores.put(type, ores.getOrDefault(type, 0) + 1);
  }
  
  public boolean isGaming() {
    return LocUtils.inArena(owner.getLocation()) ||
      (alive && side != Game.Side.SPECTATOR);
  }
}
