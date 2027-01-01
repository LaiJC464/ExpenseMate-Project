const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('electronAPI', {
    saveLog: (message) => ipcRenderer.invoke('save-log', message),
    readLog: () => ipcRenderer.invoke('read-log'),
    exportExpenses: (expenses) => ipcRenderer.invoke('export-expenses', expenses)
});