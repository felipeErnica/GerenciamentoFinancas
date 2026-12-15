import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.time.LocalDate

plugins {
    id("java")
    application
}

group = "br.com.santacarolina"
version = providers.gradleProperty("appVersion").getOrElse("1.0.0")

repositories {
    mavenCentral()
    maven {
        url = uri("https://jitpack.io")
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("org.apache.logging.log4j:log4j-api:2.24.0")
    implementation("org.apache.logging.log4j:log4j-core:2.24.0")
    implementation("com.formdev:flatlaf:3.5.1")
    implementation("com.formdev:flatlaf-extras:3.5.1")
    implementation("com.formdev:flatlaf-fonts-roboto:2.137")
    runtimeOnly("com.github.weisj:jsvg:1.6.1")
    implementation("com.fasterxml.woodstox:woodstox-core:7.0.0")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml:2.17.2")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    implementation("org.swinglabs:swingx:1.6.1")
    implementation("com.miglayout:miglayout-swing:11.4.2")
    implementation("org.apache.commons:commons-lang3:3.17.0")
    implementation("com.webcohesion.ofx4j:ofx4j:1.38")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2")
    implementation("org.knowm.xchart:xchart:3.8.8")
    implementation("org.apache.poi:poi-ooxml:5.4.0")
}

application {
    mainClass = "com.santacarolina.GerenciamentoFinancas"
}

val generatedAppInfoDir = layout.buildDirectory.dir("generated/resources/appInfo")

val generateAppInfo = tasks.register("generateAppInfo") {
    val appVer = project.version.toString()
    val outDir = generatedAppInfoDir
    inputs.property("appVersion", appVer)
    outputs.dir(outDir)
    doLast {
        val dir = outDir.get().asFile.toPath()
        Files.createDirectories(dir)
        val content = """
            app.version=$appVer
            app.buildDate=${LocalDate.now()}
        """.trimIndent() + "\n"
        Files.writeString(dir.resolve("app-info.properties"), content)
    }
}

sourceSets.named("main") {
    resources.srcDir(generateAppInfo)
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = application.mainClass.get()
        attributes["Implementation-Title"] = project.name
        attributes["Implementation-Version"] = project.version.toString()
        attributes["Multi-Release"] = true
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.register("installLinux") {
    group = "distribution"
    description = "Instala a aplicação (layout compatível com auto-updater), ícone e atalho .desktop em ~/.local."
    dependsOn(tasks.named("installDist"))

    val distDirProvider = layout.buildDirectory.dir("install/${project.name}")
    val iconSourceFile = layout.projectDirectory.file("src/main/resources/icon/main_icon.svg")
    val appName = project.name

    doLast {
        val osName = System.getProperty("os.name").lowercase()
        if (osName.contains("win") || osName.contains("mac")) {
            throw GradleException("A tarefa installLinux deve ser executada em um sistema Linux (SO atual: $osName).")
        }

        val userHome = Path.of(System.getProperty("user.home"))
        val xdgDataHome = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) } ?: userHome.resolve(".local/share")
        val xdgConfigHome = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) } ?: userHome.resolve(".config")

        val baseDir = xdgDataHome.resolve("gerenciamento-financas")
        val currentDir = baseDir.resolve("current")
        val binDir = userHome.resolve(".local/bin")
        val iconsDir = xdgDataHome.resolve("icons/hicolor/scalable/apps")
        val appsDir = xdgDataHome.resolve("applications")
        val configDir = xdgConfigHome.resolve("gerenciamento-financas")

        if (Files.exists(currentDir)) {
            currentDir.toFile().deleteRecursively()
        }
        Files.createDirectories(currentDir)
        Files.createDirectories(binDir)
        Files.createDirectories(iconsDir)
        Files.createDirectories(appsDir)
        Files.createDirectories(configDir)

        val distDir = distDirProvider.get().asFile.toPath()
        Files.walk(distDir).use { paths ->
            paths.forEach { source ->
                val target = currentDir.resolve(distDir.relativize(source))
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target)
                } else {
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }

        val launcher = currentDir.resolve("bin/$appName")
        Files.setPosixFilePermissions(launcher, PosixFilePermissions.fromString("rwxr-xr-x"))

        val binLink = binDir.resolve("gerenciamento-financas")
        Files.deleteIfExists(binLink)
        Files.createSymbolicLink(binLink, launcher)

        val iconSource = iconSourceFile.asFile.toPath()
        val iconTarget = iconsDir.resolve("gerenciamento-financas.svg")
        Files.copy(iconSource, iconTarget, StandardCopyOption.REPLACE_EXISTING)

        val desktopFile = appsDir.resolve("gerenciamento-financas.desktop")
        val desktopContent = """
            [Desktop Entry]
            Type=Application
            Version=1.0
            Name=Gerenciamento de Finanças
            Comment=Sistema de Gerenciamento de Finanças
            Exec=${launcher.toAbsolutePath()}
            Icon=gerenciamento-financas
            Terminal=false
            Categories=Office;Finance;
            StartupWMClass=com-santacarolina-GerenciamentoFinancas
        """.trimIndent() + "\n"
        Files.writeString(desktopFile, desktopContent)

        val exampleMapping = configDir.resolve("path-mapping.properties.example")
        if (!Files.exists(exampleMapping)) {
            val exampleContent = """
                # Mapeamento opcional de caminhos entre servidor Windows e pontos de montagem locais no Linux.
                # Para ativar, copie este arquivo para "path-mapping.properties" nesta mesma pasta
                # e ajuste os prefixos conforme seus pontos de montagem.
                #
                # Exemplos (escape ":" e "\" no formato .properties):
                # C\:\\Financeiro=/mnt/financeiro
                # \\\\192.168.0.234\\Financeiro=/mnt/financeiro
            """.trimIndent() + "\n"
            Files.writeString(exampleMapping, exampleContent)
        }

        logger.lifecycle("Gerenciamento de Finanças instalado em: $currentDir")
        logger.lifecycle("Atalho de menu criado em: $desktopFile")
        logger.lifecycle("Executável CLI vinculado em: $binLink")
        logger.lifecycle("Exemplo de mapeamento de caminhos em: $exampleMapping")
    }
}

