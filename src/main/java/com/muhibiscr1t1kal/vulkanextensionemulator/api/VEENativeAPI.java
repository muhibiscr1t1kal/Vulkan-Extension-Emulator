package com.muhibiscr1t1kal.vulkanextensionemulator.api;

import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class VEENativeAPI {

    private static final Path DEFAULT_GAME_DIR =
        Path.of("").toAbsolutePath().normalize();
    private static final Path DEFAULT_CONFIG_DIR =
        DEFAULT_GAME_DIR.resolve("config");

    private static volatile VEENativeAPI instance = createDefault();

    private final Supplier<Path> gameDirSupplier;
    private final Supplier<Path> configDirSupplier;
    private final Predicate<String> modLoadedPredicate;
    private final ConcurrentMap<String, Boolean> modCache =
        new ConcurrentHashMap<>();

    private VEENativeAPI(
        Supplier<Path> gameDirSupplier,
        Supplier<Path> configDirSupplier,
        Predicate<String> modLoadedPredicate
    ) {
        this.gameDirSupplier = Objects.requireNonNull(gameDirSupplier, "gameDirSupplier");
        this.configDirSupplier = Objects.requireNonNull(configDirSupplier, "configDirSupplier");
        this.modLoadedPredicate = Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
    }

    private static VEENativeAPI createDefault() {
        return new VEENativeAPI(
            () -> DEFAULT_GAME_DIR,
            () -> DEFAULT_CONFIG_DIR,
            modId -> false
        );
    }

    public static VEENativeAPI getInstance() {
        return instance;
    }

    public static synchronized void bind(
        Supplier<Path> gameDirSupplier,
        Supplier<Path> configDirSupplier,
        Predicate<String> modLoadedPredicate
    ) {
        instance = new VEENativeAPI(
            gameDirSupplier,
            configDirSupplier,
            modLoadedPredicate
        );
    }

    public static synchronized void reset() {
        instance = createDefault();
    }

    public Path getGameDir() {
        return resolvePath(gameDirSupplier, DEFAULT_GAME_DIR);
    }

    public Path getConfigDir() {
        return resolvePath(configDirSupplier, DEFAULT_GAME_DIR.resolve("config"));
    }

    public boolean isModLoaded(String modId) {
        if (modId == null || modId.isBlank()) {
            return false;
        }
        return modCache.computeIfAbsent(modId, this::safeCheckMod);
    }

    private boolean safeCheckMod(String modId) {
        try {
            return modLoadedPredicate.test(modId);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Path resolvePath(Supplier<Path> supplier, Path fallback) {
        try {
            Path resolved = supplier.get();
            if (resolved == null) {
                return fallback;
            }
            return resolved.toAbsolutePath().normalize();
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}