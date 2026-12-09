package com.cinemo.app.data

import android.content.Context
import com.cinemo.app.data.tmdb.TmdbMedia
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Small on-device library; no account or cloud sync is required. */
object LibraryStore {
    private const val PREFS = "cinemo_library_v1"
    private const val WATCHLIST = "watchlist"
    private const val HISTORY = "history"
    private val gson = Gson()
    private val listType = object : TypeToken<List<TmdbMedia>>() {}.type

    private fun read(context: Context, key: String): MutableList<TmdbMedia> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, null)
            ?: return mutableListOf()
        return try { gson.fromJson<List<TmdbMedia>>(raw, listType)?.toMutableList() ?: mutableListOf() }
        catch (_: Exception) { mutableListOf() }
    }

    private fun write(context: Context, key: String, items: List<TmdbMedia>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(key, gson.toJson(items)).apply()
    }

    fun watchlist(context: Context): List<TmdbMedia> = read(context, WATCHLIST)
    fun history(context: Context): List<TmdbMedia> = read(context, HISTORY)

    fun isSaved(context: Context, media: TmdbMedia): Boolean =
        watchlist(context).any { it.id == media.id && typeOf(it) == typeOf(media) }

    fun toggleWatchlist(context: Context, media: TmdbMedia): Boolean {
        val items = read(context, WATCHLIST)
        val exists = items.any { it.id == media.id && typeOf(it) == typeOf(media) }
        if (exists) items.removeAll { it.id == media.id && typeOf(it) == typeOf(media) }
        else items.add(0, media)
        write(context, WATCHLIST, items)
        return !exists
    }

    fun addHistory(context: Context, media: TmdbMedia) {
        val items = read(context, HISTORY)
        items.removeAll { it.id == media.id && typeOf(it) == typeOf(media) }
        items.add(0, media)
        write(context, HISTORY, items.take(100))
    }

    private fun typeOf(media: TmdbMedia) = media.media_type ?: if (media.title != null) "movie" else "tv"
}
