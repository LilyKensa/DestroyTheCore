package dev.huey.destroyTheCore.roles;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.Role;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.managers.RolesManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class LightbringerRole extends Role {
  
  static final int maxCombo = 3;
  
  static boolean inBrightLight(Player pl) {
    Block block = pl.getLocation().getBlock();
    return block.getLightLevel() > 7;
  }
  
  static class Judgment {
    public UUID targetId;
    public int time;
    public int combo = 0;
    
    public Judgment(Player target) {
      targetId = target.getUniqueId();
      resetTime();
    }
    
    public Player getTarget() {
      return Bukkit.getPlayer(targetId);
    }
    
    public boolean inTime() {
      return DTC.ticksManager.ticksCount - time < 30 * 20;
    }
    
    public void resetTime() {
      time = DTC.ticksManager.ticksCount;
    }
    
    public void increase() {
      if (!inTime()) {
        combo = 0;
      }
      combo++;
      resetTime();
    }
  }
  
  static Map<UUID, Map<UUID, Judgment>> map = new HashMap<>();
  
  static Map<UUID, Judgment> getJudgments(Player pl) {
    return map.computeIfAbsent(pl.getUniqueId(), k -> new HashMap<>());
  }
  
  static Judgment getOrCreateJudgment(Player pl, Player target) {
    Map<UUID, Judgment> playerJudgments = getJudgments(pl);
    Judgment j = playerJudgments.get(target.getUniqueId());
    if (j == null || !j.inTime()) {
      j = new Judgment(target);
      playerJudgments.put(target.getUniqueId(), j);
    }
    return j;
  }
  
  static void removeJudgment(Player pl, Player target) {
    Map<UUID, Judgment> playerJudgments = map.get(pl.getUniqueId());
    if (playerJudgments != null) {
      playerJudgments.remove(target.getUniqueId());
    }
  }
  
  public LightbringerRole() {
    super(RolesManager.RoleType.ASSISTANCE, RolesManager.RoleKey.LIGHTBRINGER);
    addIcon(Material.BLAZE_SPAWN_EGG);
    addFeature();
    addFeature();
    addFeature();
    addExclusiveItem(
      Material.GLOWSTONE_DUST,
      meta -> {
        meta.addEnchant(Enchantment.FLAME, 2, true);
      }
    );
    addSkill(20 * 20, 10);
    addLevelReq(8);
  }
  
  @Override
  public ItemsManager.ItemKey defHelmet() {
    return ItemsManager.ItemKey.LIGHTBRINGER_HELMET;
  }
  
  @Override
  public void onTick(Player pl) {
    if (DTC.ticksManager.isUpdateTick()) {
      if (inBrightLight(pl)) {
        PlayerUtils.addPassiveEffect(
          pl,
          PotionEffectType.SPEED,
          30,
          1
        );
      }
      else {
        PlayerUtils.addPassiveEffect(
          pl,
          PotionEffectType.MINING_FATIGUE,
          30,
          1
        );
        PlayerUtils.addPassiveEffect(
          pl,
          PotionEffectType.WEAKNESS,
          30,
          1
        );
      }
      
      for (Player e : PlayerUtils.getEnemies(pl)) {
        if (
          LocUtils.near(e, pl, 5) &&
            e.hasPotionEffect(PotionEffectType.INVISIBILITY)
        ) {
          e.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
      }
    }
    
    if (DTC.ticksManager.isParticleTick()) {
      if (inBrightLight(pl)) {
        new ParticleBuilder(Particle.END_ROD)
          .allPlayers()
          .location(pl.getLocation().add(0, 0.1, 0))
          .offset(0.2, 0.4, 0.2)
          .count(2)
          .extra(0)
          .spawn();
      }
      
      Map<UUID, Judgment> playerJudgments = map.get(pl.getUniqueId());
      if (playerJudgments != null) {
        playerJudgments.values().removeIf(j -> !j.inTime());
        for (Judgment j : playerJudgments.values()) {
          Player target = j.getTarget();
          if (target != null) {
            new ParticleBuilder(Particle.FLAME)
              .receivers(pl)
              .location(target.getLocation().add(0, 0.1, 0))
              .offset(0.2, 0.4, 0.2)
              .count(j.combo * 2)
              .extra(0)
              .spawn();
          }
        }
      }
    }
  }
  
  @Override
  public void useSkill(Player pl) {
    skillFeedback(pl);
    
    PlayerData data = DTC.game.getPlayerData(pl);
    
    List<Player> targets = PlayerUtils.getEnemies(pl).stream()
      .filter(e -> LocUtils.near(e, pl, skillRadius))
      .toList();
    
    if (targets.isEmpty()) {
      PlayerUtils.setSkillCooldown(pl, 10);
      data.skillReloadedMessage = true;
      
      pl.sendActionBar(TextUtils.$("roles.lightbringer.skill.no-target"));
      return;
    }
    
    PlayerUtils.auraBroadcast(
      pl.getLocation(),
      10,
      TextUtils.$(
        "roles.lightbringer.skill.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("role", name)
        )
      )
    );
    
    boolean triggeredJudgment = false;
    int durationTicks = (inBrightLight(pl) ? 6 : 2) * 20;
    
    for (Player target : targets) {
      Judgment j = getOrCreateJudgment(pl, target);
      j.increase();
      
      PlayerUtils.delayAssign(
        pl,
        target,
        Particle.END_ROD,
        () -> {
          PlayerUtils.addPassiveEffect(
            target,
            PotionEffectType.BLINDNESS,
            durationTicks,
            1
          );
          PlayerUtils.addPassiveEffect(
            target,
            PotionEffectType.GLOWING,
            durationTicks,
            1
          );
        }
      );
      
      if (j.combo >= maxCombo) {
        triggeredJudgment = true;
        removeJudgment(pl, target);
        
        PlayerUtils.auraBroadcast(
          pl.getLocation(),
          10,
          TextUtils.$(
            "roles.lightbringer.skill.announce-judgment",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("role", name),
              Placeholder.component("target", PlayerUtils.getName(target)),
              Placeholder.component("count", Component.text(j.combo)),
              Placeholder.component("max", Component.text(maxCombo))
            )
          )
        );
        
        Location skyLoc = target.getLocation().add(0, 12, 0);
        Location hitLoc = LocUtils.hitboxCenter(target);
        
        double dist = skyLoc.distance(hitLoc);
        double speed = 0.8;
        int totalSteps = (int) (dist / speed);
        Vector dir = hitLoc.toVector().subtract(skyLoc.toVector()).normalize();
        Vector step = dir.multiply(speed);
        Location loc = skyLoc.clone();
        
        for (int i = 0; i <= totalSteps; ++i) {
          new ParticleBuilder(Particle.FLAME)
            .allPlayers()
            .location(loc)
            .count(2)
            .extra(0.02)
            .spawn();
          loc.add(step);
        }
        
        target.damage(
          10,
          DamageSource.builder(DamageType.IN_FIRE)
            .withCausingEntity(pl)
            .withDirectEntity(pl)
            .build()
        );
        target.setFireTicks(15 * 20);
      }
    }
    
    if (triggeredJudgment) {
      PlayerUtils.setSkillCooldown(pl, 60 * 20);
    }
  }
}
