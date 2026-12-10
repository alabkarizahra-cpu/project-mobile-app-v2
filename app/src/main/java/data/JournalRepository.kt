package data


import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class JournalEntry(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val description: String = "",
    val date: String = ""
)

class JournalRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun addEntry(entry: JournalEntry): Task<Void> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to save a memory."))

        return firestore.collection("users").document(userId)
            .collection("journalEntries").document()
            .set(
                mapOf(
                    "title" to entry.title,
                    "location" to entry.location,
                    "description" to entry.description,
                    "date" to entry.date
                )
            )
    }
    fun updateEntry(entry: JournalEntry): Task<Void> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to edit a memory."))

        if (entry.id.isBlank()) {
            return Tasks.forException(IllegalArgumentException("Missing journal entry ID."))
        }

        val document = firestore.collection("users")
            .document(userId)
            .collection("journalEntries")
            .document(entry.id)

        val changes = mapOf(
            "title" to entry.title,
            "location" to entry.location,
            "description" to entry.description,
            "date" to entry.date
        )

        return firestore.runTransaction<Void> { transaction ->
            val snapshot = transaction.get(document)
            if (!snapshot.exists()) {
                throw IllegalStateException("This journal entry no longer exists.")
            }

            transaction.update(document, changes)
            null
        }
    }
    fun getEntries(): Task<List<JournalEntry>> {
        val userId = auth.currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sign in to view your memories."))

        return firestore.collection("users").document(userId)
            .collection("journalEntries")
            .get()
            .continueWith { task ->
                task.result.documents.mapNotNull { document ->
                    document.toObject(JournalEntry::class.java)?.copy(id = document.id)
                }.sortedByDescending { it.date }
            }
    }
}