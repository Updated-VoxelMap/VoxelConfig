plugins {
    id("java")
    id("net.fabricmc.fabric-loom") version "1.18-SNAPSHOT"
    id("maven-publish")
}

val minecraftVersion = "26.4-snapshot-10"
val fabricVersion = "0.20.1"

group = "de.voxelmap"
version = "1.0.2"

base {
    archivesName.set("voxelconfig-mc26.4-snapshot-10")
}

java {
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${minecraftVersion}")
    compileOnly("net.fabricmc:fabric-loader:${fabricVersion}")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(25)
}

loom {
    // No access widener needed
}

publishing {
    publications {
        register("mavenJava", MavenPublication::class) {
            artifactId = base.archivesName.get()
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "iani"

            val releasesUrl = "https://www.iani.de/nexus/content/repositories/releases/"
            val snapshotsUrl = "https://www.iani.de/nexus/content/repositories/snapshots/"

            url = uri(
                if (version.toString().endsWith("-SNAPSHOT"))
                    snapshotsUrl
                else
                    releasesUrl
            )
            
            credentials {
                username = System.getenv("MAVEN_USERNAME") as String?
                password = System.getenv("MAVEN_PASSWORD") as String?
            }
        }
    }
}