tasks.register("uninstallLinux") {
    group = "distribution"
    description = "Remove a instalação do usuário em ~/.local (mantém configurações em ~/.config)."

    doLast {
        val userHome = Path.of(System.getProperty("user.home"))
        val xdgDataHome = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) } ?: userHome.resolve(".local/share")

        xdgDataHome.resolve("gerenciamento-financas").toFile().deleteRecursively()
        Files.deleteIfExists(userHome.resolve(".local/bin/gerenciamento-financas"))
        Files.deleteIfExists(xdgDataHome.resolve("icons/hicolor/scalable/apps/gerenciamento-financas.svg"))
        Files.deleteIfExists(xdgDataHome.resolve("applications/gerenciamento-financas.desktop"))

        logger.lifecycle("Gerenciamento de Finanças removido de ~/.local.")
    }
}

tasks.register("installWindows") {
    group = "distribution"
    description = "Instala a aplicação em %LOCALAPPDATA%\\GerenciamentoFinancas\\current e cria atalhos no Menu Iniciar e Área de Trabalho."
    dependsOn(tasks.named("installDist"))

    val distDirProvider = layout.buildDirectory.dir("install/${project.name}")
    val iconSourceFile = layout.projectDirectory.file("src/main/resources/icon/main_icon.ico")
    val appName = project.name
    val mainClassProvider = application.mainClass

    doLast {
        val osName = System.getProperty("os.name").lowercase()
        if (!osName.contains("win")) {
            throw GradleException("A tarefa installWindows deve ser executada em um sistema Windows (SO atual: $osName).")
        }

        val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) }
            ?: Path.of(System.getProperty("user.home"), "AppData", "Local")
        val baseDir = localAppData.resolve(appName)
        val currentDir = baseDir.resolve("current")

        if (Files.exists(currentDir)) {
            currentDir.toFile().deleteRecursively()
        }
        Files.createDirectories(currentDir)

        val distDir = distDirProvider.get().asFile.toPath()
        Files.walk(distDir).use { paths ->
            paths.forEach { source ->
                val target = currentDir.resolve(distDir.relativize(source))
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target)
                } else {
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }

        val iconTarget = baseDir.resolve("main_icon.ico")
        Files.copy(iconSourceFile.asFile.toPath(), iconTarget, StandardCopyOption.REPLACE_EXISTING)

        val javawCandidate = Path.of(System.getProperty("java.home"), "bin", "javaw.exe")
        val javawPath = if (Files.exists(javawCandidate)) javawCandidate.toAbsolutePath().toString() else "javaw.exe"
        val mainClassName = mainClassProvider.get()

        val guiLauncher = currentDir.resolve("bin").resolve("$appName-gui.bat")
        val guiLauncherContent = "@echo off\r\nstart \"\" \"$javawPath\" -cp \"%~dp0..\\lib\\*\" $mainClassName\r\n"
        Files.writeString(guiLauncher, guiLauncherContent)

        val psScript = """
            ${'$'}ErrorActionPreference = 'Stop'
            ${'$'}wsh = New-Object -ComObject WScript.Shell
            ${'$'}targets = @(
                [Environment]::GetFolderPath('Programs'),
                [Environment]::GetFolderPath('Desktop')
            )
            foreach (${'$'}folder in ${'$'}targets) {
                if ([string]::IsNullOrWhiteSpace(${'$'}folder) -or -not (Test-Path ${'$'}folder)) { continue }
                ${'$'}lnkPath = Join-Path ${'$'}folder (${'$'}env:APP_SHORTCUT_NAME + '.lnk')
                ${'$'}shortcut = ${'$'}wsh.CreateShortcut(${'$'}lnkPath)
                ${'$'}shortcut.TargetPath = ${'$'}env:APP_JAVAW_PATH
                ${'$'}shortcut.Arguments = '-cp "' + ${'$'}env:APP_LIB_GLOB + '" ' + ${'$'}env:APP_MAIN_CLASS
                ${'$'}shortcut.WorkingDirectory = ${'$'}env:APP_BASE_DIR
                ${'$'}shortcut.IconLocation = ${'$'}env:APP_ICON_PATH + ',0'
                ${'$'}shortcut.Description = ${'$'}env:APP_DESCRIPTION
                ${'$'}shortcut.Save()
            }
        """.trimIndent()

        val pb = ProcessBuilder(
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-ExecutionPolicy", "Bypass",
            "-Command", psScript
        ).inheritIO()
        pb.environment().apply {
            put("APP_SHORTCUT_NAME", "Gerenciamento de Finanças")
            put("APP_JAVAW_PATH", javawPath)
            put("APP_LIB_GLOB", currentDir.resolve("lib").toAbsolutePath().toString() + "\\*")
            put("APP_MAIN_CLASS", mainClassName)
            put("APP_BASE_DIR", baseDir.toAbsolutePath().toString())
            put("APP_ICON_PATH", iconTarget.toAbsolutePath().toString())
            put("APP_DESCRIPTION", "Sistema de Gerenciamento de Finanças")
        }

        val exitCode = pb.start().waitFor()
        if (exitCode != 0) {
            throw GradleException("Falha ao criar atalhos do Windows via PowerShell (código $exitCode).")
        }

        logger.lifecycle("Gerenciamento de Finanças instalado em: $currentDir")
        logger.lifecycle("Atalhos criados no Menu Iniciar e na Área de Trabalho (sem janela de console via javaw.exe).")
    }
}

