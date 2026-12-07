package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.records.MaybeGen;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.ParticleUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.util.Vector;

public class ShopsManager {
  
  static public class Shop implements ConfigurationSerializable {
    public String name = "Anonymous Shop";
    public Villager.Type biome = Villager.Type.PLAINS;
    public Villager.Profession prof = Villager.Profession.NONE;
    public Material blockType = Material.BEDROCK;
    
    public List<MaybeGen> items = new ArrayList<>();
    
    public Villager summonVillager(Location loc, Game.Side side) {
      World world = loc.getWorld();
      
      Villager villager = (Villager) world.spawnEntity(
        loc,
        EntityType.VILLAGER
      );
      
      villager.setAI(false);
      villager.setNoPhysics(true);
      villager.setCanPickupItems(false);
      villager.setPersistent(true);
      villager.setInvulnerable(true);
      
      villager.setVillagerType(biome);
      villager.setProfession(prof);
      
      villager.customName(Component.text(name).color(side.color));
      
      List<MerchantRecipe> recipes = new ArrayList<>();
      
      List<ItemStack> itemList = items.stream().map(MaybeGen::get).toList();
      
      for (int i = 0; i + 1 < itemList.size(); i += 2) {
        ItemStack good = itemList.get(i), cost = itemList.get(i + 1);
        
        MerchantRecipe customTrade = new MerchantRecipe(
          good,
          0,
          Integer.MAX_VALUE,
          false,
          0,
          0.0f
        );
        customTrade.addIngredient(cost);
        
        recipes.add(customTrade);
      }
      
      villager.setRecipes(recipes);
      
      return villager;
    }
    
    @Override
    public Map<String, Object> serialize() {
      Map<String, Object> map = new HashMap<>();
      
      BiConsumer<String, Object> pusher = (key, value) -> {
        if (value != null) map.put(key, value);
      };
      
      pusher.accept("name", name);
      pusher.accept("biome", biome.key().asString());
      pusher.accept("profession", prof.key().asString());
      pusher.accept("block-type", blockType.name());
      pusher.accept("items", items);
      
      return map;
    }
    
    static public Shop deserialize(Map<String, Object> map) {
      Shop shop = new Shop();
      
      if (map.containsKey("name")) {
        shop.name = (String) map.get("name");
      }
      if (map.containsKey("biome")) {
        shop.biome = Registry.VILLAGER_TYPE.get(
          Key.key(
            (String) map.get("biome")
          )
        );
      }
      if (map.containsKey("profession")) {
        shop.prof = Registry.VILLAGER_PROFESSION.get(
          Key.key((String) map.get("profession"))
        );
      }
      if (map.containsKey("block-type")) {
        shop.blockType = Material.valueOf(
          (String) map.get("block-type")
        );
      }
      
      Function<String, List<MaybeGen>> loader = CoreUtils.listLoader(
        MaybeGen.class
      )
        .compose(map::get);
      
      shop.items = loader.apply("items");
      
      return shop;
    }
  }
  
  public record VillagerData(Location loc, Villager villager) {
  }
  
  public List<Shop> shops = new ArrayList<>();
  
  public Map<Shop, Pos> scheduleShopVillagers(Set<Pos> shopPos, World world) {
    Map<Shop, Pos> map = new HashMap<>();
    
    for (Pos pos : shopPos) {
      Location redLoc = pos.spawnPoint().toLoc(world);
      
      offsetLoop: for (
        Vector offset : new Vector[]{
          new Vector(0, -2, 0),
          new Vector(1, 0, 0),
          new Vector(-1, 0, 0),
          new Vector(0, 0, 1),
          new Vector(0, 0, -1)
        }
      ) {
        for (Shop shop : shops) {
          if (shop.blockType != redLoc.clone().add(offset).getBlock().getType())
            continue;
          
          map.put(shop, pos);
          break offsetLoop;
        }
      }
    }
    
    return map;
  }
  
  public VillagerData summonOneVillager(
    Location loc, Shop shop, Game.Side side
  ) {
    ParticleUtils.cloud(loc);
    
    loc.setY(loc.getBlockY());
    
    return new VillagerData(
      loc,
      shop.summonVillager(loc, side)
    );
  }
  
  public List<VillagerData> summonShopVillagers(Map<Shop, Pos> shopPos) {
    List<VillagerData> villagers = new ArrayList<>();
    
    for (Map.Entry<Shop, Pos> entry : shopPos.entrySet()) {
      for (Game.Side side : Game.bothSide) {
        Location loc = LocUtils.live(
          LocUtils.selfSide(entry.getValue(), side).spawnPoint()
        );
        
        villagers.add(summonOneVillager(loc, entry.getKey(), side));
      }
    }
    
    return villagers;
  }
  
  public void updateVillagers(List<VillagerData> villagers) {
    villagers.removeIf(vd -> !vd.villager.isValid());
    
    for (VillagerData vd : villagers) {
      Location loc = vd.loc.clone();
      Villager villager = vd.villager;
      
      PlayerUtils.allGaming().stream()
        .filter(
          p -> !p.isInvisible() &&
            LocUtils.near(
              p,
              villager,
              5
            )
        )
        .map(
          p -> LocUtils.hitboxCenter(p)
            .toVector()
            .subtract(LocUtils.hitboxCenter(villager).toVector())
        )
        .min(Comparator.comparing(Vector::lengthSquared))
        .ifPresentOrElse((vector) -> {
          villager.setCustomNameVisible(true);
          loc.setDirection(vector);
        }, () -> {
          villager.setCustomNameVisible(false);
        });
      
      villager.setRotation(loc.getYaw(), loc.getPitch());
    }
  }
}
