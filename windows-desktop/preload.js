const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('healthCareDesktop', {
  loadStore: () => ipcRenderer.invoke('store:load'),
  saveStore: (payload) => ipcRenderer.invoke('store:save', payload),
  askAi: (payload) => ipcRenderer.invoke('ai:ask', payload)
});
