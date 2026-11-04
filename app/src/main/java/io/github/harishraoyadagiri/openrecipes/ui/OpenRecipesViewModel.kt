package io.github.harishraoyadagiri.openrecipes.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.harishraoyadagiri.openrecipes.data.Matching
import io.github.harishraoyadagiri.openrecipes.data.Recipe
import io.github.harishraoyadagiri.openrecipes.data.RecipeRepository
import io.github.harishraoyadagiri.openrecipes.data.SavedRecipe
import io.github.harishraoyadagiri.openrecipes.data.Store
import io.github.harishraoyadagiri.openrecipes.data.Suggestion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface RecipesState {
    data object Idle : RecipesState
    data object Loading : RecipesState
    data class Error(val message: String) : RecipesState
    data class Ready(val suggestions: List<Suggestion>) : RecipesState
}

data class DetailState(val id: String, val recipe: Recipe? = null, val error: String? = null)

data class ImportDraft(
    val raw: String = "",
    val items: List<String> = emptyList(),
    val selected: Set<String> = emptySet(),
    val linkOnly: Boolean = false,
)

class OpenRecipesViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)

    var pantry by mutableStateOf(store.loadPantry()); private set
    var saved by mutableStateOf(store.loadSaved()); private set
    var assumeStaples by mutableStateOf(store.loadStaples()); private set
    var recipes by mutableStateOf<RecipesState>(RecipesState.Idle); private set
    var detail by mutableStateOf<DetailState?>(null); private set
    var detailOpen by mutableStateOf(false); private set
    var importDraft by mutableStateOf<ImportDraft?>(null); private set

    private var lastQuery: String? = null
    private var searchJob: Job? = null

    fun addIngredients(raw: String) {
        val incoming = raw.split(',', '\n', ';').map(Matching::cleanName).filter { it.length >= 2 }
        addAll(incoming)
    }

    private fun addAll(items: Collection<String>) {
        val fresh = items.filter { it !in pantry }.distinct()
        if (fresh.isEmpty()) return
        updatePantry(fresh.reversed() + pantry)
    }

    fun remove(item: String) = updatePantry(pantry - item)

    fun clearPantry() = updatePantry(emptyList())

    private fun updatePantry(items: List<String>) {
        pantry = items
        store.savePantry(items)
    }

    fun updateStaples(value: Boolean) {
        assumeStaples = value
        store.saveStaples(value)
    }

    fun findRecipes(force: Boolean = false) {
        if (pantry.isEmpty()) {
            recipes = RecipesState.Idle
            lastQuery = null
            return
        }
        val key = pantry.sorted().joinToString("|") + "#" + assumeStaples
        if (!force && key == lastQuery && recipes !is RecipesState.Error) return
        lastQuery = key
        searchJob?.cancel()
        val snapshot = pantry
        val staples = assumeStaples
        recipes = RecipesState.Loading
        searchJob = viewModelScope.launch {
            recipes = try {
                RecipesState.Ready(RecipeRepository.suggest(snapshot, staples))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RecipesState.Error("OpenRecipes couldn't reach the recipe library. Check your connection and try again.")
            }
        }
    }

    fun openRecipe(id: String) {
        detail = DetailState(id)
        detailOpen = true
        viewModelScope.launch {
            val next = try {
                DetailState(id, recipe = RecipeRepository.recipe(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DetailState(id, error = "This recipe didn't load. Check your connection and try again.")
            }
            if (detail?.id == id) detail = next
        }
    }

    fun closeRecipe() {
        detailOpen = false
    }

    fun isSaved(id: String) = saved.any { it.id == id }

    fun toggleSave(recipe: Recipe) {
        saved = if (isSaved(recipe.id)) {
            saved.filterNot { it.id == recipe.id }
        } else {
            listOf(SavedRecipe(recipe.id, recipe.name, recipe.thumb, recipe.meta)) + saved
        }
        store.saveSaved(saved)
    }

    fun openImport() {
        importDraft = ImportDraft()
    }

    fun receiveShared(text: String) {
        importDraft = draftFrom(text)
    }

    fun readImportText(text: String) {
        importDraft = draftFrom(text)
    }

    private fun draftFrom(text: String): ImportDraft {
        val items = Matching.parseImport(text).filter { it !in pantry }
        return ImportDraft(
            raw = text,
            items = items,
            selected = items.toSet(),
            linkOnly = items.isEmpty() && Matching.looksLikeLinkOnly(text),
        )
    }

    fun toggleImportItem(item: String) {
        val d = importDraft ?: return
        importDraft = d.copy(selected = if (item in d.selected) d.selected - item else d.selected + item)
    }

    fun confirmImport() {
        val d = importDraft ?: return
        addAll(d.items.filter { it in d.selected })
        importDraft = null
    }

    fun dismissImport() {
        importDraft = null
    }
}
