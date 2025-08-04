package io.getstream.ai.chat.core.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import io.getstream.ai.chat.core.data.local.getCurrentUserId
import io.getstream.ai.chat.core.model.Message
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessagesRepositoryImpl @Inject constructor(
  private val database: FirebaseDatabase
) : MessagesRepository {

  private val databaseReference = database.reference
  private val localCache = mutableMapOf<String, List<Message>>()

  override fun getMessages(channelId: String): Flow<List<Message>> = callbackFlow {
    val user = FirebaseAuth.getInstance().currentUser
    val userId = user?.uid

    if (userId == null) {
      Log.e("MessagesRepo", "❌ Firebase user is null — returning empty list")
      trySend(emptyList()).isSuccess
      close() // Or keep it open with return@callbackFlow
      return@callbackFlow
    }

    val ref = databaseReference
      .child("messages")
      .child(userId)
      .child(channelId)
      .orderByChild("createdAt")

    val listener = object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        val list = snapshot.children.mapNotNull { it.getValue(Message::class.java) }
        trySend(list).isSuccess
      }

      override fun onCancelled(error: DatabaseError) {
        Log.e("MessagesRepo", "❌ Firebase read cancelled: ${error.message}")
        trySend(emptyList()).isSuccess
        // ❌ Don't crash: just close gracefully
        close()
      }
    }

    localCache[channelId]?.let {
      trySend(it).isSuccess
    }

    ref.addValueEventListener(listener)
    awaitClose { ref.removeEventListener(listener) }
  }


  override suspend fun addMessage(channelId: String, message: Message) {
    val userId = getCurrentUserId()
    try {
      databaseReference
        .child("messages")
        .child(userId)
        .child(channelId)
        .child(message.id)
        .setValue(message)
        .await()
    } catch (e: Exception) {
      Log.e("MessagesRepository", "Error adding message", e)
    }
  }

  override suspend fun hasPreviousMessages(channelId: String): Boolean {
    val userId = getCurrentUserId()
    val snapshot = databaseReference
      .child("messages")
      .child(userId)
      .child(channelId)
      .limitToFirst(1)
      .get()
      .await()

    return snapshot.exists()
  }

}

