package com.example.healthtech.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key.Companion.Home
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.healthtech.Home.HomeScreen
import com.example.healthtech.Screens.EditMedicineScreen
import com.example.healthtech.Screens.ExercisesScreen
import com.example.healthtech.Screens.FamilyCaregiversScreen
import com.example.healthtech.Screens.HealthTimelineScreen
import com.example.healthtech.Screens.MHExerciseScreen
import com.example.healthtech.Screens.NotificationsScreen
import com.example.healthtech.Screens.PillReminderScreen
import com.example.healthtech.Screens.ProfileScreen
import com.example.healthtech.Screens.SOSEmergencyScreen

import com.example.healthtech.Screens.SplashScreen
import com.example.healthtech.Screens.SymptomsCheckerScreen
import com.example.healthtech.Screens.TriagResult


@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun Navigation(){

    val navController =  rememberNavController()

    NavHost(startDestination = Routes.HomeScreen, navController = navController){


        composable<Routes.SplashScreen> {

            SplashScreen()
        }

        composable<Routes.HomeScreen> {

            HomeScreen()
        }

        composable<Routes.PillReminder> {

            PillReminderScreen()
        }

        composable<Routes.Faimily> {

            FamilyCaregiversScreen()
        }

        composable<Routes.TriagResult> {

            TriagResult()
        }

        composable<Routes.SymtomsChecker> {

            SymptomsCheckerScreen()
        }

        composable<Routes.SOSEmergency> {

            SOSEmergencyScreen()
        }

        composable<Routes.Profile> {

            ProfileScreen()
        }

        composable<Routes.HealthTimeline> {

            HealthTimelineScreen()
        }

        composable<Routes.Exercise> {

            ExercisesScreen()
        }
        composable<Routes.MHExercise> {

            MHExerciseScreen()
        }

        composable<Routes.editmedicine> {

            EditMedicineScreen()
        }

        composable<Routes.Notification> {

            NotificationsScreen()
        }
    }
}