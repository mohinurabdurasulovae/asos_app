package uz.asos.feature.cases.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.common.result.AsosErrorCode
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.result.mapSuccess
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.CasesApi
import uz.asos.core.network.dto.CaseCheckBodyDto
import uz.asos.core.network.dto.CaseDraftBodyDto
import uz.asos.feature.cases.data.model.CaseItem
import uz.asos.feature.cases.data.model.CaseProgress
import uz.asos.feature.cases.data.model.CaseStatus
import uz.asos.feature.cases.data.model.CaseTopic
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kazuslar serverdan olinadi. Ro'yxat va ochilgan kazuslar xotirada saqlanadi,
 * chunki ekranlar bir xil kazusga bir necha marta murojaat qiladi.
 */
@Singleton
internal class ApiCasesRepository @Inject constructor(
    private val casesApi: CasesApi,
    private val bookmarkRepository: BookmarkRepository,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : CasesRepository {

    private val cases = MutableStateFlow<List<CaseItem>>(emptyList())
    private val topics = MutableStateFlow<List<CaseTopic>>(emptyList())
    private val progress = MutableStateFlow<Map<Int, CaseProgress>>(emptyMap())

    /** Server kazusni raqami yoki slug bo'yicha beradi; bizda esa id bor. */
    private val keys = mutableMapOf<Int, String>()

    override suspend fun getCases(): AsosResult<List<CaseItem>> = withContext(ioDispatcher) {
        apiCaller.call { casesApi.getCases() }.mapSuccess { response ->
            val items = response.items.map { it.asCaseItem() }
            response.items.forEach { keys[it.id] = it.slug.ifBlank { it.number.toString() } }
            cases.value = items
            topics.value = response.categories.map { it.asTopic() }
            progress.update { stored ->
                /* Serverdagi holat asosiy; lekin ochilgan kazusning mahalliy
                 * qoralamasi bo'lsa, uni yo'qotmaymiz. */
                items.associate { item ->
                    item.id to (stored[item.id] ?: CaseProgress(status = item.initialStatus))
                }
            }
            items
        }
    }

    override suspend fun getCase(id: Int): AsosResult<CaseItem> = withContext(ioDispatcher) {
        val key = keyOf(id) ?: return@withContext notFound()
        apiCaller.call { casesApi.getCase(key) }.mapSuccess { response ->
            val previous = cases.value.firstOrNull { it.id == id }
            val item = response.case.asCaseItem(previous)
            keys[item.id] = item.number.toString()
            cases.update { all -> all.map { if (it.id == item.id) item else it } }
            progress.update { all ->
                val stored = all[id]
                val fromServer = response.case.asProgress()
                all + (id to (if (stored?.isSubmitted == true) stored else fromServer))
            }
            item
        }
    }

    override fun observeTopics(): Flow<List<CaseTopic>> = topics.asStateFlow()

    override fun observeProgress(): Flow<Map<Int, CaseProgress>> = progress.asStateFlow()

    override suspend fun saveDraft(id: Int, selectedArticles: Set<Int>, solution: String) {
        edit(id) { current ->
            current.copy(
                selectedArticles = selectedArticles,
                userSolution = solution,
                status = when {
                    current.isSubmitted -> current.status
                    selectedArticles.isNotEmpty() || solution.isNotBlank() -> CaseStatus.JARAYONDA
                    else -> CaseStatus.YANGI
                },
            )
        }
        val key = keyOf(id) ?: return
        withContext(ioDispatcher) {
            /* Qoralama fon rejimida saqlanadi: xato bo'lsa ham ekran to'xtamaydi. */
            apiCaller.call {
                casesApi.saveDraft(
                    key = key,
                    body = CaseDraftBodyDto(
                        step = if (solution.isNotBlank()) STEP_SOLUTION else STEP_ARTICLE,
                        selected = selectedArticles.sorted(),
                        solution = solution,
                    ),
                )
            }
        }
    }

    override suspend fun checkSolution(id: Int): AsosResult<CaseProgress> = withContext(ioDispatcher) {
        val key = keyOf(id) ?: return@withContext notFound()
        val current = progress.value[id] ?: CaseProgress()
        apiCaller.call {
            casesApi.check(
                key = key,
                body = CaseCheckBodyDto(
                    selected = current.selectedArticles.sorted(),
                    solution = current.userSolution,
                ),
            )
        }.mapSuccess { result ->
            /* Tekshiruvdan keyin to'g'ri javoblar va huquqshunos izohi ochiladi. */
            cases.update { all ->
                all.map { item ->
                    if (item.id != id) {
                        item
                    } else {
                        item.copy(
                            correctArticleNumbers = result.correct.toSet(),
                            lawyerComment = result.commentary.asLawyerComment() ?: item.lawyerComment,
                        )
                    }
                }
            }
            edit(id) { stored ->
                stored.copy(
                    isSubmitted = true,
                    isCorrect = result.isPerfect,
                    status = if (result.isPerfect) CaseStatus.YECHILGAN else CaseStatus.JARAYONDA,
                )
            }
        }
    }

    override suspend fun resetSolution(id: Int) {
        edit(id) { current ->
            current.copy(
                selectedArticles = emptySet(),
                userSolution = "",
                isSubmitted = false,
                isCorrect = false,
                status = CaseStatus.JARAYONDA,
            )
        }
        val key = keyOf(id) ?: return
        withContext(ioDispatcher) { apiCaller.call { casesApi.reset(key) } }
    }

    override suspend fun toggleBookmark(id: Int) {
        val wasSaved = progress.value[id]?.isBookmarked == true
        edit(id) { current -> current.copy(isBookmarked = !wasSaved) }

        val number = cases.value.firstOrNull { it.id == id }?.number ?: return
        val result = if (wasSaved) {
            bookmarkRepository.remove(BookmarkType.CASE, id)
        } else {
            bookmarkRepository.saveCase(number)
        }
        /* Server rad etsa, belgini qaytaramiz. */
        if (result is AsosResult.Error) edit(id) { current -> current.copy(isBookmarked = wasSaved) }
    }

    private suspend fun keyOf(id: Int): String? {
        keys[id]?.let { return it }
        if (cases.value.isEmpty()) getCases()
        return keys[id]
    }

    private fun notFound(): AsosResult.Error =
        AsosResult.Error(message = CASE_NOT_FOUND, code = AsosErrorCode.NOT_FOUND)

    private fun edit(id: Int, transform: (CaseProgress) -> CaseProgress): CaseProgress {
        var result = CaseProgress()
        progress.update { all ->
            result = transform(all[id] ?: CaseProgress())
            all + (id to result)
        }
        return result
    }

    private companion object {
        const val STEP_ARTICLE = 2
        const val STEP_SOLUTION = 3
        const val CASE_NOT_FOUND = "Kazus topilmadi"
    }
}
