package github.nighter.smartspawner.hooks.protections;

import github.nighter.smartspawner.SmartSpawner;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CheckOpenMenu {
    public static boolean CanPlayerOpenMenu(@NotNull final Player player, @NotNull Location location) {
        if (player.isOp() || player.hasPermission("*")) return true;

        for (ProtectionHook hook : SmartSpawner.getInstance().getIntegrationManager().getProtectionHooks()) {
            try {
                if (!hook.canOpenMenu(player, location)) return false;
            } catch (LinkageError e) {
                SmartSpawner.getInstance().getLogger().warning("Protection hook " + hook.getClass().getName()
                        + " failed to link; denying action: " + e);
                return false;
            }
        }
        return true;
    }
}
