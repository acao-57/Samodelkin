package edu.csci448.examples.samodelkin.data

import android.content.Context
import android.util.Log
import edu.csci448.examples.samodelkin.data.database.SamodelkinDao
import edu.csci448.examples.samodelkin.data.database.SamodelkinDatabase
import edu.csci448.examples.samodelkin.util.SamodelkinCharacterGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class SamodelkinRepo private constructor(private val samodelkinDao: SamodelkinDao) {
    companion object {
        private const val LOG_TAG = "448.SamodelkinRepo"
        @Volatile private var INSTANCE: SamodelkinRepo? = null

        /**
         * @param context
         */
        fun getInstance(context: Context): SamodelkinRepo {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    val database = SamodelkinDatabase.getInstance(context)
                    instance = SamodelkinRepo(database.samodelkinDao)
                    INSTANCE = instance
                }
                return instance
            }
        }
    }

//    private val _characters: MutableList<SamodelkinCharacter> = mutableListOf()
//    private val _charactersFlow = MutableStateFlow<List<SamodelkinCharacter>> (_characters)
//    val charactersFlow: StateFlow<List<SamodelkinCharacter>> = _charactersFlow.asStateFlow()

    init {
        Log.d(LOG_TAG, "initializing repository list")
//        repeat(10) {
//            _characters += SamodelkinCharacterGenerator.generateRandomCharacter(context)
//        }
//        _charactersFlow.update { _characters }
    }

    fun getCharacters(): Flow<List<SamodelkinCharacter>> {
        return samodelkinDao.getCharacters()
    }
    suspend fun addCharacter(characterToAdd: SamodelkinCharacter) {
        Log.d(LOG_TAG, "adding new character $characterToAdd")
        samodelkinDao.addCharacter(characterToAdd)
//        _characters += characterToAdd
//        _charactersFlow.update { _characters }
    }

    suspend fun deleteCharacter(characterToDelete: SamodelkinCharacter): Boolean //= deleteCharacterByUUID(characterToDelete.id)
    {
        val rowsDeleted = samodelkinDao.deleteCharacter(characterToDelete)
        if (rowsDeleted > 0) {
            return true
        }
        return false
    }

//    fun deleteCharacterByUUID(uuid: UUID): Boolean {
//        Log.d(LOG_TAG, "attempting to delete character $uuid")
//        _characters.forEach { character ->
//            if(character.id == uuid) {
//                Log.d(LOG_TAG, "found character!  removing")
//                _characters.remove(character)
//                _charactersFlow.update { _characters }
//                return true
//            }
//        }
//        return false
//    }

    suspend fun loadCharacter(uuid: UUID): SamodelkinCharacter? {
        return samodelkinDao.getCharacterById(uuid)
    }
//        Log.d(LOG_TAG, "searching for character with id $uuid")
//        _characters.forEach { character ->
//            if(character.id == uuid) {
//                Log.d(LOG_TAG, "found character $character")
//                return character
//            }
//        }
//        Log.d(LOG_TAG, "character not found")
//        return null
//    }
}