/*
 * FakeHomeRepository.kt
 * Module: :core:testing   ·   Work package: WP-11
 *
 * In-memory fake of HomeRepository. Results can be swapped per test; calls are recorded.
 */
package uz.asos.core.testing.repository

import uz.asos.core.common.result.AsosResult
import uz.asos.core.data.repository.HomeRepository
import uz.asos.core.model.home.DailyAnswer
import uz.asos.core.model.home.HomeFeed
import uz.asos.core.testing.data.HomeSampleData

class FakeHomeRepository : HomeRepository {

    var homeResult: AsosResult<HomeFeed> = AsosResult.Success(HomeSampleData.feed)
    var answerResult: AsosResult<DailyAnswer>? = null

    val answeredOptions = mutableListOf<Int>()
    var homeCalls = 0
        private set

    override suspend fun getHome(): AsosResult<HomeFeed> {
        homeCalls++
        return homeResult
    }

    override suspend fun answerDailyQuestion(optionId: Int, seconds: Int): AsosResult<DailyAnswer> {
        answeredOptions += optionId
        return answerResult ?: AsosResult.Success(HomeSampleData.answerFor(optionId))
    }
}
