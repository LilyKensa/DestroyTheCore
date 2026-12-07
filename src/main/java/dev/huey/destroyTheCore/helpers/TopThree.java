package dev.huey.destroyTheCore.helpers;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;

public class TopThree {
  
  public int v1, v2, v3;
  public List<Player> p1, p2, p3;
  
  public TopThree() {
    clear();
  }
  
  public void clear() {
    v1 = Integer.MIN_VALUE;
    v2 = Integer.MIN_VALUE;
    v3 = Integer.MIN_VALUE;
    
    p1 = new ArrayList<>();
    p2 = new ArrayList<>();
    p3 = new ArrayList<>();
  }
  
  public void add(Player p, int v) {
    if (v >= v1) {
      if (v > v1) {
        v3 = v2;
        p3 = p2;
        
        v2 = v1;
        p2 = p1;
        
        v1 = v;
        p1 = new ArrayList<>();
      }
      p1.add(p);
    }
    else if (v >= v2) {
      if (v > v2) {
        v3 = v2;
        p3 = p2;
        
        v2 = v;
        p2 = new ArrayList<>();
      }
      p2.add(p);
    }
    else if (v >= v3) {
      if (v > v3) {
        v3 = v;
        p3 = new ArrayList<>();
      }
      p3.add(p);
    }
  }
}
