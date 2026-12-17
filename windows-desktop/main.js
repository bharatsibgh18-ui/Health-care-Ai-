const { app, BrowserWindow, ipcMain, dialog, shell, net } = require('electron');
const path = require('path');
const fs = require('fs');

const DATA_FILE_NAME = 'healthcare_ai_desktop_v24_data.json';
const LEGACY_DATA_FILE_NAME = 'healthcare_ai_desktop_v23_data.json';
const GEMINI_MODELS = ['gemini-2.5-flash', 'gemini-2.5-flash-lite', 'gemini-2.0-flash'];

function getDataFilePath() {
  return path.join(app.getPath('userData'), DATA_FILE_NAME);
}

function getDefaultStore() {
  return {
    language: 'English',
    theme: 'dark',
    geminiApiKey: process.env.GEMINI_API_KEY || '',
    profile: {
      fullName: '',
      age: 28,
      gender: 'Male',
      heightCm: 170,
      weightKg: 68,
      bloodGroup: '',
      allergies: '',
      chronicConditions: '',
      emergencyContact: '',
      pmjayId: '',
      abhaNumber: ''
    },
    waterMlToday: 0,
    waterGoalMl: 2500,
    stepsToday: 0,
    stepGoal: 8000,
    caloriesTarget: 2100,
    streakDays: 1,
    medicines: [],
    vitalsHistory: [],
    symptomLogs: [],
    mealLogs: [],
    sleepLogs: [],
    familyMembers: [],
    appointments: [],
    clinicalNotes: [],
    chatHistory: []
  };
}

function loadStore() {
  try {
    const filePath = getDataFilePath();
    const legacyPath = path.join(app.getPath('userData'), LEGACY_DATA_FILE_NAME);
    const target = fs.existsSync(filePath) ? filePath : (fs.existsSync(legacyPath) ? legacyPath : null);
    if (target) {
      const raw = fs.readFileSync(target, 'utf8');
      const parsed = JSON.parse(raw);
      const defaults = getDefaultStore();
      return {
        ...defaults,
        ...parsed,
        profile: { ...defaults.profile, ...(parsed.profile || {}) }
      };
    }
  } catch (err) {
    console.error('Failed to read local store:', err);
  }
  return getDefaultStore();
}

function saveStore(data) {
  try {
    const filePath = getDataFilePath();
    fs.mkdirSync(path.dirname(filePath), { recursive: true });
    fs.writeFileSync(filePath, JSON.stringify(data, null, 2), 'utf8');
    return true;
  } catch (err) {
    console.error('Failed to save local store:', err);
    return false;
  }
}

function createWindow() {
  const iconPath = path.join(__dirname, 'icon.png');
  const win = new BrowserWindow({
    width: 1320,
    height: 860,
    minWidth: 980,
    minHeight: 680,
    title: 'Health Care AI v24.0',
    icon: fs.existsSync(iconPath) ? iconPath : undefined,
    backgroundColor: '#07131B',
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });

  win.removeMenu();
  win.loadFile(path.join(__dirname, 'index.html'));
}

