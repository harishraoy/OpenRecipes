package io.github.harishraoyadagiri.openrecipes.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("openrecipes", Context.MODE_PRIVATE)

    fun loadPantry(): List<String> = runCatching {
        val a = JSONArray(prefs.getString("pantry", "[]"))
        List(a.length()) { a.getString(it) }
    }.getOrDefault(emptyList())

    fun savePantry(items: List<String>) {
        prefs.edit().putString("pantry", JSONArray(items).toString()).apply()
    }

    fun loadSaved(): List<SavedRecipe> = runCatching {
        val a = JSONArray(prefs.getString("saved", "[]"))
        List(a.length()) {
            val o = a.getJSONObject(it)
            SavedRecipe(o.getString("id"), o.getString("name"), o.optString("thumb"), o.optString("meta"))
        }
    }.getOrDefault(emptyList())

    fun saveSaved(items: List<SavedRecipe>) {
        val a = JSONArray()
        items.forEach {
            a.put(JSONObject().put("id", it.id).put("name", it.name).put("thumb", it.thumb).put("meta", it.meta))
        }
        prefs.edit().putString("saved", a.toString()).apply()
    }

    fun loadStaples(): Boolean = prefs.getBoolean("staples", true)

    fun saveStaples(value: Boolean) {
        prefs.edit().putBoolean("staples", value).apply()
    }
}
