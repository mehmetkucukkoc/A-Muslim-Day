package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.HatimGroup
import com.example.util.GoogleAuthHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class HatimGroupsRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val groupsCollection = firestore.collection("hatim_groups")
    private val TAG = "HatimGroupsRepository"

    suspend fun createGroup(groupName: String, creatorName: String): Result<String> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return Result.failure(Exception("Oturum açmanız gerekiyor (Google ile giriş yapın)."))
            }
            val uid = user.uid
            val name = if (creatorName.isNotBlank()) creatorName else (user.displayName ?: "Müslüman Kul")
            val joinCode = (100000..999999).random().toString()
            
            val docRef = groupsCollection.document()
            val group = HatimGroup(
                id = docRef.id,
                groupName = groupName,
                creatorUid = uid,
                creatorName = name,
                joinCode = joinCode,
                createdAt = System.currentTimeMillis(),
                members = mapOf(uid to name),
                juzAssignments = emptyMap(),
                completedJuzList = emptyList()
            )
            docRef.set(group).await()
            Result.success(joinCode)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating hatim group", e)
            Result.failure(e)
        }
    }

    suspend fun joinGroup(joinCode: String, userName: String): Result<HatimGroup> {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                return Result.failure(Exception("Oturum açmanız gerekiyor (Google ile giriş yapın)."))
            }
            val uid = user.uid
            val name = if (userName.isNotBlank()) userName else (user.displayName ?: "Müslüman Kul")

            val querySnapshot = groupsCollection.whereEqualTo("joinCode", joinCode.trim()).get().await()
            if (querySnapshot.isEmpty) {
                return Result.failure(Exception("Bu kodla eşleşen hatim grubu bulunamadı."))
            }

            val doc = querySnapshot.documents[0]
            val group = doc.toObject(HatimGroup::class.java) ?: return Result.failure(Exception("Grup verisi okunamadı."))

            val updatedMembers = group.members.toMutableMap()
            updatedMembers[uid] = name

            doc.reference.update("members", updatedMembers).await()
            Result.success(group.copy(members = updatedMembers))
        } catch (e: Exception) {
            Log.e(TAG, "Error joining hatim group", e)
            Result.failure(e)
        }
    }

    fun observeUserGroups(): Flow<List<HatimGroup>> = callbackFlow {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val uid = user.uid
        val subscription = groupsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Listen failed.", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(HatimGroup::class.java) }
                        .filter { it.members.containsKey(uid) || it.creatorUid == uid }
                        .sortedByDescending { it.createdAt }
                    trySend(list)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun toggleJuzCompletion(groupId: String, juzNumber: Int, assignedUid: String?): Result<Unit> {
        return try {
            val docRef = groupsCollection.document(groupId)
            val snapshot = docRef.get().await()
            val group = snapshot.toObject(HatimGroup::class.java) ?: return Result.failure(Exception("Grup bulunamadı."))

            val currentCompleted = group.completedJuzList.toMutableList()
            val currentAssignments = group.juzAssignments.toMutableMap()
            val partKey = "juz_$juzNumber"

            if (currentCompleted.contains(juzNumber)) {
                currentCompleted.remove(juzNumber)
                currentAssignments.remove(partKey)
            } else {
                currentCompleted.add(juzNumber)
                if (assignedUid != null) {
                    currentAssignments[partKey] = assignedUid
                }
            }

            docRef.update(
                mapOf(
                    "completedJuzList" to currentCompleted,
                    "juzAssignments" to currentAssignments
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating juz completion", e)
            Result.failure(e)
        }
    }

    suspend fun assignJuz(groupId: String, juzNumber: Int, uid: String): Result<Unit> {
        return try {
            val docRef = groupsCollection.document(groupId)
            val snapshot = docRef.get().await()
            val group = snapshot.toObject(HatimGroup::class.java) ?: return Result.failure(Exception("Grup bulunamadı."))

            val currentAssignments = group.juzAssignments.toMutableMap()
            val partKey = "juz_$juzNumber"
            currentAssignments[partKey] = uid

            docRef.update("juzAssignments", currentAssignments).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error assigning juz", e)
            Result.failure(e)
        }
    }
}
