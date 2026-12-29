const {app,BrowserWindow,shell}=require('electron');
const path=require('node:path');
const {fileURLToPath}=require('node:url');
const root=path.resolve(__dirname,'site');
function isLocal(raw){try{const loc=fileURLToPath(raw);return loc===root||loc.startsWith(root+path.sep)}catch{return false}}
function external(raw){try{const {protocol}=new URL(raw);if(['https:','mailto:','tel:'].includes(protocol))shell.openExternal(raw).catch(()=>{})}catch{}}
function create(){const win=new BrowserWindow({width:1100,height:760,minWidth:420,minHeight:540,webPreferences:{nodeIntegration:false,contextIsolation:true,sandbox:true,webSecurity:true}});win.webContents.setWindowOpenHandler(({url})=>{if(isLocal(url))win.loadURL(url);else external(url);return {action:'deny'}});win.webContents.on('will-navigate',(e,url)=>{if(!isLocal(url)){e.preventDefault();external(url)}});win.loadFile(path.join(root,'index.html'))}
app.whenReady().then(create);app.on('activate',()=>{if(!BrowserWindow.getAllWindows().length)create()});app.on('window-all-closed',()=>app.quit());
