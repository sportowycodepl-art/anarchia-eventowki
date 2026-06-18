package com.ten_chlopak.anarchiaEventowki;

import com.ten_chlopak.anarchiaEventowki.eventowki.EventItem;
import com.ten_chlopak.anarchiaEventowki.eventowki.EventItemRegistry;
import com.ten_chlopak.anarchiaEventowki.eventowki.costume.KostiumWalentynkowy;
import com.ten_chlopak.anarchiaEventowki.eventowki.item.KoronaAnarchii;
import com.ten_chlopak.anarchiaEventowki.eventowki.item.TotemUlaskawienia;
import com.ten_chlopak.anarchiaEventowki.eventowki.item.WedkaNielota;
import com.ten_chlopak.anarchiaEventowki.eventowki.item.WedkaSurferka;
import com.ten_chlopak.anarchiaEventowki.gui.EventItemsGUI;
import com.ten_chlopak.anarchiaEventowki.gui.SzafkaGUI;
import com.ten_chlopak.anarchiaEventowki.listener.CostumeListener;
import com.ten_chlopak.anarchiaEventowki.listener.DeathListener;
import com.ten_chlopak.anarchiaEventowki.listener.SurferRodListener;
import com.ten_chlopak.anarchiaEventowki.listener.WedkaNielotaListener;
import com.ten_chlopak.anarchiaEventowki.manager.ConfigManager;
import com.ten_chlopak.anarchiaEventowki.manager.CooldownManager;
import com.ten_chlopak.anarchiaEventowki.manager.CostumeManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public final class AnarchiaEventowki extends JavaPlugin implements CommandExecutor {

    private ConfigManager configManager;
    private CooldownManager cooldownManager;
    private CostumeManager costumeManager;
    private EventItemsGUI eventItemsGUI;
    private SzafkaGUI szafkaGUI;
    private EventItemRegistry registry;
    private Economy economy;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        cooldownManager = new CooldownManager();
        costumeManager = new CostumeManager(this);
        eventItemsGUI = new EventItemsGUI(this);
        szafkaGUI = new SzafkaGUI(this);

        registry = new EventItemRegistry();
        registry.register(new KoronaAnarchii(this));
        registry.register(new WedkaSurferka(this));
        registry.register(new WedkaNielota(this));
        registry.register(new TotemUlaskawienia(this));
        registry.register(new KostiumWalentynkowy(this));

        setupEconomy();

        getCommand("eventowki").setExecutor(this);
        getCommand("szafka").setExecutor(this);
        getCommand("aszafka").setExecutor(this);

        getServer().getPluginManager().registerEvents(eventItemsGUI, this);
        getServer().getPluginManager().registerEvents(szafkaGUI, this);
        getServer().getPluginManager().registerEvents(new SurferRodListener(this), this);
        getServer().getPluginManager().registerEvents(new WedkaNielotaListener(this), this);
        getServer().getPluginManager().registerEvents(new CostumeListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);

        startActionBarTask();
        startKoronaTask();
        startExpiryCheckTask();
        setupArmorHider();

        getLogger().info("AnarchiaEventowki enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AnarchiaEventowki disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(configManager.getMessage("only_players"));
            return true;
        }

        if (command.getName().equalsIgnoreCase("eventowki")) {
            if (!player.hasPermission("anarchia.eventowki.admin") && !player.isOp()) {
                player.sendMessage(colorize(configManager.getMessage("no_permission")));
                return true;
            }
            eventItemsGUI.open(player);
            return true;
        }

        if (command.getName().equalsIgnoreCase("szafka")) {
            szafkaGUI.open(player);
            return true;
        }

        if (command.getName().equalsIgnoreCase("aszafka")) {
            if (!player.hasPermission("anarchia.eventowki.admin") && !player.isOp()) {
                player.sendMessage(colorize(configManager.getMessage("no_permission")));
                return true;
            }
            if (args.length < 4 || !args[0].equalsIgnoreCase("give") || !args[1].equalsIgnoreCase("kostium")) {
                player.sendMessage(colorize("&cUzyj: /aszafka give kostium <nazwa> <czas>"));
                return true;
            }

            String costumeName = args[2];
            EventItem eventItem = registry.get(costumeName);
            if (eventItem == null) {
                eventItem = registry.get("kostium_" + costumeName);
            }
            if (!(eventItem instanceof KostiumWalentynkowy kostium)) {
                player.sendMessage(colorize("&cNie znaleziono kostiumu o nazwie: " + costumeName));
                return true;
            }

            String durationInput = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
            long duration = parseDuration(durationInput);
            if (duration <= 0) {
                player.sendMessage(colorize("&cNieprawidlowy format czasu! Uzyj np. 8d 8h"));
                return true;
            }

            ItemStack costumeItem = kostium.createWithExpiry(System.currentTimeMillis() + duration);
            player.getInventory().addItem(costumeItem);
            player.sendMessage(colorize("&aOtrzymales kostium &d" + kostium.getDisplayName() + "&a!"));
            return true;
        }

        return false;
    }

    private long parseDuration(String input) {
        long totalMillis = 0;
        Pattern pattern = Pattern.compile("(\\d+)([dh])");
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            long amount = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            switch (unit) {
                case "d" -> totalMillis += amount * 24 * 60 * 60 * 1000;
                case "h" -> totalMillis += amount * 60 * 60 * 1000;
            }
        }
        return totalMillis;
    }

    public boolean isEventItem(ItemStack item, String key) {
        if (item == null || !item.hasItemMeta()) return false;
        EventItem eventItem = registry.get(key);
        return eventItem != null && eventItem.isItem(item);
    }

    private void startKoronaTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                ItemStack helmet = player.getInventory().getHelmet();
                if (isEventItem(helmet, "korona_anarchii")) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 2, false, false));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, Integer.MAX_VALUE, 0, false, false));
                } else {
                    player.removePotionEffect(PotionEffectType.SPEED);
                    player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
                    player.removePotionEffect(PotionEffectType.STRENGTH);
                    player.removePotionEffect(PotionEffectType.RESISTANCE);
                    player.removePotionEffect(PotionEffectType.LUCK);
                }
            }
        }, 0L, 20L);
    }

    private void startActionBarTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                ItemStack mainHand = player.getInventory().getItemInMainHand();
                ItemStack offHand = player.getInventory().getItemInOffHand();
                boolean hasSurferRod = isEventItem(mainHand, "wedka_surferka")
                        || isEventItem(offHand, "wedka_surferka");
                if (!hasSurferRod) continue;

                String text;
                if (cooldownManager.isOnCooldown(player.getUniqueId())) {
                    long remaining = cooldownManager.getRemainingSeconds(player.getUniqueId());
                    text = colorize(configManager.getMessage("wedka_surferka.actionbar_cooldown")
                            .replace("%time%", String.valueOf(remaining)));
                } else {
                    text = colorize(configManager.getMessage("wedka_surferka.actionbar_ready"));
                }
                player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                        net.md_5.bungee.api.chat.TextComponent.fromLegacyText(text));
            }
        }, 0L, 20L);
    }

    private void startExpiryCheckTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                costumeManager.hasCostumeEquipped(player.getUniqueId());
            }
        }, 0L, 1200L);
    }

    private void setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault not found - economy features disabled");
            return;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            getLogger().warning("Vault economy provider not found");
            return;
        }
        economy = rsp.getProvider();
        getLogger().info("Vault economy hooked!");
    }

    private void setupArmorHider() {
        try {
            Class.forName("com.comphenix.protocol.ProtocolLibrary");
            com.ten_chlopak.anarchiaEventowki.protocol.ArmorHider hider =
                    new com.ten_chlopak.anarchiaEventowki.protocol.ArmorHider(this);
            hider.register();
        } catch (ClassNotFoundException e) {
            getLogger().warning("ProtocolLib not found - armor hiding disabled");
        }
    }

    public ConfigManager getConfigManager() { return configManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public CostumeManager getCostumeManager() { return costumeManager; }
    public EventItemsGUI getEventItemsGUI() { return eventItemsGUI; }
    public SzafkaGUI getSzafkaGUI() { return szafkaGUI; }
    public EventItemRegistry getRegistry() { return registry; }
    public Economy getEconomy() { return economy; }
}
