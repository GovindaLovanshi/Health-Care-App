package com.example.healthtech.navigation

import kotlinx.serialization.Serializable


sealed class Routes {

     @Serializable
     data object SplashScreen:Routes()

    @Serializable
    data object HomeScreen: Routes()

     @Serializable
     data object editmedicine:Routes()

     @Serializable
     data object Exercise:Routes()

     @Serializable
     data object HealthTimeline:Routes()

     @Serializable
     data object PillReminder:Routes()

     @Serializable
     data object MHExercise:Routes()

     @Serializable
     data object Notification:Routes()

     @Serializable
     data object Faimily:Routes()

     @Serializable
     data object TriagResult:Routes()

     @Serializable
     data object SymtomsChecker:Routes()

     @Serializable
     data object SOSEmergency:Routes()

     @Serializable
     data object Profile:Routes()




}