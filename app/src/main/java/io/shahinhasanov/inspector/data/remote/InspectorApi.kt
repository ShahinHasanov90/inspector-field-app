package io.shahinhasanov.inspector.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface InspectorApi {

    @GET("inspections")
    suspend fun listForToday(
        @Query("assigned_to") assignedTo: String
    ): List<InspectionDto>

    @POST("inspections/submit")
    suspend fun submit(
        @Body payload: InspectionSubmitDto
    )
}
