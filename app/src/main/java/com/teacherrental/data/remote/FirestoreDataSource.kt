package com.teacherrental.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Generic coroutine + Flow wrapper around Cloud Firestore collections and documents.
 */
class FirestoreDataSource(
    private val firestore: FirebaseFirestore
) {
    suspend fun <T : Any> getDocument(collection: String, documentId: String, clazz: Class<T>): T? {
        return firestore.collection(collection).document(documentId).get().await().toObject(clazz)
    }

    suspend fun setDocument(collection: String, documentId: String, data: Any, merge: Boolean = false) {
        val docRef = firestore.collection(collection).document(documentId)
        if (merge) {
            docRef.set(data, SetOptions.merge()).await()
        } else {
            docRef.set(data).await()
        }
    }

    suspend fun updateFields(collection: String, documentId: String, fields: Map<String, Any?>) {
        firestore.collection(collection).document(documentId).update(fields).await()
    }

    suspend fun deleteDocument(collection: String, documentId: String) {
        firestore.collection(collection).document(documentId).delete().await()
    }

    fun <T : Any> observeCollection(
        collection: String,
        clazz: Class<T>,
        orderByField: String? = null,
        descending: Boolean = true
    ): Flow<List<T>> = callbackFlow {
        var query: Query = firestore.collection(collection)
        if (!orderByField.isNullOrBlank()) {
            query = query.orderBy(
                orderByField,
                if (descending) Query.Direction.DESCENDING else Query.Direction.ASCENDING
            )
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching { doc.toObject(clazz) }.getOrNull()
            }.orEmpty()
            trySend(items)
        }
        awaitClose { listener.remove() }
    }

    fun <T : Any> observeWhereEqualTo(
        collection: String,
        field: String,
        value: Any,
        clazz: Class<T>
    ): Flow<List<T>> = callbackFlow {
        val listener = firestore.collection(collection)
            .whereEqualTo(field, value)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { doc.toObject(clazz) }.getOrNull()
                }.orEmpty()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    fun <T : Any> observeWhereIn(
        collection: String,
        field: String,
        values: List<Any>,
        clazz: Class<T>
    ): Flow<List<T>> = callbackFlow {
        if (values.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = firestore.collection(collection)
            .whereIn(field, values)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { doc.toObject(clazz) }.getOrNull()
                }.orEmpty()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    fun <T : Any> observeDocument(
        collection: String,
        documentId: String,
        clazz: Class<T>
    ): Flow<T?> = callbackFlow {
        val listener = firestore.collection(collection)
            .document(documentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val item = runCatching { snapshot?.toObject(clazz) }.getOrNull()
                trySend(item)
            }
        awaitClose { listener.remove() }
    }

    suspend fun setSubdocument(
        parentCollection: String,
        parentDocId: String,
        subcollection: String,
        documentId: String,
        data: Any
    ) {
        firestore.collection(parentCollection)
            .document(parentDocId)
            .collection(subcollection)
            .document(documentId)
            .set(data)
            .await()
    }

    fun <T : Any> observeSubcollection(
        parentCollection: String,
        parentDocId: String,
        subcollection: String,
        clazz: Class<T>,
        orderByField: String? = null
    ): Flow<List<T>> = callbackFlow {
        var query: Query = firestore.collection(parentCollection)
            .document(parentDocId)
            .collection(subcollection)
        if (!orderByField.isNullOrBlank()) {
            query = query.orderBy(orderByField, Query.Direction.ASCENDING)
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching { doc.toObject(clazz) }.getOrNull()
            }.orEmpty()
            trySend(items)
        }
        awaitClose { listener.remove() }
    }
}
