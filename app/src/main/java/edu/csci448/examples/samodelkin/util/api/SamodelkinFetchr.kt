package edu.csci448.examples.samodelkin.util.api

import android.util.Log
import androidx.compose.runtime.Composable
import edu.csci448.examples.samodelkin.data.SamodelkinCharacter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

private const val LOG_TAG = "448.SamodelkinFetchr"

class SamodelkinFetchr {
    private var samodelkinApiService: SamodelkinApiService
    private val _characterFlow = MutableSharedFlow<SamodelkinCharacter?>(
        extraBufferCapacity = 1
    )

    val characterFlow: SharedFlow<SamodelkinCharacter?> = _characterFlow.asSharedFlow()

    init {
        val contentType = "application/json; charset=utf-8".toMediaType()
        val retrofit = Retrofit.Builder()
            .baseUrl(SamodelkinApiService.BASE_API_URL)
            .addConverterFactory(Json.asConverterFactory(contentType))
            .build()
        samodelkinApiService = retrofit.create(SamodelkinApiService::class.java)
    }

    private var _samodelkinRequest: Call<SamodelkinCharacter>? = null

    fun getCharacter() {
        _samodelkinRequest?.cancel()
        _samodelkinRequest = samodelkinApiService.getCharacter()
        _samodelkinRequest?.enqueue(object: Callback<SamodelkinCharacter> {
            override fun onFailure(call: Call<SamodelkinCharacter>, t: Throwable) {
                Log.e(LOG_TAG, "onFailure() called $t")
//  – finish in Part 2.V.A
                _characterFlow.tryEmit(null)
            }
            override fun onResponse(call: Call<SamodelkinCharacter>,
                                    response: Response<SamodelkinCharacter>
            ) {
                Log.d(LOG_TAG, "onResponse() called")
//  – finish in Part 2.V.B
                val responseCharacter = response.body()
                if (responseCharacter == null) {
                    Log.d(LOG_TAG, "null responseCharacter")
                    _characterFlow.tryEmit(null)
                } else {
                    Log.d(LOG_TAG, "update character")
                    val newCharacter = responseCharacter.copy(
                        avatarAssetPath = "file:///android_asset/characters/${responseCharacter.avatarAssetPath}"
                    )
                    Log.d(LOG_TAG, "created new character: $newCharacter")
                    _characterFlow.tryEmit(newCharacter)
                }
            }
        })
    }
}