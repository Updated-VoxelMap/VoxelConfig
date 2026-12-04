plugins {
    id("java")
    id("fabric-loom") version "1.13-SNAPSHOT"
    id("maven-publish")
}

val minecraftVersion = "1.21.11"
val fabricVersion = "0.18.2"

group = "de.voxelmap"
version = "1.0.2"

base {
    archivesName.set("voxelconfig-mc1.21.11")
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    mappings(loom.officialMojangMappings())
    modCompileOnly("net.fabricmc:fabric-loader:${fabricVersion}")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(21)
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
