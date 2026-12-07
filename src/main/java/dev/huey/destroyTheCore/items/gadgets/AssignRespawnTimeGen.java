package dev.huey.destroyTheCore.items.gadgets;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.utils.*;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;

public class AssignRespawnTimeGen extends UsableItemGen {
  
  public AssignRespawnTimeGen() {
    super(ItemsManager.ItemKey.ASSIGN_RESPAWN_TIME, Material.ENDER_EYE);
  }
  
  @Override
  public void computeMeta(ItemMeta meta) {
    meta.setMaxStackSize(16);
  }
  
  @Override
  public void use(Player pl, Block block) {
    Game.Side side = DTC.game.getPlayerData(pl).side;
    
    Player target = RandomUtils.pick(PlayerUtils.getEnemies(side));
    if (target == null) {
      pl.sendActionBar(TextUtils.$("items.assign-respawn-time.not-found"));
      return;
    }
    
    PlayerUtils.takeOneItemFromHand(pl);
    
    PlayerUtils.delayAssign(
      pl,
      target,
      Particle.FLAME,
      () -> {
        DTC.game.getPlayerData(target).addRespawnTime(30);
        
        DTC.boardsManager.refresh(target);
        
        ParticleUtils.ring(
          PlayerUtils.all(),
          LocUtils.hitboxCenter(target),
          1.2,
          Color.ORANGE
        );
        PlayerUtils.broadcast(
          TextUtils.$(
            "items.assign-respawn-time.announce",
            List.of(
              Placeholder.component("player", PlayerUtils.getName(pl)),
              Placeholder.component("item", getItem().effectiveName()),
              Placeholder.component("target", PlayerUtils.getName(target))
            )
          )
        );
      }
    );
  }
}
