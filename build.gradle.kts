plugins {
    id("java")
    id("fabric-loom") version "1.13-SNAPSHOT"
    id("maven-publish")
}

val minecraftVersion = "1.16.5"
val fabricVersion = "0.16.5"

group = "de.voxelmap"
version = "1.0.2"

base {
    archivesName.set("voxelconfig-mc1.16.5")
}

repositories {
    mavenCentral()
    maven("https://nexus.gtnewhorizons.com/repository/public/") {
        content { includeGroup("com.github.GTNewHorizons") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    mappings(loom.officialMojangMappings())
    modCompileOnly("net.fabricmc:fabric-loader:${fabricVersion}")
    annotationProcessor("com.github.GTNewHorizons:jabel-javac-plugin:1.0.2-GTNH")
    compileOnly("com.github.GTNewHorizons:jabel-javac-plugin:1.0.2-GTNH")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    sourceCompatibility = "17"
    options.release.set(8)
}

loom {
    // No access widener needed
}

publishing {
    publications {
        register("mavenJava", MavenPublication::class) {
            artifactId = base.archivesName.get()
            artifact(tasks.jar) {
                classifier = null
            }
        }
    }
    repositories {
        maven("file://${System.getenv("local_maven")}")
    }
}
