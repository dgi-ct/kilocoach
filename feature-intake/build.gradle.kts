plugins {
    id("kilocoach.android.feature")
}

android {
    namespace = "de.apps.kilocoach.intake"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":ai-estimation"))
    implementation(libs.gms.code.scanner)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project(":core-domain")))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
}
