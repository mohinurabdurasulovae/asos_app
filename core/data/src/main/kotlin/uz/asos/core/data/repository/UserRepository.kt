package uz.asos.core.data.repository

import kotlinx.coroutines.flow.Flow
import uz.asos.core.common.result.AsosResult
import uz.asos.core.model.user.ProfileOverview
import uz.asos.core.model.user.ReaderTextSize

interface UserRepository {

    /** Text size of the official text in the Modda reader. */
    val readerTextSize: Flow<ReaderTextSize>

    suspend fun setReaderTextSize(size: ReaderTextSize)

    // ------------------------------------------------------------------ WP-11

    /** GET /v1/me/profile (token required): the whole Profil screen. */
    suspend fun getProfile(): AsosResult<ProfileOverview>

    /** PATCH /v1/me { notifyDaily } — "Kunlik eslatmalar". */
    suspend fun setDailyReminders(enabled: Boolean): AsosResult<Unit>
}
