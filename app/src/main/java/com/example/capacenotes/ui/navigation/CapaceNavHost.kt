package com.example.capacenotes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.capacenotes.ui.screens.categories.CategoryManagementScreen
import com.example.capacenotes.ui.screens.categories.CategoryViewModel
import com.example.capacenotes.ui.screens.editor.NoteEditorScreen
import com.example.capacenotes.ui.screens.editor.NoteEditorViewModel
import com.example.capacenotes.ui.screens.home.HomeScreen
import com.example.capacenotes.ui.screens.home.HomeViewModel
import com.example.capacenotes.ui.screens.search.SearchScreen
import com.example.capacenotes.ui.screens.search.SearchViewModel

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val CATEGORIES = "categories"
    const val EDITOR_BASE = "editor"
    const val EDITOR_ARG_NOTE_ID = "noteId"
    const val EDITOR = "$EDITOR_BASE?$EDITOR_ARG_NOTE_ID={$EDITOR_ARG_NOTE_ID}"

    fun editorRoute(noteId: Long? = null): String {
        return if (noteId != null) {
            "$EDITOR_BASE?$EDITOR_ARG_NOTE_ID=$noteId"
        } else {
            EDITOR_BASE
        }
    }
}

@Composable
fun CapaceNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = viewModel,
                onNavigateToCreateNote = {
                    navController.navigate(Routes.editorRoute(null))
                },
                onNavigateToEditNote = { noteId ->
                    navController.navigate(Routes.editorRoute(noteId))
                },
                onNavigateToSearch = {
                    navController.navigate(Routes.SEARCH)
                },
                onNavigateToCategories = {
                    navController.navigate(Routes.CATEGORIES)
                }
            )
        }

        composable(
            route = Routes.EDITOR,
            arguments = listOf(
                navArgument(Routes.EDITOR_ARG_NOTE_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            val viewModel: NoteEditorViewModel = viewModel()
            NoteEditorScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.SEARCH) {
            val viewModel: SearchViewModel = viewModel()
            SearchScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEditNote = { noteId ->
                    navController.navigate(Routes.editorRoute(noteId))
                }
            )
        }

        composable(Routes.CATEGORIES) {
            val viewModel: CategoryViewModel = viewModel()
            CategoryManagementScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
