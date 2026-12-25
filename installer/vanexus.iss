[Setup]
AppName=VANEXUS CLIENT
AppVersion=1.0
DefaultDirName={autopf}\VANEXUS
DefaultGroupName=VANEXUS
OutputDir=..\dist
OutputBaseFilename=VANEXUS_Setup
Compression=lzma
SolidCompression=yes
SetupIconFile=..\assets\icon.ico

[Files]
Source: "..\dist\VANEXUS_CLIENT.exe"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\VANEXUS CLIENT"; Filename: "{app}\VANEXUS_CLIENT.exe"
Name: "{autodesktop}\VANEXUS CLIENT"; Filename: "{app}\VANEXUS_CLIENT.exe"
