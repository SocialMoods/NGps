plugins {
    id("java")
}

group = "ru.SocialMoods"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("com.nukkit-mot:nukkit-mot:1.26.70-R1") {
        // download only api without core transitive dependencies
        isTransitive = false
    }
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
