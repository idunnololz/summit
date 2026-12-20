include(":api")
include(":app")
include(":thirdPartyModules:animatedAvif")
include(":thirdPartyModules:calligraphy")
include(":thirdPartyModules:overlappingPane")
include(":thirdPartyModules:markwon:markwon-core")
include(":thirdPartyModules:markwon:markwon-ext-strikethrough")
include(":thirdPartyModules:markwon:markwon-ext-tables")
include(":thirdPartyModules:markwon:markwon-html")
include(":thirdPartyModules:markwon:markwon-linkify")
include(":thirdPartyModules:markwon:markwon-simple-ext")
include(":thirdPartyModules:zoomLayout")
include(":tools")

rootProject.name = "summit"

pluginManagement {
  repositories {
    gradlePluginPortal()
    google()
    mavenCentral()
  }
}

// Uncomment this to install JAVA dependencies easily. Can't commit uncommented because FDroid
// throws a fit.
// plugins {
//  id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
// }