tasks.register("uninstallWindows") {
    group = "distribution"
    description = "Remove a instalação em %LOCALAPPDATA%\\GerenciamentoFinancas e os atalhos criados no Windows."

    val appName = project.name

    doLast {
        val osName = System.getProperty("os.name").lowercase()
        if (!osName.contains("win")) {
            throw GradleException("A tarefa uninstallWindows deve ser executada em um sistema Windows (SO atual: $osName).")
        }

        val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) }
            ?: Path.of(System.getProperty("user.home"), "AppData", "Local")
        localAppData.resolve(appName).toFile().deleteRecursively()

        val psScript = """
            ${'$'}targets = @(
                [Environment]::GetFolderPath('Programs'),
                [Environment]::GetFolderPath('Desktop')
            )
            foreach (${'$'}folder in ${'$'}targets) {
                if ([string]::IsNullOrWhiteSpace(${'$'}folder)) { continue }
                ${'$'}lnkPath = Join-Path ${'$'}folder (${'$'}env:APP_SHORTCUT_NAME + '.lnk')
                if (Test-Path ${'$'}lnkPath) { Remove-Item -Force ${'$'}lnkPath }
            }
        """.trimIndent()

        val pb = ProcessBuilder(
            "powershell.exe",
            "-NoProfile",
            "-NonInteractive",
            "-ExecutionPolicy", "Bypass",
            "-Command", psScript
        ).inheritIO()
        pb.environment()["APP_SHORTCUT_NAME"] = "Gerenciamento de Finanças"

        val exitCode = pb.start().waitFor()
        if (exitCode != 0) {
            logger.warn("Não foi possível remover algum atalho automaticamente (código $exitCode).")
        }

        logger.lifecycle("Gerenciamento de Finanças removido de %LOCALAPPDATA%\\$appName.")
    }
}

