package dev.huey.destroyTheCore.utils;

import com.destroystokyo.paper.ParticleBuilder;
import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.Game;
import dev.huey.destroyTheCore.items.gadgets.GlueGen;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.util.Vector;

public class CoreUtils {
  
  /** if {@code value} is null, return {@code defValue} */
  static public <T> T def(T value, T defValue) {
    return value == null ? defValue : value;
  }
  
  /** Fix numbers to specific after point */
  static public String toFixed(double value, int pow) {
    return String.format("%." + pow + "f", value);
  }
  
  static public String toFixed(double value) {
    return toFixed(value, 2);
  }
  
  /** Snap an angle to its nearest n-th slice */
  static public double snapAngle(double angle, int slices) {
    double sliceSize = 360D / slices;
    double normalized = ((angle % 360) + 360) % 360;
    double nearestSlice = Math.round(normalized / sliceSize) * sliceSize;
    return nearestSlice % 360;
  }
  
  static public double snapAngle(double angle) {
    return snapAngle(angle, 8);
  }
  
  static public float snapAngle(float angle, int slices) {
    return (float) snapAngle((double) angle, slices);
  }
  
  static public float snapAngle(float angle) {
    return (float) snapAngle((double) angle);
  }
  
  static public String capitalize(String str) {
    return (str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase());
  }
  
  /**
   * This uses legacy color codes, for components, use {@link #formatTimeComp}
   */
  static public String formatTime(int totalSeconds, String color) {
    int minutes = totalSeconds / 60;
    int seconds = totalSeconds % 60;
    return "%s%d§7:%s%02d§r".formatted(color, minutes, color, seconds);
  }
  
  /** Randomly add drops count */
  static public int applyFortune(int levels) {
    int result = 1;
    
    for (int i = 0; i < levels; ++i) {
      if (RandomUtils.nextDouble() < 0.5) break;
      result++;
    }
    
    return result;
  }
  
  static public Component formatTimeComp(int totalSeconds, TextColor color) {
    int minutes = totalSeconds / 60;
    int seconds = totalSeconds % 60;
    return Component.join(
      JoinConfiguration.noSeparators(),
      Component.text("%d".formatted(minutes)).color(color),
      Component.text(":").color(NamedTextColor.GRAY),
      Component.text("%02d".formatted(seconds)).color(color)
    );
  }
  
  static public void dyeTeamColor(ItemStack item, Game.Side side) {
    item.editMeta(meta -> {
      if (meta instanceof LeatherArmorMeta leatherArmorMeta) {
        leatherArmorMeta.setColor(side.dyeColor);
        leatherArmorMeta.addItemFlags(ItemFlag.HIDE_DYE);
      }
    });
  }
  
  @SuppressWarnings("unchecked")
  static public <T> Function<Object, List<T>> listLoader(Class<T> elementType) {
    return unknown -> {
      List<T> result = new ArrayList<>();
      
      if (unknown == null) return result;
      if (!(unknown instanceof List<?> list)) return result;
      
      for (Object element : list) {
        if (elementType.isInstance(element)) result.add((T) element);
      }
      
      return result;
    };
  }
  
  static public void setTickOut(Runnable task, int ticks) {
    Bukkit.getScheduler().runTaskLater(DTC.instance, task, ticks);
  }
  
  static public void setTickOut(Runnable task) {
    setTickOut(task, 1);
  }
  
  static public void log(String text) {
    DTC.instance.getLogger().info(text);
  }
  
  static public void log(Object any) {
    log(any == null ? "null" : any.toString());
  }
  
  static public void error(String text) {
    DTC.instance.getLogger().severe(text);
  }
  
  /** Pure math, by Gemini */
  static public Vector calculateBounce(
    Location center, Location pos, Vector speed, double restitution
  ) {
    Vector normal = pos.toVector().subtract(center.toVector());
    Vector unitNormal = normal.normalize();
    double dotProduct = speed.dot(unitNormal);
    if (dotProduct >= 0) return speed.clone().multiply(restitution);
    Vector reflectionFactor = unitNormal.clone().multiply(2 * dotProduct);
    Vector reflectedSpeed = speed.clone().subtract(reflectionFactor);
    return reflectedSpeed.multiply(restitution);
  }
  
  static public Vector calculateBounce(
    Location center, Location pos, Vector speed
  ) {
    return calculateBounce(center, pos, speed, 0.6);
  }
  
  static public boolean isSpecialDate(Month month, int date) {
    LocalDate today = LocalDate.now();
    return today.getMonth() == month && today.getDayOfMonth() == date;
  }
  
  static public boolean isSpecialDate(int month, int date) {
    return isSpecialDate(Month.of(month), date);
  }
  
  static public void breakBlock(Block block, boolean dropItem) {
    if (block.getType().isAir()) return;
    
    Location loc = block.getLocation().toCenterLocation();
    World world = block.getWorld();
    
    boolean containedGlue = GlueGen.blockSet.remove(block.getLocation());
    if (dropItem && !containedGlue) {
      block.breakNaturally();
    }
    else {
      new ParticleBuilder(Particle.BLOCK)
        .data(block.getBlockData())
        .location(loc)
        .count(30)
        .offset(0.25, 0.25, 0.25)
        .extra(0.05)
        .spawn();
      world.playSound(
        loc,
        block.getBlockData().getSoundGroup().getBreakSound(),
        1,
        1
      );
      
      block.setType(Material.AIR);
    }
  }
  
  static public void breakBlock(Block block) {
    breakBlock(block, true);
  }
  
  public static void copyBlock(Block source, Block target) {
    target.setBlockData(source.getBlockData().clone(), false);
    
    BlockState copiedState = source.getState().copy(target.getLocation());
    copiedState.update(true, false);
  }
}
