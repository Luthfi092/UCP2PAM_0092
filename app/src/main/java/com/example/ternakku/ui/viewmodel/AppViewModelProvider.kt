package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApplication

/** Factory untuk membuat semua ViewModel beserta repository-nya. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(ternakApp().container.authRepository)
        }
        initializer {
            HewanListViewModel(ternakApp().container.hewanRepository, ternakApp().container.authRepository)
        }
        initializer {
            HewanDetailViewModel(ternakApp().container.hewanRepository, ternakApp().container.authRepository)
        }
        initializer {
            HewanFormViewModel(ternakApp().container.hewanRepository, ternakApp().container.authRepository)
        }
    }
}

fun CreationExtras.ternakApp(): TernakApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication
