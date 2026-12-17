let appState = {
  language: 'English',
  theme: 'dark',
  geminiApiKey: '',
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

let isSubmitting = false;
let pendingAttachment = null;
let selectedBodyZone = 'head';
let cameraStream = null;
let breathTimerId = null;

const BODY_ZONES = {
  head: {
    title: 'Head, Eyes & Neurological Region',
    common: 'Tension headache, migraine, sinus congestion, dizziness, eye strain.',
    care: 'Drink 1–2 glasses of water, rest in a quiet low-light room, limit screens, check BP.',
    redFlags: 'Sudden severe headache, confusion, facial drooping, slurred speech, fainting, or high fever with stiff neck.',
    prompt: 'I have symptoms in my head region (headache / dizziness). Give safe guidance and red flags.'
  },
  throat: {
    title: 'Throat, Neck & Thyroid Region',
    common: 'Sore throat, tonsillitis, dry cough, swollen lymph nodes, voice hoarseness.',
    care: 'Warm saline water gargles 3x/day, warm fluids, voice rest, avoid cold/irritating foods.',
    redFlags: 'Difficulty breathing or swallowing saliva, stridor sound, severe neck swelling.',
    prompt: 'I have throat pain and difficulty swallowing. Give safe evaluation and home care.'
  },
  chest: {
    title: 'Chest, Heart & Lungs Region',
    common: 'Cough, mild acidity reflux, muscle strain, seasonal bronchitis.',
    care: 'Sit upright, monitor SpO2 and temperature, warm hydration, avoid smoking/dust.',
    redFlags: 'Crushing chest pain radiating to arm/jaw, shortness of breath, sweating, or SpO2 < 92%. Call 108/112.',
    prompt: 'I feel discomfort in my chest / breathing area. Help me distinguish emergency vs mild causes.'
  },
  abdomen: {
    title: 'Abdomen, Stomach & Digestive Region',
    common: 'Acidity, gastritis, gas/bloating, stomach cramps, mild gastroenteritis.',
    care: 'Sip ORS or water slowly, eat light bland meals (khichdi/banana), avoid spicy/oily meals.',
    redFlags: 'Severe right lower pain, persistent vomiting, blood in vomit/stool, black stools, high fever.',
    prompt: 'I have abdominal pain / acidity discomfort. Provide triage causes, home care, and warning signs.'
  },
  arms: {
    title: 'Arms, Shoulders & Wrist Joints',
    common: 'Muscle sprain, repetitive desk strain, tennis elbow, mild joint stiffness.',
    care: 'Rest joint, apply ice for acute swelling (15 min) or warm compress for stiffness.',
    redFlags: 'Sudden left arm numbness/weakness with chest tightness, visible bone deformity.',
    prompt: 'I have arm/shoulder pain or joint stiffness. Give recovery steps and warning signs.'
  },
  back: {
    title: 'Lower Back, Spine & Pelvis Region',
    common: 'Postural backache, lumbar muscle spasm, dehydration-related flank ache.',
    care: 'Gentle posture support, warm compress, stay hydrated, avoid heavy lifting.',
    redFlags: 'Pain shooting down legs with numbness, loss of bladder/bowel control, fever with flank pain.',
    prompt: 'I have lower back or pelvic discomfort. Give safe physiotherapy/care guidance.'
  },
  legs: {
    title: 'Legs, Knees & Ankles Region',
    common: 'Muscle cramps, knee strain, prolonged standing fatigue, mild ankle sprain.',
    care: 'Elevation, gentle stretching, hydration with electrolytes, RICE (Rest, Ice, Compression, Elevation).',
    redFlags: 'One-sided sudden calf swelling/redness/warmth, inability to bear weight, cold pale foot.',
    prompt: 'I have leg cramps or knee pain. What are safe care steps and red flags?'
  }
};

const TRANSLATIONS = {
  English: {
    brandSubtitle: 'Clinical Suite v24.0',
    navTriage: 'AI Triage & Reports',
    navVideo: 'AI Video Consult',
    navUltra: 'Ultra Health Hub',
    navSmart: 'Smart Clinical Hub',
    navBodyMap: 'Interactive Body Map',
    navCalc: 'Calculators & Lab Ranges',
    navVitals: 'Vitals, Steps & Symptoms',
    navWellness: 'Water, Meds & Advisor',
    navFamily: 'Family Care & PM-JAY',
    navEmergency: 'Emergency SOS 112 / 108',
    navHistory: 'History & Health Passport',
    navProfile: 'Profile, QR ID & Settings',
    langLabel: 'Language',
    welcome: 'Welcome to Health Care AI Desktop v24.0. All clinical calculators, interactive body map, vitals, trackers, and built-in offline triage work immediately even without internet. Add an optional Gemini API Key in Profile & Settings for Cloud Multimodal Vision AI.',
    thinking: 'Evaluating clinically...',
    savedStatus: 'Saved locally on PC!'
  },
  Gujarati: {
    brandSubtitle: 'સંપૂર્ણ ક્લિનિકલ સ્યુટ v24.0',
    navTriage: 'AI સલાહ અને રિપોર્ટ્સ',
    navVideo: 'AI વિડિયો કન્સલ્ટ',
    navUltra: 'અલ્ટ્રા હેલ્થ હબ',
    navSmart: 'સ્માર્ટ ક્લિનિકલ હબ',
    navBodyMap: 'ઇન્ટરેક્ટિવ બોડી મેપ',
    navCalc: 'કેલ્ક્યુલેટર્સ અને લેબ રેન્જ',
    navVitals: 'વાઇટલ્સ, સ્ટેપ્સ અને લક્ષણો',
    navWellness: 'પાણી, દવાઓ અને સલાહકાર',
    navFamily: 'પરિવાર અને PM-JAY',
    navEmergency: 'કટોકટી SOS 112 / 108',
    navHistory: 'ઇતિહાસ અને હેલ્થ પાસપોર્ટ',
    navProfile: 'પ્રોફાઇલ, QR ID અને સેટિંગ્સ',
    langLabel: 'ભાષા',
    welcome: 'Health Care AI ડેસ્કટોપ v24.0 માં આપનું સ્વાગત છે. બધા હેલ્થ કેલ્ક્યુલેટર, ઇન્ટરેક્ટિવ બોડી મેપ, વાઇટલ્સ ટ્રેકર અને ઓફલાઇન ક્લિનિકલ ટ્રાયજ ઇન્ટરનેટ વગર પણ તરત જ કામ કરે છે.',
    thinking: 'ક્લિનિકલ વિશ્લેષણ ચાલુ છે...',
    savedStatus: 'PC પર સુરક્ષિત રીતે સાચવ્યું!'
  },
  Hindi: {
    brandSubtitle: 'पूर्ण क्लिनिकल सुइट v24.0',
    navTriage: 'AI परामर्श और रिपोर्ट',
    navVideo: 'AI वीडियो परामर्श',
    navUltra: 'अल्ट्रा हेल्थ हब',
    navSmart: 'स्मार्ट क्लिनिकल हब',
    navBodyMap: 'इंटरैक्टिव बॉडी मैप',
    navCalc: 'कैलकुलेटर और लैब मान',
    navVitals: 'वाइटल्स, कदम और लक्षण',
    navWellness: 'पानी, दवाइयां और सलाहकार',
    navFamily: 'परिवार और PM-JAY',
    navEmergency: 'आपातकालीन SOS 112 / 108',
    navHistory: 'इतिहास और हेल्थ पासपोर्ट',
    navProfile: 'प्रोफ़ाइल, QR ID और सेटिंग्स',
    langLabel: 'भाषा',
    welcome: 'Health Care AI डेस्कटॉप v24.0 में आपका स्वागत है। सभी हेल्थ कैलकुलेटर, इंटरैक्टिव बॉडी मैप, वाइटल्स और बिल्ट-इन ऑफ़लाइन ट्रायज बिना इंटरनेट के भी तुरंत काम करते हैं।',
    thinking: 'क्लिनिकल विश्लेषण हो रहा है...',
    savedStatus: 'PC पर सुरक्षित सहेजा गया!'
  }
};

function getT() {
  return TRANSLATIONS[appState.language] || TRANSLATIONS.English;
}

function applyTheme() {
  document.body.classList.toggle('theme-light', appState.theme === 'light');
  document.body.classList.toggle('theme-dark', appState.theme !== 'light');
}

function applyTranslations() {
  const t = getT();
  const keys = [
    'brandSubtitle', 'navTriage', 'navVideo', 'navUltra', 'navSmart',
    'navBodyMap', 'navCalc', 'navVitals', 'navWellness', 'navFamily',
    'navEmergency', 'navHistory', 'navProfile', 'langLabel'
  ];
  for (const id of keys) {
    const el = document.getElementById(id);
    if (el && t[id]) el.textContent = t[id];
  }
}

async function updateNetworkStatus() {
  const pill = document.getElementById('networkPill');
  try {
    const status = await window.healthCareDesktop.getNetworkStatus();
    const isOnline = navigator.onLine && (status?.online !== false);
    if (isOnline) {
      pill.textContent = appState.geminiApiKey ? 'Online • Cloud AI + Offline Ready' : 'Online • Offline Triage Active';
      pill.classList.remove('offline');
    } else {
      pill.textContent = 'Offline Mode • Built-in Engine Ready';
      pill.classList.add('offline');
    }
  } catch {
    pill.textContent = 'Clinical Engine Ready';
  }
}

async function persist() {
  try {
    appState = await window.healthCareDesktop.saveStore(appState);
  } catch (err) {
    console.error('Save failed:', err);
  }
}

function switchTab(tabName) {
  document.querySelectorAll('.nav-btn').forEach((b) => b.classList.toggle('active', b.dataset.tab === tabName));
  document.querySelectorAll('.tab-view').forEach((v) => v.classList.toggle('active', v.id === `tab-${tabName}`));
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
      retryBtn.textContent = appState.language === 'Gujarati'
        ? 'ફરી પ્રયાસ કરો'
        : appState.language === 'Hindi'
        ? 'पुनः प्रयास करें'
        : 'Retry';
      retryBtn.onclick = () => submitChatPrompt(item.retryPrompt, { isRetry: true });
      div.appendChild(retryBtn);
    }
    feed.appendChild(div);
  }
  feed.scrollTop = feed.scrollHeight;
  renderHistory();
}

