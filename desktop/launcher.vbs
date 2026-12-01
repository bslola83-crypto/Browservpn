Set fso = CreateObject("Scripting.FileSystemObject")
Set sh = CreateObject("WScript.Shell")
root = fso.GetParentFolderName(WScript.ScriptFullName)
data = sh.ExpandEnvironmentStrings("%APPDATA%") & "\BrowserVpn"
prof = data & "\profile"
If Not fso.FolderExists(data) Then fso.CreateFolder(data)
If Not fso.FolderExists(prof) Then fso.CreateFolder(prof)

' 1. ядро (скрыто); перед этим гасим зависший экземпляр
sh.Run "taskkill /F /IM bvcore.exe", 0, True
sh.Run """" & root & "\core\bvcore.exe"" run -c """ & root & "\core\config.json""", 0, False
WScript.Sleep 1500

' 2. браузер; ждём закрытия окна
sh.Run """" & root & "\firefox\firefox.exe"" -no-remote -wait-for-browser -profile """ & prof & """", 1, True

' 3. гасим ядро
sh.Run "taskkill /F /IM bvcore.exe", 0, True
