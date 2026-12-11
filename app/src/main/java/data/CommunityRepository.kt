
package data

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class CommunityData(
    val communityId: String,
    val name: String,
    val description: String,
    val imageUrl: String?,
    val createdAt: Long
)

data class CommunityTripData(
    val tripId: String,
    val communityId: String,
    val title: String,
    val dateLabel: String,
    val meetupPlace: String?,
    val meetupTime: String?,
    val hostName: String?,
    val durationLabel: String?,
    val itinerary: List<String>,
    val categories: List<String>
)

data class CommunityMemberData(
    val userId: String,
    val communityId: String,
    val displayName: String,
    val joinedAt: Long
)

data class CommunityPostData(
    val postId: String,
    val communityId: String,
    val userId: String,
    val authorName: String,
    val content: String,
    val createdAt: Long
)

class CommunityRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun getCommunities(): Task<List<CommunityData>> {
        return firestore.collection("communities")
            .get()
            .continueWith { task ->
                task.result.documents.map { document ->
                    CommunityData(
                        communityId = document.id,
                        name = document.getString("name").orEmpty(),
                        description = document.getString("description").orEmpty(),
                        imageUrl = document.getString("imageUrl"),
                        createdAt = document.getTimestamp("createdAt")
                            ?.toDate()?.time ?: 0L
                    )
                }
            }
    }

    fun getCommunityTrips(
        communityId: String
    ): Task<List<CommunityTripData>> {
        return firestore.collection("trips")
            .whereEqualTo("communityId", communityId)
            .get()
            .continueWith { task ->
                task.result.documents.mapNotNull { document ->

                    val title = document.getString("title")
                        ?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null

                    CommunityTripData(
                        tripId = document.id,
                        communityId = communityId,
                        title = title,
                        dateLabel = document.getString("dateLabel").orEmpty(),
                        meetupPlace = document.getString("meetupPlace"),
                        meetupTime = document.getString("meetupTime"),
                        hostName = document.getString("hostName"),
                        durationLabel = document.getString("durationLabel"),
                        itinerary = (document.get("itinerary") as? List<*>)
                            .orEmpty().filterIsInstance<String>(),
                        categories = (document.get("categories") as? List<*>)
                            .orEmpty().filterIsInstance<String>()
                    )
                }
            }
    }

    private fun joinedCommunityDocument(
        communityId: String
    ): DocumentReference? {

        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return null

        return firestore.collection("users")
            .document(userId)
            .collection("joinedCommunities")
            .document(communityId)
    }

    fun hasJoinedCommunity(communityId: String): Task<Boolean> {
        val membership = joinedCommunityDocument(communityId)
            ?: return Tasks.forException(
                IllegalStateException("Sign in first.")
            )

        return membership.get().continueWith { task ->
            task.result.exists()
        }
    }

    fun joinCommunity(communityId: String): Task<Unit> {
        val user = FirebaseAuth.getInstance().currentUser
            ?: return Tasks.forException(
                IllegalStateException("Sign in first.")
            )

        val userId = user.uid

        val membership = firestore.collection("users")
            .document(userId)
            .collection("joinedCommunities")
            .document(communityId)

        val member = firestore.collection("communityMembers")
            .document("${communityId}_$userId")

        val displayName = user.displayName
            ?: user.email?.substringBefore("@")
            ?: "Member"

        val batch = firestore.batch()

        batch.set(
            membership,
            mapOf("joinedAt" to FieldValue.serverTimestamp())
        )

        batch.set(
            member,
            mapOf(
                "userId" to userId,
                "communityId" to communityId,
                "displayName" to displayName,
                "joinedAt" to FieldValue.serverTimestamp()
            )
        )

        return batch.commit().continueWith { Unit }
    }

    fun leaveCommunity(communityId: String): Task<Void> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in first.")
            )

        val membership = firestore.collection("users")
            .document(userId)
            .collection("joinedCommunities")
            .document(communityId)

        val member = firestore.collection("communityMembers")
            .document("${communityId}_$userId")

        val batch = firestore.batch()
        batch.delete(membership)
        batch.delete(member)

        return batch.commit()
    }

    fun getCommunityMembers(
        communityId: String
    ): Task<List<CommunityMemberData>> {

        return firestore.collection("communityMembers")
            .whereEqualTo("communityId", communityId)
            .get()
            .continueWith { task ->
                task.result.documents.map { document ->
                    CommunityMemberData(
                        userId = document.getString("userId").orEmpty(),
                        communityId = communityId,
                        displayName = document.getString("displayName").orEmpty(),
                        joinedAt = document.getTimestamp("joinedAt")
                            ?.toDate()?.time ?: 0L
                    )
                }
            }
    }

    fun getCommunityPosts(
        communityId: String
    ): Task<List<CommunityPostData>> {

        return firestore.collection("communityPosts")
            .whereEqualTo("communityId", communityId)
            .get()
            .continueWith { task ->
                task.result.documents.map { document ->
                    CommunityPostData(
                        postId = document.id,
                        communityId = communityId,
                        userId = document.getString("userId").orEmpty(),
                        authorName = document.getString("authorName").orEmpty(),
                        content = document.getString("content").orEmpty(),
                        createdAt = document.getTimestamp("createdAt")
                            ?.toDate()?.time ?: 0L
                    )
                }
            }
    }

    // Add a new community post
    fun addCommunityPost(
        communityId: String,
        content: String
    ): Task<Void> {

        val user = FirebaseAuth.getInstance().currentUser
            ?: return Tasks.forException(
                IllegalStateException("Sign in to create a post.")
            )

        val cleanContent = content.trim()

        if (cleanContent.isBlank()) {
            return Tasks.forException(
                IllegalArgumentException("Post cannot be empty.")
            )
        }

        val post = hashMapOf(
            "communityId" to communityId,
            "userId" to user.uid,
            "authorName" to (
                    user.displayName
                        ?: user.email?.substringBefore("@")
                        ?: "Member"
                    ),
            "content" to cleanContent,
            "createdAt" to FieldValue.serverTimestamp()
        )

        return firestore.collection("communityPosts")
            .document()
            .set(post)
    }

    // Delete a community post (owner only)
    fun deleteCommunityPost(postId: String): Task<Void> {

        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(
                IllegalStateException("Sign in to delete a post.")
            )

        val postReference = firestore.collection("communityPosts")
            .document(postId)

        return postReference.get().continueWithTask { task ->

            val post = task.result

            if (!post.exists()) {
                return@continueWithTask Tasks.forException<Void>(
                    IllegalStateException("Post not found.")
                )
            }

            if (post.getString("userId") != userId) {
                return@continueWithTask Tasks.forException<Void>(
                    SecurityException("You can only delete your own posts.")
                )
            }

            postReference.delete()
        }
    }
}
