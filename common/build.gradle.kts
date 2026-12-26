plugins {
    id("net.neoforged.moddev")
}

// only plain Minecraft in here, so nothing from a loader can slip in
neoForge {
    neoFormVersion = property("neoform_version") as String
}

val gametest: SourceSet = sourceSets.create("gametest") {
    compileClasspath += sourceSets.main.get().output
}
neoForge.addModdingDependenciesTo(gametest)

dependencies {
    // both loaders bring these along
    compileOnly("net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.5")

    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
neoForge.addModdingDependenciesTo(sourceSets.test.get())

repositories {
    maven("https://maven.fabricmc.net/") {
        content { includeGroup("net.fabricmc") }
    }
}

tasks.test {
    useJUnitPlatform()
}