function buildOfflineClinicalResponse(prompt, language, profile, reasonNote) {
  const q = String(prompt || '').toLowerCase();
  const isGu = language === 'Gujarati';
  const isHi = language === 'Hindi';
  const patientName = profile?.fullName ? ` (${profile.fullName})` : '';

  const isEmergency = /chest pain|shortness of breath|unconscious|stroke|bleeding|seizure|heart attack|suicide|છાતી|શ્વાસ|सीने|सांस/i.test(q);
  const isFever = /fever|temp|chill|flu|cold|cough|throat|તાવ|ઠંડી|ઉધરસ|ગળ|बुखार|खांसी|गले/i.test(q);
  const isStomach = /stomach|abdom|acidity|gas|vomit|diarrhea|nausea|પેટ|એસિડિટી|ઉલટી|पेट|एसिडिटी|दस्त/i.test(q);
  const isHeadache = /headache|migraine|dizzy|vertigo|eye|માથા|ચક્કર|सिरदर्द|चक्कर/i.test(q);
  const isBpSugar = /bp|blood pressure|sugar|diabetes|glucose|hba1c|cholesterol|બીપી|સુગર|બ્લડ|शुगर|बीपी/i.test(q);
  const isMedicine = /medicine|tablet|dose|paracetamol|ibuprofen|antibiotic|drug|દવા|ગોળી|दवाई|दवा/i.test(q);

  let topicBlock = '';
  if (isEmergency) {
    topicBlock = isGu
      ? '• તાત્કાલિક ચેતવણી: આ લક્ષણો ગંભીર હોઈ શકે છે.\n• 108 (એમ્બ્યુલન્સ) અથવા 112 પર તરત જ કૉલ કરો અને નજીકની હોસ્પિટલ પહોંચો.\n• દર્દીને આરામથી બેસાડો કે સુવડાવો; એકલા ન મૂકશો.'
      : isHi
      ? '• तत्काल चेतावनी: ये लक्षण गंभीर हो सकते हैं।\n• तुरंत 108 (एम्बुलेंस) या 112 पर कॉल करें और नजदीकी अस्पताल जाएं।\n• मरीज को शांत बैठाएं/लिटाएं और अकेला न छोड़ें।'
      : '• URGENT TRIAGE ALERT: These symptoms can be life-threatening.\n• Call 108 (Ambulance) or 112 immediately and go to the nearest emergency hospital.\n• Keep the patient resting and never leave them alone.';
  } else if (isFever) {
    topicBlock = isGu
      ? '• સંભવિત કારણ: વાયરલ તાવ, સિઝનલ ફ્લૂ અથવા ગળાનું ઇન્ફેક્શન.\n• ઘરેલુ સંભાળ: પૂરતું પાણી, ORS, હૂંફાળા પાણીના કોગળા, હળવો ખોરાક અને આરામ લો.\n• ચેતવણી: જો તાવ 102°F થી વધે, 3 દિવસથી વધુ રહે, કે શ્વાસમાં તકલીફ થાય તો ડૉક્ટરને બતાવો.'
      : isHi
      ? '• संभावित कारण: वायरल बुखार, मौसमी फ्लू या गले का संक्रमण।\n• घरेलू देखभाल: पर्याप्त पानी/ORS पिएं, गुनगुने पानी से गरारे करें, हल्का भोजन और पूरा आराम लें।\n• चेतावनी: यदि बुखार 102°F से ऊपर रहे, 3 दिन से अधिक चले या सांस फूलने लगे तो डॉक्टर को दिखाएं।'
      : '• Possible Causes: Viral fever, seasonal flu, or upper respiratory infection.\n• Safe Home Care: Hydrate with water/ORS, warm saline gargles, light balanced food, and adequate rest.\n• Doctor Alert: Seek care if fever exceeds 102°F (38.9°C), lasts >3 days, or causes breathing difficulty.';
  } else if (isStomach) {
    topicBlock = isGu
      ? '• સંભવિત કારણ: એસિડિટી, ગેસ્ટ્રાઇટિસ, કે હળવું ફૂડ ઇન્ફેક્શન.\n• ઘરેલુ સંભાળ: છાશ, નારિયેળ પાણી કે ORS નાના ઘૂંટડે લો; તીખો અને તળેલો ખોરાક ટાળો.\n• ચેતવણી: સતત ઉલટી, લોહી આવવું કે અસહ્ય પેટના દુખાવામાં તરત જ હોસ્પિટલ જાઓ.'
      : isHi
      ? '• संभावित कारण: एसिडिटी, गैस्ट्राइटिस या हल्का पेट संक्रमण।\n• घरेलू देखभाल: ORS, नारियल पानी या छाछ थोड़ा-थोड़ा पिएं; तला-भुना और मसालेदार भोजन टालें।\n• चेतावनी: लगातार उल्टी, खून आना या तेज पेट दर्द होने पर तुरंत डॉक्टर से मिलें।'
      : '• Possible Causes: Acid reflux/gastritis or mild gastroenteritis.\n• Safe Home Care: Sip ORS, coconut water, or plain fluids frequently; eat bland meals (khichdi/banana/toast) and avoid spicy/fried foods.\n• Doctor Alert: Seek care for persistent vomiting, blood in stool, high fever, or severe localized pain.';
  } else if (isHeadache) {
    topicBlock = isGu
      ? '• સંભવિત કારણ: ડિહાઇડ્રેશન, સ્ક્રીન સ્ટ્રેઇન, માઇગ્રેન કે BP માં ફેરફાર.\n• ઘરેલુ સંભાળ: 1-2 ગ્લાસ પાણી પીવો, શાંત/અંધારા રૂમમાં આંખ બંધ કરી આરામ કરો, સ્ક્રીનથી બ્રેક લો.\n• ચેતવણી: અચાનક અતિતીવ્ર દુખાવો, ચક્કર, બોલવામાં તકલીફ હોય તો તરત 108/112 પર કૉલ કરો.'
      : isHi
      ? '• संभावित कारण: पानी की कमी, स्क्रीन थकान, माइग्रेन या BP परिवर्तन।\n• घरेलू देखभाल: 1-2 गिलास पानी पिएं, शांत व कम रोशनी वाले कमरे में आराम करें और स्क्रीन से ब्रेक लें।\n• चेतावनी: अचानक अत्यंत तेज सिरदर्द, धुंधली दृष्टि या बोलने में कठिनाई पर तुरंत 108/112 पर कॉल करें।'
      : '• Possible Causes: Dehydration, digital eye strain, tension headache, migraine, or blood pressure shift.\n• Safe Home Care: Drink 1–2 glasses of water, rest in a quiet dim room, apply a cool compress, and check your BP in Vitals Tracker.\n• Doctor Alert: Seek urgent care for sudden thunderclap headache, vision loss, weakness, or fever with stiff neck.';
  } else if (isBpSugar) {
    topicBlock = isGu
      ? '• સામાન્ય મૂલ્યો: BP ~120/80 mmHg | ખાલી પેટે સુગર 70–99 mg/dL | HbA1c <5.7%.\n• સલાહ: રોજ તમારા રીડિંગ્સ Vitals Tracker માં નોંધો, મીઠું/ખાંડ ઓછી રાખો અને નિયમિત ચાલવાનું રાખો.\n• ચેતવણી: BP ≥180/120 અથવા સુગર <70 / >300 mg/dL હોય તો તરત ડૉક્ટરનો સંપર્ક કરો.'
      : isHi
      ? '• सामान्य मान: BP ~120/80 mmHg | फास्टिंग शुगर 70–99 mg/dL | HbA1c <5.7%।\n• सलाह: वाइटल्स टैब में नियमित रीडिंग दर्ज करें, नमक व चीनी सीमित रखें और रोज़ टहलें।\n• चेतावनी: BP ≥180/120 या शुगर <70 / >300 mg/dL होने पर तुरंत डॉक्टर से संपर्क करें।'
      : '• Reference Ranges: Normal BP ~120/80 mmHg | Fasting Glucose 70–99 mg/dL | HbA1c <5.7%.\n• Action: Log readings in Vitals & Lab Trends, limit excess sodium/refined sugar, and maintain 30 min daily walking.\n• Doctor Alert: Urgent medical care needed if BP ≥180/120 or blood glucose <70 mg/dL or >300 mg/dL.';
  } else if (isMedicine) {
    topicBlock = isGu
      ? '• દવા સુરક્ષા સલાહ: કોઈપણ દવા ડૉક્ટર કે ફાર્માસિસ્ટની સલાહ અને યોગ્ય વજન/ઉંમર મુજબના ડોઝ પ્રમાણે જ લેવી.\n• ક્યારેય બે સરખા ઘટકવાળી દવાઓ (જેમ કે બે Paracetamol બ્રાન્ડ) એકસાથે ન લેવી અને એલર્જીની તપાસ હંમેશા કરવી.'
      : isHi
      ? '• दवा सुरक्षा मार्गदर्शन: कोई भी दवा डॉक्टर या फार्मासिस्ट की सलाह और सही खुराक के अनुसार ही लें।\n• कभी भी समान घटक वाली दो दवाएं एक साथ न लें, और लेने से पहले अपनी एलर्जी प्रोफ़ाइल अवश्य जांचें।'
      : '• Safe Medication Principles: Always confirm exact dose, timing (before/after food), and allergy safety with a licensed doctor or pharmacist.\n• Never combine duplicate active ingredients (e.g., multiple acetaminophen/paracetamol products) and track all doses in Water & Medicines.';
  } else {
    topicBlock = isGu
      ? '• પ્રાથમિક મૂલ્યાંકન: લક્ષણોની અવધિ, તાવ કે દુખાવાની તીવ્રતા અને દૈનિક વાઇટલ્સ (BP, સુગર, SpO2) નોંધો.\n• ઘરેલુ સંભાળ: પૂરતું પાણી, હળવો પૌષ્ટિક આહાર અને આરામ રાખો; લક્ષણો વધે તો જનરલ ફિઝિશિયનની મુલાકાત લો.'
      : isHi
      ? '• प्रारंभिक मूल्यांकन: लक्षणों की अवधि, गंभीरता और अपने वाइटल्स (BP, शुगर, SpO2) रिकॉर्ड करें।\n• घरेलू देखभाल: पर्याप्त पानी, संतुलित आहार और विश्राम लें; यदि लक्षण बढ़ें तो जनरल फिजिशियन से परामर्श करें।'
      : '• Clinical Triage Summary: Record symptom duration, severity (1–10), and baseline vitals (BP, Temperature, SpO2) in the Vitals tab.\n• Safe Care: Stay hydrated, rest adequately, avoid self-medicating without confirmation, and consult a General Physician if symptoms persist >48 hours or worsen.';
  }

  const header = isGu
    ? `🩺 ઓફલાઇન ક્લિનિકલ ગાઇડ${patientName}`
    : isHi
    ? `🩺 ऑफ़लाइन क्लिनिकल गाइड${patientName}`
    : `🩺 Built-in Clinical Triage Guide${patientName}`;
  const note = reasonNote ? `\n[${reasonNote}]` : '';
  return `${header}${note}\n\n${topicBlock}`;
}

