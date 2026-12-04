package dev.huey.destroyTheCore.items.tokens;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.records.SideData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import java.util.function.BiConsumer;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

public class LastDitchGen extends UsableItemGen {
  
  public LastDitchGen() {
    super(ItemsManager.ItemKey.LAST_DITCH, Material.ACACIA_SIGN, true);
  }
  
  @Override
  public boolean canUse(Player pl) {
    if (LocUtils.inArenaWorld(pl)) return true;
    
    PlayerData data = DTC.game.getPlayerData(pl);
    SideData self = DTC.game.getSideData(data.side),
      enemy = DTC.game.getSideData(data.side.opposite());
    
    if (self.coreHealth > enemy.coreHealth - 30) {
      pl.sendActionBar(TextUtils.$("items.last-ditch.health-too-high"));
      return false;
    }
    
    return true;
  }
  
  @Override
  public void use(Player pl, Block block) {
    PlayerData data = DTC.game.getPlayerData(pl);
    if (!LocUtils.inArenaWorld(pl) && data.side != Game.Side.SPECTATOR) {
      SideData enemy = DTC.game.getSideData(data.side.opposite());
      
      enemy.addExtraDamage(
        SideData.ExtraDamage.Reason.LAST_DITCH,
        null,
        120 * 20
      );
      
      data.addExtraExp(25);
    }
    
    for (Player p : PlayerUtils.getTeammates(data.side)) {
      PlayerUtils.fullyHeal(p);
      
      BiConsumer<PotionEffectType, Integer> effectAdder = (type, amplifier) -> {
        PlayerUtils.addEffect(
          p,
          type,
          120 * 20,
          amplifier
        );
      };
      
      effectAdder.accept(PotionEffectType.SPEED, 2);
      effectAdder.accept(PotionEffectType.STRENGTH, 1);
      effectAdder.accept(PotionEffectType.REGENERATION, 1);
    }
    
    PlayerUtils.broadcast(
      TextUtils.$(
        "items.last-ditch.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("item", getItem().effectiveName())
        )
      )
    );
  }
}
