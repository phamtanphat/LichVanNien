package app.lichvannien.ui.nav

import app.lichvannien.core.lunar.IsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared one-shot date jump signal across tabs (e.g. Month -> Today, Converter -> Today).
 */
class DateJumpState {
    private val _pendingDate = MutableStateFlow<IsoDate?>(null)
    val pendingDate: StateFlow<IsoDate?> = _pendingDate.asStateFlow()

    fun requestJump(date: IsoDate) {
        _pendingDate.value = date
    }

    fun consume() {
        _pendingDate.value = null
    }
}
