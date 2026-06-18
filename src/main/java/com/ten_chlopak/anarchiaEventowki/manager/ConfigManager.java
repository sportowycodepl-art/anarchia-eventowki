package com.ten_chlopak.anarchiaEventowki.manager;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;

public class ConfigManager {
    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration messages;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.saveDefaultConfig();
        config = plugin.getConfig();

        File msgFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!msgFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(msgFile);
    }

    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        messages = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
    }

    public String getMessage(String path) {
        String msg = messages.getString(path);
        if (msg == null) {
            plugin.getLogger().warning("Missing message: " + path);
            return "&cMissing message: " + path;
        }
        return msg;
    }

    public List<String> getMessageList(String path) {
        List<String> list = messages.getStringList(path);
        if (list.isEmpty() && messages.getString(path) != null) {
            return List.of(messages.getString(path));
        }
        return list;
    }

    public String getItemName(String key) {
        return config.getString("items." + key + ".name");
    }

    public List<String> getItemLore(String key) {
        return config.getStringList("items." + key + ".lore");
    }

    public int getItemInt(String key, String field, int def) {
        return config.getInt("items." + key + "." + field, def);
    }

    public double getItemDouble(String key, String field, double def) {
        return config.getDouble("items." + key + "." + field, def);
    }

    public boolean isItemEnabled(String key) {
        return config.getBoolean("items." + key + ".enabled", true);
    }
}
