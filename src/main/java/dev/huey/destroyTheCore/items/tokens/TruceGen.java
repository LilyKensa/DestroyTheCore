package dev.huey.destroyTheCore.items.tokens;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.SideData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public class TruceGen extends UsableItemGen {
  
  public TruceGen() {
    super(ItemsManager.ItemKey.TRUCE, Material.CRIMSON_SIGN, true);
  }
  
  @Override
  public boolean canUse(Player pl) {
    if (LocUtils.inArenaWorld(pl)) return true;
    
    SideData sideData = DTC.game.getSideData(pl);
    
    if (sideData.usedTruce) {
      pl.sendActionBar(TextUtils.$("items.truce.duped-usage"));
      return false;
    }
    
    if (DTC.game.phase.isAfter(Game.Phase.DoubleDamage)) {
      pl.sendActionBar(TextUtils.$("items.truce.too-late"));
      return false;
    }
    
    Pos enemyCore = LocUtils.enemySide(DTC.game.map.core, pl).center();
    
    for (Player p : PlayerUtils.getTeammates(pl)) {
      if (LocUtils.near(Pos.of(p), enemyCore, 20)) {
        pl.sendActionBar(TextUtils.$("items.truce.enemy-core"));
        return false;
      }
    }
    
    return true;
  }
  
  @Override
  public void use(Player pl, Block block) {
    PlayerData data = DTC.game.getPlayerData(pl);
    if (!LocUtils.inArenaWorld(pl) && data.side != Game.Side.SPECTATOR) {
      SideData sideData = DTC.game.getSideData(pl);
      
      sideData.usedTruce = true;
      
      DTC.game.truceTimer += 5 * 60 * 20;
      
      data.addExtraExp(25);
    }
    
    PlayerUtils.broadcast(
      TextUtils.$(
        "items.truce.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("item", getItem().effectiveName())
        )
      )
    );
  }
}
