package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ProfilingViewModelFactory(
    private val profilingRepository: ProfilingRepository,
    private val mahasiswaRepository: MahasiswaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfilingViewModel::class.java)) {
            return ProfilingViewModel(profilingRepository, mahasiswaRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
