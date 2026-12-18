@file:Suppress("UnstableApiUsage")

plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
    id("com.gradleup.shadow")
}

val loader = prop("loom.platform")!!
val minecraft: String = stonecutter.current.version
val common: Project = requireNotNull(stonecutter.node.sibling("")?.project) {
    "No common project for $project"
}

version = "${mod.version}-$minecraft-$loader"
base {
    archivesName.set(mod.id)
}
architectury {
    platformSetupLoomIde()
    neoForge()
}

val commonBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

val shadowBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

configurations {
    compileClasspath.get().extendsFrom(commonBundle)
    runtimeClasspath.get().extendsFrom(commonBundle)
    get("developmentNeoForge").extendsFrom(commonBundle)
}

repositories {
    maven("https://maven.neoforged.net/releases/")
    maven("https://maven.ftb.dev/releases")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    "neoForge"("net.neoforged:neoforge:${common.mod.dep("neoforge_loader")}")

    compileOnly("dev.ftb.mods:ftb-library-neoforge:${common.mod.dep("ftb_library")}") { isTransitive = false }
    compileOnly("dev.ftb.mods:ftb-quests-neoforge:${common.mod.dep("ftb_quests")}") { isTransitive = false }
    localRuntime("dev.ftb.mods:ftb-library-neoforge:${common.mod.dep("ftb_library")}") { isTransitive = false }
    localRuntime("dev.ftb.mods:ftb-teams-neoforge:${common.mod.dep("ftb_teams")}") { isTransitive = false }
    localRuntime("dev.ftb.mods:ftb-quests-neoforge:${common.mod.dep("ftb_quests")}") { isTransitive = false }
    "forgeRuntimeLibrary"("de.marhali:json5-java:3.0.0")

    commonBundle(project(common.path)) { isTransitive = false }
    shadowBundle(project(common.path, "transformProductionNeoForge")) { isTransitive = false }
}

loom {
    runConfigs.all {
        isIdeConfigGenerated = true
        runDir = "../../../run"
    }
}

java {
    withSourcesJar()
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
    archiveClassifier = "dev"
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier = null
    exclude("fabric.mod.json", "architectury.common.json")
}

tasks.processResources {
    properties(listOf("META-INF/neoforge.mods.toml"),
        "id" to mod.id,
        "name" to mod.name,
        "version" to mod.version,
        "minecraft" to common.mod.prop("mc_dep_forgelike"),
        "ftb_quests_dep" to common.mod.prop("ftb_quests_dep_forgelike"),
        "ftb_library_dep" to common.mod.prop("ftb_library_dep_forgelike")
    )
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

tasks.register<Copy>("buildAndCollect") {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
    from(tasks.shadowJar.get().archiveFile, tasks.named<Jar>("sourcesJar").get().archiveFile)
    into(rootProject.layout.buildDirectory.file("libs/${mod.version}/$loader"))
    dependsOn("build")
}
