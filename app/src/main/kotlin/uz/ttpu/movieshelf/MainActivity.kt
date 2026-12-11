package uz.ttpu.movieshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import uz.ttpu.movieshelf.presentation.movies.MovieListScreen
import uz.ttpu.movieshelf.presentation.movies.MovieListViewModel
import uz.ttpu.movieshelf.presentation.theme.MovieShelfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as MovieShelfApp).container
        val factory = viewModelFactory {
            initializer {
                MovieListViewModel(
                    getMovies = container.getMovies,
                    getFavoriteMovies = container.getFavoriteMovies,
                    toggleFavorite = container.toggleFavorite,
                    loadErrorMessage = getString(R.string.load_error),
                )
            }
        }

        setContent {
            MovieShelfTheme {
                val movies: MovieListViewModel = viewModel(factory = factory)
                val state by movies.state.collectAsStateWithLifecycle()
                var online by remember { mutableStateOf(container.fakeRemote.isOnline) }

                Scaffold(containerColor = MaterialTheme.colorScheme.surface) { innerPadding ->
                    Column(Modifier.fillMaxSize().padding(innerPadding)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 12.dp),
                        )
                        if (BuildConfig.DEBUG) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val label = stringResource(R.string.fake_network_online)
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = online,
                                    onCheckedChange = {
                                        online = it
                                        container.fakeRemote.isOnline = it
                                    },
                                    modifier = Modifier.semantics { contentDescription = label },
                                )
                            }
                            HorizontalDivider(Modifier.padding(horizontal = 24.dp))
                        }
                        MovieListScreen(
                            state = state,
                            onFavoriteClick = movies::onFavoriteClick,
                            onRefresh = movies::onRefresh,
                            onFavoritesOnlyChange = movies::onFavoritesOnlyChange,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
