package dev.huey.destroyTheCore.commands;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.bases.Subcommand;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.List;
import org.bukkit.entity.Player;

public class ArenaCommand extends Subcommand {
  
  public ArenaCommand() {
    super("arena");
    addArgument("action", () -> List.of("refresh", "open", "close"));
  }
  
  @Override
  public void execute(Player pl, List<String> args) {
    String action = args.getFirst();
    if (action == null) {
      PlayerUtils.prefixedSend(pl, TextUtils.$("commands.arena.unclear"));
      return;
    }
    
    switch (action) {
      case "refresh" -> {
        PlayerUtils.prefixedSend(pl, TextUtils.$("commands.arena.refreshing"));
        DTC.arenaManager.refresh(false);
      }
      case "open" -> {
        PlayerUtils.prefixedSend(pl, TextUtils.$("commands.arena.opened"));
        DTC.worldsManager.openArena();
      }
      case "close" -> {
        PlayerUtils.prefixedSend(pl, TextUtils.$("commands.arena.closed"));
        DTC.worldsManager.closeArena();
      }
      default -> {
        PlayerUtils.prefixedSend(
          pl,
          TextUtils.$("commands.arena.invalid-action")
        );
      }
    }
  }
}
