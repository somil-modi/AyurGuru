package com.mi.ayurguru;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public class Home extends Fragment {

    FirebaseAuth auth;
    FirebaseUser user;

    // UI Components
    LinearLayout chatContainer;
    EditText etMessage;
    ImageButton btnSend, btnVoice;
    ScrollView scrollView;

    // Voice Input Launcher
    ActivityResultLauncher<Intent> voiceLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // --- 1. Firebase Auth Logic ---
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        if (user == null) {
            Intent intent = new Intent(getActivity(), Login.class);
            startActivity(intent);
            requireActivity().finish();
        }

        // --- 2. Initialize UI Components ---
        chatContainer = view.findViewById(R.id.chatContainer);
        etMessage = view.findViewById(R.id.etMessage);
        btnSend = view.findViewById(R.id.btnSend);
        btnVoice = view.findViewById(R.id.btnVoice);
        scrollView = view.findViewById(R.id.scrollView);

        // --- 3. Setup Voice Launcher ---
        voiceLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        ArrayList<String> voiceResults = result.getData()
                                .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (voiceResults != null && !voiceResults.isEmpty()) {
                            String spokenText = voiceResults.get(0);
                            sendMessage(spokenText);
                        }
                    }
                }
        );

        // --- 4. Button Click Listeners ---
        btnSend.setOnClickListener(v -> {
            String msg = etMessage.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendMessage(msg);
                etMessage.setText("");
            }
        });

        btnVoice.setOnClickListener(v -> startVoiceInput());

        // Initial Greeting (Bilingual)
        new Handler().postDelayed(() ->
                addBotMessage("Namaste! Ask me about herbs, yoga, or health.\n\nनमस्ते! मुझसे जड़ी-बूटियों, योग या स्वास्थ्य के बारे में पूछें।"), 500);

        return view;
    }

    // --- Helper Methods ---

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak something / कुछ बोलें...");

        try {
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Voice input not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendMessage(String message) {
        addUserMessage(message);
        String response = getBotLogic(message.toLowerCase());
        new Handler().postDelayed(() -> addBotMessage(response), 600);
    }

    // ==========================================
    //       EXPANDED BILINGUAL BOT LOGIC (25+ Topics)
    // ==========================================
    private String getBotLogic(String msg) {

        // --- 1. GREETINGS ---
        if (msg.contains("hello") || msg.contains("hi") || msg.contains("namaste")) {
            String[] replies = {
                    "Namaste! How can I help you with Ayurveda today?\n\nनमस्ते! आयुर्वेद में मैं आपकी कैसे मदद कर सकता हूँ?",
                    "Hello! I am here to guide you towards better health.\n\nनमस्ते! मैं यहाँ आपको बेहतर स्वास्थ्य की ओर मार्गदर्शन देने के लिए हूँ।",
                    "Greetings! Ask me about herbs, yoga, or home remedies.\n\nनमस्कार! मुझसे जड़ी-बूटियों, योग या घरेलू नुस्खों के बारे में पूछें।"
            };
            return pickRandom(replies);
        }

        // --- 2. HEADACHE ---
        else if (msg.contains("headache") || msg.contains("migraine") || msg.contains("sar dard")) {
            String[] replies = {
                    "For a headache, try applying a paste of dry ginger powder and water on your forehead.\n\nसिरदर्द के लिए, अपने माथे पर सोंठ (सूखा अदरक) और पानी का लेप लगाएं।",
                    "A gentle massage with peppermint oil can relieve headache pain immediately.\n\nपुदीने के तेल से हल्की मालिश सिरदर्द के दर्द को तुरंत दूर कर सकती है।",
                    "Drink warm water and rest in a dark room. Sometimes hydration cures headaches.\n\nगर्म पानी पिएं और अंधेरे कमरे में आराम करें। कभी-कभी हाइड्रेशन से सिरदर्द ठीक हो जाता है।"
            };
            return pickRandom(replies);
        }

        // --- 3. COLD / COUGH ---
        else if (msg.contains("cold") || msg.contains("cough") || msg.contains("sardi") || msg.contains("khansi")) {
            String[] replies = {
                    "Turmeric milk (Golden Milk) is excellent for colds. Drink it warm before sleep.\n\nहल्दी वाला दूध सर्दी के लिए बहुत अच्छा है। सोने से पहले इसे गर्म पिएं।",
                    "Try Tulsi tea with honey and ginger. It boosts immunity.\n\nशहद और अदरक के साथ तुलसी की चाय पिएं। यह रोग प्रतिरोधक क्षमता बढ़ाता है।",
                    "Steam inhalation with eucalyptus drops is very effective for blocked noses.\n\nबंद नाक के लिए नीलगिरी की बूंदों के साथ भाप लेना बहुत प्रभावी है।"
            };
            return pickRandom(replies);
        }

        // --- 4. HAIR FALL / DANDRUFF ---
        else if (msg.contains("hair") || msg.contains("bal") || msg.contains("dandruff")) {
            String[] replies = {
                    "Massage your scalp with warm coconut oil mixed with Amla juice.\n\nअपने सिर की गुनगुने नारियल तेल और आंवला के रस से मालिश करें।",
                    "Bhringraj oil is the best Ayurvedic remedy for hair growth and stopping hair fall.\n\nबालों को बढ़ाने और झड़ना रोकने के लिए भृंगराज तेल सबसे अच्छा आयुर्वेदिक उपाय है।",
                    "Apply a paste of Neem leaves to cure dandruff and scalp itching.\n\nरूसी और सिर की खुजली को ठीक करने के लिए नीम की पत्तियों का लेप लगाएं।"
            };
            return pickRandom(replies);
        }

        // --- 5. SKIN / ACNE / GLOW ---
        else if (msg.contains("skin") || msg.contains("face") || msg.contains("acne") || msg.contains("pimple") || msg.contains("chehra")) {
            String[] replies = {
                    "Apply a paste of Turmeric (Haldi) and Sandalwood (Chandan) for glowing skin.\n\nचमकदार त्वचा के लिए हल्दी और चंदन का लेप लगाएं।",
                    "Drink plenty of water and avoid fried food to reduce pimples.\n\nमुहांसों को कम करने के लिए खूब पानी पिएं और तले हुए भोजन से बचें।",
                    "Aloe Vera gel is excellent for soothing skin irritation and burns.\n\nएलोवेरा जेल त्वचा की जलन को शांत करने के लिए बेहतरीन है।"
            };
            return pickRandom(replies);
        }

        // --- 6. WEIGHT LOSS ---
        else if (msg.contains("weight") || msg.contains("fat") || msg.contains("mota") || msg.contains("slim")) {
            String[] replies = {
                    "Drink warm water with lemon and honey on an empty stomach every morning.\n\nहर सुबह खाली पेट नींबू और शहद के साथ गर्म पानी पिएं।",
                    "Triphala powder taken at night helps in detoxification and weight management.\n\nरात में त्रिफला चूर्ण लेने से डिटॉक्स और वजन नियंत्रित करने में मदद मिलती है।",
                    "Avoid cold drinks and heavy dinners. Eat light food at night.\n\nकोल्ड ड्रिंक्स और भारी रात के खाने से बचें। रात में हल्का भोजन करें।"
            };
            return pickRandom(replies);
        }

        // --- 7. SLEEP / INSOMNIA ---
        else if (msg.contains("sleep") || msg.contains("neend") || msg.contains("insomnia")) {
            String[] replies = {
                    "Drink warm milk with a pinch of nutmeg (jaiphal) before bed.\n\nसोने से पहले एक चुटकी जायफल के साथ गर्म दूध पिएं।",
                    "Massage the soles of your feet with warm sesame oil or ghee.\n\nअपने पैरों के तलवों की गर्म तिल के तेल या घी से मालिश करें।",
                    "Avoid screens (phones) 1 hour before sleeping for better rest.\n\nबेहतर नींद के लिए सोने से 1 घंटे पहले फोन का इस्तेमाल बंद कर दें।"
            };
            return pickRandom(replies);
        }

        // --- 8. JOINT PAIN / ARTHRITIS ---
        else if (msg.contains("joint") || msg.contains("pain") || msg.contains("dard") || msg.contains("knee") || msg.contains("ghutna")) {
            String[] replies = {
                    "Massage the painful area with Mahanarayan Oil or warm Mustard oil.\n\nदर्द वाली जगह पर महानारायण तेल या गर्म सरसों के तेल से मालिश करें।",
                    "Include turmeric and ginger in your daily diet to reduce inflammation.\n\nसूजन कम करने के लिए अपने दैनिक आहार में हल्दी और अदरक शामिल करें।",
                    "Fenugreek seeds (Methi) soaked in water overnight are good for joint pain.\n\nरात भर पानी में भिगोए हुए मेथी के दाने जोड़ों के दर्द के लिए अच्छे होते हैं।"
            };
            return pickRandom(replies);
        }

        // --- 9. STOMACH / ACIDITY ---
        else if (msg.contains("acidity") || msg.contains("gas") || msg.contains("burn") || msg.contains("stomach")) {
            String[] replies = {
                    "Chew a few Fennel seeds (Saunf) after meals to prevent acidity.\n\nएसिडिटी से बचने के लिए खाने के बाद थोड़ी सौंफ चबाएं।",
                    "Drink cold milk (without sugar) for instant relief from heartburn.\n\nसीने में जलन से तुरंत राहत पाने के लिए ठंडा दूध (बिना चीनी) पिएं।",
                    "Ajwain water works wonders for stomach gas and pain.\n\nपेट की गैस और दर्द के लिए अजवाइन का पानी बहुत फायदेमंद है।"
            };
            return pickRandom(replies);
        }

        // --- 10. DIABETES / SUGAR ---
        else if (msg.contains("diabetes") || msg.contains("sugar") || msg.contains("madhumeh")) {
            String[] replies = {
                    "Jamun seeds powder is very effective in controlling blood sugar levels.\n\nजामुन की गुठली का पाउडर ब्लड शुगर को नियंत्रित करने में बहुत प्रभावी है।",
                    "Drink Karela (Bitter Gourd) juice in the morning.\n\nसुबह करेले का जूस पिएं।",
                    "Methi (Fenugreek) water on an empty stomach helps manage diabetes.\n\nखाली पेट मेथी का पानी मधुमेह को नियंत्रित करने में मदद करता है।"
            };
            return pickRandom(replies);
        }

        // --- 11. BLOOD PRESSURE (BP) ---
        else if (msg.contains("bp") || msg.contains("pressure") || msg.contains("rakatchap")) {
            String[] replies = {
                    "For High BP: Drink Amla juice regularly and reduce salt intake.\n\nहाई बीपी के लिए: नियमित रूप से आंवला जूस पिएं और नमक का सेवन कम करें।",
                    "Practicing 'Chandra Bhedana' Pranayama helps cool the body and lower BP.\n\n'चंद्र भेदन' प्राणायाम का अभ्यास शरीर को ठंडा करने और बीपी कम करने में मदद करता है।",
                    "Garlic (Lahsun) is known to maintain healthy blood pressure levels.\n\nलहसुन स्वस्थ रक्तचाप के स्तर को बनाए रखने के लिए जाना जाता है।"
            };
            return pickRandom(replies);
        }

        // --- 12. EYE CARE ---
        else if (msg.contains("eye") || msg.contains("vision") || msg.contains("aankh")) {
            String[] replies = {
                    "Wash your eyes with cool water every morning (Tridhosha balance).\n\nहर सुबह अपनी आंखों को ठंडे पानी से धोएं।",
                    "Rub your palms together and place them over your eyes to relax them.\n\nअपनी हथेलियों को आपस में रगड़ें और उन्हें अपनी आंखों पर रखकर आराम दें।",
                    "Eat almonds soaked overnight for better vision health.\n\nबेहतर दृष्टि के लिए रात भर भीगे हुए बादाम खाएं।"
            };
            return pickRandom(replies);
        }

        // --- 13. STRESS / ANXIETY ---
        else if (msg.contains("stress") || msg.contains("anxiety") || msg.contains("tension") || msg.contains("chinta")) {
            String[] replies = {
                    "Ashwagandha is known to reduce cortisol and stress. Take it with milk.\n\nअश्वगंधा तनाव कम करने के लिए जाना जाता है। इसे दूध के साथ लें।",
                    "Try deep breathing (Pranayama) or meditation for 10 minutes daily.\n\nप्रतिदिन 10 मिनट के लिए गहरी सांस (प्राणायाम) या ध्यान का प्रयास करें।",
                    "Brahmi is an excellent herb for calming the mind.\n\nब्राह्मी मन को शांत करने के लिए एक बेहतरीन जड़ी बूटी है।"
            };
            return pickRandom(replies);
        }

        // --- 14. YOGA / EXERCISE ---
        else if (msg.contains("yoga") || msg.contains("asana") || msg.contains("exercise") || msg.contains("vyayam")) {
            String[] replies = {
                    "Start with 'Surya Namaskar' (Sun Salutation) for full body fitness.\n\nपूर्ण शरीर की फिटनेस के लिए 'सूर्य नमस्कार' से शुरुआत करें।",
                    "Kapalbhati pranayama is great for detoxification and energy.\n\nकपालभाति प्राणायाम डिटॉक्स और ऊर्जा के लिए बहुत अच्छा है।",
                    "Always do yoga on an empty stomach for the best benefits.\n\nसर्वोत्तम लाभ के लिए हमेशा खाली पेट योग करें।"
            };
            return pickRandom(replies);
        }

        // --- 15. IMMUNITY ---
        else if (msg.contains("immunity") || msg.contains("power") || msg.contains("taqat")) {
            String[] replies = {
                    "Chyawanprash is the ultimate immunity booster in Ayurveda.\n\nआयुर्वेद में च्यवनप्राश सबसे बेहतरीन इम्यूनिटी बूस्टर है।",
                    "Drink Giloy juice to fight infections and build strength.\n\nसंक्रमण से लड़ने और ताकत बढ़ाने के लिए गिलोय का जूस पिएं।",
                    "Golden Milk (Haldi Doodh) keeps infections away.\n\nहल्दी वाला दूध संक्रमण को दूर रखता है।"
            };
            return pickRandom(replies);
        }

        // --- 16. DETOX / CLEANSE ---
        else if (msg.contains("detox") || msg.contains("clean") || msg.contains("shuddi")) {
            String[] replies = {
                    "Fasting once a week gives your digestive system a much-needed rest.\n\nसप्ताह में एक बार उपवास करने से आपके पाचन तंत्र को बहुत जरूरी आराम मिलता है।",
                    "Drink warm lemon water first thing in the morning.\n\nसुबह सबसे पहले गर्म नींबू पानी पिएं।",
                    "Triphala is excellent for internal cleansing of the body.\n\nशरीर की आंतरिक सफाई के लिए त्रिफला बेहतरीन है।"
            };
            return pickRandom(replies);
        }

        // --- 17. MEMORY / FOCUS ---
        else if (msg.contains("memory") || msg.contains("focus") || msg.contains("yaad") || msg.contains("brain")) {
            String[] replies = {
                    "Soak 5 almonds and 1 walnut at night and eat them in the morning.\n\nरात को 5 बादाम और 1 अखरोट भिगोकर सुबह खाएं।",
                    "Brahmi and Shankhpushpi are the best herbs for memory.\n\nयाददाश्त के लिए ब्राह्मी और शंखपुष्पी सबसे अच्छी जड़ी-बूटियाँ हैं।",
                    "Meditation improves concentration power significantly.\n\nध्यान करने से एकाग्रता शक्ति में काफी सुधार होता है।"
            };
            return pickRandom(replies);
        }

        // --- 18. THROAT PAIN ---
        else if (msg.contains("throat") || msg.contains("gala") || msg.contains("khich")) {
            String[] replies = {
                    "Gargle with warm salt water and turmeric twice a day.\n\nदिन में दो बार गर्म नमक पानी और हल्दी से गरारे करें।",
                    "Chew on a small piece of Mulethi (Licorice) for throat relief.\n\nगले की राहत के लिए मुलेठी का एक छोटा टुकड़ा चबाएं।",
                    "Ginger tea with honey is very soothing for a sore throat.\n\nशहद के साथ अदरक की चाय गले की खराश के लिए बहुत आरामदायक होती है।"
            };
            return pickRandom(replies);
        }

        // --- 19. CONSTIPATION ---
        else if (msg.contains("constipation") || msg.contains("kabz")) {
            String[] replies = {
                    "Eat papaya or guava to regulate bowel movements.\n\nमल त्याग को नियमित करने के लिए पपीता या अमरूद खाएं।",
                    "Drink a glass of warm water before going to toilet in the morning.\n\nसुबह शौचालय जाने से पहले एक गिलास गर्म पानी पिएं।",
                    "Triphala powder with warm water at night cures constipation.\n\nरात को गर्म पानी के साथ त्रिफला चूर्ण लेने से कब्ज ठीक हो जाती है।"
            };
            return pickRandom(replies);
        }

        // --- 20. FATIGUE / ENERGY ---
        else if (msg.contains("tired") || msg.contains("fatigue") || msg.contains("energy") || msg.contains("thakan")) {
            String[] replies = {
                    "Eat dates (khajoor) for instant natural energy.\n\nतुरंत प्राकृतिक ऊर्जा के लिए खजूर खाएं।",
                    "Ashwagandha helps combat chronic fatigue and weakness.\n\nअश्वगंधा पुरानी थकान और कमजोरी से लड़ने में मदद करता है।",
                    "Ensure you are drinking enough water. Dehydration causes tiredness.\n\nसुनिश्चित करें कि आप पर्याप्त पानी पी रहे हैं। निर्जलीकरण से थकान होती है।"
            };
            return pickRandom(replies);
        }

        // --- 21. MENSTRUAL PAIN (Women) ---
        else if (msg.contains("period") || msg.contains("menstrual") || msg.contains("cramp")) {
            String[] replies = {
                    "Ginger tea helps reduce menstrual cramps effectively.\n\nअदरक की चाय मासिक धर्म की ऐंठन को कम करने में मदद करती है।",
                    "Applying a hot water bag on the lower abdomen gives relief.\n\nपेट के निचले हिस्से पर गर्म पानी की थैली लगाने से आराम मिलता है।",
                    "Sesame seeds mixed with jaggery help regulate flow.\n\nगुड़ के साथ तिल खाने से प्रवाह को नियंत्रित करने में मदद मिलती है।"
            };
            return pickRandom(replies);
        }

        // --- 22. FEVER ---
        else if (msg.contains("fever") || msg.contains("bukhar") || msg.contains("temperature")) {
            String[] replies = {
                    "Drink a decoction (kadha) of Tulsi, Ginger, and Black Pepper.\n\nतुलसी, अदरक और काली मिर्च का काढ़ा पिएं।",
                    "Rest is the best medicine. Eat light foods like Khichdi.\n\nआराम सबसे अच्छी दवा है। खिचड़ी जैसा हल्का भोजन करें।",
                    "Place a cool cloth on the forehead if temperature is high.\n\nतापमान अधिक होने पर माथे पर ठंडी पट्टी रखें।"
            };
            return pickRandom(replies);
        }

        // --- 23. DOSHA (Vata, Pitta, Kapha) ---
        else if (msg.contains("dosha") || msg.contains("vata") || msg.contains("pitta") || msg.contains("kapha")) {
            String[] replies = {
                    "Ayurveda identifies three body types: Vata (Air), Pitta (Fire), and Kapha (Earth).\n\nआयुर्वेद तीन प्रकार के शरीर की पहचान करता है: वात (वायु), पित्त (अग्नि), और कफ (पृथ्वी)।",
                    "Balancing your Doshas is the key to perfect health.\n\nअपने दोषों को संतुलित करना ही उत्तम स्वास्थ्य की कुंजी है।",
                    "You can take a Dosha quiz to find your body type.\n\nआप अपने शरीर के प्रकार को जानने के लिए दोष प्रश्नोत्तरी ले सकते हैं।"
            };
            return pickRandom(replies);
        }

        // --- 24. SHOPPING ---
        else if (msg.contains("buy") || msg.contains("shop") || msg.contains("purchase") || msg.contains("price")) {
            String[] replies = {
                    "Explore our 'Shop' tab to find organic Ayurvedic herbs.\n\nजैविक आयुर्वेदिक जड़ी-बूटियाँ खोजने के लिए हमारे 'दुकान' टैब देखें।",
                    "We have a great collection of herbs. Check the menu.\n\nहमारे पास जड़ी-बूटियों का बेहतरीन संग्रह है। कृपया मेनू देखें।"
            };
            return pickRandom(replies);
        }

        // --- 25. ABOUT APP ---
        else if (msg.contains("who are you") || msg.contains("about") || msg.contains("tum kaun ho")) {
            String[] replies = {
                    "I am AyurGuru, your personal Ayurveda health assistant.\n\nमैं आयुर्गुरु हूँ, आपका व्यक्तिगत आयुर्वेद स्वास्थ्य सहायक।",
                    "I am an AI bot designed to help you with home remedies and yoga.\n\nमैं एक एआई बॉट हूँ जिसे घरेलू नुस्खों और योग में आपकी मदद करने के लिए डिज़ाइन किया गया है।"
            };
            return pickRandom(replies);
        }

        // --- DEFAULT ---
        else {
            String[] replies = {
                    "I am still learning. Ask about hair, skin, sleep, or diabetes.\n\nमैं अभी भी सीख रहा हूँ। बालों, त्वचा, नींद या मधुमेह के बारे में पूछें।",
                    "Can you ask about a specific health symptom?\n\nक्या आप किसी विशिष्ट स्वास्थ्य लक्षण के बारे में पूछ सकते हैं?",
                    "My knowledge is limited to Ayurveda. Try asking about 'Stomach pain'.\n\nमेरा ज्ञान आयुर्वेद तक ही सीमित है। 'पेट दर्द' के बारे में पूछने का प्रयास करें।"
            };
            return pickRandom(replies);
        }
    }

    // --- HELPER: Pick Random String ---
    private String pickRandom(String[] options) {
        int index = new Random().nextInt(options.length);
        return options[index];
    }

    // --- UI Helper: Add User Message Bubble ---
    private void addUserMessage(String message) {
        TextView textView = new TextView(getContext());
        textView.setText(message);
        textView.setTextSize(16);
        textView.setPadding(30, 20, 30, 20);
        textView.setTextColor(Color.WHITE);
        textView.setBackgroundResource(R.drawable.bg_bubble_user);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.END;
        params.setMargins(100, 10, 10, 10);
        textView.setLayoutParams(params);

        chatContainer.addView(textView);
        scrollToBottom();
    }

    // --- UI Helper: Add Bot Message Bubble ---
    private void addBotMessage(String message) {
        TextView textView = new TextView(getContext());
        textView.setText(""); // Start Empty for Animation
        textView.setTextSize(16);
        textView.setPadding(30, 20, 30, 20);
        textView.setTextColor(Color.BLACK);
        textView.setBackgroundResource(R.drawable.bg_bubble_bot);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.START;
        params.setMargins(10, 10, 100, 10);
        textView.setLayoutParams(params);

        chatContainer.addView(textView);
        animateText(textView, message);
    }

    // --- Animation Logic ---
    private void animateText(final TextView textView, final String textToType) {
        final long typingDelay = 30;
        final Handler handler = new Handler();

        Runnable characterAdder = new Runnable() {
            int i = 0;
            @Override
            public void run() {
                // Check to prevent crash if fragment is closed
                if (getContext() == null) return;

                textView.setText(textToType.substring(0, i + 1));
                i++;
                if (i < textToType.length()) {
                    handler.postDelayed(this, typingDelay);
                    scrollToBottom();
                }
            }
        };
        handler.postDelayed(characterAdder, typingDelay);
    }

    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }
}