package dev.huey.destroyTheCore.bases;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.items.starter.StarterBootsGen;
import dev.huey.destroyTheCore.items.starter.StarterChestplateGen;
import dev.huey.destroyTheCore.items.starter.StarterHelmetGen;
import dev.huey.destroyTheCore.items.starter.StarterLeggingsGen;
import dev.huey.destroyTheCore.managers.GuiManager;
import dev.huey.destroyTheCore.managers.ItemsManager;
import dev.huey.destroyTheCore.managers.RolesManager;
import dev.huey.destroyTheCore.records.Stats;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import xyz.xenondevs.invui.Click;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;

public class Role {
  
  /** Used to distinguish skill items, stored data is {@code true} */
  static public final NamespacedKey skillNamespace = new NamespacedKey(
    DTC.instance,
    "skill"
  );
  /**
   * Used to distinguish role-exclusive items, stored data is the name of
   * {@link #id}
   */
  static public final NamespacedKey exclusiveItemNamespace = new NamespacedKey(
    DTC.instance,
    "exclusive-item"
  );
  
  /** Prefixed send */
  static public void send(Player pl, Component message) {
    PlayerUtils.send(pl, TextUtils.$("role.prefix").append(message));
  }
  
  public RolesManager.RoleType type;
  public RolesManager.RoleKey id;
  public String translationName;
  
  /**
   * Add extra settings using:<br>
   * - {@link #addIcon}<br>
   * - {@link #addFeature}<br>
   * - {@link #addExclusiveItem}<br>
   * - {@link #addSkill}
   * - {@link #addLevelReq}
   */
  public Role(RolesManager.RoleType type, RolesManager.RoleKey id) {
    this.type = type;
    this.id = id;
    
    this.translationName = id.name().toLowerCase().replace('_', '-');
  }
  
  /** Translation with {@code %s} being the role's {@link #id} */
  Component $(String translateRoot) {
    return TextUtils.$(translateRoot.formatted(translationName));
  }
  
  /** Multi-line version of {@link #$} */
  List<Component> $a(String translateRoot) {
    List<Component> list = new ArrayList<>();
    
    String key;
    for (int i = 1; true; ++i) {
      key = "%s-%d".formatted(translateRoot.formatted(translationName), i);
      
      if (DTC.translationsManager.has(key))
        list.add(TextUtils.$(key));
      else
        break;
    }
    
    return list;
  }
  
  enum TranslationFlags {
    FEATURE,
    ITEM,
    SKILL
  }
  
  EnumSet<TranslationFlags> translationFlags = EnumSet.noneOf(
    TranslationFlags.class
  );
  
  public void loadTranslations() {
    this.name = $("roles.%s.name").color(null);
    this.lore = $a("roles.%s.desc");
    
    if (translationFlags.contains(TranslationFlags.FEATURE)) {
      featureDesc = $a("roles.%s.feature").stream()
        .map(c -> c.color(null)).toList();
    }
    if (translationFlags.contains(TranslationFlags.ITEM)) {
      itemName = $("roles.%s.item.name").color(null);
      itemDesc = $("roles.%s.item.detail").color(null);
    }
    if (translationFlags.contains(TranslationFlags.SKILL)) {
      skillName = $("roles.%s.skill.name").color(null);
      skillDesc = $a("roles.%s.skill.desc");
    }
  }
  
  public Material iconType;
  public Component name;
  public List<Component> lore;
  
  public List<Component> featureDesc;
  
  public Material itemType;
  public Component itemName;
  public Component itemDesc;
  public Consumer<ItemStack> itemEditor;
  public Consumer<ItemMeta> itemMetaEditor;
  
  public Component skillName;
  public List<Component> skillDesc;
  public int skillCooldown;
  public double skillRadius = 0;
  
  public int levelReq;
  
  public void addIcon(Material iconType) {
    this.iconType = iconType;
  }
  
  public void addFeature() {
    translationFlags.add(TranslationFlags.FEATURE);
  }
  
  public void addExclusiveItem(
    Material type, Consumer<ItemMeta> metaEditor, Consumer<ItemStack> editor
  ) {
    itemType = type;
    itemEditor = editor;
    itemMetaEditor = metaEditor;
    translationFlags.add(TranslationFlags.ITEM);
  }
  
  public void addExclusiveItem(Material type, Consumer<ItemMeta> metaEditor) {
    addExclusiveItem(type, metaEditor, item -> {
    });
  }
  
  public void addExclusiveItem(Material type) {
    addExclusiveItem(type, meta -> {
    });
  }
  
