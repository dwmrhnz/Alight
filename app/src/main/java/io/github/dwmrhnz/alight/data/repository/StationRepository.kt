package io.github.dwmrhnz.alight.data.repository

import io.github.dwmrhnz.alight.data.local.StationJsonLoader
import io.github.dwmrhnz.alight.data.model.Station
import io.github.dwmrhnz.alight.data.model.TransitLine

class StationRepository(private val loader: StationJsonLoader) {

    suspend fun getLines(): List<TransitLine> = loader.load().lines

    suspend fun getAllStations(): List<Station> = loader.load().stations

    suspend fun getStationById(id: String): Station? =
        loader.load().stations.firstOrNull { it.id == id }

    suspend fun searchStations(query: String, lineId: String?): List<Station> {
        val q = query.trim()
        return loader.load().stations.filter { station ->
            (lineId == null || lineId in station.lineIds) &&
                (q.isEmpty() ||
                    station.name.contains(q, ignoreCase = true) ||
                    station.code.contains(q, ignoreCase = true))
        }
    }
}
