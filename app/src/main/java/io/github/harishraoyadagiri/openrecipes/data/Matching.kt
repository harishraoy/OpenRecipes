package io.github.harishraoyadagiri.openrecipes.data

object Matching {
    private val NON_LETTER = Regex("[^a-z' -]")
    private val SPACES = Regex("\\s+")
    private val URL = Regex("https?://\\S+|www\\.\\S+")
    private val STOP_LINE = Regex(
        "\\b(instacart|cart|list|subtotal|total|checkout|delivery|shared|check out|items?|order|receipt|tax|fee|savings|coupon)\\b"
    )
    private val PRICE = Regex("\\$\\s*\\d+(?:[.,]\\d{1,2})?")
    private val QTY = Regex(
        "\\b\\d+(?:[.,/]\\d+)?\\s*(?:x|ct|count|pk|packs?|lbs?|oz|fl oz|g|kg|ml|l|gal|each|ea|dozen|bunch(?:es)?|bags?|cans?|jars?|bottles?|box(?:es)?)?\\b"
    )
    private val TIMES = Regex("\\bx\\s*\\d+\\b")
    private val BULLET = Regex("^\\s*[-*+]\\s*")
    private val SPLIT = Regex("[\\n\\r,;•·|\\t]+")
    private val NOISE_WORDS = setOf("organic", "fresh", "large", "small", "medium", "whole", "raw", "approx", "approximately", "x")

    // An ingredient that adds one of these words to a pantry item is a different product (rice → rice vinegar).
    private val BLOCKERS = setOf(
        "stock", "broth", "powder", "sauce", "paste", "extract", "cube", "essence", "vinegar",
        "coconut", "almond", "soy", "oat", "peanut", "flour", "noodle", "wine", "syrup", "jam",
    )
    private val STAPLES = listOf(
        "salt", "sea salt", "pepper", "black pepper", "water", "cold water", "hot water", "ice",
        "oil", "olive oil", "vegetable oil", "sunflower oil",
    )
    private val stapleSets by lazy { STAPLES.map { normalize(it).toSet() } }

    fun cleanName(raw: String): String =
        raw.lowercase().replace(NON_LETTER, " ").replace(SPACES, " ").trim().trim('-', '\'', ' ')

    fun singular(word: String): String = when {
        word.length > 4 && word.endsWith("ies") -> word.dropLast(3) + "y"
        word.length > 4 && (word.endsWith("oes") || word.endsWith("ches") || word.endsWith("shes") ||
            word.endsWith("xes") || word.endsWith("sses")) -> word.dropLast(2)
        word.length > 3 && word.endsWith("s") && !word.endsWith("ss") && !word.endsWith("us") -> word.dropLast(1)
        else -> word
    }

    fun normalize(s: String): List<String> =
        cleanName(s).split(" ").filter { it.isNotBlank() }.map(::singular)

    fun matches(pantryItem: String, ingredient: String): Boolean {
        val p = normalize(pantryItem).toSet()
        val i = normalize(ingredient).toSet()
        if (p.isEmpty() || i.isEmpty()) return false
        if (p == i) return true
        if (i.containsAll(p)) return (i - p).none { it in BLOCKERS }
        return p.containsAll(i)
    }

    fun isStaple(ingredient: String): Boolean = normalize(ingredient).toSet() in stapleSets

    fun score(recipe: Recipe, pantry: List<String>, assumeStaples: Boolean): Suggestion {
        val (have, need) = recipe.ingredients.partition { line ->
            pantry.any { matches(it, line.name) } || (assumeStaples && isStaple(line.name))
        }
        return Suggestion(recipe, have, need)
    }

    fun parseImport(text: String): List<String> {
        val out = LinkedHashSet<String>()
        for (raw in text.split(SPLIT)) {
            var line = raw.lowercase().replace(URL, " ")
            if (line.isBlank() || STOP_LINE.containsMatchIn(line)) continue
            line = line.replace(PRICE, " ").replace(TIMES, " ").replace(QTY, " ").replace(BULLET, " ")
            val words = cleanName(line).split(" ").filter { it.isNotBlank() && it !in NOISE_WORDS }
            val name = words.joinToString(" ")
            if (name.length in 2..40 && words.size <= 5) out += name
        }
        return out.take(60)
    }

    fun looksLikeLinkOnly(text: String): Boolean = URL.containsMatchIn(text.lowercase())

    private val STEP_HEADER = Regex("^(step\\s*\\d+[:.]?|\\d+[.)]?)$", RegexOption.IGNORE_CASE)
    private val STEP_PREFIX = Regex("^(step\\s*\\d+\\s*[:.\\-]?\\s*|\\d+[.)]\\s+)", RegexOption.IGNORE_CASE)
    private val SENTENCE = Regex("(?<=[.!?])\\s+")

    fun splitSteps(instructions: String): List<String> {
        val lines = instructions.replace("\r", "\n").split("\n")
            .map { it.trim() }
            .filter { it.isNotBlank() && !STEP_HEADER.matches(it) }
            .map { it.replace(STEP_PREFIX, "").trim() }
            .filter { it.isNotBlank() }
        if (lines.size >= 2) return lines
        val text = lines.firstOrNull() ?: return emptyList()
        return text.split(SENTENCE).filter { it.isNotBlank() }.chunked(2).map { it.joinToString(" ") }
    }
}
