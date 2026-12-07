package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.ItemGen;
import dev.huey.destroyTheCore.bases.itemGens.UsableItemGen;
import dev.huey.destroyTheCore.helpers.TopThree;
import dev.huey.destroyTheCore.items.gadgets.GlueGen;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.records.Pos;
import dev.huey.destroyTheCore.records.Region;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.ParticleUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.xenondevs.invui.item.BoundItem;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.window.Window;

public class ArenaManager {
  
  static public final int autoRefreshInterval = 30 * 60 * 20;
  static public final int autoRefreshTimePerPollution = 3 * 20;
  
  static World world() {
    return DTC.worldsManager.arena;
  }
  
  static Region source() {
    return DTC.game.arena.cloneSource;
  }
  
  static Region destin() {
    return DTC.game.arena.cloneDestin;
  }
  
  static boolean ok() {
    return world() != null && source() != null && destin() != null;
  }
  
  static public Item createItemGiver(ItemStack stack) {
    return BoundItem.pagedBuilder()
      .setItemProvider(stack)
      .addClickHandler((item, gui, click) -> {
        if (click.clickType() == ClickType.DOUBLE_CLICK) return;
        
        Player pl = click.player();
        
        Map<Integer, ItemStack> leftover = pl.getInventory().addItem(stack);
        
        if (!leftover.isEmpty()) {
          gui.getWindows().forEach(Window::close);
          PlayerUtils.prefixedSend(pl, TextUtils.$("gui.inv-full"));
        }
        
        pl.playSound(
          pl,
          Sound.BLOCK_NOTE_BLOCK_PLING,
          1,
          2
        );
      })
      .build();
  }
  
  static public Item createItemGiver(Material type, int count) {
    return createItemGiver(new ItemStack(type, count));
  }
  
  static public Item createItemGiver(Material type) {
    return createItemGiver(type, 1);
  }
  
  static public Item createItemGiver(ItemGen gen, int count) {
    return createItemGiver(gen.getItem(count));
  }
  
  static public Item createItemGiver(ItemGen gen) {
    return createItemGiver(gen, 1);
  }
  
  static public List<Item> getItemGivers() {
    List<Item> list = new ArrayList<>(
      List.of(
        createItemGiver(Material.COAL, 16),
        createItemGiver(Material.COPPER_INGOT, 16),
        createItemGiver(Material.IRON_INGOT, 16),
        createItemGiver(Material.GOLD_INGOT, 16),
        createItemGiver(Material.EMERALD, 16),
        createItemGiver(Material.REDSTONE, 16),
        createItemGiver(Material.LAPIS_LAZULI, 16),
        createItemGiver(Material.DIAMOND, 16),
        createItemGiver(Material.DIRT, 16),
        createItemGiver(Material.OAK_PLANKS, 16),
        createItemGiver(Material.COBBLESTONE, 16),
        createItemGiver(Material.ANCIENT_DEBRIS),
        createItemGiver(Material.SPONGE),
        createItemGiver(Material.IRON_HELMET),
        createItemGiver(Material.IRON_CHESTPLATE),
        createItemGiver(Material.IRON_LEGGINGS),
        createItemGiver(Material.IRON_BOOTS),
        createItemGiver(Material.IRON_SWORD),
        createItemGiver(Material.IRON_AXE),
        createItemGiver(Material.IRON_PICKAXE),
        createItemGiver(Material.IRON_SHOVEL),
        createItemGiver(Material.IRON_HOE),
        createItemGiver(Material.SHIELD),
        createItemGiver(Material.BOW),
        createItemGiver(Material.ARROW, 16),
        createItemGiver(Material.NETHERITE_SWORD),
        createItemGiver(Material.NETHERITE_AXE),
        createItemGiver(Material.TNT),
        createItemGiver(Material.TOTEM_OF_UNDYING),
        createItemGiver(Material.WATER_BUCKET),
        createItemGiver(Material.PUFFERFISH_BUCKET),
        createItemGiver(Material.LAVA_BUCKET),
        createItemGiver(Material.CARROT, 16),
        createItemGiver(Material.BAKED_POTATO, 16),
        createItemGiver(Material.PUMPKIN_PIE, 16),
        createItemGiver(Material.COOKED_BEEF, 16),
        createItemGiver(Material.GOLDEN_CARROT, 16),
        createItemGiver(Material.CAKE),
        createItemGiver(Material.GOLDEN_APPLE, 8),
        createItemGiver(Material.ENCHANTED_GOLDEN_APPLE, 8),
        createItemGiver(Material.EXPERIENCE_BOTTLE, 16),
        createItemGiver(Material.FIREWORK_ROCKET, 8),
        createItemGiver(Material.COBWEB, 8),
        createItemGiver(Material.BONE_MEAL, 8),
        createItemGiver(Material.VEX_SPAWN_EGG, 8)
      )
    );
    
    for (ItemGen gen : DTC.itemsManager.gens.values()) {
      if (gen.isTrash()) continue;
      if (gen instanceof UsableItemGen ugen && ugen.isInstantUse()) continue;
      
      list.add(createItemGiver(gen));
    }
    
    return list;
  }
  
