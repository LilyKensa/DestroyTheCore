package dev.huey.destroyTheCore.items.misc;

import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DrugPotionGen extends ItemGen {
  
  public DrugPotionGen() {
    super(ItemsManager.ItemKey.DRUG_POTION, Material.POTION);
  }
  
  @Override
  public void computeMeta(ItemMeta uncastedMeta) {
    PotionMeta meta = (PotionMeta) uncastedMeta;
    
    meta.setColor(Color.fromRGB(106, 205, 12));
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.NAUSEA,
        30 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.WEAKNESS,
        30 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.SLOWNESS,
        30 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.LUCK,
        10 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.SPEED,
        5 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.REGENERATION,
        5 * 20,
        0,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.STRENGTH,
        5 * 20,
        1,
        false,
        true
      ),
      true
    );
    meta.addCustomEffect(
      new PotionEffect(
        PotionEffectType.BLINDNESS,
        20,
        0,
        false,
        true
      ),
      true
    );
  }
}
