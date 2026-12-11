// Opens and manages the protected organization live location feed for staff and admin accounts.
package com.olive.app.ui.users.shared.organization

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.olive.app.data.account.AccountRole
import com.olive.app.data.location.AdminLocationRepository
import com.olive.app.data.location.MapLocationPoint
import com.olive.app.data.messaging.ChatSubscription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Holds the live user locations shown on the organization map.
internal data class AdminLocationMapState(
    val points: List<MapLocationPoint> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

// Opens the protected organization location feed for staff and admin accounts.
internal class AdminLocationMapController(
    private val repository: AdminLocationRepository?,
) {
    private val stateMutableFlow = MutableStateFlow(AdminLocationMapState())
    val stateFlow: StateFlow<AdminLocationMapState> = stateMutableFlow.asStateFlow()
    private var stateSnapshot by mutableStateOf(stateMutableFlow.value)
    var state: AdminLocationMapState
        get() = stateSnapshot
        private set(value) {
            stateMutableFlow.value = value
            stateSnapshot = value
        }
    private var subscription: ChatSubscription? = null

    /**
     * Starts the organization feed only for an authenticated staff or admin account.
     *
     * @param role Role of the signed in account, which must be staff or admin to open the feed.
     */
    fun open(role: AccountRole) {
        if (role !in setOf(AccountRole.STAFF, AccountRole.ADMIN) || repository == null || subscription != null) return
        state = AdminLocationMapState(loading = true)
        subscription = repository.observe(
            onUpdate = { points -> state = AdminLocationMapState(points = points) },
            onError = { message -> state = state.copy(loading = false, error = message) },
        )
    }

    /**
     * Stops Firebase updates and clears sensitive map data from memory.
     */
    fun close() {
        subscription?.close()
        subscription = null
        state = AdminLocationMapState()
    }
}
