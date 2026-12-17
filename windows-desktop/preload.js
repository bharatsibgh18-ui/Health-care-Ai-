const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('healthCareDesktop', {
  loadStore: () => ipcRenderer.invoke('store:load'),
  saveStore: (payload) => ipcRenderer.invoke('store:save', payload),
  askAi: (payload) => ipcRenderer.invoke('ai:ask', payload),
  exportSummary: (payload) => ipcRenderer.invoke('report:export', payload),
  openExternal: (url) => ipcRenderer.invoke('system:openExternal', url),
  getNetworkStatus: () => ipcRenderer.invoke('system:networkStatus')
});
