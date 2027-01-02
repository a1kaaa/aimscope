plugins {
    application
}

val lwjglVersion = "3.4.3"
val jomlVersion = "1.10.9"
val imguiVersion = "1.92.7.1"
val jacksonVersion = "3.3.1"
val lwjglNatives = "natives-windows"

dependencies {
    implementation(project(":common"))

    implementation(platform("org.lwjgl:lwjgl-bom:$lwjglVersion"))
    implementation("org.lwjgl:lwjgl")
    implementation("org.lwjgl:lwjgl-glfw")
    implementation("org.lwjgl:lwjgl-opengl")
    implementation("org.lwjgl:lwjgl::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-glfw::$lwjglNatives")
    implementation("org.lwjgl:lwjgl-opengl::$lwjglNatives")
    implementation("org.joml:joml:$jomlVersion")

    // Interface : viseur et HUD
    implementation("io.github.spair:imgui-java-binding:$imguiVersion")
    implementation("io.github.spair:imgui-java-lwjgl3:$imguiVersion")
    implementation("io.github.spair:imgui-java-natives-windows:$imguiVersion")

    // Réglages en JSON
    implementation("tools.jackson.core:jackson-databind:$jacksonVersion")
}

application {
    mainClass = "aimscope.client.Main"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

val copyNatives by tasks.registering(Copy::class) {
    from(rootProject.file("native/build/aimcap.dll"))
    into(layout.buildDirectory.dir("natives"))
}

// Et dit au jeu où la trouver
tasks.withType<JavaExec>().configureEach {
    dependsOn(copyNatives)
    systemProperty("aimscope.native.dir", layout.buildDirectory.dir("natives").get().asFile.path)
}