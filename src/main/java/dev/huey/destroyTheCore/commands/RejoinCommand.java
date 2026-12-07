package dev.huey.destroyTheCore.commands;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.Subcommand;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

public class RejoinCommand extends Subcommand {
  
  public RejoinCommand() {
    super("rejoin");
  }
  
  @Override
  public void execute(Player pl, List<String> args) {
    if (!LocUtils.inLobby(pl)) {
      PlayerUtils.prefixedSend(pl, TextUtils.$("commands.rejoin.wrong-world"));
      return;
    }
    
    if (!DTC.game.isPlaying) {
      PlayerUtils.prefixedSend(pl, TextUtils.$("commands.rejoin.no-game"));
      return;
    }
    
    PlayerUtils.prefixedBroadcast(
      TextUtils.$(
        "commands.rejoin.announce",
        List.of(Placeholder.component("player", PlayerUtils.getName(pl)))
      )
    );
    
    PlayerData data = DTC.game.getPlayerData(pl);
    data.kill();
    
    if (PlayerUtils.shouldHandle(pl)) pl.getInventory().clear();
    PlayerUtils.teleportToRestArea(pl);
    PlayerUtils.scheduleRespawn(pl);
    
    DTC.game.enforceRTScore(pl);
  }
}
