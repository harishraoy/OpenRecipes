package io.github.harishraoyadagiri.openrecipes.data

import io.github.harishraoyadagiri.openrecipes.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/** TheMealDB API (https://www.themealdb.com/api.php). The key comes from local.properties (mealdb.key), "1" by default. */
object MealDb {
    private val BASE = "https://www.themealdb.com/api/json/v1/${BuildConfig.MEALDB_KEY}/"

    private fun get(path: String): JSONObject {
        val conn = URL(BASE + path).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 15_000
        try {
            if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
            return JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally {
            conn.disconnect()
        }
    }

    private fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key).trim()

    fun filterByIngredient(ingredient: String): List<RecipeSummary> {
        val q = URLEncoder.encode(ingredient.trim().replace(' ', '_'), "UTF-8")
        val meals = get("filter.php?i=$q").optJSONArray("meals") ?: return emptyList()
        return List(meals.length()) { i ->
            val m = meals.getJSONObject(i)
            RecipeSummary(m.str("idMeal"), m.str("strMeal"), m.str("strMealThumb"))
        }
    }

    fun lookup(id: String): Recipe? {
        val m = get("lookup.php?i=${URLEncoder.encode(id, "UTF-8")}").optJSONArray("meals")?.optJSONObject(0)
            ?: return null
        val ingredients = (1..20).mapNotNull { i ->
            val name = m.str("strIngredient$i")
            if (name.isBlank()) null else IngredientLine(name.lowercase(), m.str("strMeasure$i"))
        }.distinctBy { it.name }
        return Recipe(
            id = m.str("idMeal"),
            name = m.str("strMeal"),
            thumb = m.str("strMealThumb"),
            category = m.str("strCategory"),
            area = m.str("strArea"),
            instructions = m.str("strInstructions"),
            ingredients = ingredients,
            source = m.str("strSource").ifBlank { null },
            youtube = m.str("strYoutube").ifBlank { null },
        )
    }
}

object RecipeRepository {
    private val details = ConcurrentHashMap<String, Recipe>()
    private val searches = ConcurrentHashMap<String, List<RecipeSummary>>()
    private val gate = Semaphore(6)

    suspend fun recipe(id: String): Recipe = details[id]
        ?: withContext(Dispatchers.IO) { gate.withPermit { MealDb.lookup(id) } }?.also { details[id] = it }
        ?: throw IOException("Recipe $id not found")

    private suspend fun search(term: String): List<RecipeSummary> {
        searches[term]?.let { return it }
        val words = term.split(" ")
        val candidates = buildList {
            add(term)
            val single = Matching.singular(term)
            if (single != term) add(single) else { add(term + "s"); add(term + "es") }
            if (words.size > 1) { add(words.last()); add(words.first()) }
        }.distinct()
        for (candidate in candidates) {
            val found = withContext(Dispatchers.IO) { gate.withPermit { MealDb.filterByIngredient(candidate) } }
            if (found.isNotEmpty()) return found.also { searches[term] = it }
        }
        return emptyList<RecipeSummary>().also { searches[term] = it }
    }

    suspend fun suggest(pantry: List<String>, assumeStaples: Boolean): List<Suggestion> = coroutineScope {
        val results = pantry.take(12).map { term -> async { attempt { search(term) } } }.awaitAll()
        if (results.all { it == null }) throw IOException("Recipe library unreachable")
        val hits = HashMap<String, Int>()
        results.filterNotNull().flatten().forEach { hits[it.id] = (hits[it.id] ?: 0) + 1 }
        val ids = hits.entries.sortedByDescending { it.value }.take(30).map { it.key }
        ids.map { id -> async { attempt { recipe(id) } } }.awaitAll()
            .filterNotNull()
            .map { Matching.score(it, pantry, assumeStaples) }
            .sortedWith(compareByDescending<Suggestion> { it.ratio }.thenByDescending { it.owned }.thenBy { it.total })
    }

    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
