package io.github.harishraoyadagiri.openrecipes.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchingTest {
    @Test
    fun matchesPluralsAndQualifiedIngredients() {
        assertTrue(Matching.matches("eggs", "egg"))
        assertTrue(Matching.matches("tomatoes", "tomato"))
        assertTrue(Matching.matches("chicken", "chicken thighs"))
        assertTrue(Matching.matches("chicken thighs", "chicken"))
        assertTrue(Matching.matches("rice", "basmati rice"))
        assertTrue(Matching.matches("Garlic", "garlic clove"))
    }

    @Test
    fun rejectsDifferentProducts() {
        assertFalse(Matching.matches("chicken", "chicken stock"))
        assertFalse(Matching.matches("rice", "rice vinegar"))
        assertFalse(Matching.matches("butter", "peanut butter"))
        assertFalse(Matching.matches("milk", "coconut milk"))
        assertFalse(Matching.matches("onion", "garlic"))
    }

    @Test
    fun scoresHaveAndNeedWithStaples() {
        val recipe = Recipe(
            "1", "Test", "", "", "", "",
            listOf(
                IngredientLine("chicken breast", "2"),
                IngredientLine("salt", "pinch"),
                IngredientLine("coconut milk", "1 can"),
                IngredientLine("red pepper", "1"),
            ),
            null, null,
        )
        val withStaples = Matching.score(recipe, listOf("chicken"), assumeStaples = true)
        assertEquals(listOf("chicken breast", "salt"), withStaples.have.map { it.name })
        assertEquals(listOf("coconut milk", "red pepper"), withStaples.need.map { it.name })
        val without = Matching.score(recipe, listOf("chicken"), assumeStaples = false)
        assertEquals(1, without.owned)
        assertEquals(4, without.total)
    }

    @Test
    fun parsesSharedGroceryText() {
        val shared = """
            My Instacart list
            Bananas, 3 ct · ${'$'}1.29
            2 lb Chicken Thighs
            - Organic Baby Spinach 5 oz
            Eggs x2
            Subtotal ${'$'}23.40
            https://www.instacart.com/store/lists/abc123
        """.trimIndent()
        assertEquals(listOf("bananas", "chicken thighs", "baby spinach", "eggs"), Matching.parseImport(shared))
    }

    @Test
    fun detectsLinkOnlyShares() {
        val text = "Check out my list on Instacart https://www.instacart.com/store/lists/abc123"
        assertTrue(Matching.parseImport(text).isEmpty())
        assertTrue(Matching.looksLikeLinkOnly(text))
    }

    @Test
    fun splitsInstructionsIntoSteps() {
        val steps = Matching.splitSteps("STEP 1\r\nHeat the oil.\r\n\r\nSTEP 2\r\n2. Add the onions and cook.")
        assertEquals(listOf("Heat the oil.", "Add the onions and cook."), steps)
        val paragraph = Matching.splitSteps("Heat oil. Add onion. Fry well. Serve hot.")
        assertEquals(listOf("Heat oil. Add onion.", "Fry well. Serve hot."), paragraph)
    }
}
