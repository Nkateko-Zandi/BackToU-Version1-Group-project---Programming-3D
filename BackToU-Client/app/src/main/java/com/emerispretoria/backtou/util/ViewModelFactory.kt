package com.emerispretoria.backtou.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Small generic [ViewModelProvider.Factory]
 * Class adopted from Android Developer (2026)
 */
class ViewModelFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}
/**
 * Android Developer., 2026. ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 19 September 2026).
 */