package github.nighter.smartspawner.hooks.protections.api;

import github.nighter.smartspawner.hooks.protections.ProtectionHook;
import me.angeschossen.lands.api.LandsIntegration;
import me.angeschossen.lands.api.flags.type.Flags;
import me.angeschossen.lands.api.flags.type.RoleFlag;
import me.angeschossen.lands.api.land.LandWorld;
import me.angeschossen.lands.api.player.LandPlayer;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class Lands implements ProtectionHook {

    private static LandsIntegration landsIntegration;

    public Lands(Plugin smartSpawner) {
        this(LandsIntegration.of(smartSpawner));
    }

    Lands(LandsIntegration integration) {
        landsIntegration = integration;
    }

    private boolean hasRoleFlag(@NotNull Player player, @NotNull Location location, @NotNull RoleFlag flag) {
        if (landsIntegration == null) {
            return true;
        }

        LandWorld world = landsIntegration.getWorld(location.getWorld());
        if (world == null) { // Lands is not enabled in this world
            return true;
        }

        LandPlayer landPlayer = landsIntegration.getLandPlayer(player.getUniqueId());
        if (landPlayer == null) { // Player data is not loaded; fail closed
            return false;
        }

        return world.hasRoleFlag(landPlayer, location, flag, Material.SPAWNER, true);
    }

    @Override
    public boolean canBreak(@NotNull Player player, @NotNull Location location) {
        return hasRoleFlag(player, location, Flags.BLOCK_BREAK);
    }

    @Override
    public boolean canStack(@NotNull Player player, @NotNull Location location) {
        return hasRoleFlag(player, location, Flags.BLOCK_PLACE);
    }

    @Override
    public boolean canOpenMenu(@NotNull Player player, @NotNull Location location) {
        return hasRoleFlag(player, location, Flags.INTERACT_CONTAINER);
    }
}
