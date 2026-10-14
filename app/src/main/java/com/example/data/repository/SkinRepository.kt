package com.example.data.repository

import android.util.Log
import com.example.data.model.Skin
import com.example.data.model.UserSkin
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore-backed skins, creations and favorites. Reads are live snapshot listeners (served from the
 * offline cache first); writes resolve when the server acknowledges them.
 */
class SkinRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private fun skinsCollection() = db.collection("skins")
    private fun creationsRef(uid: String) = db.collection("users").document(uid).collection("creations")
    private fun favoritesRef(uid: String) = db.collection("users").document(uid).collection("favorites")

    private fun <T> Query.observe(label: String, map: (List<DocumentSnapshot>) -> T): Flow<T> = callbackFlow {
        val registration = addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "listen failed: $label (${error.code})", error)
                return@addSnapshotListener
            }
            if (snapshot != null) trySend(map(snapshot.documents))
        }
        awaitClose { registration.remove() }
    }

    /** Official catalog plus community skins, newest first. */
    // shortcut: first 200 skins only, no paging; add cursor pagination once the community grows.
    val skins: Flow<List<Skin>> = skinsCollection()
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(200)
        .observe("skins") { docs -> docs.mapNotNull { FirestoreMapper.skinFromMap(it.id, it.data) } }

    fun creations(uid: String): Flow<List<UserSkin>> =
        creationsRef(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .observe("creations/$uid") { docs ->
                docs.mapNotNull { doc ->
                    val createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    FirestoreMapper.creationFromMap(doc.id, doc.data, createdAt?.toDate()?.time)
                }
            }

    fun favoriteIds(uid: String): Flow<Set<String>> =
        favoritesRef(uid).observe("favorites/$uid") { docs -> docs.map { it.id }.toSet() }

    suspend fun setFavorite(uid: String, skinId: String, favorite: Boolean) {
        val doc = favoritesRef(uid).document(skinId)
        if (favorite) doc.set(mapOf("createdAt" to FieldValue.serverTimestamp())).await() else doc.delete().await()
    }

    fun newCreationId(uid: String): String = creationsRef(uid).document().id

    suspend fun saveCreation(uid: String, skin: UserSkin, isNew: Boolean) {
        val doc = creationsRef(uid).document(skin.id)
        val fields = FirestoreMapper.creationToMap(skin)
        if (isNew) {
            doc.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
        } else {
            // merge keeps the original createdAt, which the rules require to stay unchanged
            doc.set(fields, SetOptions.merge()).await()
        }
    }

    /** Deleting a creation also takes down its community copy. */
    suspend fun deleteCreation(uid: String, skin: UserSkin) {
        db.runBatch { batch ->
            batch.delete(creationsRef(uid).document(skin.id))
            skin.publishedSkinId?.let { batch.delete(skinsCollection().document(it)) }
        }.await()
    }

    /** Copies a creation into the public `skins` collection and links it back. Returns the new skin id. */
    suspend fun publish(uid: String, creatorName: String, skin: UserSkin): String {
        val published = skinsCollection().document()
        db.runBatch { batch ->
            batch.set(
                published,
                FirestoreMapper.communitySkinToMap(skin, uid, creatorName) + ("createdAt" to FieldValue.serverTimestamp())
            )
            batch.update(creationsRef(uid).document(skin.id), "publishedSkinId", published.id)
        }.await()
        return published.id
    }

    suspend fun unpublish(uid: String, skin: UserSkin) {
        val publishedId = skin.publishedSkinId ?: return
        db.runBatch { batch ->
            batch.delete(skinsCollection().document(publishedId))
            batch.update(creationsRef(uid).document(skin.id), "publishedSkinId", null)
        }.await()
    }

    private companion object {
        const val TAG = "SkinRepository"
    }
}
