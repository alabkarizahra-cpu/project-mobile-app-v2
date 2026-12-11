package data

import com.example.project_mobile_app.R
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import ui.screens.AdditionalExperienceData
import ui.screens.PlaceExperience
import ui.screens.RiyadhDemoData
import ui.screens.TravelerReview

class ExperiencesRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("experiences")

    private val localCatalog: List<PlaceExperience> =
        (RiyadhDemoData.places + AdditionalExperienceData.places).distinctBy { it.id }

    fun getExperiences(): Task<List<PlaceExperience>> {
        return collection.get().continueWith { task ->
            if (!task.isSuccessful) {
                return@continueWith localCatalog
            }

            val docs = task.result?.documents.orEmpty()
            if (docs.isEmpty()) {
                seedDefaultExperiences()
                return@continueWith localCatalog
            }

            val localById = localCatalog.associateBy { it.id }

            docs.mapNotNull { doc ->
                val id = doc.id
                val fallback = localById[id]

                PlaceExperience(
                    id = id,
                    title = doc.getString("title") ?: fallback?.title ?: return@mapNotNull null,
                    categoryBadge = doc.getString("categoryBadge") ?: fallback?.categoryBadge.orEmpty(),
                    filterCategory = doc.getString("filterCategory") ?: fallback?.filterCategory.orEmpty(),
                    rating = doc.getDouble("rating") ?: fallback?.rating ?: 4.8,
                    reviewCount = (doc.getLong("reviewCount")?.toInt()) ?: fallback?.reviewCount ?: 0,
                    distanceText = doc.getString("distanceText") ?: fallback?.distanceText.orEmpty(),
                    locationText = doc.getString("locationText") ?: fallback?.locationText.orEmpty(),
                    durationText = doc.getString("durationText") ?: fallback?.durationText.orEmpty(),
                    entryType = doc.getString("entryType") ?: fallback?.entryType.orEmpty(),
                    hoursText = doc.getString("hoursText") ?: fallback?.hoursText.orEmpty(),
                    storyTitle = doc.getString("storyTitle") ?: fallback?.storyTitle.orEmpty(),
                    storyDescription = doc.getString("storyDescription") ?: fallback?.storyDescription.orEmpty(),
                    expectDescription = doc.getString("expectDescription") ?: fallback?.expectDescription.orEmpty(),
                    tipText = doc.getString("tipText") ?: fallback?.tipText.orEmpty(),
                    savedPlanName = doc.getString("savedPlanName") ?: fallback?.savedPlanName.orEmpty(),
                    imageRes = fallback?.imageRes ?: resolveDrawableById(id),
                    mapXFraction = (doc.getDouble("mapXFraction")?.toFloat()) ?: fallback?.mapXFraction ?: 0.5f,
                    mapYFraction = (doc.getDouble("mapYFraction")?.toFloat()) ?: fallback?.mapYFraction ?: 0.5f,
                    review = fallback?.review ?: TravelerReview(
                        initials = "LL",
                        authorName = "LocalLens Traveler",
                        rating = 5,
                        date = "2026",
                        comment = "Great local experience!"
                    )
                )
            }
        }
    }

    private fun seedDefaultExperiences() {
        localCatalog.forEach { place ->
            collection.document(place.id).set(
                mapOf(
                    "id" to place.id,
                    "title" to place.title,
                    "categoryBadge" to place.categoryBadge,
                    "filterCategory" to place.filterCategory,
                    "rating" to place.rating,
                    "reviewCount" to place.reviewCount,
                    "distanceText" to place.distanceText,
                    "locationText" to place.locationText,
                    "durationText" to place.durationText,
                    "entryType" to place.entryType,
                    "hoursText" to place.hoursText,
                    "storyTitle" to place.storyTitle,
                    "storyDescription" to place.storyDescription,
                    "expectDescription" to place.expectDescription,
                    "tipText" to place.tipText,
                    "savedPlanName" to place.savedPlanName,
                    "mapXFraction" to place.mapXFraction,
                    "mapYFraction" to place.mapYFraction
                )
            )
        }
    }

    private fun resolveDrawableById(id: String): Int {
        return when (id) {
            "boulevard_city" -> R.drawable.boulevard_city
            "diriyah_turaif" -> R.drawable.diriyah_turaif
            "bujairi_terrace" -> R.drawable.bujairi_terrace
            "najd_village" -> R.drawable.najd_village
            "sulaimaniyah_cafe" -> R.drawable.riyadh_cafe
            "kafd_riyadh" -> R.drawable.kafd_riyadh
            "souq_al_zal" -> R.drawable.souq_al_zal
            "diriyah_crafts" -> R.drawable.diriyah_crafts
            "qaisariyah" -> R.drawable.qaisariyah_souq
            else -> R.drawable.boulevard_city
        }
    }
}