  int autoRefreshTime = 0;
  
  public void init() {
    refresh(true);
  }
  
  public Pos posToDelta(Pos pos, Region region) {
    return new Pos(
      pos.floorX() - region.getMin().floorX(),
      pos.floorY() - region.getMin().floorY(),
      pos.floorZ() - region.getMin().floorZ()
    );
  }
  
  public Pos sourceToDestin(Pos pos) {
    if (!ok()) return pos;
    
    Pos delta = posToDelta(pos, source());
    
    return destin().getMin().add(
      delta.floorX(),
      delta.floorY(),
      delta.floorZ()
    ).yaw(pos.getYaw()).pitch(pos.getPitch());
  }
  
  public Map<UUID, Integer> coreAttacks = new HashMap<>();
  
  public TopThree getTopThreeCoreAttackers() {
    TopThree top = new TopThree();
    
    for (UUID id : coreAttacks.keySet()) {
      Player p = Bukkit.getPlayer(id);
      if (p == null || !p.isOnline() || p.getWorld() != world()) continue;
      
      top.add(p, coreAttacks.get(id));
    }
    
    return top;
  }
  
  public void handleCoreAttack(Player pl) {
    PlayerUtils.applyCoreAttackEffect(pl);
    
    for (Player p : world().getPlayers()) {
      p.playSound(
        sourceToDestin(DTC.game.arena.core).center().toLoc(world()),
        Sound.BLOCK_ANVIL_LAND,
        1,
        1
      );
    }
    
    coreAttacks.put(
      pl.getUniqueId(),
      coreAttacks.getOrDefault(pl.getUniqueId(), 0) + 1
    );
    
    DTC.boardsManager.refresh();
  }
  
  public boolean refreshing;
  
  public void refreshOneLayer(int dy) {
    if (!ok()) return;
    
    int sourceDx = source().getMax().floorX() - source().getMin().floorX();
    int sourceDy = source().getMax().floorY() - source().getMin().floorY();
    int sourceDz = source().getMax().floorZ() - source().getMin().floorZ();
    int destinDx = destin().getMax().floorX() - destin().getMin().floorX();
    int destinDy = destin().getMax().floorY() - destin().getMin().floorY();
    int destinDz = destin().getMax().floorZ() - destin().getMin().floorZ();
    
    int maxDx = Math.min(sourceDx, destinDx);
    int maxDy = Math.min(sourceDy, destinDy);
    int maxDz = Math.min(sourceDz, destinDz);
    
    if (dy < 0 || dy >= maxDy) return;
    
    for (int dx = 0; dx < maxDx; ++dx) {
      for (int dz = 0; dz < maxDz; ++dz) {
        Block sourceBlock = source().getMin().add(dx, dy, dz)
          .toLoc(world())
          .getBlock();
        Block destinBlock = destin().getMin().add(dx, dy, dz)
          .center()
          .toLoc(world())
          .getBlock();
        
        if (
          !sourceBlock.isPassable() ||
            !destinBlock.isPassable()
        ) {
          ParticleUtils.cloud(destinBlock.getLocation().toCenterLocation());
        }
        
        CoreUtils.copyBlock(sourceBlock, destinBlock);
      }
    }
  }
  
  public void killAllEntities() {
    for (Entity e : world().getEntitiesByClass(Entity.class)) {
      if (e instanceof Player) continue;
      
      if (destin().contains(Pos.of(e))) {
        ParticleUtils.cloud(e.getLocation());
        e.remove();
      }
    }
  }
  
