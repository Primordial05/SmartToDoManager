package com.example.caexam.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.example.caexam.data.model.Task
import com.example.caexam.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TaskRepository {

    private val firestore = FirebaseFirestore.getInstance()

    init {
        // Enable offline persistence so tasks load
        // even without internet. Must be set before
        // any Firestore operation or it throws an
        // IllegalStateException
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        firestore.firestoreSettings = settings
    }

    private fun getUserTasksCollection(userId: String) =
        firestore
            .collection(Constants.COLLECTION_USERS)
            .document(userId)
            .collection(Constants.COLLECTION_TASKS)

    // Returns a real-time Flow of tasks for the user.
    // callbackFlow converts the Firestore snapshot
    // listener into a Kotlin Flow safely.
    fun observeTasks(userId: String): Flow<List<Task>> =
        callbackFlow {
            val listener = getUserTasksCollection(userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val tasks = snapshot?.documents
                        ?.mapNotNull { doc ->
                            doc.toObject(Task::class.java)
                        } ?: emptyList()
                    trySend(tasks)
                }
            // Remove listener when Flow is cancelled
            // to prevent memory leaks
            awaitClose { listener.remove() }
        }

    suspend fun addTask(task: Task): Result<String> {
        return try {
            val collection = getUserTasksCollection(task.userId)
            // Add document and get auto-generated ID
            val docRef = collection.add(task).await()
            // Write the ID back into the document
            // so it is always accessible from the object
            docRef.update("id", docRef.id).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> {
        return try {
            getUserTasksCollection(task.userId)
                .document(task.id)
                .set(task)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        return try {
            getUserTasksCollection(userId)
                .document(taskId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTaskById(userId: String, taskId: String): Result<Task> {
        return try {
            val doc = getUserTasksCollection(userId)
                .document(taskId)
                .get()
                .await()
            val task = doc.toObject(Task::class.java)
            if (task != null) {
                Result.success(task)
            } else {
                Result.failure(Exception("Task not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
