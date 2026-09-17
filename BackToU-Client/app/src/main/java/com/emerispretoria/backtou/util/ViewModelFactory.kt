package com.emerispretoria.backtou.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Small generic [ViewModelProvider.Factory] so ViewModels can take
 * constructor parameters (repositories) without pulling in a DI framework.
 * Usage: `ViewModelProvider(this, ViewModelFactory { MyViewModel(dep) })[MyViewModel::class.java]`.
 */
class ViewModelFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}