tasks.register("installApp") {
    group = "distribution"
    description = "Instala a aplicação automaticamente conforme o sistema operacional (Linux ou Windows)."
    val osName = System.getProperty("os.name").lowercase()
    when {
        osName.contains("win") -> dependsOn(tasks.named("installWindows"))
        osName.contains("nux") || osName.contains("nix") || osName.contains("aix") -> dependsOn(tasks.named("installLinux"))
    }
    doLast {
        if (!osName.contains("win") && !osName.contains("nux") && !osName.contains("nix") && !osName.contains("aix")) {
            throw GradleException("Sistema operacional não suportado para installApp: $osName")
        }
    }
}

tasks.register("uninstallApp") {
    group = "distribution"
    description = "Remove a instalação da aplicação conforme o sistema operacional (Linux ou Windows)."
    val osName = System.getProperty("os.name").lowercase()
    when {
        osName.contains("win") -> dependsOn(tasks.named("uninstallWindows"))
        osName.contains("nux") || osName.contains("nix") || osName.contains("aix") -> dependsOn(tasks.named("uninstallLinux"))
    }
    doLast {
        if (!osName.contains("win") && !osName.contains("nux") && !osName.contains("nix") && !osName.contains("aix")) {
            throw GradleException("Sistema operacional não suportado para uninstallApp: $osName")
        }
    }
}

