const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('path');
const fs = require('fs');

const DATA_FILE_NAME = 'healthcare_ai_desktop_data.json';
const GEMINI_MODELS = ['gemini-2.5-flash', 'gemini-2.5-flash-lite'];

function getDataFilePath() {
  return path.join(app.getPath('userData'), DATA_FILE_NAME);
}

function getDefaultStore() {
  return {
    language: 'English',
    geminiApiKey: process.env.GEMINI_API_KEY || '',
    profile: {
      fullName: '',
      age: 30,
      gender: 'Not Specified',
      bloodGroup: 'Unknown',
      allergies: '',
      chronicConditions: ''
    },
    waterMlToday: 0,
    medicines: [],
    chatHistory: []
  };
}

function loadStore() {
  try {
    const filePath = getDataFilePath();
    if (fs.existsSync(filePath)) {
      const raw = fs.readFileSync(filePath, 'utf8');
      const parsed = JSON.parse(raw);
      return { ...getDefaultStore(), ...parsed };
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
    width: 1180,
    height: 780,
    minWidth: 900,
    minHeight: 620,
    title: 'Health Care AI',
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

ipcMain.handle('store:load', () => {
  return loadStore();
});

ipcMain.handle('store:save', (_event, payload) => {
  const current = loadStore();
  const merged = { ...current, ...(payload || {}) };
  saveStore(merged);
  return merged;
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
      const apiMsg = data?.error?.message || `HTTP ${res.status} error from AI service`;
      const retryableStatus = res.status === 404 || res.status === 429 || res.status === 503;
      return { ok: false, isNetworkError: false, retryable: retryableStatus, error: apiMsg };
    }

    const reply = data?.candidates?.[0]?.content?.parts?.map((p) => p.text || '').join('').trim();
    if (!reply) {
      return { ok: false, isNetworkError: false, retryable: true, error: 'AI service returned an empty response.' };
    }
    return { ok: true, text: reply };
  } catch (err) {
    const msg = err?.message || 'Unable to reach AI service.';
    const isAbortOrSocket = err?.name === 'AbortError' ||
      /fetch|network|ENOTFOUND|ECONNREFUSED|ECONNRESET|ETIMEDOUT|EAI_AGAIN/i.test(msg);
    return {
      ok: false,
      isNetworkError: Boolean(isAbortOrSocket),
      retryable: Boolean(isAbortOrSocket),
      error: err?.name === 'AbortError' ? 'Request timed out. Please try again.' : msg
    };
  } finally {
    clearTimeout(timeout);
  }
}

ipcMain.handle('ai:ask', async (_event, payload) => {
  const { prompt, language, history, profile, apiKey } = payload || {};
  const cleanPrompt = String(prompt || '').trim();
  if (!cleanPrompt) {
    return { ok: false, isNetworkError: false, error: 'Please enter a symptom or health question.' };
  }

  const effectiveKey = String(apiKey || loadStore().geminiApiKey || process.env.GEMINI_API_KEY || '').trim();
  if (!effectiveKey) {
    return {
      ok: false,
      isNetworkError: false,
      error: 'Gemini API key is not configured for desktop mode. Open Health Profile & Key in the left panel to add your key.'
    };
  }

  const systemPrompt = [
    'You are Health Care AI (MediAssist), a clinical triage & patient education assistant.',
    `Respond accurately to the exact question asked in ${language || 'English'}.`,
    'Do not output generic or identical template responses. Include specific causes, safe home care, red flags, and recommended specialist.',
    profile?.fullName ? `Patient Name: ${profile.fullName}, Age: ${profile.age || 30}, Allergies: ${profile.allergies || 'None'}, Conditions: ${profile.chronicConditions || 'None'}.` : ''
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
  contents.push({ role: 'user', parts: [{ text: cleanPrompt }] });

  let lastResult = { ok: false, isNetworkError: false, error: 'Unable to generate response.' };
  for (const model of GEMINI_MODELS) {
    const result = await queryGeminiModel(model, effectiveKey, systemPrompt, contents);
    if (result.ok) {
      return result;
    }
    lastResult = result;
    if (!result.retryable) {
      break;
    }
  }

  return lastResult;
});

app.whenReady().then(() => {
  createWindow();
  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') {
    app.quit();
  }
});
