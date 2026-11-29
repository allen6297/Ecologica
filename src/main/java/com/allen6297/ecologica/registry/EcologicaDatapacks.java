package com.allen6297.ecologica.registry;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.Ecologica;
import com.allen6297.ecologica.lichen.LichenFinishPool;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/**
 * Reloadable datapack registries. Packs can add or replace entries under
 * {@code data/<namespace>/ecologica/<registry>/}.
 */
public final class EcologicaDatapacks {
    public static final ResourceKey<Registry<LichenFinishPool>> VEGETATION_POOLS =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "vegetation_pools"));

    /** Default end-of-weathering pool: mostly clears, sometimes leaves vegetation. */
    public static final ResourceKey<LichenFinishPool> DEFAULT_FINISH = ResourceKey.create(
            VEGETATION_POOLS, Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "lichen"));

    private EcologicaDatapacks() {}

    public static void register(@NonNull NewDatapackRegistryEvent event) {
        event.reloadableRegistry(VEGETATION_POOLS, LichenFinishPool.CODEC);
    }
}
