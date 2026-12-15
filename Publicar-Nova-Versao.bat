@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
title Publicador de Nova Versão - Gerenciamento de Finanças

cd /d "%~dp0"

set "BACKEND_DIR=C:\GerenciamentoFinancas-Backend (service)"
set "DEST_DIR=!BACKEND_DIR!\releases"
set "SOURCE_DIR=%~dp0build\release"
set "NOTES_FILE=%TEMP%\gf-release-notes-%RANDOM%.txt"
set "APP_VERSION=desconhecida"
set "ETAPA=Inicialização"

cls
echo ============================================================================
echo    PUBLICADOR DE NOVA VERSÃO - GERENCIAMENTO DE FINANÇAS
echo ============================================================================
echo.
echo  Este assistente vai:
echo    1. Baixar a atualização mais recente do código (Git)
echo    2. Preparar a nova versão do aplicativo (Gradle)
echo    3. Publicar os arquivos na pasta do servidor para os computadores
echo       do escritório atualizarem automaticamente.
echo.
echo  Pasta do projeto : %CD%
echo  Pasta do servidor: !DEST_DIR!
echo.
choice /C SN /N /M "Deseja iniciar o lançamento agora? [S = Sim / N = Não]: "
if errorlevel 2 goto :cancelado

echo.
echo ----------------------------------------------------------------------------
echo  Verificando pré-requisitos...
echo ----------------------------------------------------------------------------

where git >nul 2>&1
if errorlevel 1 (
    set "MOTIVO=O programa Git não foi encontrado neste computador."
    goto :erro
)

where java >nul 2>&1
if errorlevel 1 (
    set "MOTIVO=O Java não foi encontrado neste computador."
    goto :erro
)

if not exist "gradlew.bat" (
    set "MOTIVO=Arquivo gradlew.bat não encontrado na pasta do projeto."
    goto :erro
)

if not exist "!BACKEND_DIR!" (
    set "MOTIVO=A pasta do servidor não foi encontrada em: !BACKEND_DIR!"
    goto :erro
)

echo  [OK] Pré-requisitos verificados.

echo.
echo ----------------------------------------------------------------------------
echo  [1/5] Salvando alterações locais e baixando novidades do Git...
echo ----------------------------------------------------------------------------
set "ETAPA=[1/5] Atualização via Git (git stash / git pull)"

git stash
if errorlevel 1 (
    set "MOTIVO=Falha ao executar 'git stash'."
    goto :erro
)

git pull
if errorlevel 1 (
    set "MOTIVO=Falha ao baixar novidades com 'git pull'. Verifique a internet ou credenciais do Git."
    goto :erro
)

echo  [OK] Código atualizado com sucesso.

echo.
echo ----------------------------------------------------------------------------
echo  [2/5] Lendo versão e descrição completa do último commit...
echo ----------------------------------------------------------------------------
set "ETAPA=[2/5] Leitura da versão e mensagem do commit"

if exist "gradle.properties" (
    for /f "usebackq tokens=1,* delims==" %%A in ("gradle.properties") do (
        if /i "%%A"=="appVersion" set "APP_VERSION=%%B"
    )
)

git log -1 --pretty=%%B > "!NOTES_FILE!"
if errorlevel 1 (
    set "MOTIVO=Não foi possível ler a mensagem do último commit no Git."
    goto :erro
)

echo  Versão a publicar : !APP_VERSION!
echo  Notas da versão   :
echo  --------------------------------------------------------------------------
type "!NOTES_FILE!"
echo  --------------------------------------------------------------------------

echo.
echo ----------------------------------------------------------------------------
echo  [3/5] Compilando, testando e empacotando a nova versão (aguarde)...
echo        Esta etapa pode levar alguns minutos. Não feche esta janela.
echo ----------------------------------------------------------------------------
set "ETAPA=[3/5] Build e empacotamento Gradle (clean build packageRelease)"

call gradlew.bat clean build packageRelease "-PreleaseNotesFile=!NOTES_FILE!"
if errorlevel 1 (
    set "MOTIVO=A compilação ou os testes falharam durante o build do Gradle."
    goto :erro
)

if not exist "!SOURCE_DIR!\latest.json" (
    set "MOTIVO=O arquivo latest.json não foi encontrado em !SOURCE_DIR! após o build."
    goto :erro
)

echo  [OK] Pacote da versão !APP_VERSION! gerado com sucesso.

echo.
echo ----------------------------------------------------------------------------
echo  [4/5] Movendo arquivos da nova versão para a pasta do servidor...
echo ----------------------------------------------------------------------------
set "ETAPA=[4/5] Movimentação dos arquivos para a pasta do servidor"

if not exist "!DEST_DIR!" (
    mkdir "!DEST_DIR!"
    if errorlevel 1 (
        set "MOTIVO=Não foi possível criar a pasta de destino: !DEST_DIR!"
        goto :erro
    )
)

for %%F in ("!SOURCE_DIR!\*") do (
    if /i not "%%~nxF"=="latest.json" (
        echo  Movendo %%~nxF ...
        move /Y "%%~fF" "!DEST_DIR!\%%~nxF" >nul
        if errorlevel 1 (
            set "MOTIVO=Não foi possível mover o arquivo %%~nxF para !DEST_DIR!."
            goto :erro
        )
    )
)

echo  Movendo latest.json ^(ativando a nova versão para o escritório^)...
move /Y "!SOURCE_DIR!\latest.json" "!DEST_DIR!\latest.json" >nul
if errorlevel 1 (
    set "MOTIVO=Não foi possível mover latest.json para !DEST_DIR!."
    goto :erro
)

echo  [OK] Todos os arquivos foram movidos para !DEST_DIR!.

echo.
echo ----------------------------------------------------------------------------
echo  [5/5] Finalizando...
echo ----------------------------------------------------------------------------
if exist "!NOTES_FILE!" del /f /q "!NOTES_FILE!" >nul 2>&1

echo.
echo ============================================================================
echo    LANÇAMENTO CONCLUÍDO COM SUCESSO!
echo ============================================================================
echo.
echo  Versão publicada : !APP_VERSION!
echo  Pasta do servidor: !DEST_DIR!
echo.
echo  Os computadores do escritório receberão a atualização automaticamente
echo  na próxima vez que abrirem o Gerenciamento de Finanças.
echo ============================================================================
echo.
pause
exit /b 0

:cancelado
echo.
echo  Operação cancelada pelo usuário. Nenhuma alteração foi publicada.
echo.
pause
exit /b 0

:erro
if exist "!NOTES_FILE!" del /f /q "!NOTES_FILE!" >nul 2>&1
echo.
echo ============================================================================
echo    ERRO NO LANÇAMENTO DA NOVA VERSÃO
echo ============================================================================
echo.
echo  Etapa  : !ETAPA!
echo  Motivo : !MOTIVO!
echo.
echo  Por favor, tire uma foto ou print desta tela e envie ao responsável
echo  técnico para análise.
echo ============================================================================
echo.
pause
exit /b 1
