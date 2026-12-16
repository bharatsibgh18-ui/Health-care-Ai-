let appState = {
  language: 'English',
  geminiApiKey: '',
  profile: { fullName: '', age: 30, bloodGroup: '', allergies: '', chronicConditions: '' },
  waterMlToday: 0,
  medicines: [],
  chatHistory: []
};

let isSubmitting = false;

const TRANSLATIONS = {
  English: {
    brandSubtitle: 'Clinical Desktop v21.0',
    navTriage: 'AI Triage Chat',
    navWellness: 'Water & Medicines',
    navEmergency: 'Emergency Guide',
    navProfile: 'Health Profile & Key',
    langLabel: 'Language',
    triageTitle: 'AI Symptom & Clinical Triage',
    triageSub: 'Personalized clinical support in English, Gujarati, and Hindi',
    clearChatBtn: 'Clear Chat',
    chipFever: 'Fever & Body Ache',
    chipHeadache: 'Headache',
    chipLab: 'Lab Values',
    chipAcidity: 'Acidity Relief',
    chatPlaceholder: 'Describe your symptoms or health question...',
    sendBtn: 'Send',
    welcome: 'Welcome to Health Care AI Desktop. Describe your symptoms, medications, or lab questions below.',
    wellnessTitle: 'Hydration & Medicine Schedule',
    wellnessSub: 'Local desktop health tracking saved automatically',
    waterCardTitle: 'Daily Water Intake',
    waterResetBtn: 'Reset',
    medCardTitle: 'Medicines',
    medNamePlaceholder: 'Medicine name & dose',
    medTimePlaceholder: 'e.g. 08:00 AM',
    addMedBtn: 'Add',
    removeBtn: 'Remove',
    emergencyTitle: 'Emergency Red-Flag Numbers',
    emergencySub: 'Seek immediate medical assistance if severe symptoms appear',
    emergencyCardTitle: 'Call Emergency Services Immediately',
    redFlagsLabel: 'Red Flags:',
    redFlagsText: 'Crushing chest pain, severe breathing difficulty, sudden facial droop/weakness, uncontrolled bleeding, or unresponsiveness.',
    profileTitle: 'Health Profile & AI Configuration',
    profileSub: 'Stored locally on your Windows PC',
    lblFullName: 'Full Name',
    lblAge: 'Age',
    lblBlood: 'Blood Group',
    lblAllergies: 'Known Allergies',
    lblConditions: 'Chronic Conditions',
    lblApiKey: 'Gemini API Key (Desktop AI Replies)',
    saveProfileBtn: 'Save Profile',
    savedStatus: 'Saved locally!',
    retryBtn: 'Retry',
    thinking: 'Analyzing your symptoms...'
  },
  Gujarati: {
    brandSubtitle: 'ક્લિનિકલ ડેસ્કટોપ v21.0',
    navTriage: 'AI સલાહ ચેટ',
    navWellness: 'પાણી અને દવાઓ',
    navEmergency: 'કટોકટી માર્ગદર્શિકા',
    navProfile: 'પ્રોફાઇલ અને API કી',
    langLabel: 'ભાષા',
    triageTitle: 'AI લક્ષણો અને ક્લિનિકલ સલાહ',
    triageSub: 'અંગ્રેજી, ગુજરાતી અને હિન્દીમાં સચોટ આરોગ્ય માર્ગદર્શન',
    clearChatBtn: 'ચેટ સાફ કરો',
    chipFever: 'તાવ અને કળતર',
    chipHeadache: 'માથાનો દુખાવો',
    chipLab: 'લેબ રિપોર્ટ મૂલ્યો',
    chipAcidity: 'એસિડિટીમાં રાહત',
    chatPlaceholder: 'તમારા લક્ષણો અથવા આરોગ્ય પ્રશ્ન લખો...',
    sendBtn: 'મોકલો',
    welcome: 'Health Care AI ડેસ્કટોપમાં આપનું સ્વાગત છે. નીચે તમારા લક્ષણો, દવાઓ અથવા રિપોર્ટ વિશે પૂછો.',
    wellnessTitle: 'પાણી અને દવાઓનું ટ્રેકિંગ',
    wellnessSub: 'તમારા Windows PC પર આપમેળે સુરક્ષિત રીતે સંગ્રહિત થાય છે',
    waterCardTitle: 'દૈનિક પાણીનું પ્રમાણ',
    waterResetBtn: 'રીસેટ કરો',
    medCardTitle: 'દવાઓ',
    medNamePlaceholder: 'દવાનું નામ અને ડોઝ',
    medTimePlaceholder: 'દા.ત. 08:00 AM',
    addMedBtn: 'ઉમેરો',
    removeBtn: 'દૂર કરો',
    emergencyTitle: 'કટોકટી હેલ્પલાઇન નંબરો',
    emergencySub: 'ગંભીર લક્ષણો જણાય તો તાત્કાલિક તબીબી મદદ લો',
    emergencyCardTitle: 'તાત્કાલિક કટોકટી સેવાને કોલ કરો',
    redFlagsLabel: 'ગંભીર ચેતવણી ચિહ્નો:',
    redFlagsText: 'છાતીમાં ભારે દુખાવો, શ્વાસ લેવામાં તકલીફ, ચહેરા/હાથમાં અચાનક નબળાઈ, અનિયંત્રિત રક્તસ્રાવ અથવા બેભાન થવું.',
    profileTitle: 'આરોગ્ય પ્રોફાઇલ અને AI સેટિંગ્સ',
    profileSub: 'તમારા Windows PC પર લોકલ સ્ટોર થાય છે',
    lblFullName: 'પૂરું નામ',
    lblAge: 'ઉંમર',
    lblBlood: 'બ્લડ ગ્રુપ',
    lblAllergies: 'એલર્જીની વિગત',
    lblConditions: 'જૂની બીમારીઓ',
    lblApiKey: 'Gemini API કી (ડેસ્કટોપ AI જવાબો માટે)',
    saveProfileBtn: 'પ્રોફાઇલ સાચવો',
    savedStatus: 'સુરક્ષિત રીતે સાચવ્યું!',
    retryBtn: 'ફરી પ્રયાસ કરો',
    thinking: 'તમારા લક્ષણોનું વિશ્લેષણ થઈ રહ્યું છે...'
  },
  Hindi: {
    brandSubtitle: 'क्लिनिकल डेस्कटॉप v21.0',
    navTriage: 'AI परामर्श चैट',
    navWellness: 'पानी और दवाइयां',
    navEmergency: 'आपातकालीन गाइड',
    navProfile: 'प्रोफ़ाइल और API कुंजी',
    langLabel: 'भाषा',
    triageTitle: 'AI लक्षण एवं क्लिनिकल परामर्श',
    triageSub: 'अंग्रेज़ी, गुजराती और हिंदी में सटीक स्वास्थ्य सहायता',
    clearChatBtn: 'चैट साफ़ करें',
    chipFever: 'बुखार और बदन दर्द',
    chipHeadache: 'सिरदर्द',
    chipLab: 'लैब रिपोर्ट मान',
    chipAcidity: 'एसिडिटी राहत',
    chatPlaceholder: 'अपने लक्षण या स्वास्थ्य प्रश्न लिखें...',
    sendBtn: 'भेजें',
    welcome: 'Health Care AI डेस्कटॉप में आपका स्वागत है। नीचे अपने लक्षण, दवाइयों या रिपोर्ट के बारे में पूछें।',
    wellnessTitle: 'पानी और दवाई समय-सारणी',
    wellnessSub: 'आपके Windows PC पर स्वतः सहेजा जाता है',
    waterCardTitle: 'दैनिक पानी की मात्रा',
    waterResetBtn: 'रीसेट',
    medCardTitle: 'दवाइयां',
    medNamePlaceholder: 'दवाई का नाम और खुराक',
    medTimePlaceholder: 'उदा. 08:00 AM',
    addMedBtn: 'जोड़ें',
    removeBtn: 'हटाएं',
    emergencyTitle: 'आपातकालीन हेल्पलाइन नंबर',
    emergencySub: 'गंभीर लक्षण दिखने पर तुरंत चिकित्सा सहायता लें',
    emergencyCardTitle: 'तुरंत आपातकालीन सेवाओं को कॉल करें',
    redFlagsLabel: 'गंभीर चेतावनी संकेत:',
    redFlagsText: 'सीने में तेज दर्द, सांस लेने में गंभीर कठिनाई, अचानक चेहरे/हाथ में कमजोरी, अनियंत्रित रक्तस्राव या बेहोशी।',
    profileTitle: 'स्वास्थ्य प्रोफ़ाइल और AI सेटिंग्स',
    profileSub: 'आपके Windows PC पर स्थानीय रूप से संग्रहीत',
    lblFullName: 'पूरा नाम',
    lblAge: 'उम्र',
    lblBlood: 'ब्लड ग्रुप',
    lblAllergies: 'ज्ञात एलर्जी',
    lblConditions: 'पुरानी बीमारियां',
    lblApiKey: 'Gemini API कुंजी (डेस्कटॉप AI उत्तरों के लिए)',
    saveProfileBtn: 'प्रोफ़ाइल सहेजें',
    savedStatus: 'स्थानीय रूप से सहेजा गया!',
    retryBtn: 'पुनः प्रयास करें',
    thinking: 'आपके लक्षणों का विश्लेषण हो रहा है...'
  }
};

