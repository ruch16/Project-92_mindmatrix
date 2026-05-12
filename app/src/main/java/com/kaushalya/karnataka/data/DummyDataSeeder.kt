package com.kaushalya.karnataka.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.kaushalya.karnataka.data.db.entity.PriceUnit
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.data.repository.WorkerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DummyDataSeeder @Inject constructor(
    private val repository: WorkerRepository,
    private val dataStore: DataStore<Preferences>,
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_SEEDED = booleanPreferencesKey("dummy_data_seeded")
    }

    suspend fun seedIfNeeded() {
        val prefs = dataStore.data.first()
        if (prefs[KEY_SEEDED] == true) return

        val workers = listOf(
            // 1. Raju - Electrician, Bengaluru
            Worker(
                id = "dummy_worker_001",
                name = "Raju Naik",
                nameKannada = "ರಾಜು ನಾಯಕ್",
                phone = "9845012345",
                trade = "Electrician",
                tradeKannada = "ವಿದ್ಯುತ್ ತಜ್ಞ",
                tradeCategory = TradeCategory.ELECTRICIAN,
                district = "Bengaluru Urban",
                taluk = "Bengaluru North",
                village = "Hebbal",
                bio = "Experienced electrician with 8 years of service in residential and commercial electrical work across Bengaluru. Specializes in wiring, panel upgrades, and solar installations.",
                bioKannada = "ಬೆಂಗಳೂರಿನಲ್ಲಿ ೮ ವರ್ಷಗಳ ಅನುಭವ ಹೊಂದಿರುವ ವಿದ್ಯುತ್ ತಜ್ಞ.",
                averageRating = 4.7f,
                totalReviews = 34,
                isVerified = true,
                skills = listOf("wiring", "solar_panel", "panel_upgrade", "home_automation", "fault_finding"),
                completedJobs = 120,
                yearsExperience = 8
            ),
            // 2. Meena - Beautician, Mysuru
            Worker(
                id = "dummy_worker_002",
                name = "Meena Gowda",
                nameKannada = "ಮೀನಾ ಗೌಡ",
                phone = "9741123456",
                trade = "Beautician",
                tradeKannada = "ಸೌಂದರ್ಯ ತಜ್ಞ",
                tradeCategory = TradeCategory.BEAUTICIAN,
                district = "Mysuru",
                taluk = "Mysuru",
                village = "Vijayanagar",
                bio = "Professional beautician offering bridal makeup, skincare, and hair styling services in Mysuru. Trained from VLCC with 5 years of experience.",
                bioKannada = "ಮೈಸೂರಿನಲ್ಲಿ ಬ್ರೈಡಲ್ ಮೇಕಪ್ ಮತ್ತು ಚರ್ಮ ಆರೈಕೆ ಸೇವೆ ನೀಡುವ ಅನುಭವಿ ಸೌಂದರ್ಯ ತಜ್ಞ.",
                averageRating = 4.9f,
                totalReviews = 58,
                isVerified = true,
                skills = listOf("bridal_makeup", "hair_styling", "skincare", "mehendi", "nail_art"),
                completedJobs = 200,
                yearsExperience = 5
            ),
            // 3. Suresh - Plumber, Dharwad
            Worker(
                id = "dummy_worker_003",
                name = "Suresh Patil",
                nameKannada = "ಸುರೇಶ್ ಪಾಟೀಲ್",
                phone = "9632214567",
                trade = "Plumber",
                tradeKannada = "ಪ್ಲಂಬರ್",
                tradeCategory = TradeCategory.PLUMBER,
                district = "Dharwad",
                taluk = "Dharwad",
                village = "Sattur",
                bio = "Skilled plumber with expertise in pipe fitting, bathroom installations, and leak repair. Serving Dharwad and Hubli for over 10 years.",
                bioKannada = "ಧಾರವಾಡ ಮತ್ತು ಹುಬ್ಬಳ್ಳಿಯಲ್ಲಿ ೧೦ ವರ್ಷಗಳ ಅನುಭವ ಹೊಂದಿರುವ ಪ್ಲಂಬರ್.",
                averageRating = 4.5f,
                totalReviews = 22,
                isVerified = false,
                skills = listOf("pipe_fitting", "leak_repair", "bathroom_installation", "water_tank", "drainage"),
                completedJobs = 85,
                yearsExperience = 10
            ),
            // 4. Lakshmi - Cook, Bengaluru
            Worker(
                id = "dummy_worker_004",
                name = "Lakshmi Devi",
                nameKannada = "ಲಕ್ಷ್ಮಿ ದೇವಿ",
                phone = "9880334455",
                trade = "Cook",
                tradeKannada = "ಅಡಿಗೆಯವರು",
                tradeCategory = TradeCategory.COOK,
                district = "Bengaluru Urban",
                taluk = "Bengaluru South",
                village = "Jayanagar",
                bio = "Expert cook specializing in traditional Karnataka cuisine, North Indian, and event catering. Available for households, events, and tiffin services.",
                bioKannada = "ಕರ್ನಾಟಕ ಮತ್ತು ಉತ್ತರ ಭಾರತ ಅಡಿಗೆಯಲ್ಲಿ ಪರಿಣಿತ. ಮನೆ ಮತ್ತು ಕಾರ್ಯಕ್ರಮಗಳಿಗೆ ಅಡಿಗೆ ಸೇವೆ.",
                averageRating = 4.8f,
                totalReviews = 47,
                isVerified = true,
                skills = listOf("karnataka_cuisine", "north_indian", "event_catering", "tiffin_service", "sweets"),
                completedJobs = 160,
                yearsExperience = 12
            ),
            // 5. Venkatesh - Carpenter, Tumkur
            Worker(
                id = "dummy_worker_005",
                name = "Venkatesh Reddy",
                nameKannada = "ವೆಂಕಟೇಶ್ ರೆಡ್ಡಿ",
                phone = "9731445566",
                trade = "Carpenter",
                tradeKannada = "ಬಡಗಿ",
                tradeCategory = TradeCategory.CARPENTER,
                district = "Tumkur",
                taluk = "Tumkur",
                village = "B.H. Road",
                bio = "Skilled carpenter offering custom furniture, door and window fitting, and modular kitchen work. Known for precision and timely delivery.",
                bioKannada = "ಕಸ್ಟಮ್ ಪೀಠೋಪಕರಣ ಮತ್ತು ಮಾಡ್ಯುಲರ್ ಕಿಚನ್ ತಯಾರಿಸುವ ಪರಿಣಿತ ಬಡಗಿ.",
                averageRating = 4.6f,
                totalReviews = 19,
                isVerified = false,
                skills = listOf("furniture_making", "door_fitting", "modular_kitchen", "wood_polishing", "window_frames"),
                completedJobs = 73,
                yearsExperience = 7
            ),
            // 6. Praveen - Painter, Mangaluru
            Worker(
                id = "dummy_worker_006",
                name = "Praveen Kumar",
                nameKannada = "ಪ್ರವೀಣ್ ಕುಮಾರ್",
                phone = "9845567788",
                trade = "Painter",
                tradeKannada = "ಚಿತ್ರಕಾರ",
                tradeCategory = TradeCategory.PAINTER,
                district = "Dakshina Kannada",
                taluk = "Mangaluru",
                village = "Bejai",
                bio = "Professional painter specializing in interior and exterior painting, waterproofing, and texture finishes. Serving Mangaluru and coastal Karnataka for 6 years.",
                bioKannada = "ಮಂಗಳೂರು ಮತ್ತು ಕರಾವಳಿ ಕರ್ನಾಟಕದಲ್ಲಿ ೬ ವರ್ಷಗಳ ಅನುಭವ ಹೊಂದಿರುವ ಪೇಂಟರ್.",
                averageRating = 4.4f,
                totalReviews = 28,
                isVerified = true,
                skills = listOf("interior_painting", "exterior_painting", "waterproofing", "texture_finish", "wall_putty"),
                completedJobs = 95,
                yearsExperience = 6
            )
        )

        val serviceCards = listOf(
            // Raju's services
            ServiceCard(
                id = "dummy_svc_001", workerId = "dummy_worker_001",
                title = "Home Electrical Wiring", titleKannada = "ಮನೆ ವಿದ್ಯುತ್ ವೈರಿಂಗ್",
                description = "Complete home wiring for new construction or rewiring of existing homes. Includes switchboard installation and safety certification.",
                priceMin = 5000.0, priceMax = 20000.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("wiring", "home", "construction"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
            ),
            ServiceCard(
                id = "dummy_svc_002", workerId = "dummy_worker_001",
                title = "Fault Finding & Repair", titleKannada = "ದೋಷ ಪತ್ತೆ ಮತ್ತು ದುರಸ್ತಿ",
                description = "Quick diagnosis and repair of electrical faults, short circuits, and power failures in homes and offices.",
                priceMin = 300.0, priceMax = 1500.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("repair", "fault", "emergency"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            ),
            // Meena's services
            ServiceCard(
                id = "dummy_svc_003", workerId = "dummy_worker_002",
                title = "Bridal Makeup Package", titleKannada = "ವಧು ಮೇಕಪ್ ಪ್ಯಾಕೇಜ್",
                description = "Complete bridal makeup including pre-bridal skin treatment, wedding day makeup, and hair styling. HD and airbrush options available.",
                priceMin = 8000.0, priceMax = 25000.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("bridal", "makeup", "wedding"), isAiGenerated = false,
                availabilityDays = listOf("Fri", "Sat", "Sun")
            ),
            ServiceCard(
                id = "dummy_svc_004", workerId = "dummy_worker_002",
                title = "Hair Styling & Spa", titleKannada = "ಹೇರ್ ಸ್ಟೈಲಿಂಗ್ ಮತ್ತು ಸ್ಪಾ",
                description = "Professional hair styling, deep conditioning, and scalp treatment at your doorstep.",
                priceMin = 500.0, priceMax = 2000.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("hair", "spa", "doorstep"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Wed", "Thu", "Sat", "Sun")
            ),
            // Suresh's services
            ServiceCard(
                id = "dummy_svc_005", workerId = "dummy_worker_003",
                title = "Bathroom Fitting", titleKannada = "ಬಾತ್‌ರೂಮ್ ಫಿಟಿಂಗ್",
                description = "Complete bathroom fitting including WC, wash basin, shower, and all pipe connections with quality fittings.",
                priceMin = 3000.0, priceMax = 12000.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("bathroom", "fitting", "plumbing"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            ),
            // Lakshmi's services
            ServiceCard(
                id = "dummy_svc_006", workerId = "dummy_worker_004",
                title = "Daily Tiffin Service", titleKannada = "ದೈನಂದಿನ ಟಿಫಿನ್ ಸೇವೆ",
                description = "Fresh home-cooked Karnataka meals delivered daily. Monthly subscription available with customized menu options.",
                priceMin = 100.0, priceMax = 200.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("tiffin", "daily", "homefood"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            ),
            ServiceCard(
                id = "dummy_svc_007", workerId = "dummy_worker_004",
                title = "Event Catering", titleKannada = "ಕಾರ್ಯಕ್ರಮ ಕ್ಯಾಟರಿಂಗ್",
                description = "Full catering service for weddings, housewarmings, and corporate events. Traditional Karnataka sadhya and North Indian options.",
                priceMin = 200.0, priceMax = 500.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("catering", "events", "wedding"), isAiGenerated = false,
                availabilityDays = listOf("Sat", "Sun")
            ),
            // Venkatesh's services
            ServiceCard(
                id = "dummy_svc_008", workerId = "dummy_worker_005",
                title = "Custom Furniture", titleKannada = "ಕಸ್ಟಮ್ ಪೀಠೋಪಕರಣ",
                description = "Design and build custom wooden furniture including beds, wardrobes, dining sets, and study tables as per your requirements.",
                priceMin = 5000.0, priceMax = 50000.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("furniture", "custom", "wood"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            ),
            // Praveen's services
            ServiceCard(
                id = "dummy_svc_009", workerId = "dummy_worker_006",
                title = "Interior Painting", titleKannada = "ಒಳಾಂಗಣ ಪೇಂಟಿಂಗ್",
                description = "Professional interior painting with premium emulsion paints. Includes surface preparation, putty work, and two coats of paint.",
                priceMin = 8.0, priceMax = 18.0, priceUnit = PriceUnit.PER_JOB,
                tags = listOf("interior", "painting", "emulsion"), isAiGenerated = false,
                availabilityDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            )
        )

        // Insert all workers and their service cards
        workers.forEach { worker ->
            repository.saveWorker(worker)
        }
        serviceCards.forEach { card ->
            repository.saveServiceCard(card)
        }

        // Mark as seeded so we don't insert again on next launch
        dataStore.edit { it[KEY_SEEDED] = true }
    }
}
