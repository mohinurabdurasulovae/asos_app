/*
 * DefaultHomeRepository.kt
 * Module: :core:data   ·   Work package: WP-11
 *
 * HomeRepository backed by HomeApi.
 */
package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.mapper.asModel
import uz.asos.core.data.repository.HomeRepository
import uz.asos.core.model.home.DailyAnswer
import uz.asos.core.model.home.HomeFeed
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.HomeApi
import uz.asos.core.network.dto.HomeDailyAnswerRequestDto
import javax.inject.Inject

internal class DefaultHomeRepository @Inject constructor(
    private val homeApi: HomeApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : HomeRepository {

    override suspend fun getHome(): AsosResult<HomeFeed> = withContext(ioDispatcher) {
        apiCaller.call { homeApi.getHome() }.mapSuccess { it.asModel() }
    }

    override suspend fun answerDailyQuestion(optionId: Int, seconds: Int): AsosResult<DailyAnswer> =
        withContext(ioDispatcher) {
            apiCaller.call {
                homeApi.answerDailyQuestion(HomeDailyAnswerRequestDto(optionId = optionId, seconds = seconds.coerceIn(0, 3600)))
            }.mapSuccess { it.asModel() }
        }
}
