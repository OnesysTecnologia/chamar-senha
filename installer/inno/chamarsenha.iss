; Chamar Senha - Instalador Inno Setup (complemento Onmex)
; Compilar: ISCC.exe /DAppVersion=1.0.0 chamarsenha.iss
; Ou via PowerShell: installer\build-installer.ps1

#ifndef AppVersion
  #define AppVersion "1.0.0"
#endif

#define AppName "Chamar Senha"
#define AppExeName "ChamarSenha.cmd"
#define AppPublisher "Onesys"
#define AppId "{{E8F4A2B1-6C3D-4E9F-A1B2-3D4E5F607182}"
#define SourceRoot "..\.."
#define StageDir SourceRoot + "\target\installer\Chamar Senha"
#define IconFile SourceRoot + "\src\br\com\onesys\chamarsenha\resources\logo_chamar_senha.ico"

#ifexist "..\..\target\installer\Chamar Senha\ChamarSenha.jar"
  #define HasAppBuild
#endif

#ifndef HasAppBuild
  #error "Build do aplicativo nao encontrado. Execute: installer\build-installer.ps1"
#endif

[Setup]
AppId={#AppId}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher={#AppPublisher}
AppComments=Complemento do sistema Onmex para chamada de senhas.
DefaultDirName={autopf}\Onmex\Chamar Senha
DefaultGroupName=Onmex
DisableProgramGroupPage=yes
OutputDir={#SourceRoot}\target\dist
OutputBaseFilename=ChamarSenha-Setup-{#AppVersion}
SetupIconFile={#IconFile}
UninstallDisplayIcon={app}\logo_chamar_senha.ico
Compression=lzma2
SolidCompression=yes
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
WizardStyle=modern
UsePreviousAppDir=yes
MinVersion=10.0

[Languages]
Name: "brazilianportuguese"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Tasks]
Name: "desktopicon"; Description: "Criar atalho na Area de Trabalho"; GroupDescription: "Atalhos:"; Flags: unchecked

[Files]
Source: "{#StageDir}\ChamarSenha.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "{#StageDir}\lib\*"; DestDir: "{app}\lib"; Flags: ignoreversion recursesubdirs
Source: "{#StageDir}\logo_chamar_senha.ico"; DestDir: "{app}"; Flags: ignoreversion
Source: "launch\ChamarSenha.cmd"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\{#AppName}"; Filename: "{app}\{#AppExeName}"; IconFilename: "{app}\logo_chamar_senha.ico"; WorkingDir: "{app}"
Name: "{autodesktop}\{#AppName}"; Filename: "{app}\{#AppExeName}"; IconFilename: "{app}\logo_chamar_senha.ico"; WorkingDir: "{app}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#AppExeName}"; Description: "Executar {#AppName}"; Flags: nowait postinstall skipifsilent shellexec

[Code]
function OnmexInstalled(): Boolean;
begin
  Result :=
    FileExists(ExpandConstant('{autopf}\Onmex\Onmex.exe')) or
    FileExists(ExpandConstant('{pf32}\Onmex\Onmex.exe'));
end;

function InitializeSetup(): Boolean;
begin
  Result := True;
  if not OnmexInstalled() then
  begin
    if MsgBox(
      'O Onmex nao foi encontrado neste computador.' + #13#10 + #13#10 +
      'O Chamar Senha utiliza o Java e a configuracao de banco do Onmex (~/.onmex/database.properties).' + #13#10 + #13#10 +
      'Deseja continuar a instalacao mesmo assim?',
      mbConfirmation, MB_YESNO) = IDNO then
      Result := False;
  end;
end;