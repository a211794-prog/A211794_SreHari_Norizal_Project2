package com.example.a211794_srehari_norizal_project2.data.cloud

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class FirestoreRepository {

    companion object {
        // Quick Q&A edit point: change collection name here
        const val COLLECTION_NAME = "community_sessions"
    }

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun isAvailable(): Boolean = firestore != null

    fun observeCommunitySessions(
        onUpdate: (List<CommunitySession>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        val db = firestore
        if (db == null) {
            onError("Firebase is not initialized. Verify app/google-services.json and sync Gradle.")
            return null
        }

        return db.collection(COLLECTION_NAME)
            .orderBy("timestampMillis", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Failed to listen to Firestore updates.")
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    CommunitySession(
                        docId = doc.id,
                        author = doc.getString("author") ?: "Anonymous",
                        title = doc.getString("title") ?: "Untitled Session",
                        eqPreset = doc.getString("eqPreset") ?: "Flat",
                        outputDevice = doc.getString("outputDevice") ?: "IEM",
                        durationMins = (doc.getLong("durationMins") ?: 0L).toInt(),
                        estimatedDb = (doc.getLong("estimatedDb") ?: 78L).toInt(),
                        motionRiskLevel = doc.getString("motionRiskLevel") ?: "LOW",
                        note = doc.getString("note") ?: "",
                        likes = (doc.getLong("likes") ?: 0L).toInt(),
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L
                    )
                } ?: emptyList()

                onUpdate(items)
            }
    }

    fun publishSession(
        author: String,
        title: String,
        eqPreset: String,
        outputDevice: String,
        durationMins: Int,
        estimatedDb: Int,
        motionRiskLevel: String,
        note: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val db = firestore
        if (db == null) {
            onFailure("Firebase is not configured. Add google-services.json inside app/.")
            return
        }

        val payload = hashMapOf(
            "author" to author.ifBlank { "Sre Hari (A211794)" },
            "title" to title.trim(),
            "eqPreset" to eqPreset.ifBlank { "Flat Reference" },
            "outputDevice" to outputDevice.ifBlank { "Simgot EW200" },
            "durationMins" to durationMins,
            "estimatedDb" to estimatedDb,
            "motionRiskLevel" to motionRiskLevel,
            "note" to note.trim(),
            "likes" to 0,
            "timestampMillis" to System.currentTimeMillis()
        )

        db.collection(COLLECTION_NAME)
            .add(payload)
            .addOnSuccessListener { docRef -> onSuccess(docRef.id) }
            .addOnFailureListener { e -> onFailure(e.localizedMessage ?: "Firestore upload failed.") }
    }

    fun incrementLike(
        docId: String,
        onFailure: (String) -> Unit
    ) {
        val db = firestore ?: return
        db.collection(COLLECTION_NAME)
            .document(docId)
            .update("likes", FieldValue.increment(1))
            .addOnFailureListener { e -> onFailure(e.localizedMessage ?: "Unable to update cheer count.") }
    }

    fun deleteSession(
        docId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val db = firestore
        if (db == null) {
            onFailure("Firebase is not configured.")
            return
        }
        db.collection(COLLECTION_NAME)
            .document(docId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e.localizedMessage ?: "Delete failed.") }
    }
}
