plugins {
    id("dev.architectury.loom")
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
    maven("https://maven.architectury.dev")
    maven("https://maven.ftb.dev/releases")
}

configurations.all {
    resolutionStrategy.force("net.fabricmc:sponge-mixin:${mod.dep("mixin_compile")}")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${mod.dep("fabric_loader")}")

    modCompileOnly("dev.architectury:architectury:${mod.dep("architectury")}") { isTransitive = false }
    modCompileOnly("dev.ftb.mods:ftb-library-fabric:${mod.dep("ftb_library")}") { isTransitive = false }
    modCompileOnly("dev.ftb.mods:ftb-quests-fabric:${mod.dep("ftb_quests")}") { isTransitive = false }
}

java {
    withSourcesJar()
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}