function renderUltraHub() {
  const waterGoal = appState.waterGoalMl || 2500;
  const waterPct = Math.min(100, Math.round(((appState.waterMlToday || 0) / waterGoal) * 100));
  const stepPct = Math.min(100, Math.round(((appState.stepsToday || 0) / (appState.stepGoal || 8000)) * 100));
  const meds = appState.medicines || [];
  const medsTaken = meds.filter((m) => m.takenToday).length;
  const medScore = meds.length ? Math.round((medsTaken / meds.length) * 100) : 85;
  const lastSleep = (appState.sleepLogs || [])[0]?.hours || 7.5;
  const sleepScore = Math.min(100, Math.round((Number(lastSleep) / 8) * 100));
  const overall = Math.round(waterPct * 0.25 + stepPct * 0.25 + medScore * 0.25 + sleepScore * 0.25);

  document.getElementById('ultraScoreVal').textContent = `${overall}%`;
  document.getElementById('ultraScoreBand').textContent = overall >= 80 ? 'Optimal Wellness' : overall >= 55 ? 'Good Balance' : 'Needs Hydration & Steps';
  document.getElementById('ultraStreakVal').textContent = `${appState.streakDays || 1} day(s)`;
  document.getElementById('ultraWaterVal').textContent = `${appState.waterMlToday || 0} ml`;
  document.getElementById('ultraWaterPct').textContent = `${waterPct}% of ${waterGoal} ml`;
  document.getElementById('ultraStepsVal').textContent = `${appState.stepsToday || 0}`;

  const mealCals = (appState.mealLogs || []).reduce((acc, m) => acc + (Number(m.calories) || 0), 0);
  document.getElementById('ultraMealsCalVal').textContent = `${mealCals} kcal logged`;

  const mealList = document.getElementById('mealList');
  mealList.innerHTML = '';
  (appState.mealLogs || []).slice(0, 8).forEach((m, idx) => {
    const li = document.createElement('li');
    li.textContent = `${m.date} • ${m.name} — ${m.calories} kcal (${m.protein || 0}g protein)`;
    const del = document.createElement('button');
    del.className = 'ghost-btn';
    del.textContent = 'Remove';
    del.onclick = async () => {
      appState.mealLogs.splice(idx, 1);
      renderUltraHub();
      await persist();
    };
    li.appendChild(del);
    mealList.appendChild(li);
  });

  const sleepList = document.getElementById('sleepList');
  sleepList.innerHTML = '';
  (appState.sleepLogs || []).slice(0, 8).forEach((s, idx) => {
    const li = document.createElement('li');
    li.textContent = `${s.date} • ${s.hours} hrs (Quality ${s.quality}/5) ${s.notes || ''}`;
    const del = document.createElement('button');
    del.className = 'ghost-btn';
    del.textContent = 'Remove';
    del.onclick = async () => {
      appState.sleepLogs.splice(idx, 1);
      renderUltraHub();
      await persist();
    };
    li.appendChild(del);
    sleepList.appendChild(li);
  });
}

