package ui.screens

import androidx.annotation.DrawableRes
import com.example.project_mobile_app.R

data class PlaceExperience(
    val id: String,
    val title: String,
    val categoryBadge: String,
    val filterCategory: String,
    val rating: Double,
    val reviewCount: Int,
    val distanceText: String,
    val locationText: String,
    val durationText: String,
    val entryType: String,
    val hoursText: String,
    val storyTitle: String,
    val storyDescription: String,
    val expectDescription: String,
    val tipText: String,
    val savedPlanName: String,
    @DrawableRes val imageRes: Int,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val review: TravelerReview
)

data class TravelerReview(
    val initials: String,
    val authorName: String,
    val rating: Int,
    val date: String,
    val comment: String
)

object RiyadhDemoData {
    val places = listOf(
        PlaceExperience(
            id = "boulevard_city",
            title = "Boulevard City",
            categoryBadge = "Entertainment · Food",
            filterCategory = "Entertainment",
            rating = 4.9,
            reviewCount = 512,
            distanceText = "",
            locationText = "Hittin, Riyadh",
            durationText = "Allow 3 hours",
            entryType = "Free / Zone tickets",
            hoursText = "Demo hours · 16:00–02:00",
            storyTitle = "Riyadh's Vibrant Entertainment Hub",
            storyDescription = "Experience dazzling neon screens, musical fountain shows, international dining, and live theaters in the heart of Hittin.",
            expectDescription = "Dancing fountain performances, outdoor cafes, gaming arcades, and global restaurants.",
            tipText = "Arrive around Maghrib to catch the fountain lights turning on and avoid peak weekend parking.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.boulevard_city,
            mapXFraction = 0.22f,
            mapYFraction = 0.20f,
            review = TravelerReview(
                initials = "LA",
                authorName = "Lama Al-Harbi",
                rating = 5,
                date = "15 Nov 2026",
                comment = "The dancing fountain show at night and the outdoor cafes make it unbeatable!"
            )
        ),
        PlaceExperience(
            id = "diriyah_turaif",
            title = "At-Turaif, Diriyah",
            categoryBadge = "Heritage · UNESCO",
            filterCategory = "Heritage",
            rating = 4.9,
            reviewCount = 340,
            distanceText = "",
            locationText = "Diriyah, Riyadh",
            durationText = "Allow 2 hours",
            entryType = "Ticketed entry",
            hoursText = "Demo hours · 10:00–23:00",
            storyTitle = "Birthplace of the First Saudi State",
            storyDescription = "Walk through historic Najdi mud-brick palaces, open-air courtyards, and interactive heritage museums overlooking Wadi Hanifah.",
            expectDescription = "Salwa Palace, guided cultural walks, traditional Najdi architecture, and historic exhibitions.",
            tipText = "Book your entry pass online in advance and visit late afternoon for golden sunset views.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.diriyah_turaif,
            mapXFraction = 0.44f,
            mapYFraction = 0.34f,
            review = TravelerReview(
                initials = "SA",
                authorName = "Sara Al-Qahtani",
                rating = 5,
                date = "14 Nov 2026",
                comment = "The Najdi mud architecture at sunset is breathtaking. A must-visit in Riyadh!"
            )
        ),
        PlaceExperience(
            id = "bujairi_terrace",
            title = "Bujairi Terrace",
            categoryBadge = "Food · Dining",
            filterCategory = "Food",
            rating = 4.8,
            reviewCount = 290,
            distanceText = "",
            locationText = "Diriyah, Riyadh",
            durationText = "Allow 2 hours",
            entryType = "Dining pass",
            hoursText = "Demo hours · 09:00–00:00",
            storyTitle = "Fine Dining Overlooking At-Turaif",
            storyDescription = "Enjoy Saudi and international restaurants on palm-lined stone terraces with panoramic views of historic Diriyah across the valley.",
            expectDescription = "Takya Saudi cuisine, specialty coffee lounges, upscale restaurants, and palm oasis walkways.",
            tipText = "Reserve a terrace table right before sunset for the best view of illuminated At-Turaif.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.bujairi_terrace,
            mapXFraction = 0.72f,
            mapYFraction = 0.22f,
            review = TravelerReview(
                initials = "MA",
                authorName = "Maha Al-Dosari",
                rating = 5,
                date = "10 Nov 2026",
                comment = "Amazing food and views of Diriyah. Highly recommend booking dinner outdoors."
            )
        ),
        PlaceExperience(
            id = "najd_village",
            title = "Najd Village Restaurant",
            categoryBadge = "Food · Traditional",
            filterCategory = "Food",
            rating = 4.8,
            reviewCount = 430,
            distanceText = "",
            locationText = "Al Olaya, Riyadh",
            durationText = "Allow 1.5 hours",
            entryType = "Menu pricing",
            hoursText = "Demo hours · 12:30–00:00",
            storyTitle = "Authentic Saudi Najdi Hospitality",
            storyDescription = "Dine in traditional mud-walled majlis rooms on floor cushions while tasting classic Kabsa, Jareesh, Matazeez, and Henaini.",
            expectDescription = "Traditional floor seating, authentic Saudi platters, Arabic coffee with dates, and heritage decor.",
            tipText = "Order the Najdi Sufra platter if you are with a group to sample all traditional dishes.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.najd_village,
            mapXFraction = 0.24f,
            mapYFraction = 0.56f,
            review = TravelerReview(
                initials = "FA",
                authorName = "Fatima Al-Arfaj",
                rating = 5,
                date = "12 Nov 2026",
                comment = "Best Jareesh and Kabsa in Riyadh! The traditional majlis seating feels so authentic."
            )
        ),
        PlaceExperience(
            id = "sulaimaniyah_cafe",
            title = "Sulaimaniyah Cafe",
            categoryBadge = "Food · Cafe",
            filterCategory = "Food",
            rating = 4.7,
            reviewCount = 195,
            distanceText = "",
            locationText = "As Sulaimaniyah, Riyadh",
            durationText = "Allow 1 hour",
            entryType = "Menu pricing",
            hoursText = "Demo hours · 07:00–23:30",
            storyTitle = "Local Roastery & Cozy Courtyard",
            storyDescription = "Unwind in a serene Riyadh cafe serving locally roasted V60 pour-overs, Saudi cardamom lattes, and freshly baked pistachio croissants.",
            expectDescription = "Single-origin Saudi coffee beans, quiet study corners, shaded patio, and artisanal desserts.",
            tipText = "Try their signature iced cardamom latte and date cake in the late afternoon.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.riyadh_cafe,
            mapXFraction = 0.64f,
            mapYFraction = 0.42f,
            review = TravelerReview(
                initials = "GH",
                authorName = "Ghaida Al-Qarni",
                rating = 5,
                date = "9 Nov 2026",
                comment = "Super cozy vibe and great V60 coffee! Perfect spot to chill with friends."
            )
        ),
        PlaceExperience(
            id = "kafd_riyadh",
            title = "KAFD Wadi Walk",
            categoryBadge = "Entertainment · Food",
            filterCategory = "Entertainment",
            rating = 4.8,
            reviewCount = 275,
            distanceText = "",
            locationText = "Al Aqiq, Riyadh",
            durationText = "Allow 1.5 hours",
            entryType = "Free entry",
            hoursText = "Demo hours · 08:00–01:00",
            storyTitle = "Riyadh's Futuristic Skyline & Dining",
            storyDescription = "Stroll beneath award-winning geometric skyscrapers, shaded skybridges, and sleek outdoor plazas lined with trendy cafes and restaurants.",
            expectDescription = "Modern architectural landmarks, KAFD Grand Mosque, outdoor dining plazas, and evening walks.",
            tipText = "Best visited after 5 PM when the towers light up and the outdoor restaurant terraces open.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.kafd_riyadh,
            mapXFraction = 0.72f,
            mapYFraction = 0.62f,
            review = TravelerReview(
                initials = "DA",
                authorName = "Dana Al-Shehri",
                rating = 5,
                date = "6 Nov 2026",
                comment = "Feels like walking in the future! Amazing restaurants and coffee spots."
            )
        ),
        PlaceExperience(
            id = "souq_al_zal",
            title = "Souq Al-Zal",
            categoryBadge = "Crafts · Heritage",
            filterCategory = "Crafts",
            rating = 4.7,
            reviewCount = 189,
            distanceText = "",
            locationText = "Ad Dirah, Riyadh",
            durationText = "Allow 1 hour",
            entryType = "Free entry",
            hoursText = "Demo hours · 15:30–22:30",
            storyTitle = "Riyadh's Oldest Traditional Market",
            storyDescription = "Discover handwoven Sadu carpets, antique brass dallahs, oud incense, and lively traditional auctions in the heart of old Riyadh.",
            expectDescription = "Handcrafted textiles, vintage collectibles, local Saudi coffee spots, and historic Qasr Al Hukm nearby.",
            tipText = "Visit after Asr prayer when the shops open up and the alleys come alive.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.souq_al_zal,
            mapXFraction = 0.28f,
            mapYFraction = 0.80f,
            review = TravelerReview(
                initials = "RM",
                authorName = "Reem Al-Mutairi",
                rating = 5,
                date = "2 Nov 2026",
                comment = "Found authentic handmade Sadu cushions and amazing oud. Very friendly shopkeepers."
            )
        ),
        PlaceExperience(
            id = "diriyah_crafts",
            title = "Diriyah Crafts Workshop",
            categoryBadge = "Crafts · Culture",
            filterCategory = "Crafts",
            rating = 4.9,
            reviewCount = 142,
            distanceText = "",
            locationText = "Al Bujairi, Diriyah",
            durationText = "Allow 1 hour",
            entryType = "Free entry",
            hoursText = "Demo hours · 10:00–21:00",
            storyTitle = "Live Najdi Pottery & Palm Weaving",
            storyDescription = "Watch Saudi artisans shape clay pottery, weave colorful Sadu patterns, and craft traditional palm-frond baskets live.",
            expectDescription = "Interactive pottery & weaving demonstrations, handmade souvenirs, and local artist galleries.",
            tipText = "Ask the artisans about trying a quick pottery wheel session.",
            savedPlanName = "Saved to Riyadh weekend",
            imageRes = R.drawable.diriyah_crafts,
            mapXFraction = 0.70f,
            mapYFraction = 0.82f,
            review = TravelerReview(
                initials = "JA",
                authorName = "Jawahir Hazazi",
                rating = 5,
                date = "1 Nov 2026",
                comment = "Loved watching the live Sadu weaving and picking up handmade ceramic cups!"
            )
        )
    )
}

object AdditionalExperienceData {
    val places = listOf(
        PlaceExperience(
            id = "qaisariyah",
            title = "Qaisariyah Souq",
            categoryBadge = "Heritage · Traditional Market",
            filterCategory = "Heritage",
            rating = 4.8,
            reviewCount = 0,
            distanceText = "",
            locationText = "Al-Ahsa, Saudi Arabia",
            durationText = "Duration not specified",
            entryType = "Check entry details",
            hoursText = "Check opening hours",
            storyTitle = "Traditional Heritage Market",
            storyDescription = "Historic covered market with spices, textiles, and local stories.",
            expectDescription = "Traditional shops, local crafts and heritage.",
            tipText = "Confirm opening hours before visiting.",
            savedPlanName = "Saved to favorites",
            imageRes = R.drawable.qaisariyah_souq,
            mapXFraction = 0f,
            mapYFraction = 0f,
            review = TravelerReview(
                initials = "",
                authorName = "",
                rating = 0,
                date = "",
                comment = "No traveler reviews yet."
            )
        )
    )
}