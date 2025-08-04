package io.getstream.ai.chat.core.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import com.skydoves.firebase.database.ktx.flow
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.ChannelsSnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

@Singleton
class ChannelsRepositoryImpl @Inject constructor(
	private val databaseReference: DatabaseReference,
	private val json: Json
) : ChannelsRepository {

	override fun fetchChannels(): Flow<Result<ChannelsSnapshot>> = callbackFlow {
		val userId = getCurrentUserId()
		if (userId == null) {
			trySend(Result.success(ChannelsSnapshot(emptyMap())))
			close()
			return@callbackFlow
		}

		val ref = databaseReference.child("channels").child(userId)

		val listener = object : ValueEventListener {
			override fun onDataChange(snapshot: DataSnapshot) {
				try {
					val map = snapshot.children.associate { child ->
						val channel = child.getValue(Channel::class.java)
						val id = child.key.orEmpty()
						id to channel!!
					}
					trySend(Result.success(ChannelsSnapshot(map)))
				} catch (e: Exception) {
					trySend(Result.failure(e))
				}
			}

			override fun onCancelled(error: DatabaseError) {
				trySend(Result.failure(error.toException()))
			}
		}

		ref.addValueEventListener(listener)
		awaitClose { ref.removeEventListener(listener) }
	}


	override suspend fun addChannel(channel: Channel) {
		val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
		databaseReference
			.child("channels")
			.child(uid)
			.child(channel.id)
			.setValue(channel)
	}

	private fun getCurrentUserId(): String? {
		return FirebaseAuth.getInstance().currentUser?.uid
	}
}
