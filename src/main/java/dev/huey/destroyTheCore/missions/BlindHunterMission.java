package dev.huey.destroyTheCore.missions;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.Mission;
import dev.huey.destroyTheCore.utils.*;
import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.world.GenericGameEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class BlindHunterMission extends Mission implements Listener {
  
  static public final int maxHealth = 150;
  static public final int detectRadius = 50;
  static public final int shootDelay = 5;
  static public final double bulletMaxDist = 100;
  static public final double bulletRadius = 0.4;
  static public final double bulletDamage = 32;
  
  BossBar healthBar;
  Husk hunter;
  boolean killed = false;
  
  int cooldown = 0;
  
  public void addCooldown() {
    cooldown += RandomUtils.range(5 * 20, 20 * 20 + 1);
  }
  
  Map<Game.Side, Double> scores = new HashMap<>();
  
  public double getScore(Game.Side side) {
    return scores.getOrDefault(side, 0D);
  }
  
  void addScore(Game.Side side, double amount) {
    scores.put(side, getScore(side) + amount);
  }
  
  void addScore(Player pl, double amount) {
    addScore(DTC.game.getPlayerData(pl).side, amount);
  }
  
  public void spawnVibrationParticle(
    Location origin, Entity destin, int ticks
  ) {
    World world = origin.getWorld();
    if (world == null) return;
    
    Vibration.Destination destination = new Vibration.Destination.EntityDestination(
      destin
    );
    Vibration vibration = new Vibration(destination, ticks);
    
    world.spawnParticle(Particle.VIBRATION, origin, 1, vibration);
  }
  
  void shoot(Location loc) {
    if (hunter == null || !hunter.isValid()) return;
    
    loc = loc.clone().add(
      RandomUtils.nextDouble() * 0.2,
      RandomUtils.nextDouble() * 0.2,
      RandomUtils.nextDouble() * 0.2
    );
    
    World world = hunter.getWorld();
    Location start = hunter.getEyeLocation();
    Vector startVec = start.toVector();
    
    Vector direction = loc.toVector().subtract(startVec);
    if (direction.lengthSquared() == 0) return;
    direction.normalize();
    
    Location rotatedHunterLoc = hunter.getLocation().clone();
    rotatedHunterLoc.setDirection(direction);
    hunter.teleport(rotatedHunterLoc);
    
    RayTraceResult blockHit = world.rayTraceBlocks(
      start,
      direction,
      bulletMaxDist,
      FluidCollisionMode.NEVER,
      true
    );
    
    double maxTravelDist = (blockHit != null)
      ? blockHit.getHitPosition().distance(startVec)
      : bulletMaxDist;
    
    BoundingBox searchArea = BoundingBox.of(start, start)
      .expandDirectional(direction.clone().multiply(maxTravelDist))
      .expand(bulletRadius);
    
    for (Entity entity : world.getNearbyEntities(searchArea)) {
      if (
        !(entity instanceof LivingEntity target) ||
          entity.equals(hunter)
      ) continue;
      
      BoundingBox expandedHitbox = target.getBoundingBox().expand(bulletRadius);
      RayTraceResult entityHit = expandedHitbox.rayTrace(
        startVec,
        direction,
        maxTravelDist
      );
      
      if (entityHit != null) {
        target.damage(
          bulletDamage,
          DamageSource.builder(DamageType.ARROW)
            .withCausingEntity(hunter)
            .withDirectEntity(hunter)
            .withDamageLocation(start)
            .build()
        );
      }
    }
    
    for (double d = 0.2; d <= maxTravelDist; d += 0.2) {
      Location particleLoc = start.clone().add(direction.clone().multiply(d));
      Particle.SOUL_FIRE_FLAME.builder()
        .allPlayers()
        .location(particleLoc)
        .count(1)
        .offset(0, 0, 0)
        .extra(0)
        .spawn();
      if (RandomUtils.hit(0.4)) {
        Particle.CAMPFIRE_COSY_SMOKE.builder()
          .allPlayers()
          .location(particleLoc)
          .count(1)
          .offset(0.1, 0.1, 0.1)
          .extra(0.02)
          .spawn();
      }
    }
  }
  
  public BlindHunterMission() {
    super("blind-hunter");
    addResult();
  }
  
  public void move() {
    hunter.getPathfinder().moveTo(
      centerLoc.clone().add(
        RandomUtils.aroundZero(30),
        0,
        RandomUtils.aroundZero(30)
      )
    );
  }
  
  @Override
  public void start() {
    healthBar = BossBar.bossBar(
      TextUtils.$("missions.blind-hunter.boss-bar"),
      1F,
      BossBar.Color.YELLOW,
      BossBar.Overlay.PROGRESS
    );
    for (Player p : Bukkit.getOnlinePlayers()) healthBar.addViewer(p);
    
    hunter = centerLoc.getWorld().spawn(centerLoc, Husk.class, husk -> {
      husk.setAdult();
      
      husk.customName(TextUtils.$("missions.blind-hunter.hunter"));
      husk.setCustomNameVisible(true);
      
      AttrUtils.set(husk, Attribute.MAX_HEALTH, maxHealth);
      husk.setHealth(maxHealth);
      
      husk.setGlowing(true);
      
      husk.getPathfinder().setCanFloat(true);
      
      husk.getEquipment().setHelmet(
        new ItemStack(Material.DARK_OAK_FENCE_GATE)
      );
    });
    
    move();
    addCooldown();
    
    DTC.missionsManager.team.addEntity(hunter);
  }
  
  @EventHandler
  public void onEntityTarget(EntityTargetEvent ev) {
    if (ev.getEntity() == hunter) {
      ev.setCancelled(true);
    }
  }
  
  boolean isMovementEvent(GameEvent type) {
    return type == GameEvent.STEP ||
      type == GameEvent.SWIM ||
      type == GameEvent.FLAP ||
      type == GameEvent.HIT_GROUND;
  }
  
  @EventHandler
  public void onGenericGame(GenericGameEvent ev) {
    if (!(ev.getEntity() instanceof Player pl)) return;
    
    Location loc = ev.getLocation();
    
    spawnVibrationParticle(loc, hunter, shootDelay);
    
    if (cooldown > 0) return;
    
    GameEvent gev = ev.getEvent();
    if (pl.isSneaking() && isMovementEvent(gev)) return;
    
    if (!LocUtils.near(loc, hunter.getLocation(), detectRadius)) return;
    
    addCooldown();
    
    hunter.getWorld().playSound(
      hunter.getLocation(),
      Sound.ENTITY_CAMEL_HUSK_HURT,
      1,
      1.2f
    );
    
    CoreUtils.setTickOut(() -> {
      hunter.getWorld().playSound(
        hunter.getLocation(),
        Sound.ENTITY_FIREWORK_ROCKET_BLAST,
        1,
        0.8f
      );
      
      shoot(loc.add(0, 0.5, 0));
    }, shootDelay);
  }
  
  @EventHandler
  public void onEntityDamageByEntity(EntityDamageByEntityEvent ev) {
    if (!(ev.getDamager() instanceof Player pl)) return;
    if (ev.getEntity().getUniqueId() != hunter.getUniqueId()) return;
    
    healthBar.progress(
      (float) (hunter.getHealth() / maxHealth)
    );
    
    addScore(pl, ev.getFinalDamage());
    
    cooldown -= 3 * 20;
  }
  
  @EventHandler
  public void onEntityDeath(EntityDeathEvent ev) {
    if (ev.getEntity().getUniqueId() != hunter.getUniqueId()) return;
    
    ev.getDrops().clear();
    
    killed = true;
    end();
  }
  
  @Override
  public void tick() {
    if (DTC.ticksManager.isSeconds()) {
      if (RandomUtils.hit(0.5)) {
        move();
      }
    }
    
    cooldown--;
  }
  
  @Override
  public void finish() {
    for (Player p : Bukkit.getOnlinePlayers()) healthBar.removeViewer(p);
    
    double redScore = getScore(Game.Side.RED), greenScore = getScore(
      Game.Side.GREEN
    );
    
    Game.Side winner = Game.Side.SPECTATOR;
    
    hunter.remove();
    
    if (!killed || redScore == greenScore) {
      declareDraw();
      return;
    }
    else if (redScore > greenScore) {
      winner = Game.Side.RED;
    }
    else if (greenScore > redScore) {
      winner = Game.Side.GREEN;
    }
    
    declareWinner(winner);
  }
}
