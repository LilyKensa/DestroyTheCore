package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.records.MaybeGen;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.Region;
import dev.huey.destroyTheCore.records.Stats;
import dev.huey.destroyTheCore.utils.CoreUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerialization;

public class ConfigManager {
  
  static public String templateWorldPrefix = "template-";
  
  public List<String> availableTemplates = new ArrayList<>();;
  
  void refreshTemplateWorlds() {
    availableTemplates.clear();
    
    try (
         DirectoryStream<Path> stream = Files.newDirectoryStream(
           DTC.worldsManager.lobby.getWorldFolder().toPath().getParent(),
           templateWorldPrefix + "*"
         )
    ) {
      for (Path entry : stream) {
        File file = entry.toFile();
        if (!file.isDirectory()) continue;
        
        availableTemplates.add(
          file.getName().substring(templateWorldPrefix.length())
        );
      }
    }
    catch (IOException ex) {
      ex.printStackTrace();
    }
  }
  
  static public File getConfigFile(String path) {
    return new File(DTC.instance.getDataFolder(), path);
  }
  
  public abstract static class Config {
    
    String path;
    File file;
    YamlConfiguration config;
    
    public Config(String path) {
      this.path = path;
    }
    
    public void load() {
      file = getConfigFile(path);
      
      if (file.exists()) {
        config = YamlConfiguration.loadConfiguration(file);
      }
      else {
        CoreUtils.log("Creating %s!".formatted(path));
        
        config = new YamlConfiguration();
        save();
      }
      
      read();
    }
    
    public void save() {
      write();
      
      try {
        config.save(file);
      }
      catch (IOException e) {
        CoreUtils.error("Cannot save %s!".formatted(path));
      }
    }
    
    public abstract void read();
    
    public abstract void write();
  }
  
  public Config config, stats, lobby, arena, shops, map;
  
  public void init() {
    ConfigurationSerialization.registerClass(Region.class);
    ConfigurationSerialization.registerClass(Stats.class);
    ConfigurationSerialization.registerClass(MaybeGen.class);
    ConfigurationSerialization.registerClass(Pos.class);
    ConfigurationSerialization.registerClass(Game.LobbyPos.class);
    ConfigurationSerialization.registerClass(Game.MapPos.class);
    ConfigurationSerialization.registerClass(ShopsManager.Shop.class);
    
    config = new Config("config.yml") {
      @Override
      public void read() {
        DTC.translationsManager.currentLocale = Locale
          .forLanguageTag(
            CoreUtils.def(config.getString("lang"), "en-us")
          );
        
        DTC.worldsManager.mapName = config.getString("map");
        DTC.worldsManager.cloneLive();
        
        ConfigurationSection settingsSection = config
          .getConfigurationSection("settings");
        if (settingsSection != null) {
          DTC.settingsManager.load(settingsSection);
        }
      }
      
      @Override
      public void write() {
        config.set(
          "lang",
          DTC.translationsManager.currentLocale.toLanguageTag()
            .toLowerCase()
        );
        config.set("map", DTC.worldsManager.mapName);
        
        YamlConfiguration settingSection = new YamlConfiguration();
        DTC.settingsManager.save(settingSection);
        config.set("settings", settingSection);
      }
    };
    stats = new Config("stats.yml") {
      @Override
      public void read() {
        ConfigurationSection statsSection = config.getConfigurationSection(
          "stats"
        );
        if (statsSection == null) return;
        
        Map<String, Object> values = statsSection.getValues(true);
        for (String key : values.keySet()) {
          DTC.game.stats.put(
            UUID.fromString(key),
            (Stats) values.get(key)
          );
        }
      }
      
      @Override
      public void write() {
        config.set(
          "stats",
          DTC.game.stats.entrySet().stream().collect(
            Collectors.toMap(
              entry -> entry.getKey().toString(),
              Map.Entry::getValue
            )
          )
        );
      }
    };
    shops = new Config("shops.yml") {
      @Override
      public void read() {
        DTC.shopsManager.shops = CoreUtils.listLoader(ShopsManager.Shop.class)
          .apply(
            config.get("shops")
          );
      }
      
      @Override
      public void write() {
        config.set("shops", DTC.shopsManager.shops);
      }
    };
    lobby = new Config("lobby.yml") {
      @Override
      public void read() {
        DTC.game.lobby = (Game.LobbyPos) config.get("locations");
      }
      
      @Override
      public void write() {
        config.set("locations", DTC.game.lobby);
      }
    };
    arena = new Config("arena.yml") {
      @Override
      public void read() {
        DTC.game.arena = (Game.ArenaPos) config.get("locations");
      }
      
      @Override
      public void write() {
        config.set("locations", DTC.game.arena);
      }
    };
    
    load();
  }
  
  public void load() {
    refreshTemplateWorlds();
    
    config.load();
    
    // Recreate as map changes
    map = new Config(
      "maps/%s.yml".formatted(DTC.worldsManager.mapName)
    ) {
      @Override
      public void read() {
        DTC.game.map = (Game.MapPos) config.get("locations");
      }
      
      @Override
      public void write() {
        config.set("locations", DTC.game.map);
      }
    };
    
    stats.load();
    shops.load();
    lobby.load();
    arena.load();
    map.load();
    
    DTC.toolsManager.refresh();
  }
  
  public void save() {
    config.save();
    stats.save();
    shops.save();
    lobby.save();
    arena.save();
    map.save();
  }
  
  public void exit() {
    save();
  }
}
