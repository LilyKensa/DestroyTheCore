package dev.huey.destroyTheCore.gui.shop;

import dev.huey.destroyTheCore.DTC;
import dev.huey.destroyTheCore.managers.ShopsManager;
import dev.huey.destroyTheCore.utils.TextUtils;
import org.bukkit.Material;
import xyz.xenondevs.invui.item.BoundItem;
import xyz.xenondevs.invui.item.ItemBuilder;

public class NewShopItem {
  
  static public BoundItem get() {
    return BoundItem.builder()
      .setItemProvider(
        (pl, gui) -> new ItemBuilder(Material.EMERALD)
          .setCustomName(TextUtils.$("gui.buttons.new-shop.title"))
      )
      .addClickHandler((item, gui, click) -> {
        DTC.shopsManager.shops.add(new ShopsManager.Shop());
        DTC.guiManager.openShopListEditor(click.player());
      })
      .build();
  }
}