val packageRelease = tasks.register("packageRelease") {
    group = "distribution"
    description = "Gera pacote de release (.zip, latest.json com SHA-256, ícones e scripts bootstrap) em build/release."
    dependsOn(tasks.named("check"), tasks.named("distZip"))

    val appVer = project.version.toString()
    val zipFileProvider = tasks.named<Zip>("distZip").flatMap { it.archiveFile }
    val releaseDirProvider = layout.buildDirectory.dir("release")
    val scriptsDirFile = layout.projectDirectory.dir("scripts").asFile
    val svgIconFile = layout.projectDirectory.file("src/main/resources/icon/main_icon.svg").asFile
    val icoIconFile = layout.projectDirectory.file("src/main/resources/icon/main_icon.ico").asFile
    val mandatoryProp = providers.gradleProperty("mandatory").map { it.toBoolean() }.orElse(true)
    val releaseNotesProp = providers.gradleProperty("releaseNotes").orElse("Melhorias gerais e correções.")
    val releaseNotesFileProp = providers.gradleProperty("releaseNotesFile")
    val minJavaProp = providers.gradleProperty("minJavaVersion").map { it.toInt() }.orElse(21)

    doLast {
        val zipPath = zipFileProvider.get().asFile.toPath()
        val releaseDir = releaseDirProvider.get().asFile.toPath()
        Files.createDirectories(releaseDir)

        val zipTarget = releaseDir.resolve(zipPath.fileName)
        Files.copy(zipPath, zipTarget, StandardCopyOption.REPLACE_EXISTING)

        val digest = MessageDigest.getInstance("SHA-256")
        Files.newInputStream(zipTarget).use { input ->
            val buf = ByteArray(16 * 1024)
            var n: Int
            while (input.read(buf).also { n = it } != -1) {
                digest.update(buf, 0, n)
            }
        }
        val sha256 = digest.digest().joinToString("") { "%02x".format(it) }

        fun jsonEscape(value: String): String = value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n")

        val releaseNotesText = releaseNotesFileProp.orNull
            ?.takeIf { it.isNotBlank() }
            ?.let { Path.of(it) }
            ?.takeIf { Files.isRegularFile(it) }
            ?.let { Files.readString(it, Charsets.UTF_8).trim() }
            ?.takeIf { it.isNotBlank() }
            ?: releaseNotesProp.get()

        val manifestJson = """
            {
              "version": "${jsonEscape(appVer)}",
              "mandatory": ${mandatoryProp.get()},
              "minJavaVersion": ${minJavaProp.get()},
              "releaseDate": "${LocalDate.now()}",
              "changelog": "${jsonEscape(releaseNotesText)}",
              "fileName": "${jsonEscape(zipPath.fileName.toString())}",
              "sha256": "$sha256"
            }
        """.trimIndent() + "\n"
        Files.writeString(releaseDir.resolve("latest.json"), manifestJson)

        Files.copy(svgIconFile.toPath(), releaseDir.resolve("main_icon.svg"), StandardCopyOption.REPLACE_EXISTING)
        Files.copy(icoIconFile.toPath(), releaseDir.resolve("main_icon.ico"), StandardCopyOption.REPLACE_EXISTING)

        if (scriptsDirFile.isDirectory) {
            scriptsDirFile.listFiles()?.filter { it.isFile }?.forEach { script ->
                Files.copy(script.toPath(), releaseDir.resolve(script.name), StandardCopyOption.REPLACE_EXISTING)
            }
        }

        logger.lifecycle("Release v$appVer empacotada em: $releaseDir")
        logger.lifecycle("Arquivo: ${zipTarget.fileName} (SHA-256: $sha256)")
    }
}

tasks.register("publishRelease") {
    group = "distribution"
    description = "Empacota e copia a release para o diretório informado em -PreleaseDir=<caminho> (ou releasePublishDir)."
    dependsOn(packageRelease)

    val releaseDirProvider = layout.buildDirectory.dir("release")
    val targetDirProp = providers.gradleProperty("releaseDir")
        .orElse(providers.gradleProperty("releasePublishDir"))

    doLast {
        val targetPathStr = targetDirProp.orNull?.takeIf { it.isNotBlank() }
            ?: throw GradleException(
                "Informe o diretório de destino via -PreleaseDir=/caminho/releases (ou releasePublishDir em gradle.properties)."
            )
        val sourceDir = releaseDirProvider.get().asFile.toPath()
        val targetDir = Path.of(targetPathStr)
        Files.createDirectories(targetDir)

        Files.list(sourceDir).use { files ->
            files.filter { Files.isRegularFile(it) }.forEach { src ->
                Files.copy(src, targetDir.resolve(src.fileName), StandardCopyOption.REPLACE_EXISTING)
            }
        }
        logger.lifecycle("Release publicada em: $targetDir")
    }
}