  public void addSkill(int cd, double radius) {
    skillCooldown = cd;
    skillRadius = radius;
    translationFlags.add(TranslationFlags.SKILL);
  }
  
  public void addSkill(int cd) {
    addSkill(cd, 0);
  }
  
  public void addLevelReq(int lvl) {
    levelReq = lvl;
  }
  
  /** Announce that a player has changed to this role */
  public void announce(Player pl) {
    PlayerUtils.prefixedBroadcast(
      TextUtils.$(
        "role.change",
        List.of(
          Placeholder.component("player", PlayerUtils.getName(pl)),
          Placeholder.component("role", name)
        )
      )
    );
  }
  
  public void editSkillItemMeta(ItemMeta meta) {
    meta.setEnchantmentGlintOverride(true);
    
    meta.displayName(
      TextUtils.$(
        "role.skill.title",
        List.of(Placeholder.component("name", skillName))
      )
    );
    
    List<Component> lore = new ArrayList<>();
    for (Component line : skillDesc)
      lore.add(
        line.decoration(TextDecoration.ITALIC, false)
      );
    
    lore.add(Component.empty());
    lore.add(
      TextUtils.$(
        "role.skill.cooldown",
        List.of(
          Placeholder.component(
            "cooldown",
            Component.text(skillCooldown / 20)
          )
        )
      )
    );
    
    meta.lore(lore);
    
    meta.addItemFlags(
      ItemFlag.HIDE_ATTRIBUTES,
      ItemFlag.HIDE_ARMOR_TRIM,
      ItemFlag.HIDE_DYE,
      ItemFlag.HIDE_ADDITIONAL_TOOLTIP
    );
    
    meta.getPersistentDataContainer().set(
      skillNamespace,
      PersistentDataType.BOOLEAN,
      true
    );
  }
  
  public ItemStack getSkillItem() {
    ItemStack item = new ItemStack(Material.KNOWLEDGE_BOOK);
    item.editMeta(this::editSkillItemMeta);
    return item;
  }
  
  public ItemStack getExclusiveItem() {
    if (itemType == null) return ItemStack.empty();
    
    ItemStack item = new ItemStack(itemType);
    item.editMeta(meta -> {
      meta.setUnbreakable(true);
      
      CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
      cmd.setStrings(
        List.of(
          "dtc:%s_exclusive_item".formatted(
            this.id.name().toLowerCase()
          )
        )
      );
      meta.setCustomModelDataComponent(cmd);
      
      meta.displayName(itemName);
      meta.lore(
        List.of(
          TextUtils.$(
            "role.item-lore",
            List.of(Placeholder.component("role", name))
          )
        )
      );
      
      meta.getPersistentDataContainer().set(
        exclusiveItemNamespace,
        PersistentDataType.STRING,
        id.name()
      );
      
      itemMetaEditor.accept(meta);
    });
    
    itemEditor.accept(item);
    
    return item;
  }
  
  /** Helmet on spawn, default to {@link StarterHelmetGen} */
  public ItemsManager.ItemKey defHelmet() {
    return ItemsManager.ItemKey.STARTER_HELMET;
  }
  
  /** Chestplate on spawn, default to {@link StarterChestplateGen} */
  public ItemsManager.ItemKey defChestplate() {
    return ItemsManager.ItemKey.STARTER_CHESTPLATE;
  }
  
  /** Leggings on spawn, default to {@link StarterLeggingsGen} */
  public ItemsManager.ItemKey defLeggings() {
    return ItemsManager.ItemKey.STARTER_LEGGINGS;
  }
  
  /** Boots on spawn, default to {@link StarterBootsGen} */
  public ItemsManager.ItemKey defBoots() {
    return ItemsManager.ItemKey.STARTER_BOOTS;
  }
  
  /** Used in {@link Game#onTick} */
  public void onTick(Player pl) {
  }
  
  /** @implNote Optional */
  public void onPhaseChange(Game.Phase phase, Player pl) {
  }
  
  /** Call this if the skill is successfully used */
  public void skillFeedback(Player pl) {
    DTC.game.getPlayerData(pl).skills++;
    
    pl.playSound(
      pl.getLocation(),
      Sound.BLOCK_CONDUIT_ACTIVATE,
      1,
      1
    );
    LocUtils.ring(
      pl.getLocation().add(0, 0.1, 0),
      0.8,
      loc -> {
        new ParticleBuilder(Particle.END_ROD)
          .allPlayers()
          .location(loc)
          .extra(0)
          .spawn();
      }
    );
    pl.swingMainHand();
  }
  
