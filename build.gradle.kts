plugins {
    id("org.irkut.jvm")
}

group = "io.github.junonevoluted"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    irkutCompiler(files("tools/irkut/dist/irkut-compiler.jar"))
    implementation(fileTree("libs") { include("*.jar") })

    implementation("com.badlogicgames.gdx:gdx:1.14.2")
    implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:1.14.2")
    runtimeOnly("com.badlogicgames.gdx:gdx-platform:1.14.2:natives-desktop")

    implementation(platform("org.lwjgl:lwjgl-bom:3.4.1"))
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(27)
}

tasks.named<JavaExec>("runIrkut") {
    environment("JAVA_TOOL_OPTIONS", "--enable-native-access=ALL-UNNAMED")
}

tasks.withType<JavaExec>().configureEach {
    jvmArgs(
        "-Dfile.encoding=UTF-8",
        "-Dstdout.encoding=UTF-8",
        "-Dstderr.encoding=UTF-8"
    )
}