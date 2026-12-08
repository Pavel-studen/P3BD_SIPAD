package com.example.sipad

import android.app.Application
import com.example.sipad.data.remote.AuthTokenManager
import com.example.sipad.data.remote.RetrofitClient

class SIPADApplication : Application() {

    lateinit var database: SIPADDatabase
        private set

    lateinit var mahasiswaRepository: MahasiswaRepository
        private set

    lateinit var mahasiswaViewModelFactory: MahasiswaViewModelFactory
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var authViewModelFactory: AuthViewModelFactory
        private set

    lateinit var profilingRepository: ProfilingRepository
        private set

    lateinit var profilingViewModelFactory: ProfilingViewModelFactory
        private set

    lateinit var complaintRepository: ComplaintRepository
        private set

    lateinit var complaintViewModelFactory: ComplaintViewModelFactory
        private set

    lateinit var teamRepository: TeamRepository
        private set

    lateinit var teamViewModelFactory: TeamViewModelFactory
        private set

    override fun onCreate() {
        super.onCreate()

        AuthTokenManager.initialize(this)
        database = SIPADDatabase.getDatabase(this)

        val mahasiswaDao = database.mahasiswaDao()
        mahasiswaRepository = MahasiswaRepository(mahasiswaDao)
        mahasiswaViewModelFactory = MahasiswaViewModelFactory(mahasiswaRepository)

        authRepository = AuthRepository(RetrofitClient.apiService)
        authViewModelFactory = AuthViewModelFactory(authRepository)

        profilingRepository = ProfilingRepository(RetrofitClient.apiService)
        profilingViewModelFactory = ProfilingViewModelFactory(
            profilingRepository = profilingRepository,
            mahasiswaRepository = mahasiswaRepository
        )

        complaintRepository = ComplaintRepository(RetrofitClient.apiService)
        complaintViewModelFactory = ComplaintViewModelFactory(complaintRepository)

        teamRepository = TeamRepository(RetrofitClient.apiService)
        teamViewModelFactory = TeamViewModelFactory(teamRepository)
    }
}
