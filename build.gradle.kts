plugins {
    java
}

val pluginName = gradle.extra["pluginName"] as String
val pluginVersion = gradle.extra["pluginVersion"] as String
val pluginGroup = gradle.extra["pluginGroup"] as String
val pluginMain = gradle.extra["pluginMain"] as String
val pluginApi = gradle.extra["pluginApi"] as String
val pluginJava = gradle.extra["pluginJava"] as Int
val pluginAuthor = gradle.extra["pluginAuthor"] as String
val pluginDescription = gradle.extra["pluginDescription"] as String

group = pluginGroup
version = pluginVersion

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$pluginApi.build.+")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(pluginJava))
    }
}

tasks.processResources {
    val props = mapOf(
        "pluginName" to pluginName,
        "pluginVersion" to pluginVersion,
        "pluginMain" to pluginMain,
        "pluginApi" to pluginApi,
        "pluginAuthor" to pluginAuthor,
        "pluginDescription" to pluginDescription,
    )
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}
