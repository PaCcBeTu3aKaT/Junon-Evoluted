plugins { java }

group = "io.github.junonevoluted"
version = "0.1.4"
repositories { mavenCentral() }
java { toolchain.languageVersion = JavaLanguageVersion.of(27) }
val compiler = files("tools/irkut/dist/irkut-compiler.jar")
val irkOutput = layout.buildDirectory.dir("classes/irkut/main")
dependencies {
        implementation("com.badlogicgames.gdx:gdx:1.14.2")
        implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:1.14.2")
        implementation("com.badlogicgames.gdx:gdx-freetype:1.14.2")
        runtimeOnly("com.badlogicgames.gdx:gdx-freetype-platform:1.14.2:natives-desktop")
        runtimeOnly("com.badlogicgames.gdx:gdx-platform:1.14.2:natives-desktop")
        implementation(enforcedPlatform("org.lwjgl:lwjgl-bom:3.4.1"))
}
val compileIrkut = tasks.register<JavaExec>("compileIrkut") {
    group = "build"
    mainClass.set("irkut.cli.Main")
    classpath = compiler
    javaLauncher.set(javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(27) })
    inputs.files(fileTree("src/main/irk"), file("irk.toml"), compiler, configurations.compileClasspath)
    outputs.dir(irkOutput)
    doFirst {
        delete(irkOutput.get().asFile)
        args = listOf("build", "--project", projectDir.absolutePath, "--output", irkOutput.get().asFile.absolutePath,
            "--gradle-classes", "--classpath", configurations.compileClasspath.get().asPath)
    }
}
sourceSets.main { output.dir(mapOf("builtBy" to compileIrkut), irkOutput) }
tasks.compileJava {
    dependsOn(compileIrkut)
    classpath += files(irkOutput)
}
tasks.withType<JavaCompile>().configureEach { options.encoding = "UTF-8"; options.release.set(27) }
tasks.withType<JavaExec>().configureEach {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(27) })
    jvmArgs("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "--enable-native-access=ALL-UNNAMED")
    workingDir = projectDir
}
tasks.register<JavaExec>("runIrkut") {
    group = "application"
    dependsOn(tasks.classes)
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set(providers.provider {
        val root = irkOutput.get().asFile
        val entry = root.walkTopDown().filter { it.isFile && it.name.startsWith("\$IrkutEntry\$") && it.extension == "class" }.single()
        entry.relativeTo(root).invariantSeparatorsPath.removeSuffix(".class").replace('/', '.')
    })
}