function getT() {
  return TRANSLATIONS[appState.language] || TRANSLATIONS.English;
}

function applyTranslations() {
  const t = getT();
  const textBindings = [
    ['brandSubtitle', t.brandSubtitle],
    ['navTriage', t.navTriage],
    ['navWellness', t.navWellness],
    ['navEmergency', t.navEmergency],
    ['navProfile', t.navProfile],
    ['langLabel', t.langLabel],
    ['triageTitle', t.triageTitle],
    ['triageSub', t.triageSub],
    ['clearChatBtn', t.clearChatBtn],
    ['chipFever', t.chipFever],
    ['chipHeadache', t.chipHeadache],
    ['chipLab', t.chipLab],
    ['chipAcidity', t.chipAcidity],
    ['sendBtn', t.sendBtn],
    ['wellnessTitle', t.wellnessTitle],
    ['wellnessSub', t.wellnessSub],
    ['waterCardTitle', t.waterCardTitle],
    ['waterResetBtn', t.waterResetBtn],
    ['medCardTitle', t.medCardTitle],
    ['addMedBtn', t.addMedBtn],
    ['emergencyTitle', t.emergencyTitle],
    ['emergencySub', t.emergencySub],
    ['emergencyCardTitle', t.emergencyCardTitle],
    ['redFlagsLabel', t.redFlagsLabel],
    ['redFlagsText', t.redFlagsText],
    ['profileTitle', t.profileTitle],
    ['profileSub', t.profileSub],
    ['lblFullName', t.lblFullName],
    ['lblAge', t.lblAge],
    ['lblBlood', t.lblBlood],
    ['lblAllergies', t.lblAllergies],
    ['lblConditions', t.lblConditions],
    ['lblApiKey', t.lblApiKey],
    ['saveProfileBtn', t.saveProfileBtn]
  ];
  for (const [id, value] of textBindings) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  }
  document.getElementById('chatInput').placeholder = t.chatPlaceholder;
  document.getElementById('medName').placeholder = t.medNamePlaceholder;
  document.getElementById('medTime').placeholder = t.medTimePlaceholder;
}

