package dev.huey.destroyTheCore.roles;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.Role;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.managers.RolesManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.utils.*;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class IllusionistRole extends Role {
  
  static public final int maxDuration = 10 * 20;
  static public final int searchRadius = 15;
  static public final double ringRadius = 3.0;
  static public final int cloneCount = 8;
  static public final double maxVerticalOffset = 5;
  
  static public class IllusionGroup {
    public UUID ownerId;
    public Game.Side side;
    public List<Mannequin> clones = new ArrayList<>();
    public int duration = maxDuration;
    
    public IllusionGroup(Player owner, Location targetLoc) {
      this.ownerId = owner.getUniqueId();
      this.side = DTC.game.getPlayerData(owner).side;
      
      List<Location> ringSlots = new ArrayList<>();
      for (int i = 0; i < cloneCount; i++) {
        double angle = (2 * Math.PI / cloneCount) * i;
        double offsetX = Math.cos(angle) * ringRadius;
        double offsetZ = Math.sin(angle) * ringRadius;
        
        Location spawnLoc = targetLoc.clone().add(offsetX, 0, offsetZ);
        
        if (LocUtils.inArenaSafeArea(spawnLoc)) continue;
        
        double originalY = spawnLoc.getY();
        double minY = Math.max(
          originalY - maxVerticalOffset,
          spawnLoc.getWorld().getMinHeight()
        );
        double maxY = Math.min(
          originalY + maxVerticalOffset,
          spawnLoc.getWorld().getMaxHeight()
        );
        while (
          spawnLoc.getY() >= minY &&
            spawnLoc.getBlock().isPassable()
        ) {
          spawnLoc.setY(spawnLoc.getY() - 1);
        }
        while (
          spawnLoc.getY() <= maxY &&
            !spawnLoc.getBlock().isPassable()
        ) {
          spawnLoc.setY(spawnLoc.getY() + 1);
        }
        
        if (
          spawnLoc.clone().add(0, -1, 0).getBlock().isPassable() ||
            spawnLoc.getBlock().isCollidable()
        ) continue;
        
        Vector lookDir = targetLoc.toVector().subtract(spawnLoc.toVector());
        if (lookDir.lengthSquared() > 0) {
          spawnLoc.setDirection(lookDir);
        }
        
        ringSlots.add(spawnLoc);
      }
      
      if (ringSlots.size() < 2) return;
      
      Location origin = owner.getLocation();
      for (int i = 0; i < ringSlots.size() - 1; i++) {
        spawnClone(owner, origin);
      }
      
      Collections.shuffle(ringSlots);
      CoreUtils.setTickOut(() -> {
        owner.teleport(ringSlots.get(0));
        ParticleUtils.cloud(ringSlots.get(0));
        
        for (int i = 0; i < ringSlots.size() - 1; i++) {
          Mannequin clone = clones.get(i);
          if (clone.isValid()) {
            Location dest = ringSlots.get(i + 1);
            clone.teleport(dest);
            ParticleUtils.cloud(dest);
          }
        }
      });
    }
    
    private void spawnClone(Player owner, Location loc) {
      Mannequin clone = (Mannequin) loc.getWorld().spawnEntity(
        loc,
        EntityType.MANNEQUIN
      );
      clone.setAI(false);
      clone.setSilent(true);
      clone.setProfile(
        ResolvableProfile.resolvableProfile(owner.getPlayerProfile())
      );
      clone.setDescription(
        Component.text(
          Math.round(
            Math.min(Math.max(4, owner.getHealth()), 17) + RandomUtils.range(
              7
            ) - 3
          )
        ).color(
          NamedTextColor.WHITE
        )
          .append(Component.text(" ❤").color(NamedTextColor.RED))
      );
      
      DTC.game.gameTeams.get(side).addEntity(clone);
      clone.customName(owner.name().color(side.color));
      clone.setCustomNameVisible(true);
      
      EntityEquipment eq = clone.getEquipment();
      eq.setArmorContents(owner.getInventory().getArmorContents());
      eq.setItemInMainHand(owner.getInventory().getItemInMainHand());
      eq.setItemInOffHand(owner.getInventory().getItemInOffHand());
      
      AttrUtils.set(clone, Attribute.MAX_HEALTH, 1);
      clone.setHealth(1);
      
      clones.add(clone);
    }
    
    public void igniteRandomClone() {
      clones.removeIf(c -> !c.isValid() || c.isDead());
      if (clones.isEmpty()) return;
      
      Mannequin chosen = clones.remove(RandomUtils.range(0, clones.size()));
      Location center = LocUtils.hitboxCenter(chosen);
      World world = center.getWorld();
      
      // Wind Charge visual & sound effect
      world.playSound(center, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.2f, 1.0f);
      new ParticleBuilder(Particle.GUST_EMITTER_SMALL)
        .allPlayers()
        .location(center)
        .count(1)
        .spawn();
      
      // Apply Slowness II & Darkness for 5s to enemies within 3 blocks, plus knockback
      for (Player enemy : center.getNearbyPlayers(3.0)) {
        PlayerData enemyData = DTC.game.getPlayerData(enemy);
        if (enemyData.side == side) continue;
        
        PlayerUtils.addEffect(
          enemy,
          PotionEffectType.SLOWNESS,
          5 * 20,
          2,
          true,
          false
        );
        PlayerUtils.addEffect(
          enemy,
          PotionEffectType.DARKNESS,
          5 * 20,
          1,
          true,
          false
        );
        
        Vector knockback = enemy.getLocation().toVector()
          .subtract(center.toVector())
          .setY(0.4)
          .normalize()
          .multiply(0.9);
        enemy.setVelocity(knockback);
      }
      
      chosen.remove();
    }
    
    public void destroyAll() {
      for (Mannequin clone : clones) {
        if (clone.isValid()) {
          new ParticleBuilder(Particle.POOF)
            .allPlayers()
            .location(LocUtils.hitboxCenter(clone))
            .count(5)
            .extra(0.05)
            .spawn();
          clone.remove();
        }
      }
      clones.clear();
      duration = -1;
    }
  }
  
  static public List<IllusionGroup> activeGroups = new ArrayList<>();
  
  static public void onTick() {
    if (DTC.game.paused) return;
    
    for (IllusionGroup group : activeGroups) {
      group.clones.removeIf(c -> !c.isValid() || c.isDead());
      
      if (group.duration > 0) {
        group.duration--;
      }
      if (group.duration <= 0 || group.clones.isEmpty()) {
        group.destroyAll();
      }
    }
    
    activeGroups.removeIf(g -> g.duration <= 0 || g.clones.isEmpty());
  }
  
  static public void onEntityDamage(EntityDamageEvent ev) {
    Entity victim = ev.getEntity();
    Entity attacker = (ev instanceof EntityDamageByEntityEvent byEntity)
      ? byEntity.getDamager()
      : null;
    
    if (
      attacker instanceof Projectile proj &&
        proj.getShooter() instanceof Entity shooter
    ) {
      attacker = shooter;
    }
    
    // 1. Check if a clone was attacked
    for (IllusionGroup group : activeGroups) {
      if (
        victim instanceof Mannequin mannequin &&
          group.clones.contains(mannequin)
      ) {
        ev.setCancelled(true);
        group.clones.remove(mannequin);
        
        Location loc = LocUtils.hitboxCenter(mannequin);
        
        // Deal 2 hearts (4.0 damage) thorns damage to the attacker
        if (attacker instanceof LivingEntity livingAttacker) {
          Player owner = Bukkit.getPlayer(group.ownerId);
          if (livingAttacker != owner) {
            livingAttacker.damage(
              4.0,
              DamageSource.builder(DamageType.THORNS)
                .withCausingEntity(owner != null ? owner : mannequin)
                .withDirectEntity(mannequin)
                .withDamageLocation(loc)
                .build()
            );
          }
        }
        
        mannequin.getWorld().playSound(
          loc,
          Sound.ENTITY_ILLUSIONER_MIRROR_MOVE,
          1f,
          1.2f
        );
        new ParticleBuilder(Particle.POOF)
          .allPlayers()
          .location(loc)
          .count(8)
          .extra(0.05)
          .spawn();
        mannequin.remove();
        
        return;
      }
    }
    
    // 2. Check if the real Illusionist took damage while clones are active
    if (victim instanceof Player pl) {
      Iterator<IllusionGroup> it = activeGroups.iterator();
      while (it.hasNext()) {
        IllusionGroup group = it.next();
        if (!group.ownerId.equals(pl.getUniqueId())) continue;
        
        group.clones.removeIf(c -> !c.isValid() || c.isDead());
        int remaining = group.clones.size();
        
        if (remaining > 0) {
          // Apply Weakness I for seconds equal to remaining clones
          PlayerUtils.addEffect(
            pl,
            PotionEffectType.WEAKNESS,
            remaining * 20,
            1,
            true,
            false
          );
          pl.getWorld().playSound(
            pl.getLocation(),
            Sound.ENTITY_ILLUSIONER_CAST_SPELL,
            1f,
            0.8f
          );
        }
        
        group.destroyAll();
        it.remove();
      }
    }
  }
  
  static public void onRightClick(PlayerInteractEvent ev) {
    if (!ev.getAction().isRightClick()) return;
    Player pl = ev.getPlayer();
    ItemStack item = ev.getItem();
    
    if (item == null || !DTC.rolesManager.isExclusiveItem(item)) return;
    PlayerData data = DTC.game.getPlayerData(pl);
    if (data.role.id != RolesManager.RoleKey.ILLUSIONIST) return;
    
    if (pl.hasCooldown(Material.FEATHER)) return;
    
    // Find an active clone within 15 blocks belonging to this Illusionist
    for (IllusionGroup group : activeGroups) {
      if (!group.ownerId.equals(pl.getUniqueId())) continue;
      
      boolean hasNearbyClone = group.clones.stream().anyMatch(
        c -> c.isValid() &&
          c.getLocation().distanceSquared(
            pl.getLocation()
          ) <= searchRadius * searchRadius
      );
      
      if (hasNearbyClone) {
        group.igniteRandomClone();
        pl.setCooldown(Material.FEATHER, 20);
        return;
      }
    }
  }
  
  public IllusionistRole() {
    super(RolesManager.RoleType.ASSISTANCE, RolesManager.RoleKey.ILLUSIONIST);
    addIcon(Material.GLOW_BERRIES);
    addFeature();
    addExclusiveItem(
      Material.FEATHER,
      meta -> {
        meta.addEnchant(Enchantment.FEATHER_FALLING, 3, true);
      }
    );
    addSkill(120 * 20, searchRadius);
    addLevelReq(8);
  }
  
  @Override
  public ItemsManager.ItemKey defHelmet() {
    return ItemsManager.ItemKey.ILLUSIONIST_HELMET;
  }
  
  @Override
  public void onTick(Player pl) {
    if (DTC.ticksManager.isSeconds()) {
      PlayerUtils.addPassiveEffect(
        pl,
        PotionEffectType.JUMP_BOOST,
        30,
        1
      );
    }
  }
  
  @Override
  public void useSkill(Player pl) {
    PlayerData data = DTC.game.getPlayerData(pl);
    
    // Find nearest enemy within 15 blocks
    Player nearestEnemy = null;
    double nearestDistSq = searchRadius * searchRadius;
    
    for (Player target : pl.getLocation().getNearbyPlayers(searchRadius)) {
      if (target.equals(pl)) continue;
      if (target.getGameMode() == GameMode.SPECTATOR) continue;
      
      PlayerData targetData = DTC.game.getPlayerData(target);
      if (targetData.side == data.side) continue;
      
      double distSq = pl.getLocation().distanceSquared(target.getLocation());
      if (distSq <= nearestDistSq) {
        nearestDistSq = distSq;
        nearestEnemy = target;
      }
    }
    
    if (nearestEnemy == null) {
      PlayerUtils.setSkillCooldown(pl, 3 * 20);
      
      data.skillReloadedMessage = true;
      pl.sendActionBar(TextUtils.$("roles.illusionist.skill.no-target"));
      return;
    }
    
    IllusionGroup group = new IllusionGroup(pl, nearestEnemy.getLocation());
    if (group.clones.isEmpty()) {
      PlayerUtils.setSkillCooldown(pl, 10);
      
      data.skillReloadedMessage = true;
      pl.sendActionBar(TextUtils.$("roles.illusionist.skill.no-space"));
      return;
    }
    
    PlayerUtils.addEffect(
      nearestEnemy,
      PotionEffectType.BLINDNESS,
      20,
      0,
      true,
      false
    );
    
    // Clear any existing illusion group owned by this player before spawning a new one
    activeGroups.removeIf(g -> {
      if (g.ownerId.equals(pl.getUniqueId())) {
        g.destroyAll();
        return true;
      }
      return false;
    });
    
    activeGroups.add(group);
    
    PlayerUtils.auraBroadcast(
      pl.getLocation(),
      10,
      TextUtils.$(
        "roles.illusionist.skill.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("role", name)
        )
      )
    );
    
    skillFeedback(pl);
  }
}
