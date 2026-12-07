package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.helpers.TopThree;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.records.SideData;
import dev.huey.destroyTheCore.records.Stats;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import fr.mrmicky.fastboard.FastBoard;
import java.util.*;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scoreboard.Scoreboard;
import xyz.xenondevs.invui.util.TriConsumer;

public class BoardsManager {
  
  final Map<UUID, FastBoard> boards = new HashMap<>();
  
  /** Call this whenever you change any of the stuff on the board */
  public void refresh(Player pl) {
    FastBoard board = boards.get(pl.getUniqueId());
    
    PlayerData data = DTC.game.getPlayerData(pl);
    boolean inGame = data.side != Game.Side.SPECTATOR;
    
    List<String> lines = new ArrayList<>();
    
    lines.addAll(
      List.of(
        "",
        TextUtils.$r(
          "board.team",
          List.of(Placeholder.component("side", data.side.title()))
        )
      )
    );
    
    if (!LocUtils.inLobby(pl) || inGame) {
      lines.add(
        TextUtils.$r(
          "board.role",
          List.of(Placeholder.component("role", data.role.name))
        )
      );
    }
    
    if (DTC.game.isPlaying) {
      Game.Side firstSide = inGame ? data.side : Game.Side.RED;
      SideData side1 = DTC.game.getSideData(firstSide),
        side2 = DTC.game.getSideData(firstSide.opposite());
      String col1 = firstSide == Game.Side.RED ? "§c" : "§a",
        col2 = firstSide == Game.Side.RED ? "§a" : "§c";
      
      Function<SideData, String> coreInvulnDisplay = sideData -> {
        if (!sideData.isInvuln()) return "";
        return " §7[%s§7]".formatted(
          CoreUtils.formatTime(Math.ceilDiv(sideData.invulnTicks, 20), "§f")
        );
      };
      
      lines.addAll(
        List.of(
          "",
          TextUtils.$r(
            "board.phase",
            List.of(
              Placeholder.component(
                "index",
                Component.text(DTC.game.phase.index + 1)
              ),
              Placeholder.component(
                "title",
                DTC.game.phase.displayName().color(null)
              )
            )
          ),
          TextUtils.$r(
            "board.countdown",
            List.of(
              Placeholder.unparsed(
                "time",
                CoreUtils.formatTime(
                  Math.ceilDiv(DTC.game.phaseTimer, 20),
                  "§e"
                )
              )
            )
          ),
          "",
          TextUtils.$r(
            "board.health",
            List.of(
              Placeholder.unparsed(
                "a",
                col1 + side1.coreHealth + coreInvulnDisplay.apply(side1)
              ),
              Placeholder.unparsed(
                "b",
                col2 + side2.coreHealth + coreInvulnDisplay.apply(side2)
              )
            )
          )
        )
      );
      
      if (DTC.game.isInTruce()) {
        lines.add(
          TextUtils.$r(
            "board.truce",
            List.of(
              Placeholder.unparsed(
                "time",
                CoreUtils.formatTime(
                  Math.ceilDiv(DTC.game.truceTimer, 20),
                  "§e"
                )
              )
            )
          )
        );
      }
      
      lines.add("");
      
      if (inGame) {
        lines.addAll(
          List.of(
            TextUtils.$r(
              "board.sin",
              List.of(
                Placeholder.component("value", Component.text(data.respawnTime))
              )
            ),
            TextUtils.$r(
              "board.kd",
              List.of(
                Placeholder.component("kills", Component.text(data.kills)),
                Placeholder.component("deaths", Component.text(data.deaths))
              )
            ),
            TextUtils.$r(
              "board.attacks",
              List.of(
                Placeholder.component("value", Component.text(data.coreAttacks))
              )
            ),
            TextUtils.$r(
              "board.ores",
              List.of(
                Placeholder.component(
                  "value",
                  Component.text(
                    data.ores.values().stream().reduce(0, Integer::sum)
                  )
                )
              )
            ),
            ""
          )
        );
      }
    }
    else { // Not playing
      Stats stat = DTC.game.getStats(pl);
      
      lines.add("");
      
      if (LocUtils.inArenaWorld(pl)) {
        TopThree topAttackers = DTC.arenaManager.getTopThreeCoreAttackers();
        
        lines.add(
          TextUtils.$r(
            "board.arena.refresh-countdown",
            List.of(
              Placeholder.unparsed(
                "time",
                CoreUtils.formatTime(
                  Math.ceilDiv(
                    ArenaManager.autoRefreshInterval - DTC.arenaManager.autoRefreshTime,
                    20
                  ),
                  "§e"
                )
              )
            )
          )
        );
        lines.add("");
        
        if (topAttackers.p1.isEmpty()) {
          lines.add(TextUtils.$r("board.arena.empty"));
        }
        else {
          lines.add(TextUtils.$r("board.arena.desc"));
          
          TriConsumer<String, List<Player>, Integer> sender = (
            name, players, count
          ) -> {
            if (players.isEmpty()) return;
            
            lines.add(
              TextUtils.$r(
                "board.arena." + name,
                List.of(
                  Placeholder.component(
                    "players",
                    Component.join(
                      JoinConfiguration.separator(Component.text(", ")),
                      players.stream().map(PlayerUtils::getName)
                        .toList().toArray(new Component[0])
                    )
                  ),
                  Placeholder.component("count", Component.text(count))
                )
              )
            );
          };
          
          sender.accept("first", topAttackers.p1, topAttackers.v1);
          sender.accept("second", topAttackers.p2, topAttackers.v2);
          sender.accept("third", topAttackers.p3, topAttackers.v3);
        }
      }
      else {
        lines.addAll(
          List.of(
            TextUtils.$r(
              "board.wins",
              List.of(
                Placeholder.component("wins", Component.text(stat.wins)),
                Placeholder.component("all", Component.text(stat.games)),
                Placeholder.unparsed(
                  "ratio",
                  stat.games == 0 ? "0.0"
                    : CoreUtils.toFixed(
                      100D * stat.wins / stat.games
                    )
                )
              )
            ),
            TextUtils.$r(
              "board.kd",
              List.of(
                Placeholder.component("kills", Component.text(stat.kills)),
                Placeholder.component("deaths", Component.text(stat.deaths))
              )
            ),
            TextUtils.$r(
              "board.attacks",
              List.of(
                Placeholder.component("value", Component.text(stat.coreAttacks))
              )
            ),
            TextUtils.$r(
              "board.ores",
              List.of(
                Placeholder.component(
                  "value",
                  Component.text(
                    stat.ores.values().stream().reduce(0, Integer::sum)
                  )
                )
              )
            ),
            TextUtils.$r(
              "board.skills",
              List.of(
                Placeholder.component(
                  "value",
                  Component.text(stat.skills)
                )
              )
            )
          )
        );
      }
      
      lines.add("");
      
      double levelRatio = Math.min(
        Math.max(0, (double) stat.exp / stat.maxExp),
        1
      );
      
      lines.addAll(
        List.of(
          TextUtils.$r(
            "board.exp",
            List.of(
              Placeholder.component("levels", Component.text(stat.levels)),
              Placeholder.component(
                "bar",
                Component.join(
                  JoinConfiguration.noSeparators(),
                  Component.text("|".repeat((int) (levelRatio * 8)))
                    .color(NamedTextColor.AQUA),
                  Component.text(
                    "|".repeat(8 - (int) (levelRatio * 8))
                  )
                )
              ),
              Placeholder.component(
                "exp",
                Component.text(stat.exp)
              ),
              Placeholder.component(
                "max",
                Component.text(stat.maxExp)
              )
            )
          ),
          ""
        )
      );
    }
    
    board.updateLines(lines);
  }
  
