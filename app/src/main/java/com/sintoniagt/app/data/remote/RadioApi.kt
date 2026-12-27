package com.sintoniagt.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Catálogo de Radio-Browser filtrado únicamente a Guatemala (GT).
 */
interface RadioApi {
    @GET("json/stations/bycountrycodeexact/GT")
    suspend fun emisorasDeGuatemala(
        @Query("hidebroken") hidebroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 100
    ): List<EmisoraDto>
}
