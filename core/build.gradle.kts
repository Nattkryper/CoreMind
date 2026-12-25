plugins { kotlin("jvm") }
kotlin { jvmToolchain(17) }
dependencies { testImplementation("junit:junit:4.13.2") }

tasks.test {
    val model = providers.gradleProperty("qwenFixture").orNull
    if (model == null) {
        exclude("**/QwenImportTest*")
    } else {
        val fixture = rootProject.file(model)
        inputs.file(fixture)
        systemProperty("fixture", fixture.absolutePath)
    }
}
