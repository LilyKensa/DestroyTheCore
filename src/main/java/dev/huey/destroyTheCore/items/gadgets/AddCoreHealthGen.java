package dev.huey.destroyTheCore.items.gadgets;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.records.SideData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public class AddCoreHealthGen extends UsableItemGen {
  
  public AddCoreHealthGen() {
    super(ItemsManager.ItemKey.ADD_CORE_HEALTH, Material.DRAGON_BREATH);
  }
  
  @Override
  public void use(Player pl, Block block) {
    Game.Side side = DTC.game.getPlayerData(pl).side;
    if (!LocUtils.inArenaWorld(pl) && side != Game.Side.SPECTATOR) {
      SideData sideData = DTC.game.getSideData(side);
      
      if (sideData.coreHealth >= SideData.maxCoreHealth) {
        pl.sendActionBar(TextUtils.$("items.add-core-health.core-full"));
        return;
      }
      
      PlayerUtils.takeOneItemFromHand(pl);
      
      sideData.coreHealth++;
      
      DTC.boardsManager.refresh();
    }
    
    PlayerUtils.broadcast(
      TextUtils.$(
        "items.add-core-health.announce",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("item", getItem().effectiveName())
        )
      )
    );
  }
}
