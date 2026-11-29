package com.allen6297.ecologica.gametest;

import java.util.List;

import org.jspecify.annotations.NonNull;
import java.util.function.Consumer;

import com.allen6297.ecologica.Ecologica;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.BuiltinTestFunctions;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestFunctionLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/**
 * 26.3 game tests are registry objects: a function plus a test instance that points at the platform structure.
 */
public final class EcologicaGameTests {
    private static final Identifier STRUCTURE = Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "platform");
    private static boolean functionsRegistered;

    /**
     * Must run before {@link BuiltinTestFunctions#bootstrap} calls {@link TestFunctionLoader#runLoaders}.
     * The mod constructor is too late: the test-function registry is already built by then.
     */
    public static void registerFunctions() {
        if (functionsRegistered) {
            return;
        }
        functionsRegistered = true;
        TestFunctionLoader.registerLoader(output -> {
            registerFunction(output, "seep_forms_one", FenMossTests::seepFormsOneConcretionAndLeavesTheMoss);
            registerFunction(output, "seep_needs_a_patch", FenMossTests::seepDoesNothingBelowThePatchSize);
            registerFunction(output, "seep_pauses_when_full", FenMossTests::seepPausesWhenTheNeighborhoodIsFull);
            registerFunction(output, "stripping_stops_the_seep", FenMossTests::strippingThePatchStopsTheSeep);
            registerFunction(output, "digging_sediment_returns_moss", FenMossTests::diggingTheSedimentReturnsTheMoss);
            registerFunction(output, "spread_follows_the_fen_tag", FenMossTests::spreadFollowsTheFenTag);
            registerFunction(output, "patch_builds_peat", FenSoilTests::livingPatchTurnsMudIntoPeat);
            registerFunction(output, "mud_does_not_become_iron", FenSoilTests::mudDoesNotBecomeBogIronDirectly);
            registerFunction(output, "small_patch_does_not_build_peat", FenSoilTests::smallPatchDoesNotAccumulate);
            registerFunction(output, "exposed_peat_dries", FenSoilTests::exposedPeatDries);
            registerFunction(output, "moss_keeps_peat_wet", FenSoilTests::mossKeepsPeatFromDrying);
            registerFunction(output, "water_keeps_peat_wet", FenSoilTests::waterKeepsPeatFromDrying);
            registerFunction(output, "water_rewets_dried_soil", FenSoilTests::waterTurnsDriedSoilBackIntoMud);
            registerFunction(output, "moss_pops_off_dried_soil", FenSoilTests::mossPopsOffDriedSoil);
            registerFunction(output, "peat_is_furnace_fuel", FenSoilTests::peatBurnsLongerThanAPlankAndShorterThanCoal);
            registerFunction(output, "column_turns_soil_and_stone_into_deepslate", TundraTests::columnTurnsSoilAndStoneIntoDeepslate);
            registerFunction(output, "column_leaves_water_and_wood", TundraTests::columnLeavesWaterAndWood);
            registerFunction(output, "belt_sets_greenstone_ore_and_a_vein", TundraTests::beltSetsGreenstoneOreAndAVein);
            registerFunction(output, "stone_weathers_to_gravel", TundraTests::stoneWeathersToGravel);
            registerFunction(output, "gravel_weathers_to_sand", TundraTests::gravelWeathersToSand);
            registerFunction(output, "sand_weathers_to_soil", TundraTests::sandWeathersToSoil);
            registerFunction(output, "coarse_dirt_finishes_the_lichen", TundraTests::coarseDirtFinishesTheLichen);
            registerFunction(output, "mud_does_not_weather", TundraTests::mudDoesNotWeather);
            registerFunction(output, "shears_halt_weathering", TundraTests::shearsHaltWeathering);
            registerFunction(output, "shade_halts_weathering", TundraTests::shadeHaltsWeathering);
            registerFunction(output, "sprouted_spreads_onto_an_adjacent_face", TundraTests::sproutedSpreadsOntoAnAdjacentFace);
            registerFunction(output, "sheared_lichen_does_not_spread", TundraTests::shearedLichenDoesNotSpread);
            registerFunction(output, "glow_lichen_becomes_sprouted", TundraTests::glowLichenBecomesSproutedAndKeepsItsFaces);
            registerFunction(output, "glow_lichen_stays_ordinary_in_the_wrong_place", TundraTests::glowLichenStaysOrdinaryOutsideTheBiomeOrTheSun);
            registerFunction(output, "bonemeal_sprouts_glow_lichen", TundraTests::bonemealSproutsGlowLichen);
            registerFunction(output, "grazes_unsprouted_lichen", MuskoxTests::grazesUnsproutedLichen);
            registerFunction(output, "does_not_eat_sprouted_lichen", MuskoxTests::doesNotEatSproutedLichen);
            registerFunction(output, "ring_forms_around_a_calf", MuskoxTests::ringFormsAroundACalf);
            registerFunction(output, "ring_waits_without_a_wolf", MuskoxTests::ringWaitsWithoutAWolf);
            registerFunction(output, "fed_muskox_gives_qiviut", MuskoxTests::fedMuskoxGivesQiviut);
            registerFunction(output, "crowded_herd_gives_no_qiviut", MuskoxTests::crowdedHerdGivesNoQiviut);
            registerFunction(output, "fed_wolf_drops_the_hunt", MuskoxTests::fedWolfDropsTheHunt);
            registerFunction(output, "moss_refuses_intact_stone", SuccessionTests::mossRefusesIntactStone);
            registerFunction(output, "moss_sits_on_gravel", SuccessionTests::mossSitsOnGravel);
            registerFunction(output, "moss_spread_follows_the_tundra_tag", SuccessionTests::spreadFollowsTheTundraTag);
            registerFunction(output, "moss_does_not_spread_onto_stone", SuccessionTests::spreadRefusesStone);
            registerFunction(output, "dirt_patch_can_become_a_shrub", SuccessionTests::dirtPatchCanBecomeAShrub);
            registerFunction(output, "gravel_does_not_become_a_shrub", SuccessionTests::gravelDoesNotBecomeAShrub);
            registerFunction(output, "lone_moss_on_dirt_stays_moss", SuccessionTests::loneMossOnDirtStaysMoss);
            registerFunction(output, "shrub_replace_follows_the_tag", SuccessionTests::shrubReplaceFollowsTheTag);
            registerFunction(output, "dwarf_spruce_is_a_short_trunk", DwarfSpruceTests::placeBuildsAShortTrunk);
            registerFunction(output, "spruce_growth_follows_the_woodland_tag", DwarfSpruceTests::growthFollowsTheWoodlandTag);
            registerFunction(output, "first_sapling_stage_stays_a_sapling", DwarfSpruceTests::firstStageDoesNotSkipTheSapling);
            registerFunction(output, "trunk_is_exactly_three_spruce_logs", DwarfSpruceTests::trunkIsExactlyThreeVanillaSpruceLogs);
        });
    }

    public static void register(@NonNull RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "default"),
                new TestEnvironmentDefinition.AllOf(List.of()));
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, STRUCTURE, 100, 0, true);
        for (String name : List.of(
                "seep_forms_one",
                "seep_needs_a_patch",
                "seep_pauses_when_full",
                "stripping_stops_the_seep",
                "digging_sediment_returns_moss",
                "spread_follows_the_fen_tag",
                "patch_builds_peat",
                "mud_does_not_become_iron",
                "small_patch_does_not_build_peat",
                "exposed_peat_dries",
                "moss_keeps_peat_wet",
                "water_keeps_peat_wet",
                "water_rewets_dried_soil",
                "moss_pops_off_dried_soil",
                "peat_is_furnace_fuel",
                "column_turns_soil_and_stone_into_deepslate",
                "column_leaves_water_and_wood",
                "belt_sets_greenstone_ore_and_a_vein",
                "stone_weathers_to_gravel",
                "gravel_weathers_to_sand",
                "sand_weathers_to_soil",
                "coarse_dirt_finishes_the_lichen",
                "mud_does_not_weather",
                "shears_halt_weathering",
                "shade_halts_weathering",
                "sprouted_spreads_onto_an_adjacent_face",
                "sheared_lichen_does_not_spread",
                "glow_lichen_becomes_sprouted",
                "glow_lichen_stays_ordinary_in_the_wrong_place",
                "bonemeal_sprouts_glow_lichen",
                "grazes_unsprouted_lichen",
                "does_not_eat_sprouted_lichen",
                "ring_forms_around_a_calf",
                "ring_waits_without_a_wolf",
                "fed_muskox_gives_qiviut",
                "crowded_herd_gives_no_qiviut",
                "fed_wolf_drops_the_hunt",
                "moss_refuses_intact_stone",
                "moss_sits_on_gravel",
                "moss_spread_follows_the_tundra_tag",
                "moss_does_not_spread_onto_stone",
                "dirt_patch_can_become_a_shrub",
                "gravel_does_not_become_a_shrub",
                "lone_moss_on_dirt_stays_moss",
                "shrub_replace_follows_the_tag",
                "dwarf_spruce_is_a_short_trunk",
                "spruce_growth_follows_the_woodland_tag",
                "first_sapling_stage_stays_a_sapling",
                "trunk_is_exactly_three_spruce_logs")) {
            Identifier id = Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, name);
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }
    }

    private static void registerFunction(
            java.util.function.BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> output,
            String name,
            Consumer<GameTestHelper> test) {
        output.accept(ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, name)), test);
    }

    private EcologicaGameTests() {}
}