ipcMain.handle('store:load', () => loadStore());

ipcMain.handle('store:save', (_event, payload) => {
  const current = loadStore();
  const merged = { ...current, ...(payload || {}) };
  saveStore(merged);
  return merged;
});

ipcMain.handle('system:networkStatus', () => {
  try {
    return { online: net.isOnline() };
  } catch {
    return { online: true };
  }
});

ipcMain.handle('system:openExternal', async (_event, rawUrl) => {
  try {
    const clean = String(rawUrl || '').trim();
    if (!/^https?:\/\//i.test(clean)) {
      return { ok: false, error: 'Invalid external URL' };
    }
    await shell.openExternal(clean);
    return { ok: true };
  } catch (err) {
    return { ok: false, error: err?.message || 'Unable to open link' };
  }
});

ipcMain.handle('report:export', async (_event, { content, defaultName, isHtml }) => {
  try {
    const res = await dialog.showSaveDialog({
      title: 'Export Health Care AI Clinical Report',
      defaultPath: defaultName || (isHtml ? 'Health_Care_AI_Passport.html' : 'Health_Care_AI_Summary.txt'),
      filters: isHtml
        ? [{ name: 'HTML Printable Passport', extensions: ['html'] }, { name: 'All Files', extensions: ['*'] }]
        : [{ name: 'Text Report', extensions: ['txt'] }, { name: 'All Files', extensions: ['*'] }]
    });
    if (res.canceled || !res.filePath) {
      return { ok: false, canceled: true };
    }
    fs.writeFileSync(res.filePath, String(content || ''), 'utf8');
    return { ok: true, filePath: res.filePath };
  } catch (err) {
    return { ok: false, error: err?.message || 'Unable to save report.' };
  }
});

