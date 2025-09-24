package com.example.fitness.data

import android.util.Log
import android.util.Log.e
import androidx.compose.ui.layout.FirstBaseline
import com.example.fitness.data.entity.UserEntity
import com.example.fitness.model.User
import com.example.fitness.model.UserData
import com.example.fitness.model.Workout
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firebasedb: FirebaseFirestore,
    private val roomdb: AppDatabase
) {

    fun getUser(): User {
        val snapshot = auth.currentUser

        val user = User(
            userId = snapshot?.uid.toString(),
            email = snapshot?.email.toString(),
            photoUrl = snapshot?.photoUrl.toString()
        )
        return user
    }

    suspend fun saveUserLocal(user: User){
        roomdb.userDao().insertUser(user= UserEntity(userId = user.userId, email = user.email, photoUrl = user.photoUrl))
    }

    suspend fun getUserLocal(userId: String): User? {
        val user = roomdb.userDao().getUserById(userId)
        return user?.let {
            User(
                userId = user.userId,
                email = user.email,
                photoUrl = user.photoUrl
            )
        }
    }

    suspend fun getUserData(): UserData? {
        val userId = auth.currentUser?.uid ?: ""

        return try {
            val snapshot = firebasedb.collection("users").document(userId)
                .get()
                .await()

            if (!snapshot.exists()) {
                Log.e("USER", "User data does not exist for userId: $userId")
                return null
            }

                snapshot.toObject(UserData::class.java)

        } catch (e: Exception) {
            Log.e("USER", "Error getting user data", e)
            null
        }
    }
    suspend fun updateUserData(
        name: String,
        age: Int,
        weight: Float?,
        height: Float?
    )
    {
        val userId = auth.currentUser?.uid

        if (userId!=null){
            val userData = hashMapOf(
                "userId" to userId,
                "name" to name,
                "age" to age,
                "weight" to weight,
                "height" to height
            )

            try{
                firebasedb.collection("users").document(userId)
                    .set(userData)
                    .await()
                Log.d("USER", "updateUserData: ")
            }catch (e: Exception){
                Log.e("USER", "Error updating user data", e)
            }
        }

    }


}
