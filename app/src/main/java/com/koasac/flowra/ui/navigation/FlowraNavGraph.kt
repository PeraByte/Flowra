package com.koasac.flowra.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.koasac.flowra.ui.screens.about.AboutScreen
import com.koasac.flowra.ui.screens.addedit.AddEditTaskScreen
import com.koasac.flowra.ui.screens.detail.TaskDetailScreen
import com.koasac.flowra.ui.screens.home.HomeScreen
import com.koasac.flowra.ui.screens.privacy.PrivacyPolicyScreen

object Routes {
    const val HOME = "home"
    const val ADD_EDIT = "task/edit?id={id}"
    const val DETAIL = "task/{id}"
    const val ABOUT = "about"
    const val PRIVACY = "privacy"

    fun addEdit(id: Long? = null) =
        if (id == null) "task/edit?id=-1" else "task/edit?id=$id"
    fun detail(id: Long) = "task/$id"
}

@Composable
fun FlowraNavGraph() {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(320),
            ) + fadeIn(tween(220))
        },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(320),
            ) + fadeOut(tween(180))
        },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddTask = { nav.navigate(Routes.addEdit()) },
                onTaskClick = { id -> nav.navigate(Routes.detail(id)) },
                onAbout = { nav.navigate(Routes.ABOUT) },
                onPrivacy = { nav.navigate(Routes.PRIVACY) },
            )
        }
        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(navArgument("id") {
                type = NavType.LongType
                defaultValue = -1L
            }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: -1L
            AddEditTaskScreen(
                taskId = id.takeIf { it > 0L },
                onDone = { nav.popBackStack() },
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            TaskDetailScreen(
                taskId = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.addEdit(id)) },
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.PRIVACY) {
            PrivacyPolicyScreen(onBack = { nav.popBackStack() })
        }
    }
}