async function queryGeminiModel(model, effectiveKey, systemPrompt, contents) {
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(effectiveKey)}`;
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 30000);

  try {
    const res = await fetch(endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      signal: controller.signal,
      body: JSON.stringify({
        system_instruction: { parts: [{ text: systemPrompt }] },
        contents,
        generationConfig: { temperature: 0.3 }
      })
    });

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const apiMsg = data?.error?.message || `HTTP ${res.status} from Gemini API`;
      const isAuthErr = res.status === 400 || res.status === 401 || res.status === 403;
      const retryableStatus = res.status === 404 || res.status === 429 || res.status === 500 || res.status === 503;
      return {
        ok: false,
        isNetworkError: false,
        isAuthError: isAuthErr,
        retryable: retryableStatus,
        error: apiMsg
      };
    }

    const reply = data?.candidates?.[0]?.content?.parts?.map((p) => p.text || '').join('').trim();
    if (!reply) {
      return { ok: false, isNetworkError: false, retryable: true, error: 'Empty AI response' };
    }
    return { ok: true, text: reply, source: `Cloud AI (${model})` };
  } catch (err) {
    const msg = err?.message || 'Unable to reach AI endpoint.';
    const isTimeout = err?.name === 'AbortError' || /ETIMEDOUT|timeout/i.test(msg);
    const isSocketOrDns = /ENOTFOUND|ECONNREFUSED|ECONNRESET|EAI_AGAIN|fetch failed|network/i.test(msg);
    return {
      ok: false,
      isNetworkError: Boolean(isSocketOrDns) && !net.isOnline(),
      retryable: Boolean(isTimeout || isSocketOrDns),
      error: isTimeout ? 'AI request timed out on slow connection.' : msg
    };
  } finally {
    clearTimeout(timeout);
  }
}

ipcMain.handle('ai:ask', async (_event, payload) => {
  const { prompt, language, history, profile, apiKey, attachment } = payload || {};
  const cleanPrompt = String(prompt || '').trim();
  if (!cleanPrompt && !attachment?.base64) {
    return { ok: false, isNetworkError: false, error: 'Please enter a symptom, medicine, or lab question.' };
  }

  const stored = loadStore();
  const effectiveKey = String(apiKey || stored.geminiApiKey || process.env.GEMINI_API_KEY || '').trim();

  if (!effectiveKey) {
    return {
      ok: true,
      isOfflineFallback: true,
      source: 'Offline Clinical Engine',
      text: buildOfflineClinicalResponse(
        cleanPrompt,
        language || 'English',
        profile,
        'Offline Triage Engine active — add a Gemini API key in Profile & Settings for Cloud Multimodal AI'
      )
    };
  }

  const systemPrompt = [
    'You are Health Care AI (MediAssist), a clinical triage & patient education assistant.',
    `Respond accurately to the exact question asked in ${language || 'English'}.`,
    'Include specific possible causes, safe home care, red flags, and recommended medical specialist.',
    profile?.fullName
      ? `Patient: ${profile.fullName}, Age: ${profile.age || 28}, Gender: ${profile.gender || 'Unspecified'}, Blood: ${profile.bloodGroup || 'Unknown'}, Allergies: ${profile.allergies || 'None'}, Conditions: ${profile.chronicConditions || 'None'}.`
      : ''
  ].filter(Boolean).join(' ');

  const contents = [];
  if (Array.isArray(history)) {
    for (const item of history.slice(-8)) {
      if (item && item.text && !item.isError) {
        contents.push({
          role: item.sender === 'USER' ? 'user' : 'model',
          parts: [{ text: String(item.text) }]
        });
      }
    }
  }

  const currentParts = [];
  if (cleanPrompt) {
    currentParts.push({ text: cleanPrompt });
  }
  if (attachment?.base64 && attachment?.mimeType) {
    currentParts.push({
      inline_data: {
        mime_type: String(attachment.mimeType),
        data: String(attachment.base64)
      }
    });
  }
  contents.push({ role: 'user', parts: currentParts });

  let lastResult = { ok: false, isNetworkError: false, error: 'Unable to reach Cloud AI.' };
  for (let i = 0; i < GEMINI_MODELS.length; i++) {
    const model = GEMINI_MODELS[i];
    const result = await queryGeminiModel(model, effectiveKey, systemPrompt, contents);
    if (result.ok) return result;
    lastResult = result;
    if (!result.retryable) break;
    await new Promise((r) => setTimeout(r, 500 + i * 350));
  }

  // Non-blocking warning + clean single-line localized clinical fallback (App Check / firewall / offline safe)
  console.warn('[HealthCareAI Desktop] Cloud AI fallback active:', lastResult.error);
  const localizedNote = language === 'Gujarati'
    ? 'સૂચના: ક્લાઉડ સુરક્ષા/કનેક્શન ચકાસણી વિના બિલ્ટ-ઇન ક્લિનિકલ ગાઇડ બતાવી છે.'
    : language === 'Hindi'
    ? 'सूचना: क्लाउड सत्यापन/कनेक्शन के बिना बिल्ट-इन क्लिनिकल गाइड दिखाई गई है।'
    : 'Notice: Cloud verification/connection bypassed — showing built-in clinical guidance.';

  return {
    ok: true,
    isOfflineFallback: true,
    cloudError: lastResult.error,
    source: 'Offline Clinical Fallback',
    text: buildOfflineClinicalResponse(
      cleanPrompt,
      language || 'English',
      profile,
      localizedNote
    )
  };
});

app.whenReady().then(() => {
  createWindow();
  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
