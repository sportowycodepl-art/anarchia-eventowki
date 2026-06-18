package com.ten_chlopak.anarchiaEventowki.protocol;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.manager.CostumeManager;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;

public class ArmorHider {
    private final AnarchiaEventowki plugin;

    public ArmorHider(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    public void register() {
        try {
            ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
            protocolManager.addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.ENTITY_EQUIPMENT) {
                @Override
                public void onPacketSending(PacketEvent event) {
                    if (event.isCancelled()) return;
                    PacketContainer packet = event.getPacket();
                    Player receiver = event.getPlayer();

                    int entityId = packet.getIntegers().read(0);
                    Player target = findPlayerByEntityId(entityId);
                    if (target == null) return;
                    if (receiver.getUniqueId().equals(target.getUniqueId())) return;
                    if (!ArmorHider.this.plugin.getCostumeManager().hasCostumeEquipped(target.getUniqueId())) return;

                    try {
                        List<Pair<EnumWrappers.ItemSlot, ItemStack>> equipment =
                                (List<Pair<EnumWrappers.ItemSlot, ItemStack>>) packet.getModifier().read(1);
                        if (equipment == null) return;

                        List<Pair<EnumWrappers.ItemSlot, ItemStack>> modified = new ArrayList<>();
                        ItemStack costumeItem = createCostumeVisual();

                        for (Pair<EnumWrappers.ItemSlot, ItemStack> pair : equipment) {
                            EnumWrappers.ItemSlot slot = pair.getFirst();
                            if (slot == EnumWrappers.ItemSlot.CHEST) {
                                modified.add(new Pair<>(slot, costumeItem.clone()));
                            } else if (slot == EnumWrappers.ItemSlot.HEAD
                                    || slot == EnumWrappers.ItemSlot.LEGS
                                    || slot == EnumWrappers.ItemSlot.FEET) {
                                modified.add(new Pair<>(slot, new ItemStack(Material.AIR)));
                            } else {
                                modified.add(pair);
                            }
                        }

                        packet.getModifier().write(1, modified);
                    } catch (Exception e) {
                        // Silently handle incompatible versions
                    }
                }
            });
            plugin.getLogger().info("Armor hider registered via ProtocolLib");
        } catch (Exception e) {
            plugin.getLogger().warning("ProtocolLib not available - costume armor hiding disabled");
        }
    }

    private Player findPlayerByEntityId(int entityId) {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.getEntityId() == entityId) return p;
        }
        return null;
    }

    private ItemStack createCostumeVisual() {
        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0xFF69B4));
        meta.setDisplayName(org.bukkit.ChatColor.translateAlternateColorCodes('&', "&d&lKostium &5&lwalentynkowy"));
        item.setItemMeta(meta);
        return item;
    }
}
