package com.example.fitness.data

import com.example.fitness.data.entity.CustomExerciseEntity
import com.example.fitness.data.relations.WorkoutWithExercises
import com.example.fitness.model.Exercise
import com.example.fitness.model.User
import com.example.fitness.model.Workout
import com.example.fitness.model.WorkoutSet
import com.google.firebase.auth.FirebaseUser

fun convertWorkoutEntityToWorkoutModel(workoutWithExercisesList: List<WorkoutWithExercises>):List<Workout>{

    return workoutWithExercisesList.map { workoutWithExercises ->
        Workout(
            name = workoutWithExercises.workout.name,
            dateTime = workoutWithExercises.workout.dateTime.let { it ->
                com.google.firebase.Timestamp(it, 0)
            },
            id = workoutWithExercises.workout.workoutId,
            isCompleted = workoutWithExercises.workout.isComplete,
            duration = workoutWithExercises.workout.duration,
            hasStarted = workoutWithExercises.workout.hasStarted,
            exercises = workoutWithExercises.exercise.map { exerciseWithSets ->
                Exercise(
                    index = exerciseWithSets.exercise.exerciseIndex,
                    name = exerciseWithSets.exercise.name,
                    type = exerciseWithSets.exercise.type,
                    noOfSets = exerciseWithSets.exercise.noOfSets,
                    note = exerciseWithSets.exercise.note,
                    sets = exerciseWithSets.sets.map { set ->
                        com.example.fitness.model.WorkoutSet(
                            setNumber = set.setNumber,
                            reps = set.reps,
                            weight = set.weight,
                            isCompleted = set.isCompleted,
                        )

                    }
                )
            }
        )
    }
}


fun convertSingleWorkoutEntityToWorkoutModel(workoutWithExercises: WorkoutWithExercises):Workout{

        return Workout(
            name = workoutWithExercises.workout.name,
            dateTime = workoutWithExercises.workout.dateTime.let { dateTime ->
                com.google.firebase.Timestamp(dateTime, 0)
            },
            duration = workoutWithExercises.workout.duration,
            hasStarted = workoutWithExercises.workout.hasStarted,
            isCompleted = workoutWithExercises.workout.isComplete,
            exercises = workoutWithExercises.exercise.map { exerciseWithSets ->
                Exercise(
                    index = exerciseWithSets.exercise.exerciseIndex,
                    name = exerciseWithSets.exercise.name,
                    type = exerciseWithSets.exercise.type,
                    noOfSets = exerciseWithSets.exercise.noOfSets,
                    note = exerciseWithSets.exercise.note,
                    sets = exerciseWithSets.sets.map { set ->
                        com.example.fitness.model.WorkoutSet(
                            setNumber = set.setNumber,
                            reps = set.reps,
                            weight = set.weight,
                            isCompleted = set.isCompleted,
                        )

                    }
                )
            }
        )

}

fun convertFirebaseUserToUserModel(firebaseUser: FirebaseUser?): User {
    val user = firebaseUser.let {
        var photoUrl = it?.photoUrl.toString()
        if (photoUrl.isBlank()) photoUrl =
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQBhpBll5MktNJAXwHAzaRPsJGl-xG6WnGRyoJI3pb0PiwHAMtx5FomHKdCGsEGwO7n1qs&usqp=CAU"
        User(
            userId = it?.uid.toString(),
            email = it?.email.toString(),
            photoUrl = photoUrl
        )
    }
    return user
}

fun convertCustomExerciseEntityToExerciseModel(customExerciseEntityList: List<CustomExerciseEntity>): List<Exercise> {
    return customExerciseEntityList.map { exerciseEntity ->
        Exercise(
            index = exerciseEntity.id,
            name = exerciseEntity.name,
            type = exerciseEntity.type,
            noOfSets = 3,
            isCustom = true,
            sets = listOf(
                WorkoutSet(setNumber = 1, reps = 0, weight = 0.0f),
                WorkoutSet(setNumber = 2, reps = 0, weight = 0.0f),
                WorkoutSet(setNumber = 3, reps = 0, weight = 0.0f)
            ),
        )
    }
}


// Gets the 5 Weeks Window of Start and End Date in milliseconds
// End date is the upcoming Saturday
// Start date is 34 days before the end date


//    fun getFiveWeeksStartAndEndDate(): Pair<Long, Long> {
//        // Current date in UTC
//        val today = Instant.now().atZone(ZoneOffset.UTC).toLocalDate()
//
//        // Go to upcoming Saturday (or today if Saturday)
//        val endDateLocal = today.with(DayOfWeek.SATURDAY)
//            .let { if (it.isBefore(today)) it.plusWeeks(1) else it } // ensure not before today
//
//        // Start date 34 days before end
//        val startDateLocal = endDateLocal.minusDays(34)
//
//        // Convert to epoch millis
//        val startMillis = startDateLocal.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
//        val endMillis = endDateLocal.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
//
//        return Pair(startMillis, endMillis)
//    }




