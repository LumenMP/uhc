plugins {
    `java-library`
    `maven-publish`
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

dependencies {
    compileOnlyApi("dev.lumenmp.game:game-api:0.0.1")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

publishing {
    publications {
        create<MavenPublication>("api") {
            from(components["java"])
            groupId = project.group.toString() + ".uhc"
            artifactId = "uhc-api"
        }
    }
}
