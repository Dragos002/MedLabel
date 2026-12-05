package com.medlabel.app.network

import retrofit2.http.GET
import retrofit2.http.Query

interface MedLabelApi {
    @GET("drug/label.json")
    suspend fun searchDrugLabels(
        @Query("search") search: String = "openfda.generic_name:\"ibuprofen\"",
        @Query("limit") limit: Int = 5,
    ): DrugLabelResponseDto
}