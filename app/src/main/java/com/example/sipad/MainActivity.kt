package com.example.sipad

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

        val profilingViewModel = ViewModelProvider(
            this,
            app.profilingViewModelFactory
        )[ProfilingViewModel::class.java]

        val complaintViewModel = ViewModelProvider(
            this,
            app.complaintViewModelFactory
        )[ComplaintViewModel::class.java]

        val teamViewModel = ViewModelProvider(
            this,
            app.teamViewModelFactory
        )[TeamViewModel::class.java]

        val hasDeepLinkCode = handleDeepLink(intent)
        if (!hasDeepLinkCode && savedInstanceState == null) {
            authViewModel.checkSavedSession()
        }

        setContent {
            SIPADTheme {
                SIPADApp(
                    mahasiswaViewModel = mahasiswaViewModel,
                    authViewModel = authViewModel,
                    profilingViewModel = profilingViewModel,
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

    private fun handleDeepLink(intent: Intent?): Boolean {
        val uri: Uri = intent?.data ?: return false

        if (
            uri.scheme == "com.example.sipad" &&
            uri.host == "auth" &&
            uri.path == "/callback"
        ) {
            val code = uri.getQueryParameter("code")
            if (!code.isNullOrBlank()) {
                authViewModel.googleCallback(code)
                return true
            }

            val errorDesc = uri.getQueryParameter("error_description")
                ?: uri.getQueryParameter("error")
            if (!errorDesc.isNullOrBlank()) {
                authViewModel.setAuthError("Autentikasi Google dibatalkan: $errorDesc")
                return true
            }
        }
        return false
    }
}

@Composable
fun SIPADApp(
    mahasiswaViewModel: MahasiswaViewModel,
    authViewModel: AuthViewModel,
    profilingViewModel: ProfilingViewModel,
    complaintViewModel: ComplaintViewModel,
    teamViewModel: TeamViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val authState by authViewModel.uiState.collectAsState()
    val profilingState by profilingViewModel.uiState.collectAsState()
    val teamState by teamViewModel.uiState.collectAsState()
    val complaintState by complaintViewModel.uiState.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = authState.currentUser != null && currentRoute in listOf(
        "dashboard",
        "profil",
        "skillset",
        "hasil_role",
        "detail_kelompok",
        "pengaduan"
    )

    // Global 401 unauthorized handler matching api.js interceptor.
    LaunchedEffect(
        profilingState.unauthorized,
        teamState.unauthorized,
        complaintState.unauthorized
    ) {
        if (profilingState.unauthorized || teamState.unauthorized || complaintState.unauthorized) {
            authViewModel.handleUnauthorized()
        }
    }

    // Open Google OAuth in device browser and clear URL immediately so recomposition doesn't re-open.
    LaunchedEffect(authState.googleRedirectUrl) {
        val url = authState.googleRedirectUrl
        if (!url.isNullOrBlank()) {
            authViewModel.clearGoogleRedirectUrl()
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(browserIntent)
        }
    }

    // Sync navigation with authentication state.
    LaunchedEffect(authState.isBooting, authState.currentUser) {
        if (authState.isBooting) return@LaunchedEffect

        if (authState.currentUser != null) {
            if (currentRoute == null || currentRoute == "login") {
                navController.navigate("dashboard") {
                    popUpTo("login") { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            profilingViewModel.reset()
            teamViewModel.reset()
            complaintViewModel.reset()
            if (currentRoute != null && currentRoute != "login") {
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    if (authState.isBooting) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = Color(0xFF0773DF))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Menyiapkan Portal SIPAD...",
                color = Color(0xFF486284),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        return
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
                    onGoogleLoginClick = { authViewModel.googleRedirect() },
                    isLoading = authState.isLoading,
                    errorMessage = authState.errorMessage,
                    devUsers = authState.devUsers,
                    isDevLoading = authState.isDevLoading,
                    onLoadDevUsers = { authViewModel.loadDevUsers() },
                    onDevLoginClick = { email -> authViewModel.loginWithDevAccount(email) }
                )
            }

            composable("dashboard") {
                DashboardScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    profilingViewModel = profilingViewModel,
                    teamViewModel = teamViewModel,
                    currentUser = authState.currentUser
                )
            }

            composable("profil") {
                ProfilScreen(
                    navController = navController,
                    currentUser = authState.currentUser,
                    profilingViewModel = profilingViewModel,
                    onAvatarUpdated = { authViewModel.refreshCurrentUser() }
                )
            }

            composable("skillset") {
                SkillsetScreen(
                    navController = navController,
                    profilingViewModel = profilingViewModel,
                    onProfileSaved = {
                        authViewModel.refreshCurrentUser()
                        teamViewModel.loadMyTeam(force = true)
                        profilingViewModel.loadProfiling(
                            currentUser = authState.currentUser,
                            force = true
                        )
                    }
                )
            }

            composable("hasil_role") {
                HasilRoleScreen(
                    navController = navController,
                    teamViewModel = teamViewModel
                )
            }

            composable("detail_kelompok") {
                DetailKelompokScreen(
                    navController = navController,
                    teamViewModel = teamViewModel,
                    currentUser = authState.currentUser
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