function renderSmartHub() {
  const notesList = document.getElementById('clinicalNotesList');
  notesList.innerHTML = '';
  (appState.clinicalNotes || []).slice(0, 8).forEach((n, idx) => {
    const li = document.createElement('li');
    li.textContent = `${n.date} • ${n.text}`;
    const del = document.createElement('button');
    del.className = 'ghost-btn';
    del.textContent = 'Remove';
    del.onclick = async () => {
      appState.clinicalNotes.splice(idx, 1);
      renderSmartHub();
      await persist();
    };
    li.appendChild(del);
    notesList.appendChild(li);
  });

  const apptList = document.getElementById('apptList');
  apptList.innerHTML = '';
  (appState.appointments || []).slice(0, 8).forEach((a, idx) => {
    const li = document.createElement('li');
    li.textContent = `${a.doctor} — ${a.date}`;
    const del = document.createElement('button');
    del.className = 'ghost-btn';
    del.textContent = 'Cancel';
    del.onclick = async () => {
      appState.appointments.splice(idx, 1);
      renderSmartHub();
      await persist();
    };
    li.appendChild(del);
    apptList.appendChild(li);
  });
}

function renderBodyZone(zoneKey) {
  selectedBodyZone = BODY_ZONES[zoneKey] ? zoneKey : 'head';
  const z = BODY_ZONES[selectedBodyZone];
  document.querySelectorAll('.body-zone').forEach((el) => {
    el.classList.toggle('active', el.dataset.zone === selectedBodyZone);
  });
  document.getElementById('zoneTitle').textContent = z.title;
  document.getElementById('zoneCommon').textContent = `Common causes: ${z.common}`;
  document.getElementById('zoneCare').textContent = z.care;
  document.getElementById('zoneRedFlags').textContent = z.redFlags;
}