  public void refresh() {
    for (Player p : Bukkit.getOnlinePlayers()) {
      refresh(p);
    }
  }
  
  public void onUITick() {
    for (Player pl : Bukkit.getOnlinePlayers()) {
      if (boards.containsKey(pl.getUniqueId())) {
        refresh(pl);
      }
    }
  }
  
  public void show(Player pl) {
    FastBoard board = new FastBoard(pl);
    board.updateTitle(TextUtils.$r("board.title"));
    
    this.boards.put(pl.getUniqueId(), board);
    refresh(pl);
  }
  
  public void hide(Player pl) {
    FastBoard board = this.boards.remove(pl.getUniqueId());
    if (board != null) board.delete();
  }
  
  public void setBukkitScoreboard(Player pl, Scoreboard board) {
    pl.setScoreboard(board);
    refresh(pl);
  }
  
  public void handleWorldChange(Player pl, World world) {
    if (world == DTC.worldsManager.lobby) {
      setBukkitScoreboard(pl, DTC.game.lobbyBoard);
    }
    else {
      setBukkitScoreboard(pl, DTC.game.gameBoard);
    }
  }
  
  public void onPlayerJoin(PlayerJoinEvent ev) {
    Player pl = ev.getPlayer();
    if (!LocUtils.inTemplate(pl)) {
      show(pl);
    }
    
    CoreUtils.setTickOut(() -> handleWorldChange(pl, pl.getWorld()));
  }
  
  public void onPlayerQuit(PlayerQuitEvent ev) {
    hide(ev.getPlayer());
  }
  
  public void onPlayerTeleport(PlayerTeleportEvent ev) {
    if (!LocUtils.isSameWorld(ev.getFrom(), ev.getTo())) {
      handleWorldChange(ev.getPlayer(), ev.getTo().getWorld());
    }
  }
  
  public void onLanguageChange() {
    for (Player p : PlayerUtils.all()) {
      FastBoard board = boards.get(p.getUniqueId());
      if (board == null) continue;
      
      board.updateTitle(TextUtils.$r("board.title"));
      refresh(p);
    }
  }
}
