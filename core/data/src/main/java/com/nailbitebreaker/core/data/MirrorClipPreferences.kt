package com.nailbitebreaker.core.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages persistent storage for recorded affirmation clips in the Mirror screen.
 */
object MirrorClipPreferences {
    private const val PREF_NAME = "mirror_clips_prefs"
    private const val KEY_CLIPS = "saved_clips"

    data class MirrorClip(
        val id: String,
        val uriString: String,
        val affirmationText: String,
        val timestamp: Long = System.currentTimeMillis()
    ) {
        val formattedDate: String
            get() {
                val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
                return sdf.format(Date(timestamp))
            }
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getSavedClips(context: Context): List<MirrorClip> {
        val prefs = getPrefs(context)
        val jsonString = prefs.getString(KEY_CLIPS, "[]") ?: "[]"
        val clips = mutableListOf<MirrorClip>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optString("id", System.currentTimeMillis().toString())
                val uriString = obj.optString("uriString", "")
                val affirmationText = obj.optString("affirmationText", "")
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                if (uriString.isNotEmpty()) {
                    clips.add(MirrorClip(id, uriString, affirmationText, timestamp))
                }
            }
        } catch (_: Exception) {}
        return clips.sortedByDescending { it.timestamp }
    }

    fun saveClip(context: Context, uriString: String, affirmationText: String): List<MirrorClip> {
        val clips = getSavedClips(context).toMutableList()
        val newClip = MirrorClip(
            id = System.currentTimeMillis().toString(),
            uriString = uriString,
            affirmationText = affirmationText,
            timestamp = System.currentTimeMillis()
        )
        clips.add(0, newClip)

        val jsonArray = JSONArray()
        for (clip in clips) {
            val obj = JSONObject().apply {
                put("id", clip.id)
                put("uriString", clip.uriString)
                put("affirmationText", clip.affirmationText)
                put("timestamp", clip.timestamp)
            }
            jsonArray.put(obj)
        }

        getPrefs(context).edit().putString(KEY_CLIPS, jsonArray.toString()).apply()
        return clips
    }

    fun deleteClip(context: Context, id: String): List<MirrorClip> {
        val clips = getSavedClips(context).filter { it.id != id }
        val jsonArray = JSONArray()
        for (clip in clips) {
            val obj = JSONObject().apply {
                put("id", clip.id)
                put("uriString", clip.uriString)
                put("affirmationText", clip.affirmationText)
                put("timestamp", clip.timestamp)
            }
            jsonArray.put(obj)
        }
        getPrefs(context).edit().putString(KEY_CLIPS, jsonArray.toString()).apply()
        return clips
    }
}