  /** @implNote Required - The skill callback */
  public void useSkill(Player pl) {
    PlayerUtils.prefixedSend(
      pl,
      "This skill is not implemented yet!",
      NamedTextColor.RED
    );
  }
  
  /** @see GuiManager */
  public ItemProvider getGuiItem(Player pl) {
    List<Component> combinedLore = new ArrayList<>();
    
    if (lore != null) {
      combinedLore.addAll(lore);
      combinedLore.add(Component.empty());
    }
    
    combinedLore.add(
      TextUtils.$(
        "role.desc.type",
        List.of(
          Placeholder.component(
            "type",
            TextUtils.$(
              "role.desc.types." + type.name().toLowerCase()
            ).color(null)
          )
        )
      )
    );
    
    if (featureDesc != null) {
      String featureLineType = "first";
      
      for (Component line : featureDesc) {
        combinedLore.add(
          TextUtils.$(
            "role.desc.feature." + featureLineType,
            List.of(Placeholder.component("desc", line))
          )
        );
        
        featureLineType = "others";
      }
    }
    
    String boundLineType = "first";
    for (ItemsManager.ItemKey itemKey : new ItemsManager.ItemKey[]{
      defHelmet(),
      defChestplate(),
      defLeggings(),
      defBoots(),
    }) {
      ItemGen gen = DTC.itemsManager.gens.get(itemKey);
      
      if (!gen.id.name().startsWith("STARTER")) {
        combinedLore.add(
          TextUtils.$(
            "role.desc.bound-armor." + boundLineType,
            List.of(Placeholder.component("desc", gen.name))
          )
        );
      }
    }
    
    if (itemName != null) {
      combinedLore.add(
        TextUtils.$(
          "role.desc.item",
          List.of(
            Placeholder.component("name", itemName),
            Placeholder.component("detail", itemDesc)
          )
        )
      );
    }
    
    if (!combinedLore.getLast().equals(Component.empty()))
      combinedLore.add(Component.empty());
    
    if (skillName != null && skillDesc != null) {
      combinedLore.add(
        TextUtils.$(
          "role.skill.title",
          List.of(Placeholder.component("name", skillName))
        )
      );
      combinedLore.addAll(skillDesc);
      combinedLore.add(
        TextUtils.$(
          "role.skill.cooldown",
          List.of(
            Placeholder.component(
              "cooldown",
              Component.text(skillCooldown / 20)
            )
          )
        )
      );
    }
    
    Stats stat = DTC.game.getStats(pl);
    
    return new ItemBuilder(Material.NETHERITE_SWORD)
      .setCustomName(
        TextUtils.$(
          "role.name" + (stat.levels >= levelReq ? "" : "-locked"),
          List.of(
            Placeholder.component("name", name),
            Placeholder.component("levels", Component.text(levelReq))
          )
        )
      )
      .addModifier(item -> {
        item.editMeta(meta -> {
          meta.setItemModel(iconType.getKey());
          meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
        return item;
      })
      .addLoreLines(
        combinedLore.toArray(new Component[0])
      );
  }
  
  /** @see GuiManager */
  public void handleClick(Item item, Gui gui, Click click) {
    Player pl = click.player();
    
    gui.closeForAllViewers();
    
    if (LocUtils.inLive(pl)) {
      pl.playSound(
        pl.getLocation(),
        Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
        1,
        1
      );
      PlayerUtils.broadcast(
        TextUtils.$(
          "items.choose-role.announce",
          List.of(
            Placeholder.component("player", PlayerUtils.getName(pl)),
            Placeholder.component(
              "item",
              DTC.itemsManager.gens
                .get(ItemsManager.ItemKey.CHOOSE_ROLE)
                .getItem().effectiveName()
            ),
            Placeholder.component("role", name)
          )
        )
      );
      
      DTC.rolesManager.setRole(pl, this, false);
      DTC.game.enforceDisplay(pl);
      DTC.boardsManager.refresh(pl);
      return;
    }
    
    if (
      DTC.game.getStats(pl).levels >= levelReq || PlayerUtils.isAdmin(pl)
    ) {
      announce(pl);
      pl.playSound(
        pl.getLocation(),
        Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
        1,
        1
      );
      DTC.rolesManager.setRole(pl, this, false);
    }
    else {
      pl.playSound(
        pl.getLocation(),
        Sound.ENTITY_ENDERMAN_TELEPORT,
        1,
        1
      );
      pl.sendActionBar(TextUtils.$("items.choose-role.locked"));
    }
  }
}
