package dev.huey.destroyTheCore.missions;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.missions.TimedMission;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.*;
import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Silverfish;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class SilverfishesMission extends TimedMission {
  
  static final int maxCount = 50;
  
  record EffectRec(PotionEffectType type, Color color) {
  }
  
  static final List<EffectRec> randomEffects = List.of(
    // --- Negative / Bad Effects (60% - 10 effects) ---
    new EffectRec(PotionEffectType.POISON, Color.GREEN),
    new EffectRec(PotionEffectType.WITHER, Color.BLACK),
    new EffectRec(PotionEffectType.SLOWNESS, Color.GRAY),
    new EffectRec(PotionEffectType.WEAKNESS, Color.SILVER),
    new EffectRec(PotionEffectType.BLINDNESS, Color.BLACK),
    new EffectRec(PotionEffectType.NAUSEA, Color.OLIVE),
    new EffectRec(PotionEffectType.HUNGER, Color.MAROON),
    new EffectRec(PotionEffectType.MINING_FATIGUE, Color.fromRGB(139, 90, 43)), // Brownish
    new EffectRec(PotionEffectType.LEVITATION, Color.WHITE),
    new EffectRec(PotionEffectType.UNLUCK, Color.TEAL),
    
    // --- Positive / Good Effects (40% - 6 effects) ---
    new EffectRec(PotionEffectType.STRENGTH, Color.ORANGE),
    new EffectRec(PotionEffectType.SPEED, Color.AQUA),
    new EffectRec(PotionEffectType.REGENERATION, Color.fromRGB(255, 105, 180)), // Pink
    new EffectRec(PotionEffectType.LUCK, Color.LIME),
    new EffectRec(PotionEffectType.FIRE_RESISTANCE, Color.fromRGB(255, 140, 0)), // Deep Orange
    new EffectRec(PotionEffectType.JUMP_BOOST, Color.YELLOW)
  );
  
  public SilverfishesMission() {
    super("silverfishes");
  }
  
  int count = 0;
  
  Map<UUID, EffectRec> fishIds = new HashMap<>();
  
  public void spawnFish() {
    ParticleUtils.cloud(centerLoc);
    
    Silverfish fish = centerLoc.getWorld().spawn(
      centerLoc,
      Silverfish.class,
      f -> {
        AttrUtils.set(f, Attribute.SCALE, 1.5);
        AttrUtils.set(f, Attribute.MAX_HEALTH, 2);
        f.setHealth(2);
        
        f.customName(TextUtils.$("missions.silverfishes.silverfish"));
        
        double angle = RandomUtils.nextDouble() * 2 * Math.PI;
        double radius = Math.sqrt(RandomUtils.nextDouble()) * 0.5;
        f.setVelocity(
          new Vector(
            Math.cos(angle) * radius,
            0.5 + RandomUtils.nextDouble() * 0.5,
            Math.sin(angle) * radius
          )
        );
      }
    );
    
    fishIds.put(fish.getUniqueId(), RandomUtils.pick(randomEffects));
    
    DTC.missionsManager.team.addEntity(fish);
  }
  
  @EventHandler
  public void onEntityDeath(EntityDeathEvent ev) {
    Entity entity = ev.getEntity();
    UUID id = entity.getUniqueId();
    
    if (!fishIds.containsKey(id)) return;
    EffectRec rec = fishIds.get(id);
    
    int looting = 0;
    if (ev.getDamageSource().getCausingEntity() instanceof Player killer) {
      ItemStack item = killer.getInventory().getItemInMainHand();
      if (item.containsEnchantment(Enchantment.LOOTING)) {
        looting = item.getEnchantmentLevel(Enchantment.LOOTING);
      }
    }
    
    ev.getDrops().clear();
    ev.getDrops().add(
      DTC.itemsManager.gens
        .get(ItemsManager.ItemKey.PLACEHOLDER)
        .getItem(RandomUtils.range(3) + CoreUtils.applyFortune(looting))
    );
    
    Location loc = entity.getLocation();
    AreaEffectCloud cloud = loc.getWorld().spawn(loc, AreaEffectCloud.class);
    
    cloud.setDuration(5 * 20);
    cloud.setRadius(2.5f);
    cloud.setRadiusPerTick(-0.01f);
    cloud.setColor(rec.color);
    
    cloud.addCustomEffect(
      new PotionEffect(
        rec.type,
        3 * 20,
        0,
        false,
        true
      ),
      true
    );
  }
  
  @Override
  public void innerStart() {
    
  }
  
  @Override
  public void innerTick() {
    if (DTC.ticksManager.ticksCount % 2 == 0) {
      if (count < maxCount) {
        spawnFish();
        count++;
      }
    }
    
    if (DTC.ticksManager.isParticleTick()) {
      for (Map.Entry<UUID, EffectRec> entry : fishIds.entrySet()) {
        Entity entity = Bukkit.getEntity(entry.getKey());
        if (entity == null) continue;
        
        new ParticleBuilder(Particle.ENTITY_EFFECT)
          .location(entity.getLocation().add(0, entity.getHeight() / 2, 0))
          .count(3)
          .offset(0.25, 0.25, 0.25)
          .color(entry.getValue().color())
          .spawn();
      }
    }
  }
  
  @Override
  public void innerFinish() {
    for (UUID id : fishIds.keySet()) {
      Entity fish = Bukkit.getEntity(id);
      if (fish != null && fish.isValid()) {
        ParticleUtils.cloud(fish.getLocation());
        fish.remove();
      }
    }
  }
}
