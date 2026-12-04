package dev.huey.destroyTheCore.items.tokens;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

public class RespawnTeammatesGen extends UsableItemGen {
  
  public RespawnTeammatesGen() {
    super(ItemsManager.ItemKey.RESPAWN_TEAMMATES, Material.MANGROVE_SIGN, true);
  }
  
  @Override
  public void use(Player pl, Block block) {
    PlayerData data = DTC.game.getPlayerData(pl);
    
    for (Player p : Bukkit.getOnlinePlayers()) {
      if (LocUtils.inArena(pl) && !LocUtils.inArena(p)) continue;
      
      PlayerData d = DTC.game.getPlayerData(p);
      if (!d.side.equals(data.side)) continue;
      
      if (!d.alive) PlayerUtils.respawn(p);
      
      PlayerUtils.fullyHeal(p);
      PlayerUtils.addEffect(
        p,
        PotionEffectType.ABSORPTION,
        120 * 20,
        5
      );
      
      data.addExtraExp(25);
    }
    
    PlayerUtils.broadcast(
      TextUtils.$(
        "items.respawn-teammates.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("item", getItem().effectiveName())
        )
      )
    );
  }
}
