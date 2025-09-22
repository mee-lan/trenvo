package com.example.fitness.data

import android.util.Log
import com.example.fitness.model.Workout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton



@Singleton
class WorkoutRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {

    suspend fun addWorkout(workout: Workout) {
        val userId = auth.currentUser?.uid

        if (userId != null) {

            try {
                db.collection("users").document(userId)
                    .collection("workouts")
                    .add(workout)
                    .await()
            }
            catch (e: Exception){
                Log.e("USER", "Error adding workout", e)
            }
        }
    }

    suspend fun getWorkouts(): List<Workout> {

        val userId = auth.currentUser?.uid ?: return emptyList()

        return try {
            val snapshot=db.collection("users").document(userId)
                .collection("workouts")
                .get()
                .await()

            snapshot.toObjects<Workout>()
        }
        catch (e: Exception){
            Log.e("USER", "Error getting workouts", e)
            emptyList<Workout>()
        }
    }
}