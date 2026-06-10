package com.example.data

import kotlinx.coroutines.flow.Flow

class AffirmationRepository(private val affirmationDao: AffirmationDao) {

    val allAffirmations: Flow<List<Affirmation>> = affirmationDao.getAllAffirmations()
    val enabledAffirmations: Flow<List<Affirmation>> = affirmationDao.getEnabledAffirmations()

    suspend fun insert(affirmation: Affirmation) {
        affirmationDao.insertAffirmation(affirmation)
    }

    suspend fun update(affirmation: Affirmation) {
        affirmationDao.updateAffirmation(affirmation)
    }

    suspend fun delete(affirmation: Affirmation) {
        affirmationDao.deleteAffirmation(affirmation)
    }

    suspend fun ensurePresets() {
        if (affirmationDao.getAffirmationCount() == 0) {
            val presets = listOf(
                Affirmation(
                    text = "من هر روز با اعتماد به نفس و قدرت بیشتری زندگی می‌کنم.",
                    category = "اعتماد به نفس",
                    isPreset = true
                ),
                Affirmation(
                    text = "ذهن من آرام، متمرکز و سرشار از خلاقیت است.",
                    category = "آرامش ذهنی",
                    isPreset = true
                ),
                Affirmation(
                    text = "همه‌روزه حافظه و غنای ذهن من قوی‌تر و مقتدرتر می‌شود.",
                    category = "حافظه و یادگیری",
                    isPreset = true
                ),
                Affirmation(
                    text = "من لایق سلامتی کامل، آرامش عمیق و ثروت فراوان هستم.",
                    category = "ثروت و فراوانی",
                    isPreset = true
                ),
                Affirmation(
                    text = "باورهای همسو با موفقیت به سرعت در تار و پود ذهنم ریشه می‌دوانند.",
                    category = "باورهای تقویت‌کننده",
                    isPreset = true
                ),
                Affirmation(
                    text = "من خالق شادمانی و آرامش محض در تک‌تک لحظات زندگی خود هستم.",
                    category = "آرامش ذهنی",
                    isPreset = true
                ),
                Affirmation(
                    text = "توانمندی‌های درونی من برای غلبه بر هر چالشی نامحدود است.",
                    category = "اعتماد به نفس",
                    isPreset = true
                ),
                Affirmation(
                    text = "هر سلول از جسم من موجی از فرکانس سلامتی و سرزندگی مرتعش می‌کند.",
                    category = "سلامتی",
                    isPreset = true
                ),
                Affirmation(
                    text = "من مغناطیس جذب ایده‌های پولساز و ثروت‌آفرین در کار خود هستم.",
                    category = "ثروت و فراوانی",
                    isPreset = true
                )
            )
            affirmationDao.insertAffirmations(presets)
        }
    }
}
