plugins {
    id("net.neoforged.moddev")
}

evaluationDependsOn(":common")
val common = project(":common").sourceSets

repositories {
    maven("https://thedarkcolour.github.io/KotlinForForge/") {
        content { includeGroup("thedarkcolour") }
    }
}

// the gametests stay out of the shipped jar
val gametest: SourceSet = sourceSets.create("gametest") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations {
    named(gametest.implementationConfigurationName) { extendsFrom(implementation.get()) }
}

neoForge {
    version = property("neoforge_version") as String
    addModdingDependenciesTo(gametest)

    mods {
        register("satchel") {
            sourceSet(sourceSets.main.get())
            sourceSet(common["main"])
            sourceSet(gametest)
            sourceSet(common["gametest"])
        }
    }

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
        register("gameTestServer") {
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", "satchel")
        }
    }
}

dependencies {
    implementation("thedarkcolour:kotlinforforge-neoforge:${property("kotlin_for_forge_version")}")

    implementation(common["main"].output)
    "gametestImplementation"(common["gametest"].output)
}

tasks.jar {
    from(common["main"].output)
    from(rootProject.file("LICENSE"))
}

// Loom does the same for the tests on Fabric
tasks.check {
    dependsOn("runGameTestServer")
}