async function persist() {
  try {
    appState = await window.healthCareDesktop.saveStore(appState);
  } catch (err) {
    console.error('Save failed:', err);
  }
}

function renderChat() {
  const t = getT();
  const feed = document.getElementById('chatMessages');
  feed.innerHTML = '';
  if (!appState.chatHistory.length) {
    const empty = document.createElement('div');
    empty.className = 'msg ai';
    empty.textContent = t.welcome;
    feed.appendChild(empty);
    return;
  }
  for (const item of appState.chatHistory) {
    const div = document.createElement('div');
    div.className = `msg ${item.sender === 'USER' ? 'user' : 'ai'}${item.isError ? ' error' : ''}`;
    const span = document.createElement('span');
    span.textContent = item.text;
    div.appendChild(span);

    if (item.isError && item.retryPrompt) {
      const retryBtn = document.createElement('button');
      retryBtn.className = 'retry-btn';
      retryBtn.type = 'button';
      retryBtn.textContent = t.retryBtn;
      retryBtn.onclick = () => submitChatPrompt(item.retryPrompt);
      div.appendChild(retryBtn);
    }
    feed.appendChild(div);
  }
  feed.scrollTop = feed.scrollHeight;
}

function renderWellness() {
  const t = getT();
  document.getElementById('waterTotal').textContent = String(appState.waterMlToday || 0);
  const list = document.getElementById('medList');
  list.innerHTML = '';
  (appState.medicines || []).forEach((med, idx) => {
    const li = document.createElement('li');
    const span = document.createElement('span');
    span.textContent = `${med.name} • ${med.time}`;
    const btn = document.createElement('button');
    btn.className = 'ghost-btn';
    btn.textContent = t.removeBtn;
    btn.onclick = async () => {
      appState.medicines.splice(idx, 1);
      renderWellness();
      await persist();
    };
    li.appendChild(span);
    li.appendChild(btn);
    list.appendChild(li);
  });
}