function runAllOfflineCalculators() {
  const hCm = Math.max(80, Number(document.getElementById('calcHeightCm').value) || 170);
  const wKg = Math.max(15, Number(document.getElementById('calcWeightKg').value) || 68);
  const age = Math.max(5, Number(document.getElementById('calcAge').value) || 28);
  const isMale = document.getElementById('calcGender').value !== 'female';
  const actFactor = Number(document.getElementById('calcActivity').value) || 1.55;
  const sbp = Math.max(50, Number(document.getElementById('calcSbp').value) || 120);
  const dbp = Math.max(30, Number(document.getElementById('calcDbp').value) || 80);

  const hM = hCm / 100;
  const bmi = wKg / (hM * hM);
  const whoCat = bmi < 18.5 ? 'Underweight' : bmi < 25 ? 'Normal' : bmi < 30 ? 'Overweight' : 'Obese';
  const indianCat = bmi < 18.5 ? 'Underweight' : bmi < 23 ? 'Normal' : bmi < 25 ? 'Overweight' : 'Obese (Indian Guideline)';
  const bmr = Math.round(10 * wKg + 6.25 * hCm - 5 * age + (isMale ? 5 : -161));
  const tdee = Math.round(bmr * actFactor);
  const heightInches = hCm / 2.54;
  const idealWt = ((isMale ? 50 : 45.5) + Math.max(0, heightInches - 60) * 2.3).toFixed(1);
  const waterMl = Math.round(wKg * 35);
  const maxHr = 220 - age;
  const fatBurnLo = Math.round(maxHr * 0.6);
  const cardioHi = Math.round(maxHr * 0.85);
  const mapVal = Math.round(dbp + (sbp - dbp) / 3);
  const mapCat = mapVal < 70 ? 'Low MAP' : mapVal <= 100 ? 'Normal Perfusion (70-100)' : 'Elevated MAP';

  document.getElementById('bmiResultText').textContent = [
    `• BMI: ${bmi.toFixed(1)} kg/m² (${whoCat} WHO | ${indianCat})`,
    `• BMR: ${bmr} kcal/day | Daily TDEE: ${tdee} kcal/day (Fat loss ~${Math.max(1200, tdee - 450)} kcal)`,
    `• Ideal Body Weight (Devine): ${idealWt} kg`,
    `• Recommended Daily Water: ${waterMl} ml`,
    `• Max Heart Rate: ${maxHr} bpm | Target Zone: ${fatBurnLo}–${cardioHi} bpm`,
    `• Mean Arterial Pressure (MAP): ${mapVal} mmHg (${mapCat})`
  ].join('\n');
}

function renderVitalsAndSymptoms() {
  document.getElementById('stepsTotal').textContent = String(appState.stepsToday || 0);
  document.getElementById('stepsGoal').textContent = String(appState.stepGoal || 8000);

  const vitList = document.getElementById('vitalsList');
  vitList.innerHTML = '';
  (appState.vitalsHistory || []).slice(0, 10).forEach((v, idx) => {
    const li = document.createElement('li');
    const span = document.createElement('span');
    span.textContent = `${v.date} • BP ${v.bp || '-'} | Sugar ${v.sugar || '-'} | HR ${v.hr || '-'} | SpO2 ${v.spo2 || '-'}% | ${v.temp || '-'}°F`;
    const btn = document.createElement('button');
    btn.className = 'ghost-btn';
    btn.textContent = 'Remove';
    btn.onclick = async () => {
      appState.vitalsHistory.splice(idx, 1);
      renderVitalsAndSymptoms();
      await persist();
    };
    li.appendChild(span);
    li.appendChild(btn);
    vitList.appendChild(li);
  });

  const symList = document.getElementById('symptomList');
  symList.innerHTML = '';
  (appState.symptomLogs || []).slice(0, 10).forEach((s, idx) => {
    const li = document.createElement('li');
    const span = document.createElement('span');
    span.textContent = `${s.date} • ${s.name} (${s.severity}/10)${s.notes ? ` — ${s.notes}` : ''}`;
    const btn = document.createElement('button');
    btn.className = 'ghost-btn';
    btn.textContent = 'Remove';
    btn.onclick = async () => {
      appState.symptomLogs.splice(idx, 1);
      renderVitalsAndSymptoms();
      await persist();
    };
    li.appendChild(span);
    li.appendChild(btn);
    symList.appendChild(li);
  });
}

function renderWellness() {
  const goal = appState.waterGoalMl || 2500;
  const total = appState.waterMlToday || 0;
  document.getElementById('waterTotal').textContent = String(total);
  document.getElementById('waterGoalDisplay').textContent = String(goal);
  document.getElementById('waterProgressFill').style.width = `${Math.min(100, Math.round((total / goal) * 100))}%`;

  const list = document.getElementById('medList');
  list.innerHTML = '';
  (appState.medicines || []).forEach((med, idx) => {
    const li = document.createElement('li');
    const span = document.createElement('span');
    span.className = med.takenToday ? 'med-taken' : '';
    span.textContent = `${med.name} • ${med.time}`;

    const actions = document.createElement('div');
    actions.className = 'btn-row';
    const takeBtn = document.createElement('button');
    takeBtn.className = med.takenToday ? 'ghost-btn' : 'primary-btn';
    takeBtn.textContent = med.takenToday ? 'Taken ✓' : 'Mark Taken';
    takeBtn.onclick = async () => {
      appState.medicines[idx].takenToday = !appState.medicines[idx].takenToday;
      renderWellness();
      renderUltraHub();
      await persist();
    };

    const delBtn = document.createElement('button');
    delBtn.className = 'ghost-btn';
    delBtn.textContent = 'Remove';
    delBtn.onclick = async () => {
      appState.medicines.splice(idx, 1);
      renderWellness();
      renderUltraHub();
      await persist();
    };
    actions.appendChild(takeBtn);
    actions.appendChild(delBtn);
    li.appendChild(span);
    li.appendChild(actions);
    list.appendChild(li);
  });
}

function renderFamily() {
  const list = document.getElementById('familyList');
  list.innerHTML = '';
  (appState.familyMembers || []).forEach((f, idx) => {
    const li = document.createElement('li');
    li.textContent = `${f.name} (${f.relation}) • ${f.details || '-'} • ${f.phone || '-'}`;
    const del = document.createElement('button');
    del.className = 'ghost-btn';
    del.textContent = 'Remove';
    del.onclick = async () => {
      appState.familyMembers.splice(idx, 1);
      renderFamily();
      await persist();
    };
    li.appendChild(del);
    list.appendChild(li);
  });
}

