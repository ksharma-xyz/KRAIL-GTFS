package app.krail.gtfs.filter

import app.krail.kgtfs.filter.BusStopsFilter.filterOutBusStandData
import app.krail.kgtfs.filter.LightRailStopFilter
import app.krail.kgtfs.filter.LightRailStopFilter.processLightRailData
import app.krail.kgtfs.model.StopJson
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LightRailStopFilterTest {

    private fun stop(id: String, name: String, productClass: Int = LIGHT_RAIL, isParent: Boolean? = null) = StopJson(
        id = id,
        name = name,
        lat = "-33.877186",
        lon = "151.187361",
        productClass = mutableSetOf(productClass),
        isParent = isParent,
    )

    private fun ids(stops: List<StopJson>) = stops.map { it.id to it.isParent }

    @Test
    fun `a platform pair becomes the whole stop, with the platform kept as a child`() {
        val feed = listOf(stop("203781", "Glebe Light Rail"), stop("203782", "Glebe Light Rail"))

        val result = processLightRailData(filterOutBusStandData(feed, preserveChildren = true))

        assertEquals(listOf("203755" to null, "203781" to false), ids(result))
        assertEquals(setOf("Glebe Light Rail"), result.map { it.name }.toSet())
        assertEquals(setOf(LIGHT_RAIL), result.first().productClass)
        assertEquals("-33.877186", result.first().lat)
    }

    @Test
    fun `whichever platform the feed lists first, the stop is the same`() {
        val feed = listOf(stop("203782", "Glebe Light Rail"), stop("203781", "Glebe Light Rail"))

        val result = processLightRailData(filterOutBusStandData(feed, preserveChildren = true))

        assertEquals(listOf("203755" to null, "203782" to false), ids(result))
    }

    @Test
    fun `a stop the feed publishes itself is not added twice`() {
        val data = listOf(stop("203755", "Glebe Light Rail"), stop("203781", "Glebe Light Rail", isParent = false))

        assertEquals(ids(data), ids(processLightRailData(data)))
    }

    @Test
    fun `other stops pass through untouched`() {
        val data = listOf(
            stop("2000257", "Central Grand Concourse Light Rail"),
            stop("200060", "Central Station", productClass = 1),
            stop("203723", "Glebe Point Rd", productClass = 5),
        )

        assertEquals(data, processLightRailData(data))
    }

    @Test
    fun `a stop in the table has at most two platforms and is not itself a platform`() {
        val table = LightRailStopFilter.STOP_ID_BY_PLATFORM_ID

        assertTrue(table.entries.groupBy { it.value }.all { (_, platforms) -> platforms.size <= 2 })
        assertTrue(table.values.none { it in table })
    }

    private companion object {
        const val LIGHT_RAIL = 4
    }
}
