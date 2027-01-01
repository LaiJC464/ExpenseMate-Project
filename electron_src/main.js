const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('path');
const fs = require('fs');

let mainWindow;

const LOG_FILE = path.join(app.getPath('userData'), 'activity.log');

function createWindow() {
    mainWindow = new BrowserWindow({
        width: 1100,
        height: 750,
        webPreferences: {
            preload: path.join(__dirname, 'preload.js'),
            contextIsolation: true,
            nodeIntegration: false
        }
    });

    mainWindow.loadURL('http://127.0.0.1:3000');
}

app.whenReady().then(createWindow);

ipcMain.handle('save-log', async (event, message) => {
    fs.appendFileSync(LOG_FILE, `${new Date().toISOString()} - ${message}\n`);
    return true;
});

ipcMain.handle('read-log', async () => {
    if (!fs.existsSync(LOG_FILE)) return '';
    return fs.readFileSync(LOG_FILE, 'utf8');
});

ipcMain.handle('export-expenses', async (event, expenses) => {
    const { filePath } = await require('electron').dialog.showSaveDialog({
        title: 'Export Expenses',
        defaultPath: 'expenses.csv',
        filters: [{ name: 'CSV Files', extensions: ['csv'] }]
    });

    if (!filePath) return false;

    const header = 'Description,Amount,Category,Date';
    const rows = expenses.map(e =>
        [e.description, e.amount, e.category, e.date]
            .map(value => `"${String(value).replace(/"/g, '""')}"`)
            .join(',')
    );

    fs.writeFileSync(filePath, [header, ...rows].join('\n'));
    return true;
});