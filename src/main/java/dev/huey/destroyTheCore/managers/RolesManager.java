package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.bases.Role;
import dev.huey.destroyTheCore.records.PlayerData;
import dev.huey.destroyTheCore.roles.*;
import dev.huey.destroyTheCore.utils.CoreUtils;
import dev.huey.destroyTheCore.utils.LocUtils;
import dev.huey.destroyTheCore.utils.PlayerUtils;
import dev.huey.destroyTheCore.utils.TextUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

public class RolesManager {
  
  public enum RoleType {
    USELESS,
    ATTACKING,
    DEFENSE,
    WORKING,
    ASSISTANCE
  }
  
  public enum RoleKey {
    DEFAULT,
    ATTACKER,
    GUARD,
    GOLD_DIGGER,
    RANGER,
    KEKKAI_MASTER,
    WANDERER,
    ASSASSIN,
    CONSTRUCTOR,
    PROVOCATEUR,
    MOLE,
    JOCKEY,
    ROYAL,
    GLUTTON,
    HACKER,
    GAMBLER,
    SORCERER,
    SUMMONER,
    FAIRY,
    FARMER,
    DARKBRINGER,
    LIGHTBRINGER,
    ILLUSIONIST,
    BOMBER
  }
  
  public Map<RoleKey, Role> roles;
  
  public void init() {
    roles = Stream.of(
      new DefaultRole(),
      new AttackerRole(),
      new GuardRole(),
      new GoldDiggerRole(),
      new ConstructorRole(), // Lv 2
      new FarmerRole(), // Lv 2
      new JockeyRole(), // Lv 2
      new ProvocateurRole(), // Lv 3
      new FairyRole(), // Lv 3
      new KekkaiMasterRole(), // Lv 4
      new SorcererRole(), // Lv 4
      new RoyalRole(), // Lv 5
      new AssassinRole(), // Lv 5
      new GluttonRole(), // Lv 6
      new RangerRole(), // Lv 6
      new WandererRole(), // Lv 7
      new HackerRole(), // Lv 7
      new IllusionistRole() // Lv 8
      // new GamblerRole(),
      // new MoleRole(),
      // new LightbringerRole(),
      // new DarkbringerRole(),
    ).collect(
      Collectors.toMap(r -> r.id, r -> r, (e, n) -> e, LinkedHashMap::new)
    );
      
    loadTranslations();
  }
  
  public void loadTranslations() {
    for (Role role : roles.values()) {
      role.loadTranslations();
    }
  }
  
  public void setRole(Player pl, Role role) {
    setRole(pl, role, true);
  }
  
  public void setRole(Player pl, Role role, boolean shouldNotify) {
    PlayerData data = DTC.game.getPlayerData(pl);
    
    if (shouldNotify) {
      pl.sendTitlePart(
        TitlePart.TITLE,
        TextUtils.$("player.role-changed.title")
      );
      pl.sendTitlePart(
        TitlePart.SUBTITLE,
        TextUtils.$(
          "player.role-changed.subtitle",
          List.of(
            Placeholder.component("from", data.role.name),
            Placeholder.component("to", role.name)
          )
        )
      );
      
      pl.playSound(
        pl.getLocation(),
        Sound.BLOCK_BELL_USE,
        1,
        1
      );
      pl.playSound(
        pl.getLocation(),
        Sound.BLOCK_BELL_RESONATE,
        1,
        1
      );
    }
    
    data.setRole(role);
    
    DTC.game.enforceDisplay(pl);
    DTC.boardsManager.refresh(pl);
    
    if (!LocUtils.inLive(pl) && !LocUtils.inArenaWorld(pl)) return;
    
    PlayerInventory inv = pl.getInventory();
    
    BiConsumer<EquipmentSlot, ItemsManager.ItemKey> replacer = (slot, key) -> {
      ItemStack replacement = DTC.itemsManager.gens
        .get(key).getItem();
      
      if (key.name().startsWith("STARTER")) {
        CoreUtils.dyeTeamColor(replacement, data.side);
      }
      
      ItemStack item = inv.getItem(slot);
      
      if (
        item.isEmpty() ||
          DTC.itemsManager.isTrash(item) ||
          replacement.getItemMeta()
            .hasEnchant(Enchantment.BINDING_CURSE)
      ) {
        PlayerUtils.softReplaceItem(pl, slot, replacement);
      }
    };
    
    replacer.accept(EquipmentSlot.HEAD, role.defHelmet());
    replacer.accept(EquipmentSlot.CHEST, role.defChestplate());
    replacer.accept(EquipmentSlot.LEGS, role.defLeggings());
    replacer.accept(EquipmentSlot.FEET, role.defBoots());
    
    ItemStack[] contents = inv.getContents();
    boolean hasItem = false;
    for (int i = 0; i < contents.length; ++i) {
      ItemStack item = contents[i];
      if (item == null) continue;
      
      if (DTC.rolesManager.isSkillItem(item)) {
        contents[i].editMeta(role::editSkillItemMeta);
      }
      if (isExclusiveItem(item)) {
        hasItem = true;
        contents[i] = role.getExclusiveItem();
      }
    }
    
    inv.setContents(contents);
    pl.updateInventory();
    
    if (!hasItem) PlayerUtils.give(pl, role.getExclusiveItem());
    
    pl.setCooldown(
      Material.KNOWLEDGE_BOOK,
      Math.min(pl.getCooldown(Material.KNOWLEDGE_BOOK), role.skillCooldown)
    );
  }
  
  public boolean isExclusiveItem(ItemStack item) {
    return (item.hasItemMeta() &&
      item.getItemMeta()
        .getPersistentDataContainer().has(
          Role.exclusiveItemNamespace
        ));
  }
  
  public boolean checkExclusiveItem(ItemStack item, RoleKey key) {
    if (!isExclusiveItem(item)) return false;
    
    String roleIdStr = item.getItemMeta().getPersistentDataContainer().get(
      Role.exclusiveItemNamespace,
      PersistentDataType.STRING
    );
    
    return RolesManager.RoleKey.valueOf(roleIdStr).equals(key);
  }
  
  public boolean canTakeExclusiveItem(Player pl, ItemStack item) {
    PlayerData data = DTC.game.getPlayerData(pl);
    return !isExclusiveItem(item) || checkExclusiveItem(item, data.role.id);
  }
  
  public void onPhaseChange(Game.Phase phase) {
    for (Role role : roles.values())
      for (
        Player p : PlayerUtils.all().stream().filter(
          p -> DTC.game.getPlayerData(p).role.id.equals(
            role.id
          )
        ).toList()
      ) {
        role.onPhaseChange(phase, p);
      }
  }
  
  public boolean isSkillItem(ItemStack item) {
    return (item.hasItemMeta() &&
      item.getItemMeta()
        .getPersistentDataContainer().has(
          Role.skillNamespace
        ));
  }
  
  public void onLanguageChange() {
    loadTranslations();
  }
}