  List<ShopsManager.VillagerData> villagers = new ArrayList<>();
  
  public void refreshShops() {
    villagers.clear();
    
    Map<ShopsManager.Shop, Pos> shopPos = DTC.shopsManager
      .scheduleShopVillagers(DTC.game.arena.shops, DTC.worldsManager.arena);
    
    for (Map.Entry<ShopsManager.Shop, Pos> entry : shopPos.entrySet()) {
      villagers.add(
        DTC.shopsManager.summonOneVillager(
          sourceToDestin(entry.getValue()).spawnPoint().toLoc(world()),
          entry.getKey(),
          Game.Side.SPECTATOR
        )
      );
    }
  }
  
  void finalizeRefresh() {
    coreAttacks.clear();
    
    killAllEntities();
    refreshShops();
    
    refreshing = false;
    autoRefreshTime = 0;
    
    GlueGen.clearArenaRecords();
    
    DTC.game.refreshPlayerData();
  }
  
  public void refresh(boolean instant) {
    if (!ok() || refreshing) return;
    refreshing = true;
    
    int sourceDy = source().getMax().floorY() - source().getMin().floorY();
    int destinDy = destin().getMax().floorY() - destin().getMin().floorY();
    int maxDy = Math.min(sourceDy, destinDy);
    
    for (Player p : world().getPlayers()) {
      PlayerUtils.normalTitleTimes(p);
      p.sendTitlePart(TitlePart.TITLE, TextUtils.$("game.arena.refresh"));
      p.sendTitlePart(TitlePart.SUBTITLE, Component.empty());
    }
    
    if (instant) {
      for (int dy = 0; dy < maxDy; ++dy) {
        refreshOneLayer(dy);
      }
      
      finalizeRefresh();
    }
    else {
      new BukkitRunnable() {
        
        int dy = 0;
        
        @Override
        public void run() {
          refreshOneLayer(dy);
          dy++;
          
          if (dy >= maxDy) {
            finalizeRefresh();
            cancel();
          }
        }
      }.runTaskTimer(DTC.instance, 0, 2);
    }
  }
  
  public void addPollution() {
    if (refreshing) return;
    
    autoRefreshTime = Math.min(
      autoRefreshTime + autoRefreshTimePerPollution,
      autoRefreshInterval
    );
    
    for (Player p : world().getPlayers()) {
      DTC.boardsManager.refresh(p);
    }
  }
  
  public void onTick() {
    if (!ok()) return;
    
    DTC.shopsManager.updateVillagers(villagers);
    
    if (world().getPlayerCount() > 0 && !refreshing) {
      autoRefreshTime++;
      
      if (autoRefreshTime >= autoRefreshInterval) {
        refresh(false);
      }
    }
    
    if (DTC.ticksManager.isUpdateTick()) {
      for (Player p : world().getPlayers()) {
        if (!PlayerUtils.shouldHandle(p)) continue;
        
        PlayerData d = DTC.game.getPlayerData(p);
        
        if (p.getLocation().getBlock().getType() == Material.NETHER_PORTAL) {
          d.alive = false;
          PlayerUtils.backToLobby(p);
          
          PlayerInventory inv = p.getInventory();
          inv.clear();
          PlayerUtils.giveLobbyItems(p);
          inv.setHeldItemSlot(4);
          
          DTC.game.enforceLevelScore(p);
          
          p.setCooldown(
            DTC.itemsManager.gens.get(
              ItemsManager.ItemKey.ARENA_ENTRY
            ).iconType,
            5 * 20
          );
        }
      }
    }
  }
  
  public void onBlockPhysics(BlockPhysicsEvent ev) {
    Block block = ev.getBlock();
    if (block.getWorld() != world()) return;
    
    if (!destin().contains(Pos.of(block))) {
      ev.setCancelled(true);
    }
  }
  
  public void onBlockFromTo(BlockFromToEvent ev) {
    Block sourceBlock = ev.getBlock();
    Block targetBlock = ev.getToBlock();
    
    boolean targetGroup = destin().contains(Pos.of(targetBlock));
    boolean sourceGroup = destin().contains(Pos.of(sourceBlock));
    
    if (targetGroup != sourceGroup) {
      ev.setCancelled(true);
    }
  }
}
