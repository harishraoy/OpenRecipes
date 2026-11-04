package io.github.harishraoyadagiri.openrecipes.data

data class IngredientLine(val name: String, val measure: String)

data class RecipeSummary(val id: String, val name: String, val thumb: String)

data class Recipe(
    val id: String,
    val name: String,
    val thumb: String,
    val category: String,
    val area: String,
    val instructions: String,
    val ingredients: List<IngredientLine>,
    val source: String?,
    val youtube: String?,
) {
    val meta: String
        get() = listOf(area, category).filter { it.isNotBlank() && it != "Unknown" }.joinToString(" · ")
}

data class Suggestion(
    val recipe: Recipe,
    val have: List<IngredientLine>,
    val need: List<IngredientLine>,
) {
    val owned: Int get() = have.size
    val total: Int get() = have.size + need.size
    val ratio: Double get() = if (total == 0) 0.0 else owned.toDouble() / total
}

data class SavedRecipe(val id: String, val name: String, val thumb: String, val meta: String)
