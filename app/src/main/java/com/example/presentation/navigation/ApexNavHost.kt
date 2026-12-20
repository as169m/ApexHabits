package com.example.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presentation.ApexHabitsViewModel
import com.example.presentation.ApexUiState
import com.example.presentation.achievements.AchievementsScreen
import com.example.presentation.backup.BackupScreen
import com.example.presentation.calendar.CalendarScreen
import com.example.presentation.challenges.ChallengesScreen
import com.example.presentation.createhabit.CreateEditHabitScreen
import com.example.presentation.dashboard.DashboardScreen
import com.example.presentation.goals.GoalsScreen
import com.example.presentation.habitdetails.HabitDetailScreen
import com.example.presentation.habits.HabitsListScreen
import com.example.presentation.journal.JournalScreen
import com.example.presentation.motivation.MotivationScreen
import com.example.presentation.profile.ProfileScreen
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.statistics.StatisticsScreen
import com.example.presentation.timer.FocusTimerScreen
import com.example.ui.theme.ApexTheme

object ApexRoutes {
    const val TODAY = "today"
    const val HABITS = "habits"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val CREATE_HABIT = "create_habit?editId={editId}"
    const val HABIT_DETAIL = "habit_detail/{habitId}"
    const val CALENDAR = "calendar"
    const val TIMER = "timer?habitId={habitId}&habitName={habitName}&targetSec={targetSec}"
    const val GOALS = "goals"
    const val CHALLENGES = "challenges"
    const val ACHIEVEMENTS = "achievements"
    const val JOURNAL = "journal"
    const val MOTIVATION = "motivation"
    const val SETTINGS = "settings"
    const val BACKUP = "backup"

    fun createOrEdit(editId: Long = 0L) = "create_habit?editId=$editId"
    fun detail(habitId: Long) = "habit_detail/$habitId"
    fun timer(habitId: Long = 0L, name: String = "Deep Focus", targetSec: Long = 1500L) =
        "timer?habitId=$habitId&habitName=${android.net.Uri.encode(name)}&targetSec=$targetSec"
}

