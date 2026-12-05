# AI-use log

## Log Table

<table>
  <thead>
    <tr>
      <th style="width: 11%;">Date</th>
      <th style="width: 22%;">What you were trying to do</th>
      <th style="width: 22%;">What you prompted (short)</th>
      <th style="width: 22%;">What the model produced</th>
      <th style="width: 23%;">What you accepted or rejected, and WHY</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><b>31-10-2026</b></td>
      <td>Generate 2-screen clickable prototype (Schedule &amp; Scanner views)</td>
      <td>"Create a 2-screen Jetpack Compose prototype with Material 3 for MedLabel: Screen 1 shows a list of scheduled medications with a FAB, Screen 2 shows a scanner view with input fields, linked with Navigation Compose."</td>
      <td>Complete 2-screen prototype structure including <code>NavHost</code>, <code>ScheduleScreen</code>, <code>ScannerScreen</code>, and Material 3 cards.</td>
      <td><b>ACCEPTED:</b> Overall layout and screen navigation.<br><br><b>MODIFIED:</b> Tweaked card padding, changed the FAB button label to "Scan Label", and adjusted text field alignment.<br><br><b>REJECTED:</b> Hardcoded background colors; switched them to use default Material3 surface colors.</td>
    </tr>
    <tr>
      <td><b>31-10-2026</b></td>
      <td>Create mock medication data model and sample list</td>
      <td>"Create a Kotlin data class MedicationEntry and a hardcoded list of sample medications for the schedule view."</td>
      <td><code>MedicationEntry</code> data class and a hardcoded list with sample items.</td>
      <td><b>ACCEPTED:</b> Basic structure (name, dosage, instructions).<br><br><b>MODIFIED:</b> Renamed fields to match simple names (e.g., <code>dosage</code> instead of <code>dosageString</code>) and updated mock items to realistic medicine names like Lisinopril and Metformin.</td>
    </tr>
    <tr>
      <td><b>31-10-2026</b></td>
      <td>Fix initial Gradle setup and missing resource errors</td>
      <td>"Fix Gradle setup errors and missing manifest icon references so the app can compile and run."</td>
      <td>Updated <code>build.gradle.kts</code> configuration, aligned Compose compiler plugin, and cleaned <code>AndroidManifest.xml</code>.</td>
      <td><b>ACCEPTED:</b> Updated <code>compileSdk</code> to 35 and set default system icon (<code>@android:drawable/sym_def_app_icon</code>) so the prototype builds and launches cleanly on the emulator.</td>
    </tr>
    <tr>
      <td><b>05-12-2026</b></td>
      <td>Add ViewModel/Lifecycle Compose dependencies and align AGP 9.4.1 / SDK 37 build</td>
      <td>"Walk me through adding lifecycle-viewmodel-compose and lifecycle-runtime-compose and fixing AGP 9.4.1 / compileSdk 37 build errors."</td>
      <td>Dependency lines for Lifecycle 2.11.0, AGP 9.4.1 / Kotlin 2.4.21 plugin alignment, and removal of deprecated <code>android.lint.useK2Uast</code>.</td>
      <td><b>ACCEPTED:</b> <code>compileSdk = 37</code>, Lifecycle 2.11.0 libraries, and removing <code>useK2Uast</code>.<br><br><b>MODIFIED:</b> Used <code>libs.junit</code> from the version catalog instead of a raw <code>junit</code> reference, and kept <code>com.android.application</code> + <code>kotlin.compose</code> without duplicate <code>kotlin.android</code>.</td>
    </tr>
    <tr>
      <td><b>05-12-2026</b></td>
      <td>Move Schedule state into <code>ScheduleViewModel</code> with immutable <code>ScheduleUiState</code> and UDF</td>
      <td>"Give me step-by-step guide to extract Schedule state into a ViewModel with StateFlow, derived properties, and stateless ScheduleScreen wiring."</td>
      <td><code>ScheduleUiState</code>, <code>ScheduleViewModel</code>, <code>ScheduleRoute</code>, stateless <code>ScheduleScreen</code>, and updated <code>AppNavGraph</code>.</td>
      <td><b>ACCEPTED:</b> Single immutable state with <code>StateFlow</code>, derived <code>visibleItems</code>/<code>pendingCount</code>/<code>shownCountLabel</code>, and UDF event callbacks.<br><br><b>MODIFIED:</b> Fixed <code>MedicationCard</code> parameter type to <code>MedicationScheduleItem</code> and added <code>addMedication</code> so scanner saves flow through the ViewModel instead of <code>mutableStateListOf</code>.</td>
    </tr>
    <tr>
      <td><b>05-12-2026</b></td>
      <td>Write JVM unit tests for <code>ScheduleViewModel</code></td>
      <td>"Provide JVM unit tests verifying initial state, search/pending filters, sorting, and non-mutating state updates."</td>
      <td><code>ScheduleViewModelTest</code> covering seed state, case-insensitive search, combined filters, alphabetical sort, and state immutability.</td>
      <td><b>ACCEPTED:</b> All 5 unit test cases verified via <code>./gradlew test</code>.<br><br><b>MODIFIED:</b> Wired <code>testImplementation(libs.junit)</code> in <code>app/build.gradle.kts</code> so tests run cleanly on the JVM.</td>
    </tr>
    <tr>
      <td><b>05-12-2026</b></td>
      <td>Set up Retrofit client, repository layer, and async <code>refresh()</code> in <code>ScheduleViewModel</code></td>
      <td>"Walk me through adding Retrofit networking, a MedicationsRepository interface, coroutine refresh with loading/error states, and Retry UI."</td>
      <td><code>Network.kt</code>, <code>MedicationsRepository</code> + <code>NetworkMedicationsRepository</code>, <code>isLoading</code>/<code>errorMessage</code> state fields, and loading/error/Retry branches in <code>ScheduleScreen</code>.</td>
      <td><b>ACCEPTED:</b> Repository behind an interface, <code>viewModelScope</code> coroutine fetch, and Retry button while keeping search, filters, and taken flags intact.<br><br><b>MODIFIED:</b> Passed <code>ScheduleViewModel.factory()</code> in <code>NavGraph.kt</code> to fix a runtime <code>NoSuchMethodException</code> on app launch.</td>
    </tr>
    <tr>
      <td><b>05-12-2026</b></td>
      <td>Connect <code>MedLabelApi</code> to openFDA and update JVM unit tests for async repository/ViewModel</td>
      <td>"Configure a real public drug label API endpoint instead of 404 and update repository and ViewModel unit tests with fakes."</td>
      <td>openFDA <code>BASE_URL</code>, <code>searchDrugLabels</code> endpoint, nested openFDA DTOs with fallback mapping, and updated <code>MedicationsRepositoryTest</code> and <code>ScheduleViewModelTest</code>.</td>
      <td><b>ACCEPTED:</b> Live openFDA integration with safe null fallbacks and all unit tests passing via <code>./gradlew test</code>.<br><br><b>MODIFIED:</b> Used <code>CompletableDeferred</code> in <code>ScheduleViewModelTest</code> to verify mid-flight <code>isLoading</code> deterministically.</td>
    </tr>
  </tbody>
</table>