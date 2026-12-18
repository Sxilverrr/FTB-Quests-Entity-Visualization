plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
}

val minecraft = stonecutter.current.version

version = "${mod.version}+$minecraft"
base {
    archivesName.set("${mod.id}-common")
}

architectury.common(stonecutter.tree.branches.mapNotNull {
    if (stonecutter.current.project !in it) null
    else it.project.prop("loom.platform")
})

repositories {
    maven("https://maven.ftb.dev/releases")
}

configurations.all {
    resolutionStrategy.force("net.fabricmc:sponge-mixin:${mod.dep("mixin_compile")}")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    implementation("net.fabricmc:fabric-loader:${mod.dep("fabric_loader")}")

    compileOnly("dev.ftb.mods:ftb-library:${mod.dep("ftb_library")}") { isTransitive = false }
    compileOnly("dev.ftb.mods:ftb-quests:${mod.dep("ftb_quests")}") { isTransitive = false }
    compileOnly("de.marhali:json5-java:3.0.0")
}

java {
    withSourcesJar()
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_25
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}
