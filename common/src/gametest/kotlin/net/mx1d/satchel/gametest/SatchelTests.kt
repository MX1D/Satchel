package net.mx1d.satchel.gametest

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.gametest.framework.GameTestHelper
import net.mx1d.satchel.Satchel
import java.util.function.Consumer

// the same tests run on both loaders, the test instances are in the resources
object SatchelTests {
    private val tests: Map<String, (GameTestHelper) -> Unit> = mapOf(
        "upgrades_keep_everything" to CraftingTests::upgradesKeepEverything,
        "dyes_like_leather" to CraftingTests::dyesLikeLeather,
        "shift_clicked_recipes_use_the_satchel" to CraftingTests::shiftClickedRecipesUseTheSatchel,
        "found_in_chests" to CraftingTests::foundInChests,
        "satchels_never_nest" to NestingTests::satchelsNeverNest,
        "hoppers_do_not_nest" to NestingTests::hoppersDoNotNest,
        "bundles_do_not_nest" to NestingTests::bundlesDoNotNest,
        "open_satchel_stays_in_place" to MenuTests::openSatchelStaysInPlace,
        "dropping_closes_the_menu" to MenuTests::droppingClosesTheMenu,
        "stacked_satchels_stay_shut" to MenuTests::stackedSatchelsStayShut,
        "second_player_cannot_share" to MenuTests::secondPlayerCannotShare,
        "buttons_sort_and_deposit" to MenuTests::buttonsSortAndDeposit,
        "filter_takes_no_items" to MenuTests::filterTakesNoItems,
        "random_clicks_conserve_items" to MenuTests::randomClicksConserveItems,
        "pickup_follows_the_filter" to PickupTests::pickupFollowsTheFilter,
        "pickup_into_an_open_satchel" to PickupTests::pickupIntoAnOpenSatchel,
        "pickup_leaves_the_rest" to PickupTests::pickupLeavesTheRest,
        "worn_from_hand_and_inventory" to WornTests::wornFromHandAndInventory,
        "creative_slot_only_takes_satchels" to WornTests::creativeSlotOnlyTakesSatchels,
        "others_only_see_the_look" to WornTests::othersOnlySeeTheLook,
        "death_drops_it_once" to WornTests::deathDropsItOnce,
        "keep_inventory_keeps_it" to WornTests::keepInventoryKeepsIt,
        "config_keeps_it_on_death" to WornTests::configKeepsItOnDeath,
        "survives_a_relog" to WornTests::survivesARelog,
        "survives_a_dimension_change" to WornTests::survivesADimensionChange,
        "clear_reaches_the_back" to WornTests::clearReachesTheBack,
        "destroyed_satchel_spills" to WornTests::destroyedSatchelSpills
    )

    fun register() = tests.forEach { (name, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, Satchel.id(name), Consumer(test)) }
}
