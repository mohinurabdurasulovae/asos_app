/*
 * FakeUserRepository.kt
 * Module: :core:testing   ·   Work package: WP-02
 *
 * In-memory fake of UserRepository.
 */
package uz.asos.core.testing.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import uz.asos.core.data.repository.UserRepository
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.ProfileOverview
import uz.asos.core.model.user.ReaderTextSize
import uz.asos.core.testing.data.ProfileSampleData

class FakeUserRepository : UserRepository {

    private val textSize = MutableStateFlow(ReaderTextSize.MEDIUM)

    override val readerTextSize: Flow<ReaderTextSize> = textSize

    override suspend fun setReaderTextSize(size: ReaderTextSize) {
        textSize.value = size
    }

    // ------------------------------------------------------------------ WP-11

    var profileResult: AsosResult<ProfileOverview> = AsosResult.Success(ProfileSampleData.profile)
    var remindersResult: AsosResult<Unit> = AsosResult.Success(Unit)
    val reminderCalls = mutableListOf<Boolean>()
    var profileCalls = 0
        private set

    override suspend fun getProfile(): AsosResult<ProfileOverview> {
        profileCalls++
        return profileResult
    }

    override suspend fun setDailyReminders(enabled: Boolean): AsosResult<Unit> {
        reminderCalls += enabled
        return remindersResult
    }
}