function renderHistory() {
  const list = document.getElementById('historyChatList');
  list.innerHTML = '';
  const items = (appState.chatHistory || []).filter((m) => !m.isPending).slice(-20).reverse();
  if (!items.length) {
    const li = document.createElement('li');
    li.textContent = 'No consultation messages yet.';
    list.appendChild(li);
    return;
  }
  items.forEach((m) => {
    const li = document.createElement('li');
    li.textContent = `[${m.sender}] ${String(m.text || '').slice(0, 220)}${(m.text || '').length > 220 ? '...' : ''}`;
    list.appendChild(li);
  });
}

function renderProfile() {
  const p = appState.profile || {};
  document.getElementById('profName').value = p.fullName || '';
  document.getElementById('profAge').value = p.age || 28;
  document.getElementById('profGender').value = p.gender || 'Male';
  document.getElementById('profHeight').value = p.heightCm || 170;
  document.getElementById('profWeight').value = p.weightKg || 68;
  document.getElementById('profBlood').value = p.bloodGroup || '';
  document.getElementById('profAllergies').value = p.allergies || '';
  document.getElementById('profConditions').value = p.chronicConditions || '';
  document.getElementById('profEmergencyContact').value = p.emergencyContact || '';
  document.getElementById('profPmjay').value = p.pmjayId || '';
  document.getElementById('profAbha').value = p.abhaNumber || '';
  document.getElementById('apiKeyInput').value = appState.geminiApiKey || '';
  document.getElementById('languageSelect').value = appState.language || 'English';
  document.getElementById('sosContactDisplay').textContent = p.emergencyContact || 'Not configured';

  const idBody = document.getElementById('idCardBody');
  idBody.innerHTML = `
    <strong>Name:</strong> ${p.fullName || 'Not set'} | <strong>Age/Sex:</strong> ${p.age || 28} / ${p.gender || 'Male'}<br/>
    <strong>Blood Group:</strong> ${p.bloodGroup || 'Unknown'} | <strong>Height/Wt:</strong> ${p.heightCm || 170} cm / ${p.weightKg || 68} kg<br/>
    <strong>Allergies:</strong> ${p.allergies || 'None'}<br/>
    <strong>Conditions:</strong> ${p.chronicConditions || 'None'}<br/>
    <strong>Emergency SOS:</strong> ${p.emergencyContact || '112 / 108'}<br/>
    <strong>PM-JAY ID:</strong> ${p.pmjayId || 'N/A'} | <strong>ABHA ID:</strong> ${p.abhaNumber || 'N/A'}
  `;
}

