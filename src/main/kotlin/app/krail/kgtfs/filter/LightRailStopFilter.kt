package app.krail.kgtfs.filter

import app.krail.kgtfs.model.StopJson

/**
 * Gives a light rail stop the id of the whole stop instead of one of its two platforms.
 *
 * The Inner West and Newcastle feeds list only platforms: no stop above them, no `parent_station`,
 * and both platforms under the same name. [BusStopsFilter] keeps the first of the pair, so the app's
 * "Glebe Light Rail" was the Central platform. Its departure board never showed a tram to Dulwich
 * Hill, and a trip that way started with a walk from one platform to the other.
 *
 * NSW does have an id for the whole stop, which `departure_mon` and `trip` both take. It is in no
 * feed, so it is listed here, as `departure_mon` returned it for each platform on 22 Dec 2026.
 *
 * Not listed: Central Grand Concourse (`2000257`) and Dulwich Hill (`220363`). NSW has no light rail
 * stop above those two, only the train station, which the app already has.
 *
 * KRAIL's `scripts/check_station_ids.py` asks the live API about every light rail stop before a
 * release and fails on one that is still a platform, so a new line or a changed id is not silent.
 */
object LightRailStopFilter {

    /** Platform id to the id of the stop it belongs to. */
    internal val STOP_ID_BY_PLATFORM_ID: Map<String, String> = mapOf(
        // Arlington Light Rail
        "220366" to "220322",
        "220367" to "220322",
        // Bank Street Light Rail
        "200937" to "200952",
        "200938" to "200952",
        // Capitol Square Light Rail
        "2000255" to "2000200",
        "2000256" to "2000200",
        // Civic Light Rail
        "2300123" to "2300133",
        "2300124" to "2300133",
        // Convention Centre Light Rail
        "2000262" to "2000204",
        "2000263" to "2000204",
        // Crown Street Light Rail
        "2300125" to "2300134",
        "2300126" to "2300134",
        // Dulwich Grove Light Rail
        "220364" to "220355",
        "220365" to "220355",
        // Exhibition Centre Light Rail
        "2000264" to "2000203",
        "2000265" to "2000203",
        // Glebe Light Rail
        "203781" to "203755",
        "203782" to "203755",
        // Hawthorne Light Rail
        "2040111" to "204091",
        "2040112" to "204091",
        // Honeysuckle Light Rail
        "2300107" to "2300130",
        "2300108" to "2300130",
        // John Street Square Light Rail
        "200939" to "200948",
        "200940" to "200948",
        // Jubilee Park Light Rail
        "203779" to "203756",
        "203780" to "203756",
        // Leichhardt North Light Rail
        "2040113" to "204090",
        "2040114" to "204090",
        // Lewisham West Light Rail
        "204993" to "204950",
        "204994" to "204950",
        // Lilyfield Light Rail
        "2040101" to "204089",
        "2040115" to "204089",
        // Marion Light Rail
        "2040109" to "204092",
        "2040110" to "204092",
        // Newcastle Beach Light Rail
        "2300129" to "2300136",
        // Paddy's Markets Light Rail
        "2000253" to "2000202",
        "2000254" to "2000202",
        // Pyrmont Bay Light Rail
        "200943" to "200946",
        "200944" to "200946",
        // Queens Wharf Light Rail
        "2300127" to "2300135",
        "2300128" to "2300135",
        // Rozelle Bay Light Rail
        "203839" to "203817",
        "203840" to "203817",
        // Taverners Hill Light Rail
        "2040107" to "204093",
        "2040108" to "204093",
        // The Star Light Rail
        "200941" to "200947",
        "200942" to "200947",
        // Waratah Mills Light Rail
        "220368" to "220320",
        "220369" to "220320",
        // Wentworth Park Light Rail
        "200935" to "200953",
        "200936" to "200953",
    )

    /**
     * Replaces each listed platform with its whole stop, and keeps the platform as a child under the
     * same name. The app hides a child named like its parent and moves what a rider saved against it.
     */
    fun processLightRailData(data: List<StopJson>): List<StopJson> {
        val present = data.mapTo(mutableSetOf()) { it.id }
        return data.flatMap { platform ->
            val stopId = STOP_ID_BY_PLATFORM_ID[platform.id]
            // If a feed starts to publish the stop itself, that record wins.
            if (stopId == null || platform.isParent == false || stopId in present) {
                listOf(platform)
            } else {
                listOf(
                    platform.copy(id = stopId, productClass = platform.productClass.toMutableSet()),
                    platform.copy(isParent = false),
                )
            }
        }
    }
}
