plugins {
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group   = "com.github.avenue9977"
version = "1.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Build against IntelliJ IDEA 2025.3 (unified distribution; first release where "Islands Dark" is the recommended parent)
        intellijIdea("2025.3")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            // Single source of truth for compatibility (plugin.xml has no <idea-version>).
            // parentTheme "Islands Dark" exists from 252.26830 (2025.2.4); JetBrains recommends 2025.3+.
            // No upper bound so the theme works on future IDEs.
            sinceBuild = "253"
            untilBuild = provider { null }
        }
    }
}

// Resources live at the project root under resources/, not src/main/resources/
sourceSets {
    main {
        resources.srcDirs("resources")
    }
}
