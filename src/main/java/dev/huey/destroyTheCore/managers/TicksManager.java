package dev.huey.destroyTheCore.managers;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.items.gadgets.GlueGen;
import dev.huey.destroyTheCore.items.gadgets.GrenadeGen;
import dev.huey.destroyTheCore.items.gadgets.SensorGen;
import dev.huey.destroyTheCore.roles.*;
import org.bukkit.scheduler.BukkitRunnable;

public class TicksManager {
  
  static public final int particleRate = 4, updateRate = 10,
    tipRate = 5 * 60 * 20;
  
  /** Ticks elapsed from last game start */
  public int ticksCount = 0;
  
  /** Particle tick is every {@value #particleRate} ticks */
  public boolean isParticleTick() {
    return ticksCount % particleRate == 0;
  }
  
  /** Update tick is every {@value #updateRate} ticks */
  public boolean isUpdateTick() {
    return ticksCount % updateRate == 0;
  }
  
  /** Tip tick is every {@value #tipRate} ticks */
  public boolean isTipTick() {
    return ticksCount % tipRate == 0;
  }
  
  /** Second is every 20 ticks */
  public boolean isSeconds() {
    return ticksCount % 20 == 0;
  }
  
  /** The {@link BukkitRunnable} that runs every tick */
  public class TicksRunnable extends BukkitRunnable {
    @Override
    public void run() {
      ticksCount++;
      
      DTC.game.onTick();
      
      DTC.arenaManager.onTick();
      DTC.missionsManager.onTick();
      
      KekkaiMasterRole.onTick();
      WandererRole.onTick();
      IllusionistRole.onTick();
      
      GrenadeGen.onTick();
      SensorGen.onTick();
      GlueGen.onTick();
      
      if (isParticleTick()) {
        DTC.toolsManager.onParticleTick();
        DTC.glowManager.onParticleTick();
        
        KekkaiMasterRole.onParticleTick();
        RangerRole.onParticleTick();
        WandererRole.onParticleTick();
        MoleRole.onParticleTick();
        FairyRole.onParticleTick();
        
        DTC.game.onParticleTick();
      }
      
      if (isUpdateTick()) {
        DTC.itemsManager.onUpdateTick();
        
        RangerRole.onUpdateTick();
        MoleRole.onUpdateTick();
      }
      
      if (isTipTick()) {
        DTC.tipsManager.onTipTick();
      }
      
      if (isSeconds()) {
        DTC.boardsManager.onUITick();
      }
    }
  }
  
  /** Instance of {@link TicksRunnable} */
  TicksRunnable task;
  
  public void init() {
    task = new TicksRunnable();
    task.runTaskTimer(DTC.instance, 0, 1);
  }
}
