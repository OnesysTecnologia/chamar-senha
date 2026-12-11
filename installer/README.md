# Instalador Chamar Senha (Inno Setup)

Ferramenta complementar ao **Onmex**. O instalador não inclui Java, MySQL nem demais pré-requisitos do sistema principal — utiliza o runtime do Onmex (`Program Files\Onmex\runtime`) e o arquivo de configuração compartilhado em `~/.onmex/database.properties`.

## Pré-requisitos para gerar o instalador

- JDK 25 + Maven
- [Inno Setup 6](https://jrsoftware.org/isinfo.php)

## Gerar o instalador

```powershell
cd installer
.\build-installer.ps1
```

Versão customizada:

```powershell
.\build-installer.ps1 -AppVersion 1.0.0
```

Saída: `target\dist\ChamarSenha-Setup-1.0.0.exe`

## Compilação manual

```powershell
mvn -DskipTests package
.\build-installer.ps1
```

Ou, após o stage em `target\installer\Chamar Senha`:

```text
ISCC.exe /DAppVersion=1.0.0 installer\inno\chamarsenha.iss
```

## Conteúdo instalado

- `ChamarSenha.jar`
- `lib\` (dependências da aplicação)
- `ChamarSenha.cmd` (launcher usando o Java do Onmex)
- `logo_chamar_senha.ico`

Destino padrão: `C:\Program Files\Onmex\Chamar Senha`