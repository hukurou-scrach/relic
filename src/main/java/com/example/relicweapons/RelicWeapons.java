package com.example.relicweapons;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;

public class RelicWeapons extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private static final int[] GUI_SLOTS = {10, 11, 12, 13, 14, 15, 16};
    private NamespacedKey weaponKey;
    private final Map<String, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        weaponKey = new NamespacedKey(this, "relic_id");
        Bukkit.getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("relic")).setExecutor(this);
        Objects.requireNonNull(getCommand("relic")).setTabCompleter(this);
        getLogger().info("RelicWeapons initialized successfully.");
    }

    private ItemStack createWeapon(int id) {
        Material mat;
        String title;
        String tier;
        NamedTextColor color;
        String trigger;
        String abilityName;
        List<String> descLines;
        int cooldown;

        switch (id) {
            case 1 -> {
                mat = Material.NETHERITE_AXE;
                title = "Mjolnir, Stormbreaker";
                tier = "MYTHIC RELIC";
                color = NamedTextColor.GOLD;
                trigger = "RIGHT-CLICK";
                abilityName = "Tempest Strike";
                descLines = List.of("Calls down lightning at your target", "(25m), dealing 7.5 damage.");
                cooldown = 11;
            }
            case 2 -> {
                mat = Material.NETHERITE_SWORD;
                title = "Aetheris, Astral Blade";
                tier = "MYTHIC RELIC";
                color = NamedTextColor.AQUA;
                trigger = "SHIFT + RIGHT-CLICK";
                abilityName = "Zero Gravity";
                descLines = List.of("Suspends enemies within 12m with", "Levitation II for 3.5 seconds.");
                cooldown = 17;
            }
            case 3 -> {
                mat = Material.NETHERITE_HOE;
                title = "Thanatos, Soul Harvester";
                tier = "MYTHIC RELIC";
                color = NamedTextColor.DARK_RED;
                trigger = "SHIFT + RIGHT-CLICK";
                abilityName = "Necrotic Domain";
                descLines = List.of("A 10m death aura dealing 2.5 damage", "per second for 6 seconds.");
                cooldown = 19;
            }
            case 4 -> {
                mat = Material.NETHERITE_PICKAXE;
                title = "Terra Firma, Worldsplitter";
                tier = "LEGENDARY RELIC";
                color = NamedTextColor.GREEN;
                trigger = "RIGHT-CLICK";
                abilityName = "Seismic Shockwave";
                descLines = List.of("Shatters the earth within 7m, launching", "foes back with 5 damage & Slowness II.");
                cooldown = 9;
            }
            case 5 -> {
                mat = Material.NETHERITE_SHOVEL;
                title = "Zephyr, Gale Excavator";
                tier = "LEGENDARY RELIC";
                color = NamedTextColor.YELLOW;
                trigger = "RIGHT-CLICK";
                abilityName = "Tailwind Dash";
                descLines = List.of("Surge forward on a violent gust, gaining", "Speed III for 3 seconds.");
                cooldown = 7;
            }
            case 6 -> {
                mat = Material.DIAMOND_SWORD;
                title = "Ignis, Solar Brand";
                tier = "LEGENDARY RELIC";
                color = NamedTextColor.RED;
                trigger = "RIGHT-CLICK";
                abilityName = "Solar Flare";
                descLines = List.of("Unleashes a 14m wave of fire dealing", "6 damage and burning foes for 5 seconds.");
                cooldown = 8;
            }
            case 7 -> {
                mat = Material.DIAMOND_HOE;
                title = "Crimson Vow, Bloodletter";
                tier = "LEGENDARY RELIC";
                color = NamedTextColor.LIGHT_PURPLE;
                trigger = "RIGHT-CLICK";
                abilityName = "Sanguine Drain";
                descLines = List.of("Siphons 5 health from one target", "within 18m to restore your own health.");
                cooldown = 13;
            }
            default -> {
                return null;
            }
        }

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("❖ " + title, color)
                .decoration(TextDecoration.ITALIC, false).decorate(TextDecoration.BOLD));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text(tier, NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        lore.add(Component.text("Ability: ", NamedTextColor.GRAY)
                .append(Component.text(abilityName + " ", color).decorate(TextDecoration.BOLD))
                .append(Component.text("[" + trigger + "]", NamedTextColor.YELLOW))
                .decoration(TextDecoration.ITALIC, false));
        for (String line : descLines) {
            lore.add(Component.text("  " + line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }
        lore.add(Component.empty());
        lore.add(Component.text("Cooldown: ", NamedTextColor.DARK_GRAY)
                .append(Component.text(cooldown + ".0s", NamedTextColor.WHITE))
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(lore);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.INTEGER, id);
        item.setItemMeta(meta);
        return item;
    }

    private void openRelicGui(Player player) {
        RelicMenuHolder holder = new RelicMenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, 27,
                Component.text("❖ Relic Armory", NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        holder.setInventory(inventory);

        for (int id = 1; id <= GUI_SLOTS.length; id++) {
            ItemStack weapon = createWeapon(id);
            ItemMeta meta = weapon.getItemMeta();
            List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            lore.add(Component.empty());
            lore.add(Component.text("Click to receive this relic", NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
            weapon.setItemMeta(meta);
            inventory.setItem(GUI_SLOTS[id - 1], weapon);
        }
        player.openInventory(inventory);
    }

    @EventHandler
    public void onRelicMenuClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof RelicMenuHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)
                || event.getClickedInventory() != event.getView().getTopInventory()) return;

        int slot = event.getRawSlot();
        for (int i = 0; i < GUI_SLOTS.length; i++) {
            if (slot == GUI_SLOTS[i]) {
                ItemStack weapon = createWeapon(i + 1);
                giveItem(player, weapon);
                player.sendMessage(Component.text("❖ Relic received!", NamedTextColor.GREEN));
                return;
            }
        }
    }

    @EventHandler
    public void onRelicMenuDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof RelicMenuHolder) {
            event.setCancelled(true);
        }
    }

    private void giveItem(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        leftovers.values().forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        Integer id = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.INTEGER);
        if (id == null) return;

        Player player = event.getPlayer();
        boolean sneaking = player.isSneaking();
        if ((id == 2 || id == 3) && !sneaking) return;
        if ((id != 2 && id != 3) && sneaking) return;

        event.setCancelled(true);
        int cdSeconds = switch (id) {
            case 1 -> 11;
            case 2 -> 17;
            case 3 -> 19;
            case 4 -> 9;
            case 5 -> 7;
            case 6 -> 8;
            case 7 -> 13;
            default -> 10;
        };

        String cdKey = player.getUniqueId() + ":" + id;
        long now = System.currentTimeMillis();
        Long expire = cooldowns.get(cdKey);
        if (expire != null && now < expire) {
            double remain = (expire - now) / 1000.0;
            player.sendActionBar(Component.text("⏳ ON COOLDOWN ", NamedTextColor.RED).decorate(TextDecoration.BOLD)
                    .append(Component.text(String.format(Locale.US, "» %.1fs remaining", remain), NamedTextColor.GRAY)
                            .decoration(TextDecoration.BOLD, false)));
            return;
        }

        boolean activated = switch (id) {
            case 1 -> useThunderAxe(player);
            case 2 -> useGravitySword(player);
            case 3 -> useReaperScythe(player);
            case 4 -> useEarthPickaxe(player);
            case 5 -> useWindShovel(player);
            case 6 -> useFlameSword(player);
            case 7 -> useVampireHoe(player);
            default -> false;
        };
        if (activated) cooldowns.put(cdKey, now + cdSeconds * 1000L);
    }

    private boolean useThunderAxe(Player player) {
        Block targetBlock = player.getTargetBlockExact(25);
        Location loc = targetBlock != null ? targetBlock.getLocation().add(0.5, 1, 0.5)
                : player.getEyeLocation().add(player.getLocation().getDirection().multiply(15));
        World world = player.getWorld();
        world.strikeLightningEffect(loc);
        world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
        for (Entity entity : world.getNearbyEntities(loc, 3.5, 3.5, 3.5)) {
            if (entity instanceof LivingEntity target && !entity.equals(player)) target.damage(7.5, player);
        }
        player.sendActionBar(Component.text("⚡ TEMPEST STRIKE ", NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
                .append(Component.text("» Lightning unleashed", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        return true;
    }

    private boolean useGravitySword(Player player) {
        Location center = player.getLocation();
        World world = player.getWorld();
        world.playSound(center, Sound.ENTITY_SHULKER_SHOOT, 1.2f, 0.8f);
        world.spawnParticle(Particle.END_ROD, center.clone().add(0, 1, 0), 80, 5.0, 1.5, 5.0, 0.05);
        int count = 0;
        for (Entity entity : world.getNearbyEntities(center, 12.0, 12.0, 12.0)) {
            if (entity instanceof LivingEntity target && !entity.equals(player)) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 70, 1));
                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 0));
                count++;
            }
        }
        player.sendActionBar(Component.text("✦ ZERO GRAVITY ", NamedTextColor.AQUA).decorate(TextDecoration.BOLD)
                .append(Component.text("» " + count + " target(s) suspended", NamedTextColor.GRAY)
                        .decoration(TextDecoration.BOLD, false)));
        return true;
    }

    private boolean useReaperScythe(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.7f, 1.5f);
        player.sendActionBar(Component.text("☠ NECROTIC DOMAIN ", NamedTextColor.DARK_RED).decorate(TextDecoration.BOLD)
                .append(Component.text("» Soul drain active (6.0s)", NamedTextColor.GRAY)
                        .decoration(TextDecoration.BOLD, false)));
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= 6) {
                    cancel();
                    return;
                }
                Location center = player.getLocation();
                World world = player.getWorld();
                world.spawnParticle(Particle.CRIMSON_SPORE, center.clone().add(0, 1, 0), 100, 5.0, 0.5, 5.0, 0.1);
                for (Entity entity : world.getNearbyEntities(center, 10.0, 10.0, 10.0)) {
                    if (entity instanceof LivingEntity target && !entity.equals(player)) target.damage(2.5, player);
                }
                ticks++;
            }
        }.runTaskTimer(this, 0L, 20L);
        return true;
    }

    private boolean useEarthPickaxe(Player player) {
        Location center = player.getLocation();
        World world = player.getWorld();
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 0.9f);
        world.spawnParticle(Particle.EXPLOSION, center.clone().add(0, 0.5, 0), 10, 2.8, 0.5, 2.8, 0);
        for (Entity entity : world.getNearbyEntities(center, 7.0, 7.0, 7.0)) {
            if (entity instanceof LivingEntity target && !entity.equals(player)) {
                Vector push = target.getLocation().toVector().subtract(center.toVector());
                if (push.lengthSquared() < 0.01) push = player.getLocation().getDirection();
                push.normalize().multiply(1.7).setY(0.6);
                target.setVelocity(push);
                target.damage(5.0, player);
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
            }
        }
        player.sendActionBar(Component.text("❖ SEISMIC SHOCKWAVE ", NamedTextColor.GREEN).decorate(TextDecoration.BOLD)
                .append(Component.text("» Ground shattered", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        return true;
    }

    private boolean useWindShovel(Player player) {
        Vector dir = player.getLocation().getDirection().normalize().multiply(2.0);
        dir.setY(Math.max(0.45, dir.getY()));
        player.setVelocity(dir);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 2));
        World world = player.getWorld();
        world.playSound(player.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.2f);
        world.spawnParticle(Particle.CLOUD, player.getLocation(), 40, 0.5, 0.2, 0.5, 0.1);
        player.sendActionBar(Component.text("» TAILWIND DASH ", NamedTextColor.YELLOW).decorate(TextDecoration.BOLD)
                .append(Component.text("» Gale boost active", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        return true;
    }

    private boolean useFlameSword(Player player) {
        Location start = player.getEyeLocation();
        Vector dir = start.getDirection().normalize();
        World world = player.getWorld();
        world.playSound(start, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i <= 14; i++) {
            Location point = start.clone().add(dir.clone().multiply(i));
            world.spawnParticle(Particle.FLAME, point, 12, 0.35, 0.35, 0.35, 0.02);
            for (Entity entity : world.getNearbyEntities(point, 1.3, 1.3, 1.3)) {
                if (entity instanceof LivingEntity target && !entity.equals(player) && hit.add(target.getUniqueId())) {
                    target.damage(6.0, player);
                    target.setFireTicks(100);
                }
            }
        }
        player.sendActionBar(Component.text("🔥 SOLAR FLARE ", NamedTextColor.RED).decorate(TextDecoration.BOLD)
                .append(Component.text("» Flame wave released", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        return true;
    }

    private boolean useVampireHoe(Player player) {
        RayTraceResult result = player.getWorld().rayTraceEntities(player.getEyeLocation(),
                player.getLocation().getDirection(), 18.0,
                entity -> entity instanceof LivingEntity && !entity.equals(player));
        if (result == null || !(result.getHitEntity() instanceof LivingEntity target)) {
            player.sendActionBar(Component.text("✖ NO TARGET ", NamedTextColor.RED).decorate(TextDecoration.BOLD)
                    .append(Component.text("» Aim at an entity within 18m", NamedTextColor.GRAY)
                            .decoration(TextDecoration.BOLD, false)));
            return false;
        }
        target.damage(5.0, player);
        double maxHp = Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).getValue();
        player.setHealth(Math.min(maxHp, player.getHealth() + 5.0));
        World world = player.getWorld();
        world.playSound(player.getLocation(), Sound.ENTITY_WITCH_DRINK, 1.0f, 1.2f);
        world.spawnParticle(Particle.HEART, player.getLocation().add(0, 1.8, 0), 6, 0.4, 0.4, 0.4);
        world.spawnParticle(Particle.DAMAGE_INDICATOR, target.getLocation().add(0, 1, 0), 10, 0.3, 0.3, 0.3);
        player.sendActionBar(Component.text("🩸 SANGUINE DRAIN ", NamedTextColor.LIGHT_PURPLE).decorate(TextDecoration.BOLD)
                .append(Component.text("» +5.0 HP restored", NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)));
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Component prefix = Component.text("❖ RELICS ", NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
                .append(Component.text("» ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.BOLD, false));
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(Component.text("━━━━━━━━━━━ ❖ RELIC ARMORY ❖ ━━━━━━━━━━━", NamedTextColor.GOLD)
                    .decorate(TextDecoration.BOLD));
            sender.sendMessage(Component.text(" #1 ", NamedTextColor.YELLOW)
                    .append(Component.text("Mjolnir, Stormbreaker ", NamedTextColor.GOLD))
                    .append(Component.text("(Netherite Axe)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #2 ", NamedTextColor.YELLOW)
                    .append(Component.text("Aetheris, Astral Blade ", NamedTextColor.AQUA))
                    .append(Component.text("(Netherite Sword)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #3 ", NamedTextColor.YELLOW)
                    .append(Component.text("Thanatos, Soul Harvester ", NamedTextColor.DARK_RED))
                    .append(Component.text("(Netherite Hoe)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #4 ", NamedTextColor.YELLOW)
                    .append(Component.text("Terra Firma, Worldsplitter ", NamedTextColor.GREEN))
                    .append(Component.text("(Netherite Pickaxe)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #5 ", NamedTextColor.YELLOW)
                    .append(Component.text("Zephyr, Gale Excavator ", NamedTextColor.YELLOW))
                    .append(Component.text("(Netherite Shovel)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #6 ", NamedTextColor.YELLOW)
                    .append(Component.text("Ignis, Solar Brand ", NamedTextColor.RED))
                    .append(Component.text("(Diamond Sword)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text(" #7 ", NamedTextColor.YELLOW)
                    .append(Component.text("Crimson Vow, Bloodletter ", NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text("(Diamond Hoe)", NamedTextColor.GRAY)));
            sender.sendMessage(Component.text("Usage: /relic gui | /relic give <player> <1-7|all>", NamedTextColor.GRAY));
            sender.sendMessage(Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", NamedTextColor.GOLD)
                    .decorate(TextDecoration.BOLD));
            return true;
        }
        if (args[0].equalsIgnoreCase("gui")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(prefix.append(Component.text("Only players can open the relic GUI.", NamedTextColor.RED)));
                return true;
            }
            openRelicGui(player);
            return true;
        }
        if (args[0].equalsIgnoreCase("give") && args.length >= 3) {
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(prefix.append(Component.text("Player not found.", NamedTextColor.RED)));
                return true;
            }
            if (args[2].equalsIgnoreCase("all")) {
                for (int i = 1; i <= 7; i++) giveItem(target, createWeapon(i));
                sender.sendMessage(prefix.append(Component.text("Granted all 7 Relic Weapons to ", NamedTextColor.GREEN))
                        .append(Component.text(target.getName(), NamedTextColor.WHITE)));
                return true;
            }
            try {
                int id = Integer.parseInt(args[2]);
                ItemStack weapon = createWeapon(id);
                if (weapon == null) {
                    sender.sendMessage(prefix.append(Component.text("Invalid ID. Specify 1-7 or 'all'.", NamedTextColor.RED)));
                    return true;
                }
                giveItem(target, weapon);
                sender.sendMessage(prefix.append(Component.text("Granted Relic #" + id + " to ", NamedTextColor.GREEN))
                        .append(Component.text(target.getName(), NamedTextColor.WHITE)));
            } catch (NumberFormatException e) {
                sender.sendMessage(prefix.append(Component.text("Invalid ID. Specify 1-7 or 'all'.", NamedTextColor.RED)));
            }
            return true;
        }
        sender.sendMessage(prefix.append(Component.text("Usage: /relic <gui|list|give> [player] [1-7|all]", NamedTextColor.YELLOW)));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("gui", "give", "list");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return null;
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return List.of("all", "1", "2", "3", "4", "5", "6", "7");
        }
        return List.of();
    }

    private static final class RelicMenuHolder implements InventoryHolder {
        private Inventory inventory;

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
