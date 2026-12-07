package com.jp.biblioteca_mvp_android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.jp.biblioteca_mvp_android.domain.model.UserRole
import com.jp.biblioteca_mvp_android.presentation.screens.admin.AdminScreen
import com.jp.biblioteca_mvp_android.presentation.screens.catalog.BookDetailScreen
import com.jp.biblioteca_mvp_android.presentation.screens.catalog.CatalogScreen
import com.jp.biblioteca_mvp_android.presentation.screens.catalog.IsbnScannerScreen
import com.jp.biblioteca_mvp_android.presentation.screens.catalog.LocationScreen
import com.jp.biblioteca_mvp_android.presentation.screens.contact.ContactScreen
import com.jp.biblioteca_mvp_android.presentation.screens.history.HistoryScreen
import com.jp.biblioteca_mvp_android.presentation.screens.loans.LoansScreen
import com.jp.biblioteca_mvp_android.presentation.screens.login.LoginScreen
import com.jp.biblioteca_mvp_android.presentation.screens.profile.ProfileScreen
import com.jp.biblioteca_mvp_android.presentation.screens.profile.SessionViewModel
import com.jp.biblioteca_mvp_android.presentation.screens.register.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CONTACT = "contact"
    const val CATALOG = "catalog"
    const val ADMIN = "admin"
    const val BOOK_DETAIL = "book/{bookId}"
    const val LOANS = "loans"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val SCANNER = "scanner"
    const val LOCATIONS = "locations"
    fun bookDetail(id: String): String = "book/$id"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(session, currentRoute) {
        val protectedRoutes = setOf(
            Routes.CATALOG, Routes.ADMIN, Routes.BOOK_DETAIL, Routes.LOANS,
            Routes.HISTORY, Routes.PROFILE, Routes.SCANNER, Routes.LOCATIONS,
        )
        when {
            session != null && currentRoute == Routes.LOGIN -> {
                navController.navigate(Routes.CATALOG) { popUpTo(0) { inclusive = true } }
            }
            session == null && currentRoute in protectedRoutes -> {
                navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
            }
            currentRoute == Routes.ADMIN && session?.user?.role != UserRole.LIBRARIAN -> {
                navController.navigate(Routes.CATALOG) { popUpTo(Routes.ADMIN) { inclusive = true } }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { navController.navigate(Routes.CATALOG) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onRegister = { navController.navigate(Routes.REGISTER) },
                onContact = { navController.navigate(Routes.CONTACT) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = { navController.navigate(Routes.CATALOG) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CONTACT) { ContactScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.CATALOG) { entry ->
            val scannedIsbn by entry.savedStateHandle.getStateFlow("isbn", "").collectAsStateWithLifecycle()
            CatalogScreen(
                onOpenBook = { bookId -> navController.navigate(Routes.bookDetail(bookId)) },
                onOpenLoans = { navController.navigate(Routes.LOANS) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                onOpenLocations = { navController.navigate(Routes.LOCATIONS) },
                onScan = { navController.navigate(Routes.SCANNER) },
                scannedIsbn = scannedIsbn,
                onScannedIsbnConsumed = { entry.savedStateHandle["isbn"] = "" },
            )
        }
        composable(Routes.ADMIN) { entry ->
            val scannedIsbn by entry.savedStateHandle.getStateFlow("isbn", "").collectAsStateWithLifecycle()
            AdminScreen(
                onBack = { navController.popBackStack() },
                onOpenLoans = { navController.navigate(Routes.LOANS) },
                onScan = { navController.navigate(Routes.SCANNER) },
                onOpenBook = { bookId -> navController.navigate(Routes.bookDetail(bookId)) },
                scannedIsbn = scannedIsbn,
                onScannedIsbnConsumed = { entry.savedStateHandle["isbn"] = "" },
            )
        }
        composable(
            route = Routes.BOOK_DETAIL,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType }),
        ) {
            BookDetailScreen(
                onBack = { navController.popBackStack() },
                canBorrow = session?.user?.role != UserRole.LIBRARIAN,
            )
        }
        composable(Routes.LOANS) {
            LoansScreen(
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
            )
        }
        composable(Routes.HISTORY) { HistoryScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = { navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } },
            )
        }
        composable(Routes.SCANNER) {
            IsbnScannerScreen(
                onBack = { navController.popBackStack() },
                onIsbnDetected = { isbn ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("isbn", isbn)
                    navController.popBackStack()
                },
            )
        }
        composable(Routes.LOCATIONS) { LocationScreen(onBack = { navController.popBackStack() }) }
    }
}

