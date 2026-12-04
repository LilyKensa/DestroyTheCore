package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.Constants;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.gui.control.NextPageItem;
import dev.huey.destroyTheCore.gui.control.PrevPageItem;
import dev.huey.destroyTheCore.gui.control.ScrollDownItem;
import dev.huey.destroyTheCore.gui.control.ScrollUpItem;
import dev.huey.destroyTheCore.gui.role.RandomRoleItem;
import dev.huey.destroyTheCore.gui.shop.DeleteShopItem;
import dev.huey.destroyTheCore.gui.shop.DetailShopItem;
import dev.huey.destroyTheCore.gui.shop.NewShopItem;
import dev.huey.destroyTheCore.gui.shop.RenameShopItem;
import dev.huey.destroyTheCore.records.MaybeGen;
import dev.huey.destroyTheCore.utils.*;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.xenondevs.invui.Click;
import xyz.xenondevs.invui.gui.*;
import xyz.xenondevs.invui.inventory.VirtualInventory;
import xyz.xenondevs.invui.item.*;
import xyz.xenondevs.invui.window.AnvilWindow;
import xyz.xenondevs.invui.window.Window;

public class GuiManager {
  
  ItemProvider wallItem = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE)
    .hideTooltip(true);
  
  public void init() {
    Structure.addGlobalIngredient(
      '#',
      Item.simple(wallItem)
    );
    Structure.addGlobalIngredient(
      '-',
      Markers.CONTENT_LIST_SLOT_HORIZONTAL
    );
    Structure.addGlobalIngredient(
      '|',
      Markers.CONTENT_LIST_SLOT_VERTICAL
    );
    Structure.addGlobalIngredient('<', PrevPageItem.get());
    Structure.addGlobalIngredient('>', NextPageItem.get());
    Structure.addGlobalIngredient('[', ScrollUpItem.get());
    Structure.addGlobalIngredient(']', ScrollDownItem.get());
  }
  
  public void openRoleSelection(Player pl) {
    Gui roleGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # R # > # #"
      )
      .addIngredient(
        'R',
        LocUtils.inLobby(pl) ? RandomRoleItem.get() : Item.simple(wallItem)
      )
      .setContent(
        DTC.rolesManager.roles.values().stream()
          .map(
            role -> BoundItem.pagedBuilder()
              .setItemProvider(role::getGuiItem)
              .addClickHandler(role::handleClick)
              .build()
          )
          .toList()
      )
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.choose-role"))
      .setUpperGui(roleGui)
      .build();
    
    if (LocUtils.inLobby(pl)) {
      pl.playSound(
        pl,
        Sound.BLOCK_ENDER_CHEST_OPEN,
        1,
        1
      );
      
      window.addCloseHandler((reason) -> {
        pl.setCooldown(
          DTC.itemsManager.gens.get(
            ItemsManager.ItemKey.ROLE_SELECTOR
          ).iconType,
          5 * 20
        );
        pl.playSound(
          pl,
          Sound.BLOCK_ENDER_CHEST_CLOSE,
          1,
          1
        );
      });
    }
    
    window.open();
    
    AdvUtils.grant(pl, DTC.advancementsManager.chooseRoleAdv);
  }
  
  public void openTeleporter(Player pl) {
    Gui teleportGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # # # > # #"
      )
      .setContent(
        Bukkit.getOnlinePlayers().stream()
          .filter(
            p -> DTC.game.getPlayerData(p).side != Game.Side.SPECTATOR
          )
          .map(p -> (Item) new AbstractItem() {
            
            @Override
            public ItemProvider getItemProvider(Player pl) {
              ItemStack item = new ItemStack(Material.PLAYER_HEAD);
              SkullMeta meta = (SkullMeta) item.getItemMeta();
              
              meta.displayName(
                PlayerUtils.getName(p)
                  .decoration(TextDecoration.ITALIC, false)
              );
              meta.setOwningPlayer(p);
              
              item.setItemMeta(meta);
              return new ItemBuilder(item);
            }
            
            @Override
            public void handleClick(ClickType type, Player pl, Click click) {
              pl.teleport(p);
            }
          }).toList()
      )
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.teleporter"))
      .setUpperGui(teleportGui)
      .build();
    
    window.open();
  }
  
  public UUID shopEditor = null;
  
  public boolean isEditingShop() {
    return shopEditor != null && Bukkit.getOfflinePlayer(shopEditor).isOnline();
  }
  
  public void onPlayerQuit(Player pl) {
    if (shopEditor == pl.getUniqueId())
      shopEditor = null;
  }
  
  public void openShopListEditor(Player pl) {
    shopEditor = pl.getUniqueId();
    
    Gui shopListGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # + # > # #"
      )
      .addIngredient('+', NewShopItem.get())
      .setContent(
        DTC.shopsManager.shops.stream().map(
          shop -> (Item) new AbstractItem() {
            
            @Override
            public ItemProvider getItemProvider(Player pl) {
              ItemStack item = new ItemStack(shop.blockType);
              item.editMeta(meta -> {
                meta.displayName(
                  Component.text(shop.name).color(
                    NamedTextColor.YELLOW
                  ).decoration(
                    TextDecoration.ITALIC,
                    false
                  )
                );
              });
              return new ItemBuilder(item);
            }
            
            @Override
            public void handleClick(
              ClickType type, Player pl, Click click
            ) {
              DTC.guiManager.openShopTradesEditor(pl, shop);
            }
          }
        ).toList()
      )
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.shop.list"))
      .setUpperGui(shopListGui)
      .addCloseHandler((reason) -> {
        if (reason != InventoryCloseEvent.Reason.OPEN_NEW)
          shopEditor = null;
      })
      .build();
    
    window.open();
  }
  
  public void openShopTradesEditor(Player pl, ShopsManager.Shop shop) {
    List<ItemStack> displayItems = new ArrayList<>();
    for (int i = 0; i + 1 < shop.items.size(); i += 2) {
      ItemStack good = shop.items.get(i).get(), cost = shop.items.get(i + 1)
        .get();
      
      displayItems.add(good);
      displayItems.add(wallItem.get());
      displayItems.add(cost);
    }
    
    for (int i = 0; i < 7; ++i) {
      displayItems.addAll(
        List.of(
          ItemStack.empty(),
          wallItem.get(),
          ItemStack.empty()
        )
      );
    }
    
    VirtualInventory tradesInv = new VirtualInventory(
      displayItems.toArray(new ItemStack[0])
    );
    
    VirtualInventory blockInv = new VirtualInventory(
      new ItemStack[]{
        new ItemStack(shop.blockType)
      }
    );
      
    Gui shopGui = ScrollGui.inventoriesBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# | | | | | | | #",
        "# # # # # # # # #",
        "# | | | | | | | #",
        "# # [ # # # ] # #",
        "# b # # # v r d #"
      )
      .addIngredient('b', blockInv)
      .addIngredient('v', DetailShopItem.of(shop))
      .addIngredient('r', RenameShopItem.of(shop))
      .addIngredient('d', DeleteShopItem.of(shop))
      .setContent(List.of(tradesInv))
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.shop.trades"))
      .setUpperGui(shopGui)
      .addCloseHandler((reason) -> {
        ItemStack blockStack = blockInv.getItem(0);
        if (blockStack != null) shop.blockType = blockStack.getType();
        
        shop.items.clear();
        
        ItemStack[] stacks = tradesInv.getItems();
        for (int i = 0; i + 1 < stacks.length; i += 3) {
          ItemStack good = stacks[i], cost = stacks[i + 2];
          if (good == null && cost == null) continue;
          
          shop.items.add(MaybeGen.fromItem(good));
          shop.items.add(MaybeGen.fromItem(cost));
        }
        
        if (reason != InventoryCloseEvent.Reason.OPEN_NEW)
          CoreUtils.setTickOut(
            () -> openShopListEditor(pl)
          );
      })
      .build();
    
    window.open();
  }
  
  public void openShopRenameEditor(Player pl, ShopsManager.Shop shop) {
    ItemStack item = new ItemStack(shop.blockType);
    item.editMeta(meta -> {
      meta.displayName(
        Component.text(shop.name)
          .decoration(TextDecoration.ITALIC, false)
      );
    });
    
    Gui renameGui = Gui.builder()
      .setStructure("x")
      .addIngredient('x', item)
      .build();
    
    AnvilWindow window = AnvilWindow.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.shop.rename"))
      .setUpperGui(renameGui)
      .build();
    
    window.addCloseHandler((reason) -> {
      String name = window.getRenameText();
      if (!name.isEmpty()) shop.name = name;
      
      if (reason != InventoryCloseEvent.Reason.OPEN_NEW)
        CoreUtils.setTickOut(
          () -> openShopTradesEditor(pl, shop)
        );
    });
    
    window.open();
  }
  
  public void openShopDetailEditor(Player pl, ShopsManager.Shop shop) {
    List<Item> itemList = new ArrayList<>();
    
    itemList.addAll(
      Registry.VILLAGER_TYPE.stream()
        .map(biome -> (Item) new AbstractItem() {
          
          @Override
          public ItemProvider getItemProvider(Player pl) {
            ItemStack item = new ItemStack(Constants.villagerIcons.get(biome));
            item.editMeta(meta -> {
              meta.displayName(
                TextUtils.$("gui.villagers." + biome.getKey().getKey())
                  .color(NamedTextColor.YELLOW)
                  .decoration(TextDecoration.ITALIC, false)
              );
              if (biome == shop.biome) {
                meta.setEnchantmentGlintOverride(true);
                meta.lore(
                  List.of(TextUtils.$("gui.buttons.detail-shop.selected"))
                );
              }
            });
            return new ItemBuilder(item);
          }
          
          @Override
          public void handleClick(
            ClickType type, Player pl, Click click
          ) {
            shop.biome = biome;
            
            CoreUtils.setTickOut(() -> {
              openShopDetailEditor(pl, shop);
            });
          }
        })
        .toList()
    );
    
    itemList.addAll(
      Registry.VILLAGER_PROFESSION.stream().map(
        prof -> (Item) new AbstractItem() {
          
          @Override
          public ItemProvider getItemProvider(Player pl) {
            ItemStack item = new ItemStack(
              Constants.villagerJobSites.get(prof)
            );
            item.editMeta(meta -> {
              meta.displayName(
                Component.translatable(prof.translationKey())
                  .color(NamedTextColor.YELLOW)
                  .decoration(TextDecoration.ITALIC, false)
              );
              if (prof == shop.prof) {
                meta.setEnchantmentGlintOverride(true);
                meta.lore(
                  List.of(
                    TextUtils.$("gui.buttons.detail-shop.selected")
                  )
                );
              }
            });
            return new ItemBuilder(item);
          }
          
          @Override
          public void handleClick(
            ClickType type, Player pl, Click click
          ) {
            shop.prof = prof;
            
            CoreUtils.setTickOut(() -> {
              openShopDetailEditor(pl, shop);
            });
          }
        }
      ).toList()
    );
    
    Gui detailsGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # # # # # # # #"
      )
      .setContent(itemList)
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.shop.villager"))
      .setUpperGui(detailsGui)
      .addCloseHandler((reason) -> {
        if (reason != InventoryCloseEvent.Reason.OPEN_NEW) {
          CoreUtils.setTickOut(
            () -> openShopTradesEditor(pl, shop)
          );
        }
      })
      .build();
    
    window.open();
  }
  
  public void openGameMenu(Player pl) {
    Gui menuGui = Gui.builder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # # # # # # # #"
      )
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.game-menu"))
      .setUpperGui(menuGui)
      .build();
    
    window.open();
  }
  
  public void openSettings(Player pl, boolean fromGameMenu) {
    Gui settingsGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # # # > # #"
      )
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.settings"))
      .setUpperGui(settingsGui)
      .addCloseHandler((reason) -> {
        if (fromGameMenu) {
          CoreUtils.setTickOut(
            () -> openGameMenu(pl)
          );
        }
      })
      .build();
    
    window.open();
  }
  
  public void openSettings(Player pl) {
    openSettings(pl, false);
  }
  
  public void openItemGiver(Player pl) {
    Gui giverGui = PagedGui.itemsBuilder()
      .setStructure(
        "# # # # # # # # #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # # # > # #"
      )
      .setContent(ArenaManager.getItemGivers())
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.item-giver"))
      .setUpperGui(giverGui)
      .addCloseHandler((reason) -> {
        pl.playSound(
          pl,
          Sound.BLOCK_ENDER_CHEST_CLOSE,
          1,
          1
        );
      })
      .build();
    
    window.open();
    
    pl.playSound(
      pl,
      Sound.BLOCK_ENDER_CHEST_OPEN,
      1,
      1
    );
  }
  
  static public class Enchanter {
    
    static final int rowWidth = 7;
    
    static boolean isEnchantableWith(ItemStack item, Enchantment ench) {
      if (
        item.getType() == Material.BOOK ||
          item.getType() == Material.ENCHANTED_BOOK
      ) {
        return true;
      }
      return ench.canEnchantItem(item);
    }
    
    static int getEnchantmentLevel(ItemStack item, Enchantment ench) {
      if (
        item.getType() == Material.ENCHANTED_BOOK &&
          item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta
      ) {
        return storageMeta.getStoredEnchantLevel(ench);
      }
      return item.getEnchantmentLevel(ench);
    }
    
    static void setEnchantment(ItemStack item, Enchantment ench, int level) {
      if (item.getType() == Material.BOOK) {
        item.setType(Material.ENCHANTED_BOOK);
      }
      if (
        item.getType() == Material.ENCHANTED_BOOK &&
          item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta
      ) {
        storageMeta.addStoredEnchant(ench, level, true);
        item.setItemMeta(storageMeta);
      }
      else {
        item.addUnsafeEnchantment(ench, level);
      }
    }
    
    static void removeEnchantment(ItemStack item, Enchantment ench) {
      if (
        item.getType() == Material.ENCHANTED_BOOK &&
          item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta
      ) {
        storageMeta.removeStoredEnchant(ench);
        item.setItemMeta(storageMeta);
        if (storageMeta.getStoredEnchants().isEmpty()) {
          item.setType(Material.BOOK);
        }
      }
      else {
        item.removeEnchantment(ench);
      }
    }
    
    static void clearAllEnchantments(ItemStack item) {
      if (
        item.getType() == Material.ENCHANTED_BOOK &&
          item.getItemMeta() instanceof EnchantmentStorageMeta storageMeta
      ) {
        for (
          Enchantment ench : List.copyOf(
            storageMeta.getStoredEnchants().keySet()
          )
        ) {
          storageMeta.removeStoredEnchant(ench);
        }
        item.setItemMeta(storageMeta);
        item.setType(Material.BOOK);
      }
      else {
        for (Enchantment ench : List.copyOf(item.getEnchantments().keySet())) {
          item.removeEnchantment(ench);
        }
      }
    }
    
    static void returnItemToPlayer(Player pl, ItemStack item) {
      if (pl.getInventory().getItemInMainHand().getType().isAir()) {
        pl.getInventory().setItemInMainHand(item);
      }
      else {
        Map<Integer, ItemStack> overflow = pl.getInventory().addItem(item);
        overflow.values().forEach(
          drop -> pl.getWorld().dropItemNaturally(pl.getLocation(), drop)
        );
      }
    }
    
    static ItemProvider createButton(
      Material mat, Component name, List<Component> lore
    ) {
      ItemStack item = new ItemStack(mat);
      ItemMeta meta = item.getItemMeta();
      meta.setEnchantmentGlintOverride(true);
      meta.displayName(name.decoration(TextDecoration.ITALIC, false));
      meta.lore(
        lore.stream().map(line -> line.decoration(TextDecoration.ITALIC, false))
          .toList()
      );
      item.setItemMeta(meta);
      return new ItemWrapper(item);
    }
    
    static Material getEnchantmentIcon(Enchantment ench) {
      NamespacedKey key = ench.getKey();
      return switch (key.getKey()) {
        // Weapons
        case "sharpness" -> Material.DIAMOND_SWORD;
        case "smite" -> Material.ROTTEN_FLESH;
        case "bane_of_arthropods" -> Material.SPIDER_EYE;
        case "knockback" -> Material.PISTON;
        case "fire_aspect" -> Material.BLAZE_ROD;
        case "looting" -> Material.GOLD_INGOT;
        case "sweeping_edge" -> Material.IRON_SWORD;
        // Bows & Crossbows
        case "power" -> Material.BOW;
        case "punch" -> Material.SLIME_BALL;
        case "flame" -> Material.BLAZE_POWDER;
        case "infinity" -> Material.ENDER_EYE;
        case "multishot" -> Material.ARROW;
        case "piercing" -> Material.SPECTRAL_ARROW;
        case "quick_charge" -> Material.SUGAR;
        // Armor
        case "protection" -> Material.IRON_CHESTPLATE;
        case "fire_protection" -> Material.MAGMA_CREAM;
        case "feather_falling" -> Material.FEATHER;
        case "blast_protection" -> Material.TNT;
        case "projectile_protection" -> Material.SHIELD;
        case "respiration" -> Material.PUFFERFISH;
        case "aqua_affinity" -> Material.PRISMARINE_CRYSTALS;
        case "thorns" -> Material.CACTUS;
        case "depth_strider" -> Material.COD;
        case "frost_walker" -> Material.PACKED_ICE;
        case "soul_speed" -> Material.SOUL_SAND;
        case "swift_sneak" -> Material.SCULK_SENSOR;
        // Tools & Fishing
        case "efficiency" -> Material.GOLDEN_PICKAXE;
        case "silk_touch" -> Material.COBWEB;
        case "fortune" -> Material.EMERALD;
        case "luck_of_the_sea" -> Material.HEART_OF_THE_SEA;
        case "lure" -> Material.TROPICAL_FISH;
        // Trident & Mace
        case "loyalty" -> Material.LEAD;
        case "impaling" -> Material.TRIDENT;
        case "riptide" -> Material.NAUTILUS_SHELL;
        case "channeling" -> Material.LIGHTNING_ROD;
        case "density" -> Material.ANVIL;
        case "breach" -> Material.MACE;
        case "wind_burst" -> Material.WIND_CHARGE;
        // General
        case "unbreaking" -> Material.NETHERITE_SCRAP;
        case "mending" -> Material.EXPERIENCE_BOTTLE;
        case "binding_curse" -> Material.HONEY_BOTTLE;
        case "vanishing_curse" -> Material.OMINOUS_BOTTLE;
        default -> Material.ENCHANTED_BOOK;
      };
    }
  }
  
  public void openItemEnchanter(Player pl) {
    PlayerInventory inv = pl.getInventory();
    ItemStack handItem = inv.getItemInMainHand();
    
    if (handItem.getType().isAir()) {
      pl.sendActionBar(
        TextUtils.$("gui.enchanter.empty")
      );
      return;
    }
    
    List<Enchantment> applicableEnchantments = RegistryAccess.registryAccess()
      .getRegistry(RegistryKey.ENCHANTMENT)
      .stream()
      .filter(ench -> Enchanter.isEnchantableWith(handItem, ench))
      .sorted(Comparator.comparing(e -> e.getKey().getKey()))
      .toList();
    
    if (applicableEnchantments.isEmpty()) {
      pl.sendActionBar(
        TextUtils.$("gui.enchanter.invalid")
      );
      return;
    }
    
    ItemStack targetItem = handItem.clone();
    inv.setItemInMainHand(null);
    
    List<Item> contentItems = new ArrayList<>();
    
    for (Enchantment ench : applicableEnchantments) {
      Material iconMat = Enchanter.getEnchantmentIcon(ench);
      int maxLevel = Math.min(ench.getMaxLevel(), Enchanter.rowWidth - 1);
      
      contentItems.add(
        BoundItem.pagedBuilder()
          .setItemProvider(p -> {
            int currentLvl = Enchanter.getEnchantmentLevel(targetItem, ench);
            ItemStack icon = new ItemStack(iconMat);
            ItemMeta meta = icon.getItemMeta();
            meta.displayName(
              (currentLvl > 0
                ? ench.displayName(currentLvl)
                  .color(NamedTextColor.LIGHT_PURPLE)
                : Component.translatable(ench, NamedTextColor.RED)).decoration(
                  TextDecoration.ITALIC,
                  false
                )
            );
            List<Component> lore = new ArrayList<>();
            if (currentLvl > 0) {
              lore.add(
                TextUtils.$(
                  "gui.enchanter.level.current",
                  List.of(
                    Placeholder.component("level", Component.text(currentLvl))
                  )
                )
              );
              lore.add(TextUtils.$("gui.enchanter.click-to-remove"));
            }
            else {
              lore.add(TextUtils.$("gui.enchanter.level.none"));
            }
            meta.lore(lore);
            icon.setItemMeta(meta);
            return new ItemWrapper(icon);
          })
          .addClickHandler((item, gui, click) -> {
            Enchanter.removeEnchantment(targetItem, ench);
            pl.playSound(pl, Sound.UI_BUTTON_CLICK, 1f, 0.8f);
            gui.notifyWindows();
          })
          .build()
      );
      
      for (int lvl = 1; lvl <= maxLevel; lvl++) {
        final int levelOption = lvl;
        contentItems.add(
          BoundItem.pagedBuilder()
            .setItemProvider(p -> {
              int currentLvl = Enchanter.getEnchantmentLevel(targetItem, ench);
              boolean isSelected = (currentLvl == levelOption);
              
              ItemStack btn = new ItemStack(
                isSelected ? Material.ENCHANTED_BOOK : Material.BOOK,
                levelOption
              );
              ItemMeta meta = btn.getItemMeta();
              meta.setMaxStackSize(10);
              btn.setAmount(levelOption);
              meta.displayName(
                ench.displayName(levelOption)
                  .color(
                    isSelected ? NamedTextColor.GREEN : NamedTextColor.YELLOW
                  )
                  .decoration(TextDecoration.ITALIC, false)
              );
              meta.lore(
                List.of(
                  isSelected
                    ? TextUtils.$("gui.enchanter.level.selected")
                    : TextUtils.$(
                      "gui.enchanter.level.prompt",
                      List.of(
                        Placeholder.component(
                          "level",
                          Component.text(levelOption)
                        )
                      )
                    )
                )
              );
              if (isSelected) {
                meta.setEnchantmentGlintOverride(true);
              }
              btn.setItemMeta(meta);
              return new ItemWrapper(btn);
            })
            .addClickHandler((item, gui, click) -> {
              Enchanter.setEnchantment(targetItem, ench, levelOption);
              pl.playSound(pl, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.2f);
              gui.notifyWindows();
            })
            .build()
        );
      }
      
      int usedSlots = 1 + maxLevel;
      for (int pad = usedSlots; pad < Enchanter.rowWidth; pad++) {
        contentItems.add(Item.simple(ItemStack.empty()));
      }
    }
    
    PagedGui<Item> enchanterGui = PagedGui.itemsBuilder()
      .setStructure(
        "# P # # # # C M #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# - - - - - - - #",
        "# # < # # # > # #"
      )
      .addIngredient(
        'P',
        BoundItem.pagedBuilder()
          .setItemProvider(p -> {
            ItemStack preview = targetItem.clone();
            ItemMeta meta = preview.getItemMeta();
            List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore())
              : new ArrayList<>();
            lore.add(Component.empty());
            lore.add(TextUtils.$("gui.enchanter.click-to-take"));
            meta.lore(lore);
            preview.setItemMeta(meta);
            return new ItemWrapper(preview);
          })
          .addClickHandler((item, gui, click) -> {
            gui.getWindows().forEach(Window::close);
          })
          .build()
      )
      .addIngredient(
        'C',
        BoundItem.pagedBuilder()
          .setItemProvider(
            p -> Enchanter.createButton(
              Material.GRINDSTONE,
              TextUtils.$("gui.enchanter.titles.clear"),
              List.of()
            )
          )
          .addClickHandler((item, gui, click) -> {
            Enchanter.clearAllEnchantments(targetItem);
            pl.playSound(pl, Sound.BLOCK_GRINDSTONE_USE, 1f, 1f);
            gui.notifyWindows();
          })
          .build()
      )
      .addIngredient(
        'M',
        BoundItem.pagedBuilder()
          .setItemProvider(
            viewer -> Enchanter.createButton(
              Material.NETHER_STAR,
              TextUtils.$("gui.enchanter.titles.max"),
              List.of()
            )
          )
          .addClickHandler((item, gui, click) -> {
            for (Enchantment ench : applicableEnchantments) {
              if (ench.isCursed()) continue;
              Enchanter.setEnchantment(targetItem, ench, ench.getMaxLevel());
            }
            pl.playSound(pl, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
            gui.notifyWindows();
          })
          .build()
      )
      .setContent(contentItems)
      .build();
    
    Window window = Window.builder()
      .setViewer(pl)
      .setTitle(TextUtils.$("gui.titles.item-enchanter"))
      .setUpperGui(enchanterGui)
      .addCloseHandler(reason -> {
        Enchanter.returnItemToPlayer(pl, targetItem);
        pl.playSound(pl, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1f);
      })
      .build();
    
    window.open();
    
    pl.playSound(pl, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1f);
  }
}
