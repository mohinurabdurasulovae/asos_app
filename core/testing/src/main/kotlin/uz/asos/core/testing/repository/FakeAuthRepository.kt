package uz.asos.core.testing.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import uz.asos.core.data.repository.AuthRepository

class FakeAuthRepository(signedIn: Boolean = false) : AuthRepository {

    private val state = MutableStateFlow(signedIn)

    override val isSignedIn: Flow<Boolean> = state

    var signOutCalls = 0

    override suspend fun signOut() {
        signOutCalls++
        state.value = false
    }

    fun setSignedIn(signedIn: Boolean) {
        state.value = signedIn
    }
}
