package com.xy.optigui_reforged.internal;

import com.xy.optigui_reforged.filter.ConjunctionFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.PostProcessorFilter;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.filter.ContainerMapFilter;
import com.xy.optigui_reforged.internal.filter.ContainerMapFirstMatchFilter;
import com.xy.optigui_reforged.registry.FilterLoaderRegistry;
import com.xy.optigui_reforged.registry.LoadSelectorRegistry;
import com.xy.optigui_reforged.registry.SelectorRegistry;
import com.xy.optigui_reforged.resource.IFilterLoader;
import com.xy.optigui_reforged.resource.IRawFilterData;
import com.xy.optigui_reforged.selector.ISelector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Client resource reload listener: reads every filter resource through the registered filter loaders, then builds
 * the filter tree the texture replacer evaluates.
 */
public final class FilterLoader implements PreparableReloadListener {
    public static final FilterLoader INSTANCE = new FilterLoader();

    private static final Logger LOGGER = LoggerFactory.getLogger("OptiGuiReforged/FilterLoader");

    private FilterLoader() {
    }

    @Override
    public String getName() {
        return "optigui_reforged:filter_loader";
    }

    @Override
    public CompletableFuture<Void> reload(
            PreparationBarrier synchronizer,
            ResourceManager manager,
            ProfilerFiller prepareProfiler,
            ProfilerFiller applyProfiler,
            Executor prepareExecutor,
            Executor applyExecutor
    ) {
        return CompletableFuture.supplyAsync(() -> loadRawFilters(manager, LOGGER), prepareExecutor)
                .thenCompose(synchronizer::wait)
                .thenAcceptAsync(data -> loadFilters(manager, data, LOGGER), applyExecutor);
    }

    private static List<IRawFilterData> loadRawFilters(ResourceManager manager, Logger logger) {
        List<IRawFilterData> result = new ArrayList<>();
        for (IFilterLoader resourceLoader : FilterLoaderRegistry.all()) {
            result.addAll(resourceLoader.loadRawFilters(manager, logger));
        }
        return result;
    }

    private record LoadedFilter(IRawFilterData raw, IFilter<Interaction, ResourceLocation> filter) {
    }

    private static void loadFilters(ResourceManager manager, Collection<IRawFilterData> data, Logger logger) {
        List<LoadedFilter> filters = new ArrayList<>();
        for (IRawFilterData rawFilterData : data) {
            if (loadSelectorsSkip(rawFilterData, logger)) continue;

            if (rawFilterData.replaceableTextures().isEmpty()) {
                logger.warn(
                        "Ignoring container `{}` in `{}`, because no replaceable textures were specified",
                        rawFilterData.container(), rawFilterData.resource()
                );
                continue;
            }

            if (manager.getResource(rawFilterData.replacementTexture()).isEmpty()) {
                logger.warn(
                        "Ignoring container `{}` in `{}`, because replacement texture `{}` is missing",
                        rawFilterData.container(), rawFilterData.resource(), rawFilterData.replacementTexture()
                );
                continue;
            }

            Collection<IFilter<Interaction, ?>> selectorFilters = createFilters(rawFilterData, logger);
            filters.add(new LoadedFilter(
                    rawFilterData,
                    new PostProcessorFilter<Interaction, Object, ResourceLocation>(
                            new ConjunctionFilter<>(selectorFilters),
                            rawFilterData.replacementTexture()
                    )
            ));
        }

        Set<ResourceLocation> replaceable = new HashSet<>();
        for (LoadedFilter filter : filters) {
            replaceable.addAll(filter.raw().replaceableTextures());
        }

        Map<ResourceLocation, List<LoadedFilter>> byContainer = new LinkedHashMap<>();
        for (LoadedFilter filter : filters) {
            byContainer.computeIfAbsent(filter.raw().container(), k -> new ArrayList<>()).add(filter);
        }

        Map<ResourceLocation, ContainerMapFirstMatchFilter> groupedFilters = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, List<LoadedFilter>> entry : byContainer.entrySet()) {
            List<LoadedFilter> sorted = new ArrayList<>(entry.getValue());
            sorted.sort(Comparator.comparingInt((LoadedFilter f) -> f.raw().priority()).reversed());

            List<IFilter<Interaction, ResourceLocation>> containerFilters = new ArrayList<>(sorted.size());
            for (LoadedFilter filter : sorted) containerFilters.add(filter.filter());

            groupedFilters.put(entry.getKey(), new ContainerMapFirstMatchFilter(entry.getKey(), containerFilters));
        }

        TextureReplacer.onFiltersLoaded(
                // Only the matching container's filters are evaluated, not every filter
                new ContainerMapFilter(groupedFilters),
                replaceable
        );

        logger.info("Loaded {} GUI texture filters for {} containers", filters.size(), groupedFilters.size());
    }

    private static boolean loadSelectorsSkip(IRawFilterData rawFilterData, Logger logger) {
        for (Map.Entry<String, String> selector : rawFilterData.rawSelectorData()) {
            String selectorKey = selector.getKey();
            String selectorValue = selector.getValue();
            if (!LoadSelectorRegistry.contains(selectorKey)) continue;

            try {
                if (!LoadSelectorRegistry.get(selectorKey).test(selectorValue)) {
                    logger.info(
                            "Ignoring container `{}` in `{}`, because of load selector `{}={}`",
                            rawFilterData.container(), rawFilterData.resource(), selectorKey, selectorValue
                    );
                    return true;
                }
            } catch (Exception e) {
                logger.error(
                        "Ignoring container `{}` in `{}`, because load selector `{}={}` threw an exception",
                        rawFilterData.container(), rawFilterData.resource(), selectorKey, selectorValue, e
                );
                return true;
            }
        }
        return false;
    }

    private static Collection<IFilter<Interaction, ?>> createFilters(IRawFilterData rawFilterData, Logger logger) {
        List<IFilter<Interaction, ?>> selectorFilters = new ArrayList<>();
        // Filtering Interaction.container is redundant as ContainerMapFilter does this

        for (Map.Entry<String, String> selector : rawFilterData.rawSelectorData()) {
            String selectorKey = selector.getKey();
            String selectorValue = selector.getValue();
            ISelector registered = SelectorRegistry.get(selectorKey);
            if (registered == null) {
                if (!LoadSelectorRegistry.contains(selectorKey)) {
                    logger.warn(
                            "Unknown selector `{}` in container `{}` in `{}`",
                            selectorKey, rawFilterData.container(), rawFilterData.resource()
                    );
                }
                continue;
            }

            try {
                IFilter<Interaction, ?> created = registered.createFilter(selectorValue);
                if (created != null) {
                    selectorFilters.add(created);
                } else {
                    logger.info(
                            "No filter was created for container `{}` in `{}`",
                            rawFilterData.container(), rawFilterData.resource()
                    );
                }
            } catch (Exception e) {
                logger.error(
                        "No filter was created for container `{}` in `{}`, because selector `{}={}` threw an exception",
                        rawFilterData.container(), rawFilterData.resource(), selectorKey, selectorValue, e
                );
            }
        }
        return selectorFilters;
    }
}
