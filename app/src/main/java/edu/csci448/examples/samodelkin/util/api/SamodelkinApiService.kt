package edu.csci448.examples.samodelkin.util.api

import edu.csci448.examples.samodelkin.data.SamodelkinCharacter
import retrofit2.Call
import retrofit2.http.GET

private const val LOG_TAG = "448.SamodelkinApiService"
interface SamodelkinApiService {
    companion object {
        const val BASE_API_URL = "https://cs-courses.mines.edu"
    }

    @GET("csci448/samodelkin/")
    fun getCharacter(): Call<SamodelkinCharacter>
}