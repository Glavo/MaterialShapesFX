/*
 * Copyright 2025 Glavo
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    id("application")
    id("com.gradleup.shadow") version "9.2.2"
}

dependencies {
    implementation(rootProject)
}

tasks.withType<JavaCompile> {
    sourceCompatibility = "17"
    targetCompatibility = "17"
}

// val mainClassName = "org.glavo.shapes.ShapesDemo"
val mainClassName = "org.glavo.shapes.AnimationDemo"

val addOpens = listOf(
    "javafx.graphics/javafx.scene.shape",
    "javafx.graphics/com.sun.javafx.geom",
    "javafx.graphics/com.sun.javafx.geom.transform",
    "javafx.graphics/com.sun.javafx.scene.shape",
    "javafx.graphics/com.sun.javafx.sg.prism",
)

application {
    mainClass.set(mainClassName)
    applicationDefaultJvmArgs = addOpens.map { "--add-opens=$it=ALL-UNNAMED" }
}

tasks.withType<Jar> {
    manifest.attributes(
        "Main-Class" to mainClassName,
        "Enable-Native-Access" to "ALL-UNNAMED",
        "Add-Opens" to addOpens.joinToString(" ")
    )
}
