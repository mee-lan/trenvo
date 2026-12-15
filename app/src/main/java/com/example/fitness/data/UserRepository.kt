package com.example.fitness.data

import android.util.Log
import android.util.Log.e
import androidx.compose.ui.layout.FirstBaseline
import com.example.fitness.data.entity.UserEntity
import com.example.fitness.model.User
import com.example.fitness.model.UserData
import com.example.fitness.model.Workout
import com.example.fitness.ui.model.AuthResult
import com.example.fitness.ui.model.AuthState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firebasedb: FirebaseFirestore,
    private val roomdb: AppDatabase
) {

    fun getUser(): Flow<AuthResult> = callbackFlow {

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->


            val snapshot = auth.currentUser


            val user = snapshot.let {
                var photoUrl = it?.photoUrl.toString()
                if (photoUrl.isBlank()) photoUrl =
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQBhpBll5MktNJAXwHAzaRPsJGl-xG6WnGRyoJI3pb0PiwHAMtx5FomHKdCGsEGwO7n1qs&usqp=CAU"
                User(
                    userId = it?.uid.toString(),
                    email = it?.email.toString(),
                    photoUrl = photoUrl
                )
            }
            val result = if (snapshot == null) AuthResult.LoggedOut else AuthResult.Success(user)

            trySend(result)

        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }

    }

    suspend fun signUpUser(name: String, email: String, password: String): AuthResult {

        return try {

            val result = auth.createUserWithEmailAndPassword(email, password).await()

            val userResult = result.user

            val user = convertFirebaseUserToUserModel(userResult)

            AuthResult.Success(user = user)

        } catch (e: Exception) {
            Log.d("SIGNUP", "signUpUser: $e")
            AuthResult.Error(e.localizedMessage ?: "Sign up failed")
        }

    }

    suspend fun loginUser(email: String, password: String): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = convertFirebaseUserToUserModel(result.user)
            if (!user.userId.isBlank()) AuthResult.Success(user = user) else AuthResult.LoggedOut
        } catch (e: Exception) {
            Log.d("LOGIN", "loginUser: $e")
            AuthResult.Error(e.localizedMessage ?: "Login failed")
        }
    }


    suspend fun addNewUserToLocalDb() {

        val result = getUser().first()

        when (result) {
            is AuthResult.Success -> {
                val user = result.user
                val existingUser = roomdb.userDao().getUserById(user.userId)

                if (existingUser == null) {
                    roomdb.userDao().insertUser(
                        user = UserEntity(
                            userId = user.userId,
                            email = user.email,
                            photoUrl = user.photoUrl
                        )
                    )
                    Log.d("ADD_NEW_USER", "User added: $user")
                } else {
                    Log.d("ADD_NEW_USER", "User already exists: $existingUser")
                }
            }

            else -> {
                Log.d("ADD_NEW_USER", "No authenticated user found.")
            }
        }
    }

    suspend fun saveUserLocal(user: User) {
        roomdb.userDao().insertUser(
            user = UserEntity(
                userId = user.userId,
                email = user.email,
                photoUrl = user.photoUrl
            )
        )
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
        email: String,
        name: String? = "",
        age: Int? = 0,
        weight: Float? = 0.0f,
        height: Float? = 0.0f
    ) {
        val userId = auth.currentUser?.uid

        if (userId != null) {
            val userData = hashMapOf(
                "email" to email,
                "userId" to userId,
                "name" to name,
                "age" to age,
                "weight" to weight,
                "height" to height
            )

            try {
                firebasedb.collection("users").document(userId)
                    .set(userData)
                    .await()
                Log.d("USER", "updateUserData: ")
            } catch (e: Exception) {
                Log.e("USER", "Error updating user data", e)
            }
        }

    }


}
