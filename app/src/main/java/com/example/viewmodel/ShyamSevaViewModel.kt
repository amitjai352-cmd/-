package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Member
import com.example.data.MemberRepository
import com.example.data.DonationRecord
import com.example.data.DonationRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class Bhajan(
    val id: Int,
    val title: String,
    val singer: String,
    val durationText: String,
    val audioUrl: String, // Simulated
    val category: String = "श्याम बाबा",
    val occasion: String = "विशेष संकीर्तन",
    val lyrics: String = "जय श्री श्याम..."
)

data class PrasadOption(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,
    val quantityMultiplier: String,
    val iconEmoji: String
)

data class PrasadBookingRecord(
    val id: String,
    val prasadName: String,
    val price: Int,
    val quantity: Int,
    val totalAmount: Int,
    val receiverName: String,
    val receiverPhone: String,
    val deliveryAddress: String,
    val status: String,
    val date: String
)

class ShyamSevaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MemberRepository
    private val donationRepository: DonationRepository

    val allDonations: StateFlow<List<DonationRecord>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MemberRepository(database.memberDao())
        donationRepository = DonationRepository(database.donationDao())

        allDonations = donationRepository.allDonations.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed some elegant past donations for preview/first time use
        viewModelScope.launch {
            try {
                if (donationRepository.getDonationCount() == 0) {
                    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    val records = listOf(
                        DonationRecord(
                            transactionId = "TXN-SHYAM-837492-491223",
                            donorName = "सुरेश चन्द्र गोयल",
                            donorPhone = "9876543210",
                            category = "गौ सेवा (Cow Seva)",
                            amount = 1100,
                            dateText = sdf.format(Date(System.currentTimeMillis() - 86400000 * 3)), // 3 days ago
                            message = "बाबा श्याम गौशाला विकास हेतु कल्याणकारी सहयोग",
                            timestamp = System.currentTimeMillis() - 86400000 * 3
                        ),
                        DonationRecord(
                            transactionId = "TXN-SHYAM-291857-302918",
                            donorName = "अमित कुमार जैन",
                            donorPhone = "8123456789",
                            category = "भंडारा सेवा (Food Distribution)",
                            amount = 501,
                            dateText = sdf.format(Date(System.currentTimeMillis() - 86400000 * 1)), // 1 day ago
                            message = "भक्तों के पावन भंडारे हेतु समर्पण",
                            timestamp = System.currentTimeMillis() - 86400000 * 1
                        )
                    )
                    for (rec in records) {
                        donationRepository.insertDonation(rec)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- TAB SYSTEM ---
    val activeTab = MutableStateFlow(0) // 0: Darshan, 1: Bhajan, 2: Registration, 3: Donation, 4: Temple & Prasad

    // --- MEMBER REGISTRATION & ID CARD ---
    val allMembers: StateFlow<List<Member>> = repository.allItemsStateFlow()
    
    // Auxiliary helper for Room data state mapping
    private fun MemberRepository.allItemsStateFlow(): StateFlow<List<Member>> {
        return allMembers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val registeredMember = MutableStateFlow<Member?>(null)
    val nameInput = MutableStateFlow("")
    val phoneInput = MutableStateFlow("")
    val emailInput = MutableStateFlow("")
    val addressInput = MutableStateFlow("")
    val bloodGroupInput = MutableStateFlow("O+")

    fun registerMember(
        name: String,
        phone: String,
        email: String,
        address: String,
        bloodGroup: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            if (name.isBlank() || phone.isBlank()) return@launch
            
            val randomNum = Random.nextInt(1000, 9999)
            val currentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
            val membershipId = "KSS-$currentYear-$randomNum"
            
            val newMember = Member(
                fullName = name.trim(),
                phoneNumber = phone.trim(),
                email = email.trim(),
                address = address.trim(),
                bloodGroup = bloodGroup,
                membershipId = membershipId
            )
            val id = repository.insertMember(newMember)
            val insertedMember = newMember.copy(id = id.toInt())
            registeredMember.value = insertedMember
            onSuccess()
        }
    }

    fun logoutMember() {
        registeredMember.value = null
        nameInput.value = ""
        phoneInput.value = ""
        emailInput.value = ""
        addressInput.value = ""
        bloodGroupInput.value = "O+"
    }

    // --- ONLINE BHAJAN ---
    val bhajans = listOf(
        Bhajan(
            id = 1,
            title = "हारे का सहारा बाबा श्याम हमारा",
            singer = "कन्हैया मित्तल",
            durationText = "05:43",
            audioUrl = "bhajan_1.mp3",
            category = "श्याम बाबा",
            occasion = "एकादशी संकीर्तन",
            lyrics = """द्वार तुम्हारे आया हूँ प्रभु, अपनी व्यथा सुनाने को,
चरणों में तेरे बैठ के आँसू बहने देता हूँ।
हारे का सहारा बाबा श्याम हमारा!
शीश के दानी तेरी शरण में आ गया,
अब नैया पार लगा दो हे श्याम सुंदर!
कृपा करो हे श्याम बिहारी, दास तुम्हारा द्वार खड़ा,
तेरे सिवा मेरा है कौन बाबा, लाज बचायो हमारी!
हारे का सहारा बाबा श्याम हमारा!"""
        ),
        Bhajan(
            id = 2,
            title = "खाटू वाले श्याम बिहारी शरण में ले लो",
            singer = "लखबीर सिंह लख्खा",
            durationText = "06:12",
            audioUrl = "bhajan_2.mp3",
            category = "श्याम बाबा",
            occasion = "मन्दिर प्रभात दर्शन",
            lyrics = """खाटू वाले श्याम बिहारी शरण में ले लो,
शरण में ले लो बाबा, चरणों में रख लो!
तुम बिन मेरा जगत में कोई न दूजा,
किसके आगे खोलूं अपनी मैं अरज पूजा!
दीन दयाल कृपालु दया को लुटाने वाले,
हारे हुए को पल में गले से लगाने वाले,
खाटू वाले श्याम बिहारी शरण में ले लो!"""
        ),
        Bhajan(
            id = 3,
            title = "शीश के दानी का जग में डंका बाजे",
            singer = "संजू शर्मा",
            durationText = "04:55",
            audioUrl = "bhajan_3.mp3",
            category = "श्याम बाबा",
            occasion = "फाल्गुन मेला उत्सव",
            lyrics = """शीश के दानी का जग में डंका बाजे,
खाटू वाले का दरबार अनुपम साजे!
मोरछड़ी लहराए बाबा की प्यारी,
भक्तों के संकट को हरने की तैयारी!
जो भी आया सच्चे मन से द्वार तुम्हारे,
बन गए बिगड़े काम प्रभु दया से तुम्हारे,
शीश के दानी का जग में डंका बाजे!"""
        ),
        Bhajan(
            id = 4,
            title = "गाइये गणपति जगवंदन",
            singer = "अनुराधा पौडवाल",
            durationText = "03:50",
            audioUrl = "bhajan_4.mp3",
            category = "श्री गणेश",
            occasion = "गणेश उत्सव / मंगल वंदना",
            lyrics = """गाइये गणपति जगवंदन,
शंकर सुवन भवानी नंदन।
गाइये गणपति जगवंदन...
सिद्धि सदन गजवदन विनायक,
कृपा सिंधु सुंदर सबदायक।
मोदक प्रिय मुद मंगल दाता,
विद्या वारिधि बुद्धि विधाता।
तुलसीदास कर जोरे हरिहर,
बसहु राम उर श्याम निरंतर प्यारे!"""
        ),
        Bhajan(
            id = 5,
            title = "दुनिया चले न श्री राम के बिना",
            singer = "संजू शर्मा",
            durationText = "05:15",
            audioUrl = "bhajan_5.mp3",
            category = "हनुमान जी",
            occasion = "संकटमोचन आराधना",
            lyrics = """दुनिया चले न श्री राम के बिना,
राम जी चलें न हनुमान के बिना!
लक्ष्मण का प्राण बचाए हनुमान ने,
द्रोणागिरी पर्वत को उठाए हनुमान ने,
प्रभु राम जी के प्यारे भक्त अंजनी दुलारे,
संकट मोचन सदा सहाय भक्तों के हमारे,
राम जी चलें न हनुमान के बिना!"""
        ),
        Bhajan(
            id = 6,
            title = "सत्यम शिवम सुंदरम",
            singer = "तृप्ति शाक्य",
            durationText = "04:30",
            audioUrl = "bhajan_6.mp3",
            category = "शिव आराधना",
            occasion = "सोमवार शिव पूजा",
            lyrics = """ईश्वर सत्य है, सत्य ही शिव है, शिव ही सुंदर है...
सत्यम शिवम सुंदरम!
राम अवध में, काशी में शिव, कान्हा वृन्दावन में,
सृष्टि के कण-कण में समाया, अलख निरंजन देव हमारा!
भोले की महिमा अनन्त, गाएं सदा ऋषि और सन्त,
सदा दया की बारिश करते नीलकंठ भंडारी!
सत्यम शिवम सुंदरम!"""
        ),
        Bhajan(
            id = 7,
            title = "आरती कुंजबिहारी की",
            singer = "अनुराधा पौडवाल",
            durationText = "04:10",
            audioUrl = "bhajan_7.mp3",
            category = "श्री गणेश",
            occasion = "संध्या आरती",
            lyrics = """आरती कुंजबिहारी की, श्री गिरधर कृष्णमुरारी की,
गले में बैजंती माला, बजावे मुरली मधुर बाला!
सदा जो भक्त मन मोहे, मदन छवि मंद हास सोहे!
चरणों से निकली भागीरथी, परम पावन सुख की धाती,
आरती कुंजबिहारी की, श्री गिरधर कृष्णमुरारी की!"""
        )
    )

    val currentBhajanIndex = MutableStateFlow(0)
    val currentBhajanId = MutableStateFlow(1)
    val selectedCategory = MutableStateFlow("सभी")
    val bhajanCategories = listOf("सभी", "श्याम बाबा", "श्री गणेश", "हनुमान जी", "शिव आराधना")
    val isPlaying = MutableStateFlow(false)
    val playbackProgress = MutableStateFlow(0.35f) // simulated current progress

    init {
        // Simple mock player ticks to simulate progress when playing
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (isPlaying.value) {
                    val current = playbackProgress.value
                    if (current >= 1.0f) {
                        playbackProgress.value = 0.0f
                        nextBhajan()
                    } else {
                        playbackProgress.value = current + 0.015f
                    }
                }
            }
        }
    }

    fun getFilteredBhajans(cat: String): List<Bhajan> {
        return if (cat == "सभी") {
            bhajans
        } else {
            bhajans.filter { it.category == cat }
        }
    }

    fun getCurrentBhajan(): Bhajan {
        return bhajans.firstOrNull { it.id == currentBhajanId.value } ?: bhajans[0]
    }

    fun playBhajan(index: Int) {
        currentBhajanIndex.value = index
        currentBhajanId.value = bhajans[index].id
        isPlaying.value = true
        playbackProgress.value = 0.0f
    }

    fun playBhajanById(id: Int) {
        val index = bhajans.indexOfFirst { it.id == id }
        if (index != -1) {
            currentBhajanIndex.value = index
            currentBhajanId.value = id
            isPlaying.value = true
            playbackProgress.value = 0.0f
        }
    }

    fun togglePlayPause() {
        isPlaying.value = !isPlaying.value
    }

    fun restartBhajan() {
        playbackProgress.value = 0.0f
        isPlaying.value = true
    }

    fun nextBhajan() {
        val currentCat = selectedCategory.value
        val list = getFilteredBhajans(currentCat)
        val current = getCurrentBhajan()
        val index = list.indexOfFirst { it.id == current.id }
        if (index != -1 && list.isNotEmpty()) {
            val nextIndex = (index + 1) % list.size
            playBhajanById(list[nextIndex].id)
        } else {
            val fullIndex = bhajans.indexOfFirst { it.id == current.id }
            val nextIndex = (fullIndex + 1) % bhajans.size
            playBhajanById(bhajans[nextIndex].id)
        }
    }

    fun prevBhajan() {
        val currentCat = selectedCategory.value
        val list = getFilteredBhajans(currentCat)
        val current = getCurrentBhajan()
        val index = list.indexOfFirst { it.id == current.id }
        if (index != -1 && list.isNotEmpty()) {
            val prevIndex = if (index - 1 < 0) list.size - 1 else index - 1
            playBhajanById(list[prevIndex].id)
        } else {
            val fullIndex = bhajans.indexOfFirst { it.id == current.id }
            val prevIndex = if (fullIndex - 1 < 0) bhajans.size - 1 else fullIndex - 1
            playBhajanById(bhajans[prevIndex].id)
        }
    }

    // --- DONATION PORTAL ---
    val selectedAmount = MutableStateFlow(501)
    val customAmount = MutableStateFlow("")
    val donationCategory = MutableStateFlow("गौ सेवा (Cow Seva)")
    val donationMessage = MutableStateFlow("")
    val donorName = MutableStateFlow("")
    val donorPhone = MutableStateFlow("")

    val isDonationProcessing = MutableStateFlow(false)
    val isDonationSuccess = MutableStateFlow(false)
    val lastTransactionId = MutableStateFlow("")
    val lastReceiptDate = MutableStateFlow("")

    val donationCategories = listOf(
        "गौ सेवा (Cow Seva)",
        "भंडारा सेवा (Food Distribution)",
        "मंदिर विकास निधि (Temple Development)",
        "गरीब कल्याण सेवा (Social Welfare)"
    )

    fun startDonation(onReceiptReady: () -> Unit) {
        val amount = if (customAmount.value.isNotBlank()) {
            customAmount.value.toIntOrNull() ?: selectedAmount.value
        } else {
            selectedAmount.value
        }

        if (amount <= 0) return

        viewModelScope.launch {
            isDonationProcessing.value = true
            isDonationSuccess.value = false
            delay(2000) // Mock transaction delay
            
            val txNum = Random.nextInt(100000, 999999)
            val txIdStr = "TXN-SHYAM-${System.currentTimeMillis() % 1000000}-$txNum"
            lastTransactionId.value = txIdStr
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            lastReceiptDate.value = dateStr
            
            val record = DonationRecord(
                transactionId = txIdStr,
                donorName = donorName.value.ifBlank { "अनाम भक्त (Anonymous)" },
                donorPhone = donorPhone.value,
                category = donationCategory.value,
                amount = amount,
                dateText = dateStr,
                message = donationMessage.value
            )
            donationRepository.insertDonation(record)

            isDonationProcessing.value = false
            isDonationSuccess.value = true
            onReceiptReady()
        }
    }

    fun resetDonation() {
        isDonationSuccess.value = false
        customAmount.value = ""
        selectedAmount.value = 501
        donationMessage.value = ""
    }

    // --- LIVE DARSHAN CAMERAS ---
    val selectedCamera = MutableStateFlow("गर्भगृह लाइव (Garbhagriha)")
    val darshanCameras = listOf(
        "गर्भगृह लाइव (Garbhagriha)",
        "श्रृंगार दर्शन (Shringar)",
        "आरती दर्शन (Aarti)",
        "मंदिर प्रांगण (Temple Courtyard)"
    )

    val simulatedDevoteeCount = MutableStateFlow(1284)
    init {
        // Simulate changing active devotee viewer numbers
        viewModelScope.launch {
            while (true) {
                delay(3000)
                val diff = Random.nextInt(-15, 18)
                simulatedDevoteeCount.value = (simulatedDevoteeCount.value + diff).coerceIn(950, 2500)
            }
        }
    }

    val simulatedAnnouncements = listOf(
        "★ श्री श्याम संकीर्तन महोत्सव आगामी एकादशी को मंदिर प्रांगण में सायं ७ बजे से आयोजित होगा।",
        "★ सेवा समिति द्वारा भोजन भंडारा प्रतिदिन दोपहर १२:०० बजे से प्रारंभ होता है।",
        "★ कृपया कोरोना सुरक्षा नियमों का पालन करें एवं कतारबद्ध होकर शांतिपूर्वक दर्शन करें।"
    )

    // --- TEMPLE INFORMATION & PRASAD BOOKING ---
    val prasadOptions = listOf(
        PrasadOption(1, "सवामणी पेड़ा महाप्रसाद (Premium Shubh Sawamani Peda)", "शुद्ध केसर और खोया से तैयार मन्दिर का दिव्य भोग पेड़ा", 501, "१ किलोग्राम (1 Kg)", "🍩"),
        PrasadOption(2, "श्याम माखन मिश्री महाप्रसाद (Shyam Makhan Mishri)", "ताज़ा पवित्र मक्खन और मिश्री का बाल-गोपाल स्वरूप भोग", 151, "४०० ग्राम (400g)", "🥛"),
        PrasadOption(3, "सूखा मेवा प्रसाद डब्बा (Special Dry Fruits Pack)", "चुनिंदा काजू, बादाम, पिस्ता और किशमिश का पवित्र प्रसाद डिब्बा", 251, "२५० ग्राम (250g)", "🥜"),
        PrasadOption(4, "पंचमेवा लड्डू महाप्रसाद (Divine Panchmewa Ladoo)", "देशी घी, खुशबूदार इलायची और शुद्ध खोए से बने चमत्कारी लड्डू", 351, "५०० ग्राम (500g)", "🧁")
    )

    val selectedPrasadId = MutableStateFlow(1)
    val prasadQuantity = MutableStateFlow(1)
    val prasadDeliveryName = MutableStateFlow("")
    val prasadDeliveryPhone = MutableStateFlow("")
    val prasadDeliveryAddress = MutableStateFlow("")
    val prasadDeliveryPinCode = MutableStateFlow("")
    val isPrasadProcessing = MutableStateFlow(false)
    val isPrasadSuccess = MutableStateFlow(false)
    val lastPrasadInvoiceId = MutableStateFlow("")
    val lastPrasadDate = MutableStateFlow("")
    val activePrasadSubTab = MutableStateFlow(0) // 0: Information, 1: Booking, 2: Bookings History
    val bookmarkedPrasadOrders = MutableStateFlow<List<PrasadBookingRecord>>(emptyList())

    fun bookPrasad(onSuccess: () -> Unit) {
        val selectedOption = prasadOptions.firstOrNull { it.id == selectedPrasadId.value } ?: prasadOptions[0]
        val name = prasadDeliveryName.value.trim()
        val phone = prasadDeliveryPhone.value.trim()
        val address = prasadDeliveryAddress.value.trim()
        val pin = prasadDeliveryPinCode.value.trim()

        if (name.isBlank() || phone.isBlank() || address.isBlank() || pin.isBlank()) return

        viewModelScope.launch {
            isPrasadProcessing.value = true
            isPrasadSuccess.value = false
            delay(2000) // simulated payment delay

            val randomNum = Random.nextInt(100000, 999999)
            val invoiceId = "PRSD-SHYAM-${System.currentTimeMillis() % 1000000}-$randomNum"
            val currentDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

            lastPrasadInvoiceId.value = invoiceId
            lastPrasadDate.value = currentDate

            val record = PrasadBookingRecord(
                id = invoiceId,
                prasadName = selectedOption.name,
                price = selectedOption.price,
                quantity = prasadQuantity.value,
                totalAmount = selectedOption.price * prasadQuantity.value,
                receiverName = name,
                receiverPhone = phone,
                deliveryAddress = "$address, पिनकोड: $pin",
                status = "भुगतान सफल • कूरियर द्वारा भेजा जा रही है",
                date = currentDate
            )

            bookmarkedPrasadOrders.value = listOf(record) + bookmarkedPrasadOrders.value
            isPrasadProcessing.value = false
            isPrasadSuccess.value = true
            onSuccess()
        }
    }

    fun resetPrasadBooking() {
        isPrasadSuccess.value = false
        prasadQuantity.value = 1
    }
}
