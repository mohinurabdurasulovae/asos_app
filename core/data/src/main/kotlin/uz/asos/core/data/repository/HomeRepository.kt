/*
 * HomeRepository.kt
 * Module: :core:data   ·   Work package: WP-11
 *
 * Bosh sahifa data. Feature ViewModels depend on this interface only.
 */
package uz.asos.core.data.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.home.DailyAnswer
import uz.asos.core.model.home.HomeFeed

interface HomeRepository {

    /** GET /v1/home. Works for guests too (no user / continue). */
    suspend fun getHome(): AsosResult<HomeFeed>

    /** POST /v1/daily-question/answer (token required). [seconds] = time taken. */
    suspend fun answerDailyQuestion(optionId: Int, seconds: Int): AsosResult<DailyAnswer>
}
