package kar.tortube

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h892dp-xhdpi", application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReadmeTest {
    @get:Rule val ui = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private fun snap(name: String) {
        ui.waitForIdle()
        ui.mainClock.advanceTimeBy(800)
        val bitmap = ui.runOnIdle {
            val view = ui.activity.findViewById<android.view.View>(android.R.id.content)
            Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888).also {
                view.draw(android.graphics.Canvas(it))
            }
        }
        File("build/gallery/$name.png").apply {
            parentFile.mkdirs()
            outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        }
    }
    private fun sample(name: String, mb: Long, fraction: Double, paused: Boolean = false): DownloadEntry {
        val size = mb * 1048576
        val file = SavedFile(0,"$name.mp4","$name.mp4",size,progress=fraction,verifiedBytes=(fraction*size).toLong())
        return DownloadEntry(name,name,"","",if (paused) null else name,"Downloads/VelaStream",
            listOf(file),setOf(0),paused=paused,addedAt=mb)
    }
    @Test fun library() {
        val state = UiState(engineReady=true,activeTab=MainTab.Library,homeLayout=HomeLayout.Small,library=listOf(
            sample("Northern Lights", 860, 0.64),
            sample("Along the Pacific", 710, 1.0),
            sample("Island Trails", 520, 0.38, true),
            sample("Desert Skies", 380, 1.0)))
        ui.setContent {
            GaleTheme {
                Box(Modifier.fillMaxSize()) {
                    LibraryScreen(state,onAdd={},onSettings={},onOpenFile={},onPause={},onResume={},
                        onPlay={_,_->},onOpen={},onDelete={},onRetry={},onMessageShown={})
                    TorTubeNavPill(MainTab.Library,{},Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal=16.dp,vertical=10.dp))
                }
            }
        }
        snap("library")
        ui.onNodeWithText("Ready",substring=true).performClick()
        snap("ready")
    }
    @Test fun settings() {
        ui.setContent {
            GaleTheme {
                SettingsScreen(UiState(engineReady=true),{},{},{},{},{},{},{},
                    onAntiDpi={},onCleanup={},onClearAll={},onStopAll={},onStopAllAndExit={})
            }
        }
        snap("settings")
        ui.onNodeWithText("Appearance").performClick()
        snap("appearance")
    }
}
