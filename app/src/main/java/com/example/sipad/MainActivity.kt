package com.example.sipad

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sipad.ui.LoginScreen
import com.example.sipad.ui.theme.SIPADTheme

class MainActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as SIPADApplication

        val mahasiswaViewModel = ViewModelProvider(
            this,
            app.mahasiswaViewModelFactory
        )[MahasiswaViewModel::class.java]

        authViewModel = ViewModelProvider(
            this,
            app.authViewModelFactory
        )[AuthViewModel::class.java]

        val complaintViewModel = ViewModelProvider(
            this,
            app.complaintViewModelFactory
        )[ComplaintViewModel::class.java]

        val teamViewModel = ViewModelProvider(
            this,
            app.teamViewModelFactory
        )[TeamViewModel::class.java]

        handleDeepLink(intent)

        setContent {
            SIPADTheme {
                SIPADApp(
                    mahasiswaViewModel = mahasiswaViewModel,
                    authViewModel = authViewModel,
                    complaintViewModel = complaintViewModel,
                    teamViewModel = teamViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val uri: Uri = intent?.data ?: return

        if (
            uri.scheme == "com.example.sipad" &&
            uri.host == "auth" &&
            uri.path == "/callback"
        ) {
            val code = uri.getQueryParameter("code")

            if (!code.isNullOrBlank()) {
                authViewModel.exchangeCode(code)
            }
        }
    }
}

@Composable
fun SIPADApp(
    mahasiswaViewModel: MahasiswaViewModel,
    authViewModel: AuthViewModel,
    complaintViewModel: ComplaintViewModel,
    teamViewModel: TeamViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val authState by authViewModel.uiState.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = currentRoute in listOf(
        "dashboard",
        "profil",
        "skillset",
        "hasil_role",
        "detail_kelompok",
        "pengaduan"
    )

    // Membuka halaman autentikasi Google di browser.
    LaunchedEffect(authState.googleRedirectUrl) {
        val url = authState.googleRedirectUrl

        if (!url.isNullOrBlank()) {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            )

            context.startActivity(browserIntent)
        }
    }

    // Mengarahkan pengguna ke Dashboard setelah login berhasil.
    LaunchedEffect(authState.loginResponse) {
        if (authState.loginResponse != null) {
            navController.navigate("dashboard") {
                popUpTo("login") {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                SIPADBottomNavigation(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("login") {
                LoginScreen(
                    onGoogleLoginClick = {
                        authViewModel.googleRedirect()
                    },
                    isLoading = authState.isLoading,
                    errorMessage = authState.errorMessage
                )
            }

            composable("dashboard") {
                DashboardScreen(
                    navController = navController,
                    mahasiswaViewModel = mahasiswaViewModel,
                    currentUser = authState.currentUser,
                    teamViewModel = teamViewModel
                )
            }

            composable("profil") {
                ProfilScreen(
                    navController = navController,
                    currentUser = authState.currentUser,
                    mahasiswaViewModel = mahasiswaViewModel
                )
            }

            composable("skillset") {
                SkillsetScreen(
                    navController = navController,
                    nimMahasiswa = authState.currentUser
                        ?.studentProfile?.nim.orEmpty(),
                    mahasiswaViewModel = mahasiswaViewModel
                )
            }

            composable("hasil_role") {
                val nimSaya = authState.currentUser
                    ?.studentProfile?.nim.orEmpty()

                val mahasiswaSaya by mahasiswaViewModel
                    .getMahasiswaByNim(nimSaya)
                    .collectAsState(initial = null)

                HasilRoleScreen(
                    navController = navController,
                    roleUtama = mahasiswaSaya?.roleUtama.orEmpty()
                )
            }

            composable("detail_kelompok") {
                DetailKelompokScreen(
                    navController = navController,
                    teamViewModel = teamViewModel
                )
            }

            composable("pengaduan") {
                PengaduanScreen(
                    navController = navController,
                    complaintViewModel = complaintViewModel
                )
            }
        }
    }
}