async function submitChatPrompt(rawText, options = {}) {
  if (isSubmitting) return;
  const isRetry = Boolean(options?.isRetry);
  const text = String(rawText || '').trim();
  const currentAttachment = pendingAttachment;
  if (!text && !currentAttachment) return;

  isSubmitting = true;
  const t = getT();
  const sendBtn = document.getElementById('sendBtn');
  const input = document.getElementById('chatInput');
  sendBtn.disabled = true;

  try {
    if (isRetry) {
      while (appState.chatHistory.length && appState.chatHistory[appState.chatHistory.length - 1].isError) {
        appState.chatHistory.pop();
      }
    }

    const displayPrompt = currentAttachment
      ? `${text || 'Analyze this medical report / image.'}\n[Attached: ${currentAttachment.name}]`
      : text;

    const cleanHistory = (appState.chatHistory || []).filter((m) => !m.isError && !m.isPending);
    const lastEntry = cleanHistory[cleanHistory.length - 1];
    const alreadyTrailingUser = isRetry && lastEntry && lastEntry.sender === 'USER' && lastEntry.text === displayPrompt;

    const historySnapshot = alreadyTrailingUser ? cleanHistory.slice(0, -1) : [...cleanHistory];
    if (!alreadyTrailingUser) {
      appState.chatHistory.push({ sender: 'USER', text: displayPrompt });
    }
    input.value = '';
    pendingAttachment = null;
    document.getElementById('attachmentBadge').classList.add('hidden');
    appState.chatHistory.push({ sender: 'AI', text: t.thinking, isPending: true });
    renderChat();

    const effectivePrompt = currentAttachment?.textContent
      ? `${text || 'Analyze this medical report:'}\n\nReport Content:\n${currentAttachment.textContent}`
      : (text || 'Please explain this attached medical image or prescription clearly.');

    const result = await window.healthCareDesktop.askAi({
      prompt: effectivePrompt,
      language: appState.language,
      history: historySnapshot,
      profile: appState.profile,
      apiKey: appState.geminiApiKey,
      attachment: currentAttachment?.base64
        ? { base64: currentAttachment.base64, mimeType: currentAttachment.mimeType }
        : null
    });

    appState.chatHistory = appState.chatHistory.filter((m) => !m.isPending);
    if (result?.ok) {
      appState.chatHistory.push({ sender: 'AI', text: result.text });
    } else {
      appState.chatHistory.push({
        sender: 'AI',
        text: result?.error || (appState.language === 'Gujarati'
          ? 'AI જવાબ તૈયાર કરવામાં અડચણ આવી છે. કૃપા કરીને ફરી પ્રયાસ કરો.'
          : 'Unable to generate response right now.'),
        isError: true,
        retryPrompt: text || displayPrompt
      });
    }
    renderChat();
    await persist();
  } catch (err) {
    appState.chatHistory = appState.chatHistory.filter((m) => !m.isPending);
    appState.chatHistory.push({
      sender: 'AI',
      text: appState.language === 'Gujarati'
        ? 'સર્વર સાથે જોડાણમાં ભૂલ આવી છે. કૃપા કરીને ફરી પ્રયાસ કરો.'
        : `Error submitting message: ${err?.message || 'Unknown error'}`,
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
  applyTheme();
  applyTranslations();
  updateNetworkStatus();
  setInterval(updateNetworkStatus, 15000);

  renderChat();
  renderUltraHub();
  renderSmartHub();
  renderBodyZone('head');
  runAllOfflineCalculators();
  renderVitalsAndSymptoms();
  renderWellness();
  renderFamily();
  renderHistory();
  renderProfile();

  document.querySelectorAll('.nav-btn').forEach((btn) => {
    btn.addEventListener('click', () => switchTab(btn.dataset.tab));
  });

  document.getElementById('themeToggleBtn').addEventListener('click', async () => {
    appState.theme = appState.theme === 'light' ? 'dark' : 'light';
    applyTheme();
    await persist();
  });

  document.getElementById('languageSelect').addEventListener('change', async (e) => {
    appState.language = e.target.value;
    applyTranslations();
    renderChat();
    await persist();
  });

  document.getElementById('reportFileInput').addEventListener('change', async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.type.startsWith('image/')) {
      const reader = new FileReader();
      reader.onload = () => {
        const raw = String(reader.result || '');
        const base64 = raw.includes(',') ? raw.split(',')[1] : raw;
        pendingAttachment = { name: file.name, mimeType: file.type, base64 };
        document.getElementById('attachmentName').textContent = `Attached image: ${file.name}`;
        document.getElementById('attachmentBadge').classList.remove('hidden');
      };
      reader.readAsDataURL(file);
    } else {
      const textContent = await file.text();
      pendingAttachment = { name: file.name, textContent: textContent.slice(0, 12000) };
      document.getElementById('attachmentName').textContent = `Attached report: ${file.name}`;
      document.getElementById('attachmentBadge').classList.remove('hidden');
    }
    e.target.value = '';
  });

  document.getElementById('clearAttachmentBtn').addEventListener('click', () => {
    pendingAttachment = null;
    document.getElementById('attachmentBadge').classList.add('hidden');
  });

  document.getElementById('speakLastBtn').addEventListener('click', () => {
    try {
      const lastAi = [...(appState.chatHistory || [])].reverse().find((m) => m.sender === 'AI' && !m.isPending);
      if (!lastAi || !window.speechSynthesis) return;
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(lastAi.text);
      utter.lang = appState.language === 'Gujarati' ? 'gu-IN' : appState.language === 'Hindi' ? 'hi-IN' : 'en-IN';
      window.speechSynthesis.speak(utter);
    } catch {}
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

  // Video Consult camera handlers
  document.getElementById('startCamBtn').addEventListener('click', async () => {
    try {
      cameraStream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false });
      const video = document.getElementById('videoPreview');
      video.srcObject = cameraStream;
      document.getElementById('videoPlaceholder').style.display = 'none';
    } catch (err) {
      document.getElementById('videoPlaceholder').textContent = `Camera unavailable on this PC (${err.message}). You can still ask typed questions on the right.`;
    }
  });

  document.getElementById('stopCamBtn').addEventListener('click', () => {
    if (cameraStream) {
      cameraStream.getTracks().forEach((tr) => tr.stop());
      cameraStream = null;
    }
    document.getElementById('videoPreview').srcObject = null;
    document.getElementById('videoPlaceholder').style.display = 'block';
  });

  document.getElementById('captureSnapBtn').addEventListener('click', () => {
    const video = document.getElementById('videoPreview');
    if (!cameraStream || !video.videoWidth) {
      document.getElementById('videoReplyBox').textContent = 'Start camera first to capture a visual snapshot.';
      return;
    }
    const canvas = document.getElementById('videoCanvas');
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;
    canvas.getContext('2d').drawImage(video, 0, 0);
    const base64 = canvas.toDataURL('image/jpeg', 0.85).split(',')[1];
    pendingAttachment = { name: `VideoSnapshot_${Date.now()}.jpg`, mimeType: 'image/jpeg', base64 };
    document.getElementById('attachmentName').textContent = `Attached snapshot: ${pendingAttachment.name}`;
    document.getElementById('attachmentBadge').classList.remove('hidden');
    switchTab('triage');
  });

  document.getElementById('videoAskForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const q = document.getElementById('videoQuestionInput').value.trim();
    if (!q) return;
    document.getElementById('videoReplyBox').textContent = getT().thinking;
    const res = await window.healthCareDesktop.askAi({
      prompt: `AI Video Consultation question: ${q}`,
      language: appState.language,
      history: [],
      profile: appState.profile,
      apiKey: appState.geminiApiKey
    });
    document.getElementById('videoReplyBox').textContent = res?.text || res?.error || 'Completed.';
  });

  // Body Map handlers
  document.querySelectorAll('.body-zone').forEach((el) => {
    el.addEventListener('click', () => renderBodyZone(el.dataset.zone));
  });
  document.getElementById('askZoneAiBtn').addEventListener('click', () => {
    const z = BODY_ZONES[selectedBodyZone] || BODY_ZONES.head;
    switchTab('triage');
    submitChatPrompt(z.prompt);
  });

  // Ultra Hub Meals & Sleep
  document.getElementById('mealForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.mealLogs.unshift({
      date: new Date().toLocaleDateString(),
      name: document.getElementById('mealName').value.trim(),
      calories: Number(document.getElementById('mealCalories').value) || 0,
      protein: Number(document.getElementById('mealProtein').value) || 0
    });
    e.target.reset();
    renderUltraHub();
    await persist();
  });

  document.getElementById('sleepForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.sleepLogs.unshift({
      date: new Date().toLocaleDateString(),
      hours: Number(document.getElementById('sleepHours').value) || 7,
      quality: Number(document.getElementById('sleepQuality').value) || 4,
      notes: document.getElementById('sleepNotes').value.trim()
    });
    e.target.reset();
    renderUltraHub();
    await persist();
  });

  // Smart Clinical Hub
  document.getElementById('runRiskBtn').addEventListener('click', () => {
    const sbp = Number(document.getElementById('riskSbp').value) || 120;
    const sugar = Number(document.getElementById('riskSugar').value) || 95;
    const ex = Number(document.getElementById('riskExercise').value) || 30;
    let score = 15;
    if (sbp >= 140) score += 30;
    else if (sbp >= 130) score += 15;
    if (sugar >= 126) score += 30;
    else if (sugar >= 100) score += 15;
    if (ex < 20) score += 15;
    const band = score >= 55 ? 'High Attention Needed' : score >= 30 ? 'Moderate Risk — Monitor Closely' : 'Low Cardiometabolic Risk';
    document.getElementById('riskResultText').textContent = `Risk Index: ${score}/100 (${band})\nRecommendation: Maintain <120/80 BP, <100 mg/dL fasting glucose, and >=30 min daily brisk walk.`;
  });

  document.getElementById('startBreathBtn').addEventListener('click', () => {
    if (breathTimerId) {
      clearInterval(breathTimerId);
      breathTimerId = null;
      document.getElementById('breathGuideText').textContent = 'Stopped';
      return;
    }
    let sec = 0;
    const tick = () => {
      const phase = sec % 19;
      if (phase < 4) document.getElementById('breathGuideText').textContent = `Inhale slowly (${4 - phase}s)`;
      else if (phase < 11) document.getElementById('breathGuideText').textContent = `Hold breath (${11 - phase}s)`;
      else document.getElementById('breathGuideText').textContent = `Exhale gently (${19 - phase}s)`;
      sec += 1;
    };
    tick();
    breathTimerId = setInterval(tick, 1000);
  });

  document.getElementById('clinicalNoteForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const txt = document.getElementById('clinicalNoteInput').value.trim();
    if (!txt) return;
    appState.clinicalNotes.unshift({ date: new Date().toLocaleString(), text: txt });
    e.target.reset();
    renderSmartHub();
    await persist();
  });

  document.getElementById('apptForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.appointments.unshift({
      doctor: document.getElementById('apptDoctor').value.trim(),
      date: document.getElementById('apptDate').value.trim()
    });
    e.target.reset();
    renderSmartHub();
    await persist();
  });

  // Offline Calculators
  document.getElementById('runCalcBtn').addEventListener('click', runAllOfflineCalculators);

  // Steps, Vitals, Symptoms
  document.querySelectorAll('.step-add').forEach((btn) => {
    btn.addEventListener('click', async () => {
      appState.stepsToday = (appState.stepsToday || 0) + Number(btn.dataset.steps || 0);
      renderVitalsAndSymptoms();
      renderUltraHub();
      await persist();
    });
  });

  document.getElementById('stepResetBtn').addEventListener('click', async () => {
    appState.stepsToday = 0;
    renderVitalsAndSymptoms();
    renderUltraHub();
    await persist();
  });

  document.getElementById('vitalsForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const entry = {
      date: new Date().toLocaleString(),
      bp: document.getElementById('vitBp').value.trim(),
      sugar: document.getElementById('vitSugar').value.trim(),
      hr: document.getElementById('vitHr').value.trim(),
      spo2: document.getElementById('vitSpo2').value.trim(),
      temp: document.getElementById('vitTemp').value.trim()
    };
    if (!entry.bp && !entry.sugar && !entry.hr && !entry.spo2 && !entry.temp) return;
    appState.vitalsHistory.unshift(entry);
    e.target.reset();
    renderVitalsAndSymptoms();
    await persist();
  });

  document.getElementById('symptomForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('symName').value.trim();
    const severity = Number(document.getElementById('symSeverity').value) || 1;
    const notes = document.getElementById('symNotes').value.trim();
    if (!name) return;
    appState.symptomLogs.unshift({ date: new Date().toLocaleString(), name, severity, notes });
    e.target.reset();
    renderVitalsAndSymptoms();
    await persist();
  });

  // Water, Medicines & Advisor
  document.querySelectorAll('.water-add').forEach((btn) => {
    btn.addEventListener('click', async () => {
      appState.waterMlToday = (appState.waterMlToday || 0) + Number(btn.dataset.ml || 0);
      renderWellness();
      renderUltraHub();
      await persist();
    });
  });

  document.getElementById('waterResetBtn').addEventListener('click', async () => {
    appState.waterMlToday = 0;
    renderWellness();
    renderUltraHub();
    await persist();
  });

  document.getElementById('medForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('medName').value.trim();
    const time = document.getElementById('medTime').value.trim();
    if (!name || !time) return;
    appState.medicines.push({ name, time, takenToday: false });
    e.target.reset();
    renderWellness();
    renderUltraHub();
    await persist();
  });

  document.getElementById('medAdvisorForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const q = document.getElementById('medQueryInput').value.trim();
    if (!q) return;
    document.getElementById('medAdvisorResult').textContent = getT().thinking;
    const res = await window.healthCareDesktop.askAi({
      prompt: `Explain medicine uses, standard adult precautions, side effects, and interactions for: ${q}`,
      language: appState.language,
      history: [],
      profile: appState.profile,
      apiKey: appState.geminiApiKey
    });
    document.getElementById('medAdvisorResult').textContent = res?.text || res?.error || 'Completed.';
  });

  // Family & PM-JAY
  document.getElementById('openPmjayBtn').addEventListener('click', () => {
    window.healthCareDesktop.openExternal('https://hem.nha.gov.in/search');
  });

  document.getElementById('familyForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.familyMembers.unshift({
      name: document.getElementById('famName').value.trim(),
      relation: document.getElementById('famRelation').value.trim(),
      details: document.getElementById('famDetails').value.trim(),
      phone: document.getElementById('famPhone').value.trim()
    });
    e.target.reset();
    renderFamily();
    await persist();
  });

  // Profile
  document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    appState.profile = {
      fullName: document.getElementById('profName').value.trim(),
      age: Number(document.getElementById('profAge').value) || 28,
      gender: document.getElementById('profGender').value || 'Male',
      heightCm: Number(document.getElementById('profHeight').value) || 170,
      weightKg: Number(document.getElementById('profWeight').value) || 68,
      bloodGroup: document.getElementById('profBlood').value.trim(),
      allergies: document.getElementById('profAllergies').value.trim(),
      chronicConditions: document.getElementById('profConditions').value.trim(),
      emergencyContact: document.getElementById('profEmergencyContact').value.trim(),
      pmjayId: document.getElementById('profPmjay').value.trim(),
      abhaNumber: document.getElementById('profAbha').value.trim()
    };
    appState.geminiApiKey = document.getElementById('apiKeyInput').value.trim();
    await persist();
    renderProfile();
    updateNetworkStatus();
    document.getElementById('profileSavedStatus').textContent = getT().savedStatus;
    setTimeout(() => {
      document.getElementById('profileSavedStatus').textContent = '';
    }, 2500);
  });

  // Export Summary (.txt) & Passport (.html)
  const buildTextSummary = () => {
    const p = appState.profile || {};
    return [
      '=== HEALTH CARE AI v24.0 CLINICAL PASSPORT ===',
      `Exported: ${new Date().toLocaleString()}`,
      `Patient: ${p.fullName || 'Not set'} | Age/Sex: ${p.age || 28}/${p.gender || 'Male'} | Blood: ${p.bloodGroup || 'Unknown'}`,
      `Allergies: ${p.allergies || 'None'} | Conditions: ${p.chronicConditions || 'None'}`,
      `PM-JAY ID: ${p.pmjayId || 'N/A'} | ABHA: ${p.abhaNumber || 'N/A'} | SOS: ${p.emergencyContact || '112 / 108'}`,
      `Steps Today: ${appState.stepsToday || 0} | Water Today: ${appState.waterMlToday || 0} ml`,
      '',
      '--- MEDICINES ---',
      ...(appState.medicines || []).map((m) => `- ${m.name} (${m.time}) [${m.takenToday ? 'Taken' : 'Pending'}]`),
      '',
      '--- RECENT VITALS ---',
      ...(appState.vitalsHistory || []).slice(0, 12).map((v) => `- ${v.date}: BP ${v.bp || '-'}, Sugar ${v.sugar || '-'}, HR ${v.hr || '-'}, SpO2 ${v.spo2 || '-'}%, Temp ${v.temp || '-'}°F`),
      '',
      '--- RECENT SYMPTOMS ---',
      ...(appState.symptomLogs || []).slice(0, 12).map((s) => `- ${s.date}: ${s.name} (${s.severity}/10) ${s.notes || ''}`)
    ].join('\n');
  };

  document.getElementById('exportSummaryBtn').addEventListener('click', async () => {
    await window.healthCareDesktop.exportSummary({
      content: buildTextSummary(),
      defaultName: 'Health_Care_AI_v24_Passport.txt',
      isHtml: false
    });
  });

  const exportPassportHtml = async () => {
    const p = appState.profile || {};
    const html = `<!DOCTYPE html><html><head><meta charset="utf-8"><title>Health Care AI Passport</title>
<style>body{font-family:Segoe UI,sans-serif;padding:32px;color:#0f172a;max-width:780px;margin:auto}h1{color:#0f766e}pre{background:#f1f5f9;padding:16px;border-radius:10px;white-space:pre-wrap}</style></head>
<body><h1>Health Care AI v24.0 — Emergency SOS Health Passport</h1><p><strong>${p.fullName || 'Patient'}</strong> • Blood: ${p.bloodGroup || 'Unknown'} • SOS: ${p.emergencyContact || '112 / 108'}</p><pre>${buildTextSummary().replace(/</g, '&lt;')}</pre></body></html>`;
    await window.healthCareDesktop.exportSummary({
      content: html,
      defaultName: 'Health_Care_AI_v24_Passport.html',
      isHtml: true
    });
  };
  document.getElementById('exportPassportHtmlBtn').addEventListener('click', exportPassportHtml);
  document.getElementById('ultraOpenPassportBtn').addEventListener('click', exportPassportHtml);
});
