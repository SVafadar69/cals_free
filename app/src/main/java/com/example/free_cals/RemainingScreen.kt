package com.example.free_cals
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun RemainingCaloriesScreen() {
    val context = LocalContext.current
    val currentWeight = HealthStorage.get(context).weight
    val goalWeight = 165.0
    val water_weight = 6


    val remainingWeight = (currentWeight - goalWeight - water_weight)
        .coerceAtLeast(0.0)
    val remainingCalories = (remainingWeight * 3750).roundToInt()

    val treadmillBurnPerHour = 500.0
    val liftingBurnPerWorkout = 400

    val treadmillHours = remainingCalories / treadmillBurnPerHour
    val estimatedDays = kotlin.math.ceil(
        remainingCalories / (treadmillBurnPerHour + liftingBurnPerWorkout)
    ).toInt()
    val liftingWorkouts = minOf(
        estimatedDays,
        remainingCalories / liftingBurnPerWorkout
    )
    val combinedTreadmillHours = (remainingCalories - liftingWorkouts * liftingBurnPerWorkout) / treadmillBurnPerHour

    val estimatedTimeToReachGoal = treadmillHours / 12

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Weight Loss Progress", fontSize = 28.sp)
        Text("Current Weight: %.1f lbs".format(currentWeight))
        Text("Goal weight: $goalWeight lbs")
        Text("Remaining Weight: %.1f lbs ".format(remainingWeight))
        Text("Remaining Caloric Deficit", fontSize = 22.sp)
        Text("%,d kcal".format(remainingCalories), fontSize=48.sp)
        Text("Estimated time to reach goal at 12 hours of incline per day: $estimatedTimeToReachGoal", fontSize = 22.sp)
        Text("Treadmill Only", fontSize = 24.sp)
        Text("Remaining hours:  %.1f".format(treadmillHours))
        Text("Weighlifting + Treadmill", fontSize = 24.sp)
        Text("Remaining lifting workouts: $liftingWorkouts")
        Text("Remaining cardio hours: %.1f".format(combinedTreadmillHours))

    }
}