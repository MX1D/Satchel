import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    kotlin("jvm") version "2.4.21" apply false
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.neoforged.moddev") version "2.0.151" apply false
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    group = "net.mx1d"
    version = property("mod_version") as String

    extensions.configure<BasePluginExtension> {
        archivesName = "satchel-${project.name}"
    }

    extensions.configure<KotlinJvmProjectExtension> {
        jvmToolchain(25)
    }

    // fabric.mod.json and neoforge.mods.toml take their versions from gradle.properties
    tasks.named<ProcessResources>("processResources") {
        val values = listOf("mod_version", "minecraft_version", "fabric_loader_version", "fabric_kotlin_version", "neoforge_version", "kotlin_for_forge_version")
            .associateWith { project.property(it) as String }
        inputs.properties(values)
        filesMatching(listOf("fabric.mod.json", "META-INF/neoforge.mods.toml")) { expand(values) }
    }
}