function renderProfile() {
  const p = appState.profile || {};
  document.getElementById('profName').value = p.fullName || '';
  document.getElementById('profAge').value = p.age || 30;
  document.getElementById('profBlood').value = p.bloodGroup || '';
  document.getElementById('profAllergies').value = p.allergies || '';
  document.getElementById('profConditions').value = p.chronicConditions || '';
  document.getElementById('apiKeyInput').value = appState.geminiApiKey || '';
  document.getElementById('languageSelect').value = appState.language || 'English';
}

async function submitChatPrompt(rawText) {
  if (isSubmitting) return;
  const text = String(rawText || '').trim();
  if (!text) return;

  isSubmitting = true;
  const t = getT();
  const sendBtn = document.getElementById('sendBtn');
  const input = document.getElementById('chatInput');
  sendBtn.disabled = true;

  try {
    const historySnapshot = [...appState.chatHistory];
    appState.chatHistory.push({ sender: 'USER', text });
    input.value = '';
    appState.chatHistory.push({ sender: 'AI', text: t.thinking, isPending: true });
    renderChat();

    const result = await window.healthCareDesktop.askAi({
      prompt: text,
      language: appState.language,
      history: historySnapshot,
      profile: appState.profile,
      apiKey: appState.geminiApiKey
    });

    appState.chatHistory = appState.chatHistory.filter((m) => !m.isPending);

    if (result?.ok) {
      appState.chatHistory.push({ sender: 'AI', text: result.text });
    } else {
      const prefix = result?.isNetworkError
        ? 'Network connection issue while contacting AI: '
        : 'AI service message: ';
      appState.chatHistory.push({
        sender: 'AI',
        text: `${prefix}${result?.error || 'Unable to generate response right now.'}`,
        isError: true,
        retryPrompt: text
      });
    }
    renderChat();
    await persist();
  } catch (err) {
    appState.chatHistory = appState.chatHistory.filter((m) => !m.isPending);
    appState.chatHistory.push({
      sender: 'AI',
      text: `Error submitting message safely caught: ${err?.message || 'Unknown error'}`,
      isError: true,
      retryPrompt: text
    });
    renderChat();
  } finally {
    isSubmitting = false;
    sendBtn.disabled = false;
  }
}

document.addEventListener('DOMContentLoaded', async () => {
  try {
    appState = await window.healthCareDesktop.loadStore();
  } catch (err) {
    console.error(err);
  }
  applyTranslations();
  renderChat();
  renderWellness();
  renderProfile();

  document.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.nav-btn').forEach((b) => b.classList.remove('active'));
      document.querySelectorAll('.tab-view').forEach((v) => v.classList.remove('active'));
      btn.classList.add('active');
      document.getElementById(`tab-${btn.dataset.tab}`)?.classList.add('active');
    });
  });

  document.getElementById('languageSelect').addEventListener('change', async (e) => {
    appState.language = e.target.value;
    applyTranslations();
    renderChat();
    renderWellness();
    await persist();
  });

  document.getElementById('chatForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    await submitChatPrompt(document.getElementById('chatInput').value);
  });

  document.querySelectorAll('.chip-btn').forEach((chip) => {
    chip.addEventListener('click', () => submitChatPrompt(chip.dataset.symptom));
  });

  document.getElementById('clearChatBtn').addEventListener('click', async () => {
    appState.chatHistory = [];
    renderChat();
    await persist();
  });

  document.querySelectorAll('.water-add').forEach((btn) => {
    btn.addEventListener('click', async () => {
      appState.waterMlToday = (appState.waterMlToday || 0) + Number(btn.dataset.ml || 0);
      renderWellness();
      await persist();
    });
  });

  document.getElementById('waterResetBtn').addEventListener('click', async () => {
    appState.waterMlToday = 0;
    renderWellness();
    await persist();
  });

  document.getElementById('medForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('medName').value.trim();
    const time = document.getElementById('medTime').value.trim();
    if (!name || !time) return;
    appState.medicines.push({ name, time });
    document.getElementById('medName').value = '';
    document.getElementById('medTime').value = '';
    renderWellness();
    await persist();
  });

  document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.profile = {
      fullName: document.getElementById('profName').value.trim(),
      age: Number(document.getElementById('profAge').value) || 30,
      bloodGroup: document.getElementById('profBlood').value.trim(),
      allergies: document.getElementById('profAllergies').value.trim(),
      chronicConditions: document.getElementById('profConditions').value.trim()
    };
    appState.geminiApiKey = document.getElementById('apiKeyInput').value.trim();
    await persist();
    document.getElementById('profileSavedStatus').textContent = getT().savedStatus;
    setTimeout(() => {
      document.getElementById('profileSavedStatus').textContent = '';
    }, 2500);
  });
});
