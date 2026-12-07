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

        // Inisialisasi penyimpanan token autentikasi
        AuthTokenManager.initialize(this)

        // Membuat database Room
        database = SIPADDatabase.getDatabase(this)

        // Mengambil DAO dari database
        val mahasiswaDao = database.mahasiswaDao()

        // Membuat Mahasiswa Repository
        mahasiswaRepository = MahasiswaRepository(mahasiswaDao)

        // Membuat Mahasiswa ViewModel Factory
        mahasiswaViewModelFactory =
            MahasiswaViewModelFactory(mahasiswaRepository)

        // Membuat Auth Repository
        authRepository = AuthRepository(
            RetrofitClient.apiService
        )

        // Membuat Auth ViewModel Factory
        authViewModelFactory =
            AuthViewModelFactory(authRepository)

        // Membuat Complaint Repository
        complaintRepository = ComplaintRepository(
            RetrofitClient.apiService
        )

        // Membuat Complaint ViewModel Factory
        complaintViewModelFactory =
            ComplaintViewModelFactory(complaintRepository)

        // Membuat Team Repository
        teamRepository = TeamRepository(
            RetrofitClient.apiService
        )

        // Membuat Team ViewModel Factory
        teamViewModelFactory =
            TeamViewModelFactory(teamRepository)
    }
}
