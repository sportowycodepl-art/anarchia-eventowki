package com.ten_chlopak.anarchiaEventowki.protocol;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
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
                                packet.getSlotStackPairLists().read(0);
                        if (equipment == null) return;

                        List<Pair<EnumWrappers.ItemSlot, ItemStack>> modified = new ArrayList<>();
                        ItemStack[] costumeSet = createCostumeSet();

                        for (Pair<EnumWrappers.ItemSlot, ItemStack> pair : equipment) {
                            EnumWrappers.ItemSlot slot = pair.getFirst();
                            int slotId = slot.ordinal();
                            if (slotId == 4) {
                                modified.add(new Pair<>(slot, costumeSet[0].clone()));
                            } else if (slotId == 5) {
                                modified.add(new Pair<>(slot, costumeSet[3].clone()));
                            } else if (slotId == 3) {
                                modified.add(new Pair<>(slot, costumeSet[2].clone()));
                            } else if (slotId == 2) {
                                modified.add(new Pair<>(slot, costumeSet[1].clone()));
                            } else {
                                modified.add(pair);
                            }
                        }

                        packet.getSlotStackPairLists().write(0, modified);
                    } catch (Exception e) {
                        plugin.getLogger().warning("ArmorHider error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                    }
                }
            });
            plugin.getLogger().info("ArmorHider registered - costume set shown to other players");
        } catch (NoClassDefFoundError | Exception e) {
            plugin.getLogger().warning("ProtocolLib not available - costume armor hiding disabled");
        }
    }

    private Player findPlayerByEntityId(int entityId) {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.getEntityId() == entityId) return p;
        }
        return null;
    }

    private ItemStack[] createCostumeSet() {
        ItemStack[] set = new ItemStack[4];
        Material[] types = {Material.LEATHER_CHESTPLATE, Material.LEATHER_BOOTS, Material.LEATHER_LEGGINGS, Material.LEATHER_HELMET};
        for (int i = 0; i < 4; i++) {
            set[i] = new ItemStack(types[i]);
            LeatherArmorMeta meta = (LeatherArmorMeta) set[i].getItemMeta();
            meta.setColor(Color.fromRGB(0xFF69B4));
            meta.setDisplayName("");
            set[i].setItemMeta(meta);
        }
        return set;
    }
}
