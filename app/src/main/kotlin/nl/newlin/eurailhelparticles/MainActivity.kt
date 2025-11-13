package nl.newlin.eurailhelparticles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.core.ui.navigation.AppNavigation
import nl.newlin.eurailhelparticles.ui.theme.EurailHelpArticlesTheme
import nl.newlin.eurailhelparticles.worker.WorkManagerScheduler

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize cache
        AppCache.initialize(this)
        
        // Schedule daily cache refresh
        WorkManagerScheduler.scheduleDailyCacheRefresh(this)
        
        enableEdgeToEdge()
        setContent {
            EurailHelpArticlesTheme {
                    AppNavigation()
            }
        }
    }
}