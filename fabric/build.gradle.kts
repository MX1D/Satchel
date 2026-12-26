plugins {
    id("net.fabricmc.fabric-loom")
}

evaluationDependsOn(":common")
val common = project(":common").sourceSets

loom {
    mods {
        register("satchel") {
            sourceSet("main")
            sourceSet(common["main"])
        }
    }
}

// the client tests start a real server, only whoever runs them can agree to its EULA
val acceptEula = providers.gradleProperty("accept_minecraft_eula").map { it.toBoolean() }.orElse(false)

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "satchel_test"
        eula = acceptEula
    }
}

loom.mods.named("satchel_test") {
    sourceSet(common["gametest"])
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

    implementation(common["main"].output)
    "gametestImplementation"(common["gametest"].output)
}

// Minecraft isn't obfuscated anymore, so the same compiled classes run on both loaders
tasks.jar {
    from(common["main"].output)
    from(rootProject.file("LICENSE"))
}

tasks.named("runClientGameTest") {
    val accepted = acceptEula
    doFirst {
        if (!accepted.get()) {
            throw GradleException("The client tests start a Minecraft server. Read https://aka.ms/MinecraftEULA and add -Paccept_minecraft_eula=true if you agree to it.")
        }
    }
}
