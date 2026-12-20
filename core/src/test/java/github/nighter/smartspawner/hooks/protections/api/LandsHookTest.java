package github.nighter.smartspawner.hooks.protections.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import me.angeschossen.lands.api.LandsIntegration;
import me.angeschossen.lands.api.flags.type.Flags;
import me.angeschossen.lands.api.flags.type.RoleFlag;
import me.angeschossen.lands.api.land.LandWorld;
import me.angeschossen.lands.api.player.LandPlayer;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class LandsHookTest {

    private static final UUID PLAYER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void allowsWhenLandsIsNotEnabledInWorld() {
        List<String> calls = new ArrayList<>();
        Lands lands = new Lands(integration(null, landPlayer()));
        assertTrue(lands.canBreak(player(), new Location(null, 0, 0, 0)));
        assertTrue(calls.isEmpty());
    }

    @Test
    void deniesWhenLandPlayerIsNotLoaded() {
        List<String> calls = new ArrayList<>();
        Lands lands = new Lands(integration(landWorld(true, calls), null));
        assertFalse(lands.canStack(player(), new Location(null, 0, 0, 0)));
        assertTrue(calls.isEmpty());
    }

    @Test
    void delegatesAllThreeActionsToRoleFlags() {
        RoleFlag breakFlag = roleFlag("break");
        RoleFlag placeFlag = roleFlag("place");
        RoleFlag containerFlag = roleFlag("container");
        Flags.BLOCK_BREAK = breakFlag;
        Flags.BLOCK_PLACE = placeFlag;
        Flags.INTERACT_CONTAINER = containerFlag;

        List<String> calls = new ArrayList<>();
        LandPlayer landPlayer = landPlayer();
        Location location = new Location(null, 1, 2, 3);
        LandWorld world = (LandWorld) Proxy.newProxyInstance(
                LandWorld.class.getClassLoader(),
                new Class<?>[] { LandWorld.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("hasRoleFlag")) {
                        assertSame(landPlayer, args[0]);
                        assertSame(location, args[1]);
                        assertEquals(Material.SPAWNER, args[3]);
                        assertEquals(Boolean.TRUE, args[4]);
                        calls.add(((RoleFlag) args[2]).toString());
                        return true;
                    }
                    return defaultValue(method.getReturnType());
                });
        Lands lands = new Lands(integration(world, landPlayer));
        Player player = player();

        assertTrue(lands.canBreak(player, location));
        assertTrue(lands.canStack(player, location));
        assertTrue(lands.canOpenMenu(player, location));
        assertEquals(List.of("break", "place", "container"), calls);
    }

    @Test
    void returnsDeniedWhenRoleFlagIsMissing() {
        List<String> calls = new ArrayList<>();
        Lands lands = new Lands(integration(landWorld(false, calls), landPlayer()));
        assertFalse(lands.canBreak(player(), new Location(null, 0, 0, 0)));
        assertEquals(List.of("hasRoleFlag"), calls);
    }

    private static LandsIntegration integration(LandWorld world, LandPlayer landPlayer) {
        return (LandsIntegration) Proxy.newProxyInstance(
                LandsIntegration.class.getClassLoader(),
                new Class<?>[] { LandsIntegration.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("getWorld")) {
                        return world;
                    }
                    if (method.getName().equals("getLandPlayer")) {
                        return landPlayer;
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static LandWorld landWorld(boolean allow, List<String> calls) {
        return (LandWorld) Proxy.newProxyInstance(
                LandWorld.class.getClassLoader(),
                new Class<?>[] { LandWorld.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("hasRoleFlag")) {
                        calls.add("hasRoleFlag");
                        return allow;
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static LandPlayer landPlayer() {
        return (LandPlayer) Proxy.newProxyInstance(
                LandPlayer.class.getClassLoader(),
                new Class<?>[] { LandPlayer.class },
                (proxy, method, args) -> defaultValue(method.getReturnType()));
    }

    private static Player player() {
        return (Player) Proxy.newProxyInstance(
                Player.class.getClassLoader(),
                new Class<?>[] { Player.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("getUniqueId")) {
                        return PLAYER_ID;
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static RoleFlag roleFlag(String name) {
        return (RoleFlag) Proxy.newProxyInstance(
                RoleFlag.class.getClassLoader(),
                new Class<?>[] { RoleFlag.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("toString")) {
                        return name;
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }
}
