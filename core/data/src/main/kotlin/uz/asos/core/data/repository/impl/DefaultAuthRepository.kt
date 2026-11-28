package uz.asos.core.data.repository.impl

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import uz.asos.core.common.dispatcher.AsosDispatchers
import uz.asos.core.common.dispatcher.Dispatcher
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.datastore.TokenStore
import uz.asos.core.network.ApiCaller
import uz.asos.core.network.api.UserApi
import javax.inject.Inject

internal class DefaultAuthRepository @Inject constructor(
    private val tokenStore: TokenStore,
    private val userApi: UserApi,
    private val apiCaller: ApiCaller,
    @Dispatcher(AsosDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : AuthRepository {

    override val isSignedIn: Flow<Boolean> = tokenStore.isSignedIn.distinctUntilChanged()

    override suspend fun signOut() {
        withContext(ioDispatcher) {
            /* Server javob bermasa ham qurilmadan chiqamiz. */
            apiCaller.call { userApi.logout() }
            tokenStore.clear()
        }
    }
}
