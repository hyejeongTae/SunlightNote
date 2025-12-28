/**
 * dailyLogConverter.js
 * Backend DTO <-> Frontend State Conversion Adapter
 *
 * - Backend DailyLogResponseDto includes: meals: List<DailyMealDto>
 * - DailyMealDto includes: mealType, imageUrl, foods: List<DailyMealFoodDto>
 * - DailyMealFoodDto includes: customMeal, mealId, meal(MealDto), carbs/pro/fat
 */

// mealType 정규화: "BREAKFAST" / "breakfast" / "Breakfast" -> "breakfast"
const normalizeMealType = (mealType) => {
    if (!mealType) return null
    const t = String(mealType).toLowerCase()
    if (t === 'breakfast' || t === 'lunch' || t === 'dinner' || t === 'snack') return t
    return null
}

// 감정 정규화: "HAPPY" -> "happy"
const normalizeMood = (emotion) => {
    if (!emotion) return null
    const v = String(emotion).toLowerCase()
    if (v === 'happy' || v === 'neutral' || v === 'sad') return v
    return v
}

const parseTempNumber = (temp) => {
    if (temp == null) return null
    if (typeof temp === 'number') return Number.isFinite(temp) ? temp : null
    const n = Number(String(temp).replace('°', '').trim())
    return Number.isFinite(n) ? n : null
}

// 프론트 food 표시용: name/amount 최소 보장
const toFrontendFood = (foodDto) => {
    // 백엔드: customMeal 우선, 없으면 meal.name
    const name =
        foodDto?.customMeal ??
        foodDto?.meal?.name ??
        'Unknown'

    // 프론트에서 amount를 표시하니까 없으면 null로 두는 게 더 안전(임의 100 고정)
    const amount = foodDto?.amount ?? null

    return {
        // 프론트에서 필요하면 id, mealId, 영양소도 쓸 수 있게 보관
        id: foodDto?.id ?? null,
        mealId: foodDto?.mealId ?? foodDto?.meal?.id ?? null,
        customMeal: foodDto?.customMeal ?? null,

        carbs: foodDto?.carbs ?? foodDto?.meal?.carbs ?? null,
        pro: foodDto?.pro ?? foodDto?.meal?.pro ?? null,
        fat: foodDto?.fat ?? foodDto?.meal?.fat ?? null,

        meal: foodDto?.meal ?? null,

        // 프론트 표시용
        name,
        amount
    }
}

/**
 * Backend DailyLogResponseDto -> Frontend State
 */
export const convertBackendToFrontend = (dto) => {
    if (!dto) return null

    const mealsMap = {
        breakfast: { foods: [], image: null },
        lunch: { foods: [], image: null },
        dinner: { foods: [], image: null },
        snack: { foods: [], image: null }
    }

    if (Array.isArray(dto.meals)) {
        dto.meals.forEach((mealDto) => {
            const type = normalizeMealType(mealDto?.mealType)
            if (!type) return

            // 백엔드 DailyMealDto는 imageUrl을 제공 ("/uploads/dailymeal/xxx.jpg")
            mealsMap[type].image = mealDto?.imageUrl ?? null

            if (Array.isArray(mealDto?.foods)) {
                mealsMap[type].foods = mealDto.foods.map(toFrontendFood)
            }
        })
    }

    return {
        id: dto.id ?? null,
        userId: dto.userId ?? null,
        date: dto.date ?? null,

        mood: normalizeMood(dto.emotion),
        sleepHours: dto.sleepMinutes != null ? Math.round(dto.sleepMinutes / 60) : 0,
        waterCount: dto.waterIntakeCup ?? 0,
        walkTime: dto.totalWalkMinutes != null ? dto.totalWalkMinutes * 60 : 0,

        dailyComment: dto.comment ?? '',

        // 프론트 weather 구조에 맞춤
        weather: {
            icon: dto.weatherIcon ?? '☀️',
            temp: dto.weatherTemp != null ? `${dto.weatherTemp}°` : ''
        },

        // meals
        meals: mealsMap,

        // 참고용(필요 없으면 제거 가능)
        commentShort: dto.commentShort ?? '',
        dailySummary: dto.dailySummary ?? '',
        dailyAnalysis: dto.dailyAnalysis ?? false
    }
}

/**
 * Frontend State -> Backend Request Shape
 *
 * 주의:
 * - 현재 백엔드에 "DailyLog 생성 Request DTO"가 따로 없어서,
 *   일단 DailyMealDto / DailyMealFoodDto 필드를 참고해 "합리적인 요청 형태"로 만든 것.
 * - 이미지 업로드는 일반적으로 multipart/form-data로 분리하므로 여기서는 imagePath/imageUrl을 보내지 않는 쪽이 안전.
 */
export const convertFrontendToBackend = (frontendData) => {
    if (!frontendData) return null

    const meals = frontendData.meals ?? {}
    const mealsList = []

    Object.keys(meals).forEach((typeKey) => {
        const type = normalizeMealType(typeKey)
        if (!type) return

        const mealData = meals[typeKey] ?? {}
        const foods = Array.isArray(mealData.foods) ? mealData.foods : []
        const hasFoods = foods.length > 0
        const hasImage = !!mealData.image

        // 음식/이미지 둘 다 없으면 굳이 보내지 않음
        if (!hasFoods && !hasImage) return

        mealsList.push({
            mealType: type.toUpperCase(), // 백엔드가 문자열이긴 하지만 관례상 enum처럼 올 가능성 반영
            // imagePath/imageUrl은 업로드 방식 확정 전이라 제외(보내도 서버가 무시/에러 가능)
            foods: foods
                .map((food) => toBackendFood(food))
                .filter((x) => x != null)
        })
    })

    return {
        date: frontendData.date,
        emotion: frontendData.mood, // 백엔드가 "HAPPY"를 요구하면: String(frontendData.mood).toUpperCase()로 변경
        sleepMinutes: (frontendData.sleepHours ?? 0) * 60,
        waterIntakeCup: frontendData.waterCount ?? 0,
        totalWalkMinutes: Math.floor((frontendData.walkTime ?? 0) / 60),
        comment: frontendData.dailyComment ?? '',

        // weather flatten
        weatherIcon: frontendData.weather?.icon ?? null,
        weatherTemp: parseTempNumber(frontendData.weather?.temp),

        meals: mealsList
    }
}

// 프론트 food -> 백엔드 DailyMealFoodDto 유사 구조
// 우선순위:
// 1) mealId가 있으면 mealId로(표준 식품 선택)
// 2) 없으면 customMeal로(직접 입력)
const toBackendFood = (food) => {
    if (food == null) return null

    // 문자열이면 customMeal
    if (typeof food === 'string') {
        const v = food.trim()
        return v ? { customMeal: v } : null
    }

    // 객체면 mealId / customMeal 판단
    const mealId = food.mealId ?? food.meal?.id ?? null
    const name = (food.name ?? food.customMeal ?? '').trim()

    if (mealId != null) {
        return { mealId: mealId }
    }

    if (name) {
        return { customMeal: name }
    }

    return null
}
