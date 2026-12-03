package dev.huey.destroyTheCore;

import dev.huey.destroyTheCore.managers.*;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.xenondevs.invui.InvUI;

public final class DTC extends JavaPlugin {
  
  /** The global {@link JavaPlugin} instance */
  static public DTC instance;
  static public String version;
  
  static public Component prefix() {
    return TextUtils.$("general.plugin-prefix");
  }
  
  static public TranslationsManager translationsManager;
  static public ConfigManager configManager;
  static public SettingsManager settingsManager;
  static public ToolsManager toolsManager;
  static public CommandsManager commandsManager;
  static public EventsManager eventsManager;
  static public DamageManager damageManager;
  static public InventoriesManager inventoriesManager;
  static public ItemsManager itemsManager;
  static public GlowManager glowManager;
  static public WorldsManager worldsManager;
  static public RecipesManager recipesManager;
  static public RolesManager rolesManager;
  static public QuizManager quizManager;
  static public MissionsManager missionsManager;
  static public GuiManager guiManager;
  static public TipsManager tipsManager;
  static public ArenaManager arenaManager;
  static public ShopsManager shopsManager;
  static public AdvancementsManager advancementsManager;
  static public AntiCheatManager antiCheatManager;
  static public BoardsManager boardsManager;
  static public TicksManager ticksManager;
  
  static public Game game = new Game();
  
  boolean notEvenStarted = true;
  
  @Override
  public void onEnable() {
    instance = this;
    version = getPluginMeta().getVersion();
    
    InvUI.getInstance().setPlugin(this);
    
    translationsManager = new TranslationsManager();
    toolsManager = new ToolsManager();
    settingsManager = new SettingsManager();
    commandsManager = new CommandsManager();
    eventsManager = new EventsManager();
    damageManager = new DamageManager();
    inventoriesManager = new InventoriesManager();
    itemsManager = new ItemsManager();
    glowManager = new GlowManager();
    worldsManager = new WorldsManager();
    recipesManager = new RecipesManager();
    rolesManager = new RolesManager();
    quizManager = new QuizManager();
    missionsManager = new MissionsManager();
    guiManager = new GuiManager();
    tipsManager = new TipsManager();
    arenaManager = new ArenaManager();
    shopsManager = new ShopsManager();
    advancementsManager = new AdvancementsManager();
    antiCheatManager = new AntiCheatManager();
    boardsManager = new BoardsManager();
    configManager = new ConfigManager();
    ticksManager = new TicksManager();
    
    for (
      String commandName : new String[]{
        "dtc",
        "rejoin",
        "night-vision",
        "shout",
        "broadcast",
        "shuffle-team",
        "warp",
        "skip",
        "edit",
        "reset",
        "revive",
        "language",
        "stats",
        "pause",
        "suicide",
        "start"
      }
    ) {
      PluginCommand command = getCommand(commandName);
      if (command == null) {
        CoreUtils.error("Command not found: " + commandName);
      }
      else {
        command.setTabCompleter(commandsManager);
        command.setExecutor(commandsManager);
      }
    }
    
    getServer().getPluginManager().registerEvents(eventsManager, this);
    
    worldsManager.init();
    configManager.init(); // After worlds
    translationsManager.init(); // After config, before others
    toolsManager.init();
    commandsManager.init();
    itemsManager.init();
    glowManager.init();
    recipesManager.init();
    rolesManager.init();
    guiManager.init();
    tipsManager.init();
    arenaManager.init();
    advancementsManager.init();
    ticksManager.init();
    
    game.init();
    
    notEvenStarted = false;
    CoreUtils.log("Enabled");
  }
  
  @Override
  public void onDisable() {
    if (notEvenStarted) return;
    
    configManager.exit();
    
    CoreUtils.log("Disabled");
  }
}
