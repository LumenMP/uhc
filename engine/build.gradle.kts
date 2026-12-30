plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

dependencies {
    implementation(projects.api)
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

tasks {
    compileJava {
        options.compilerArgs.add("-parameters")
    }

    build {
        dependsOn(shadowJar)
    }

    shadowJar {
        archiveBaseName = rootProject.name
        archiveClassifier = ""
    }

    processResources {
        val version = project.version.toString()
        inputs.property("version", version)
        filesMatching("plugin.yml") {
            expand("version" to version)
        }
    }
}
