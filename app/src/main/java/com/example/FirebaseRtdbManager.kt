package com.example

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

data class OnlineRoomState(
    val hostName: String = "",
    val guestName: String = "",
    val selectedTeamIndex: Int = -1,
    val status: String = "WAITING", // WAITING, SYNCED, PLAYING, ROUND_RESULT, COMPLETED
    val hostDeck: List<String> = emptyList(),
    val guestDeck: List<String> = emptyList(),
    val turn: String = "host", // "host" or "guest"
    val activeStatMatch: String = "",
    val opponentCardRevealed: Boolean = false,
    val statusText: String = "",
    val isGameOver: Boolean = false,
    val lastUpdate: Long = 0L,
    val selectedStat: String = ""
) {
    fun toJsonObject(): JSONObject {
        val obj = JSONObject()
        obj.put("hostName", hostName)
        obj.put("guestName", guestName)
        obj.put("selectedTeamIndex", selectedTeamIndex)
        obj.put("status", status)
        
        val hArray = JSONArray()
        hostDeck.forEach { hArray.put(it) }
        obj.put("hostDeck", hArray)
        
        val gArray = JSONArray()
        guestDeck.forEach { gArray.put(it) }
        obj.put("guestDeck", gArray)
        
        obj.put("turn", turn)
        obj.put("activeStatMatch", activeStatMatch)
        obj.put("opponentCardRevealed", opponentCardRevealed)
        obj.put("statusText", statusText)
        obj.put("isGameOver", isGameOver)
        obj.put("lastUpdate", lastUpdate)
        obj.put("selectedStat", selectedStat)
        return obj
    }

    companion object {
        fun fromJsonString(jsonStr: String): OnlineRoomState {
            if (jsonStr.trim() == "null" || jsonStr.trim().isEmpty()) return OnlineRoomState()
            val obj = JSONObject(jsonStr)
            
            val hostDeckList = mutableListOf<String>()
            val hostDeckArray = obj.optJSONArray("hostDeck")
            if (hostDeckArray != null) {
                for (i in 0 until hostDeckArray.length()) {
                    hostDeckList.add(hostDeckArray.getString(i))
                }
            }
            
            val guestDeckList = mutableListOf<String>()
            val guestDeckArray = obj.optJSONArray("guestDeck")
            if (guestDeckArray != null) {
                for (i in 0 until guestDeckArray.length()) {
                    guestDeckList.add(guestDeckArray.getString(i))
                }
            }
            
            return OnlineRoomState(
                hostName = obj.optString("hostName", ""),
                guestName = obj.optString("guestName", ""),
                selectedTeamIndex = obj.optInt("selectedTeamIndex", -1),
                status = obj.optString("status", "WAITING"),
                hostDeck = hostDeckList,
                guestDeck = guestDeckList,
                turn = obj.optString("turn", "host"),
                activeStatMatch = obj.optString("activeStatMatch", ""),
                opponentCardRevealed = obj.optBoolean("opponentCardRevealed", false),
                statusText = obj.optString("statusText", ""),
                isGameOver = obj.optBoolean("isGameOver", false),
                lastUpdate = obj.optLong("lastUpdate", 0L),
                selectedStat = obj.optString("selectedStat", "")
            )
        }
    }
}

object FirebaseRtdbManager {
    private const val TAG = "FirebaseRtdbManager"
    
    // Fallback/standard public free Firebase Database URL for Premier League Top Trumps matchmaking
    private const val BASE_URL = "https://pltoptrumps-default-rtdb.europe-west1.firebasedatabase.app/rooms/"
    
    private val client = OkHttpClient()
    private val mediaTypeJson = "application/json; charset=utf-8".toMediaTypeOrNull()

    private fun getRoomUrl(roomCode: String): String {
        val sanitized = roomCode.trim().lowercase().replace("[^a-zA-Z0-9]".toRegex(), "")
        return "$BASE_URL$sanitized.json"
    }

    suspend fun createRoom(roomCode: String, hostName: String): Boolean = withContext(Dispatchers.IO) {
        val initialRoom = OnlineRoomState(
            hostName = hostName,
            status = "WAITING",
            statusText = "Waiting for Guest to join Lobby: ${roomCode.uppercase()}"
        )
        val url = getRoomUrl(roomCode)
        val requestBody = initialRoom.toJsonObject().toString().toRequestBody(mediaTypeJson)
        val request = Request.Builder()
            .url(url)
            .put(requestBody)
            .build()
            
        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "Room $roomCode created successfully")
                    true
                } else {
                    Log.e(TAG, "Failed to create room $roomCode: ${response.code}")
                    false
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Exception creating room $roomCode", e)
            false
        }
    }

    suspend fun getRoomState(roomCode: String): OnlineRoomState? = withContext(Dispatchers.IO) {
        val url = getRoomUrl(roomCode)
        val request = Request.Builder()
            .url(url)
            .get()
            .build()
            
        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: return@withContext null
                    if (bodyString == "null") return@withContext null
                    return@withContext OnlineRoomState.fromJsonString(bodyString)
                } else {
                    Log.e(TAG, "Failed to get room $roomCode: ${response.code}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception getting room $roomCode", e)
            null
        }
    }

    suspend fun updateRoomState(roomCode: String, state: OnlineRoomState): Boolean = withContext(Dispatchers.IO) {
        val url = getRoomUrl(roomCode)
        val requestBody = state.toJsonObject().toString().toRequestBody(mediaTypeJson)
        val request = Request.Builder()
            .url(url)
            .put(requestBody)
            .build()
            
        try {
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: IOException) {
            Log.e(TAG, "Exception updating room $roomCode", e)
            false
        }
    }

    suspend fun deleteRoom(roomCode: String): Boolean = withContext(Dispatchers.IO) {
        val url = getRoomUrl(roomCode)
        val request = Request.Builder()
            .url(url)
            .delete()
            .build()
            
        try {
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: IOException) {
            Log.e(TAG, "Exception deleting room", e)
            false
        }
    }
}
