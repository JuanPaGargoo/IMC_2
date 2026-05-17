package com.example.imc_2.data

object Repository {
    private const val EXERCISES_URL =
        "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/dist/exercises.json"
    private const val EXERCISE_IMG_BASE =
        "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"

    private var exerciseCache: List<FreeExercise>? = null

    suspend fun fetchAllExercises(): List<FreeExercise> {
        exerciseCache?.let { return it }
        val data = ApiClient.exercises.all(EXERCISES_URL)
        exerciseCache = data
        return data
    }

    fun exerciseImageUrl(ex: FreeExercise): String? =
        ex.images.firstOrNull()?.let { "$EXERCISE_IMG_BASE/$it" }

    fun exerciseCategories(): List<String> = listOf(
        "Strength", "Cardio", "Stretching", "Plyometrics",
        "Powerlifting", "Olympic Weightlifting", "Strongman",
    )

    fun exerciseLevels(): List<String> = listOf("beginner", "intermediate", "expert")

    fun filterExercises(
        all: List<FreeExercise>,
        category: String?,
        level: String?,
        search: String?,
    ): List<FreeExercise> = all.filter { ex ->
        if (!category.isNullOrBlank() && !ex.category.equals(category, ignoreCase = true)) return@filter false
        if (!level.isNullOrBlank() && ex.level != level) return@filter false
        if (!search.isNullOrBlank()) {
            val q = search.lowercase()
            return@filter ex.name.lowercase().contains(q) ||
                ex.primaryMuscles.any { it.lowercase().contains(q) } ||
                (ex.equipment ?: "").lowercase().contains(q)
        }
        true
    }

    suspend fun mealCategories(): List<MealCategory> =
        ApiClient.meals.categories().categories.orEmpty()

    suspend fun mealsByCategory(category: String): List<Meal> =
        ApiClient.meals.byCategory(category).meals.orEmpty()

    suspend fun mealDetails(id: String): Meal? =
        ApiClient.meals.lookup(id).meals?.firstOrNull()

    private val esToEn = mapOf(
        "manzana" to "apple", "pera" to "pear", "naranja" to "orange",
        "plátano" to "banana", "platano" to "banana", "uva" to "grape",
        "fresa" to "strawberry", "sandía" to "watermelon", "sandia" to "watermelon",
        "piña" to "pineapple", "pina" to "pineapple", "mango" to "mango",
        "kiwi" to "kiwi", "aguacate" to "avocado",
        "pollo" to "chicken", "res" to "beef", "carne" to "beef", "cerdo" to "pork",
        "jamón" to "ham", "jamon" to "ham", "atún" to "tuna", "atun" to "tuna",
        "salmon" to "salmon", "salmón" to "salmon",
        "camarón" to "shrimp", "camaron" to "shrimp",
        "huevo" to "egg", "huevos" to "eggs",
        "leche" to "milk", "queso" to "cheese", "yogur" to "yogurt", "mantequilla" to "butter",
        "arroz" to "rice", "avena" to "oats", "pan" to "bread", "pasta" to "pasta",
        "trigo" to "wheat", "maíz" to "corn", "maiz" to "corn",
        "brócoli" to "broccoli", "brocoli" to "broccoli",
        "zanahoria" to "carrot", "tomate" to "tomato",
        "espinaca" to "spinach", "lechuga" to "lettuce", "pepino" to "cucumber",
        "cebolla" to "onion", "ajo" to "garlic",
        "papa" to "potato", "patata" to "potato", "camote" to "sweet potato",
        "almendra" to "almond", "nuez" to "walnut",
        "maní" to "peanut", "mani" to "peanut",
        "chía" to "chia", "chia" to "chia",
        "aceite" to "oil", "azúcar" to "sugar", "azucar" to "sugar",
        "miel" to "honey", "sal" to "salt",
    )

    fun translateFoodQuery(q: String): String =
        esToEn[q.lowercase().trim()] ?: q

    suspend fun searchFood(query: String): List<FoodProduct> {
        val res = ApiClient.usda.search(query)
        return res.foods.orEmpty()
            .filter { !it.description.isNullOrBlank() && !it.foodNutrients.isNullOrEmpty() }
            .map { f ->
                val nutrients = f.foodNutrients.orEmpty()
                FoodProduct(
                    id = f.fdcId.toString(),
                    productName = f.description.orEmpty(),
                    brands = f.brandOwner ?: f.brandName,
                    dataType = f.dataType,
                    kcal = pickNutrient(nutrients, "energy"),
                    protein = pickNutrient(nutrients, "protein"),
                    carbs = pickNutrient(nutrients, "carbohydrate"),
                    fat = pickNutrient(nutrients, "total lipid", "fat"),
                    fiber = pickNutrient(nutrients, "fiber"),
                    sugar = pickNutrient(nutrients, "sugars"),
                )
            }
    }

    private fun pickNutrient(list: List<USDANutrient>, vararg keywords: String): Double? {
        val match = list.firstOrNull { n ->
            val name = n.nutrientName?.lowercase().orEmpty()
            keywords.any { kw -> name.contains(kw.lowercase()) }
        }
        val v = match?.value ?: return null
        return Math.round(v * 10.0) / 10.0
    }

    suspend fun dailyQuotes(): List<Quote> = ApiClient.quotes.today()
    suspend fun randomQuotes(): List<Quote> = ApiClient.quotes.random()
}
