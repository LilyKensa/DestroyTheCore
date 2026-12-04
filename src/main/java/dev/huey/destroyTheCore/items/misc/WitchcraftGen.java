package dev.huey.destroyTheCore.items.misc;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.Role;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.managers.RolesManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.records.SideData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.RandomUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffectType;

public class WitchcraftGen extends UsableItemGen {
  
  public WitchcraftGen() {
    super(
      ItemsManager.ItemKey.WITCHCRAFT,
      Material.PAPER,
      true
    );
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setItemModel(Material.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE.getKey());
    meta.setMaxStackSize(16);
  }
  
  @Override
  public boolean canUse(Player pl) {
    return PlayerUtils.checkCooldown(pl, iconType);
  }
  
  @Override
  public void use(Player pl, Block block) {
    PlayerData data = DTC.game.getPlayerData(pl);
    Game.Side oppSide = data.side.opposite();
    
    pl.setCooldown(iconType, 60);
    
    switch (RandomUtils.range(13)) {
      case 0 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              DTC.inventoriesManager.dropOres(e);
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.drop-ores",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 1 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              PlayerUtils.addEffect(
                e,
                PotionEffectType.POISON,
                10 * 20,
                2
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.poison",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 2 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              e.setCooldown(
                Material.KNOWLEDGE_BOOK,
                e.getCooldown(Material.KNOWLEDGE_BOOK) + 60 * 20
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.add-skill-cooldown",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 3 -> {
        List<Player> enemies = PlayerUtils.getEnemies(data.side);
        if (enemies.isEmpty()) break;
        
        Player e = RandomUtils.pick(enemies);
        Role role = RandomUtils.pick(
          DTC.rolesManager.roles.values().stream()
            .filter(r -> r.id != RolesManager.RoleKey.DEFAULT)
            .toList()
        );
        
        PlayerUtils.delayAssign(
          pl,
          e,
          Particle.WITCH,
          () -> {
            announce(
              TextUtils.$(
                "items.witchcraft.announce.random-role",
                List.of(
                  Placeholder.component("player", PlayerUtils.getName(pl)),
                  Placeholder.component("target", PlayerUtils.getName(e)),
                  Placeholder.component("role", role.name)
                )
              )
            );
            
            DTC.rolesManager.setRole(e, role);
            DTC.game.enforceDisplay(e);
            DTC.boardsManager.refresh(e);
          }
        );
      }
      case 4 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              PlayerUtils.addEffect(
                e,
                PotionEffectType.UNLUCK,
                60 * 20,
                1
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.unluck",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 5 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              DTC.game.getPlayerData(e).addRespawnTime(15);
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.add-respawn-time",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 6 -> {
        if (!LocUtils.inArenaWorld(pl)) {
          SideData sd = DTC.game.getSideData(oppSide);
          sd.banOres(60 * 20);
          
          DTC.game.noOresBars.show(oppSide);
          DTC.game.banOres(oppSide, sd.noOresTicks);
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.ban-ores",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 7 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              PlayerUtils.addEffect(
                e,
                PotionEffectType.GLOWING,
                60 * 20,
                1
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.glow",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 8 -> {
        if (!LocUtils.inArenaWorld(pl)) {
          DTC.game.getSideData(oppSide)
            .directAttackCore();
          DTC.game.checkWinner();
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.attack-core",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 9 -> {
        if (!LocUtils.inArenaWorld(pl)) {
          for (int i = 0; i < 3; ++i) {
            DTC.game.getSideData(oppSide)
              .directAttackCore();
          }
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.attack-core-3",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 10 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              PlayerUtils.addEffect(
                e,
                PotionEffectType.SLOWNESS,
                30 * 20,
                2
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.slowness",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 11 -> {
        for (Player e : PlayerUtils.getEnemies(data.side)) {
          PlayerUtils.delayAssign(
            pl,
            e,
            Particle.WITCH,
            () -> {
              PlayerUtils.addEffect(
                e,
                PotionEffectType.MINING_FATIGUE,
                30 * 20,
                1
              );
            }
          );
        }
        
        announce(
          TextUtils.$(
            "items.witchcraft.announce.mining-fatigue",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("enemy", oppSide.title())
            )
          )
        );
      }
      case 12 -> {
        List<Player> enemies = PlayerUtils.getEnemies(data.side);
        if (enemies.isEmpty()) break;
        
        Player e = RandomUtils.pick(enemies);
        
        PlayerUtils.delayAssign(
          pl,
          e,
          Particle.WITCH,
          () -> {
            announce(
              TextUtils.$(
                "items.witchcraft.announce.shuffle-hotbar",
                List.of(
                  Placeholder.component("player", PlayerUtils.getName(pl)),
                  Placeholder.component("target", PlayerUtils.getName(e))
                )
              )
            );
            
            PlayerInventory inv = e.getInventory();
            
            List<ItemStack> hotbar = new ArrayList<>(9);
            for (int slot = 0; slot < 9; slot++) {
              hotbar.add(inv.getItem(slot));
            }
            
            Collections.shuffle(hotbar);
            
            for (int slot = 0; slot < 9; slot++) {
              inv.setItem(slot, hotbar.get(slot));
            }
            
            e.updateInventory();
          }
        );
      }
    }
  }
  
  static Component prefix() {
    return TextUtils.$("items.witchcraft.prefix");
  }
  
  void announce(Component comp) {
    for (Player p : Bukkit.getOnlinePlayers()) {
      PlayerUtils.send(p, prefix().append(comp));
    }
  }
}