@Composable
fun ApexAppScaffold(
    state: ApexUiState,
    viewModel: ApexHabitsViewModel
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: ApexRoutes.TODAY
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val topLevelRoutes = setOf(ApexRoutes.TODAY, ApexRoutes.HABITS, ApexRoutes.STATS, ApexRoutes.PROFILE)
    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        bottomBar = {
            if (showBottomBar) {
                ApexBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(ApexRoutes.TODAY) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddClick = { navController.navigate(ApexRoutes.createOrEdit(0L)) }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(bottom = if (showBottomBar) 0.dp else padding.calculateBottomPadding())) {
            NavHost(
                navController = navController,
                startDestination = ApexRoutes.TODAY,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(ApexRoutes.TODAY) {
                    DashboardScreen(
                        state = state,
                        onSelectDate = viewModel::selectDate,
                        onToggleHabit = viewModel::toggleHabit,
                        onIncrementHabit = viewModel::incrementHabit,
                        onConfirmLimit = viewModel::confirmLimit,
                        onRecordSetback = viewModel::recordSetback,
                        onSkipHabit = viewModel::skipHabit,
                        onCompleteAll = viewModel::completeAllBinaryToday,
                        onAddNote = { hid, text -> viewModel.addHabitNote(hid, state.selectedDate, text) },
                        onMoveHabit = { from, to -> viewModel.reorderHabit(from, to, state.activeHabits) },
                        onOpenHabitDetail = { navController.navigate(ApexRoutes.detail(it)) },
                        onEditHabit = { navController.navigate(ApexRoutes.createOrEdit(it)) },
                        onOpenTimer = { id, name, sec -> navController.navigate(ApexRoutes.timer(id, name, sec)) },
                        onOpenCalendar = { navController.navigate(ApexRoutes.CALENDAR) },
                        onOpenMotivation = { navController.navigate(ApexRoutes.MOTIVATION) },
                        onOpenProfile = { navController.navigate(ApexRoutes.PROFILE) },
                        onOpenAddHabit = { navController.navigate(ApexRoutes.createOrEdit(0L)) },
                        onOpenTemplates = { navController.navigate(ApexRoutes.HABITS) },
                        onPinWidget = viewModel::pinWidgetHabit
                    )
                }

                composable(ApexRoutes.HABITS) {
                    HabitsListScreen(
                        state = state,
                        onOpenCreate = { navController.navigate(ApexRoutes.createOrEdit(0L)) },
                        onOpenDetail = { navController.navigate(ApexRoutes.detail(it)) },
                        onOpenEdit = { navController.navigate(ApexRoutes.createOrEdit(it)) },
                        onOpenLibrary = { navController.navigate(ApexRoutes.HABITS) },
                        onAddFromTemplate = { tpl -> viewModel.addFromTemplate(tpl) },
                        onRestoreArchived = { id -> viewModel.archiveHabit(id, false) }
                    )
                }

                composable(ApexRoutes.STATS) {
                    StatisticsScreen(
                        state = state,
                        onOpenCalendar = { navController.navigate(ApexRoutes.CALENDAR) },
                        onOpenTimer = { navController.navigate(ApexRoutes.timer()) },
                        onOpenAchievements = { navController.navigate(ApexRoutes.ACHIEVEMENTS) },
                        onExportPdf = { yearly -> viewModel.sharePdfReport(yearly) }
                    )
                }

                composable(ApexRoutes.PROFILE) {
                    ProfileScreen(
                        state = state,
                        onUpdateProfile = viewModel::updateProfile,
                        onOpenGoals = { navController.navigate(ApexRoutes.GOALS) },
                        onOpenChallenges = { navController.navigate(ApexRoutes.CHALLENGES) },
                        onOpenAchievements = { navController.navigate(ApexRoutes.ACHIEVEMENTS) },
                        onOpenJournal = { navController.navigate(ApexRoutes.JOURNAL) },
                        onOpenMotivation = { navController.navigate(ApexRoutes.MOTIVATION) },
                        onOpenTimer = { navController.navigate(ApexRoutes.timer()) },
                        onOpenCalendar = { navController.navigate(ApexRoutes.CALENDAR) },
                        onOpenBackup = { navController.navigate(ApexRoutes.BACKUP) },
                        onOpenSettings = { navController.navigate(ApexRoutes.SETTINGS) }
                    )
                }

                composable(
                    route = ApexRoutes.CREATE_HABIT,
                    arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = 0L })
                ) { entry ->
                    val editId = entry.arguments?.getLong("editId") ?: 0L
                    CreateEditHabitScreen(
                        state = state,
                        editHabitId = editId.takeIf { it > 0L },
                        onBack = { navController.popBackStack() },
                        onSave = { h, s, r ->
                            viewModel.saveHabit(h, s, r) { navController.popBackStack() }
                        }
                    )
                }

                composable(
                    route = ApexRoutes.HABIT_DETAIL,
                    arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                ) { entry ->
                    val hid = entry.arguments?.getLong("habitId") ?: 0L
                    HabitDetailScreen(
                        habitId = hid,
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(ApexRoutes.createOrEdit(it)) },
                        onOpenTimer = { id, name, sec -> navController.navigate(ApexRoutes.timer(id, name, sec)) }
                    )
                }

                composable(ApexRoutes.CALENDAR) {
                    CalendarScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSetEntryStatus = { hid, date, status, valNum ->
                            viewModel.setEntryManual(hid, date, status, valNum, "")
                        }
                    )
                }

                composable(
                    route = ApexRoutes.TIMER,
                    arguments = listOf(
                        navArgument("habitId") { type = NavType.LongType; defaultValue = 0L },
                        navArgument("habitName") { type = NavType.StringType; defaultValue = "Deep Focus" },
                        navArgument("targetSec") { type = NavType.LongType; defaultValue = 1500L }
                    )
                ) { entry ->
                    FocusTimerScreen(
                        state = state,
                        initialHabitId = entry.arguments?.getLong("habitId") ?: 0L,
                        initialHabitName = entry.arguments?.getString("habitName") ?: "Deep Focus",
                        initialTargetSec = entry.arguments?.getLong("targetSec") ?: 1500L,
                        onBack = { navController.popBackStack() },
                        onConfigure = viewModel::configureTimer,
                        onStartOrResume = viewModel::startOrResumeTimer,
                        onPause = viewModel::pauseTimer,
                        onStopAndSave = viewModel::stopAndSaveTimer
                    )
                }

                composable(ApexRoutes.GOALS) {
                    GoalsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveGoal = viewModel::saveGoal,
                        onDeleteGoal = viewModel::deleteGoal,
                        onAddMilestone = viewModel::addMilestone,
                        onToggleMilestone = viewModel::toggleMilestone
                    )
                }

                composable(ApexRoutes.CHALLENGES) {
                    ChallengesScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onJoin = viewModel::joinChallenge,
                        onComplete = viewModel::completeChallenge,
                        onCreateCustom = viewModel::createCustomChallenge,
                        onShare = { txt -> viewModel.shareText(txt, "Share Challenge Certificate") }
                    )
                }

                composable(ApexRoutes.ACHIEVEMENTS) {
                    AchievementsScreen(state = state, onBack = { navController.popBackStack() })
                }

                composable(ApexRoutes.JOURNAL) {
                    JournalScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveJournal = viewModel::saveJournal
                    )
                }

                composable(ApexRoutes.MOTIVATION) {
                    MotivationScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleFavQuote = viewModel::toggleFavoriteQuote,
                        onAddAffirmation = viewModel::addAffirmation,
                        onToggleFavAffirmation = viewModel::toggleFavoriteAffirmation,
                        onDeleteAffirmation = viewModel::deleteAffirmation,
                        onSaveWhyVision = viewModel::saveWhyAndVision,
                        onShare = { txt -> viewModel.shareText(txt, "Share Quote") }
                    )
                }

                composable(ApexRoutes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenBackup = { navController.navigate(ApexRoutes.BACKUP) }
                    )
                }

                composable(ApexRoutes.BACKUP) {
                    BackupScreen(state = state, viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun ApexBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavSlot("Today", Icons.Rounded.Today, Icons.Outlined.Today, currentRoute == ApexRoutes.TODAY, "nav_today") { onSelect(ApexRoutes.TODAY) }
            NavSlot("Habits", Icons.Rounded.Checklist, Icons.Outlined.Checklist, currentRoute == ApexRoutes.HABITS, "nav_habits") { onSelect(ApexRoutes.HABITS) }

            // Prominent Central Add Habit Button
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(8.dp, CircleShape, ambientColor = MaterialTheme.colorScheme.primary)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(MaterialTheme.colorScheme.primary, ApexTheme.extended.secondaryAccent)
                        )
                    )
                    .clickable(onClick = onAddClick)
                    .testTag("nav_add_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add new habit", tint = Color.White, modifier = Modifier.size(28.dp))
            }

            NavSlot("Stats", Icons.Rounded.Insights, Icons.Outlined.Insights, currentRoute == ApexRoutes.STATS, "nav_stats") { onSelect(ApexRoutes.STATS) }
            NavSlot("Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, currentRoute == ApexRoutes.PROFILE, "nav_profile") { onSelect(ApexRoutes.PROFILE) }
        }
    }
}

@Composable
private fun NavSlot(
    label: String,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (selected) activeIcon else inactiveIcon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
