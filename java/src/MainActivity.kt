package com.main.android_projekt

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.main.android_projekt.ui.theme.AndroidProjektTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import coil.compose.AsyncImage
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import com.main.android_projekt.api.MovieDetail
import com.main.android_projekt.api.MovieResult
import com.main.android_projekt.api.RetrofitInstance
import com.main.android_projekt.data.MovieEntity
import com.main.android_projekt.data.MovieRepository
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            AndroidProjektTheme {
                val surface = MaterialTheme.colorScheme.surface
                val background = MaterialTheme.colorScheme.background
                val view = LocalView.current
                val window = (view.context as Activity).window

                SideEffect {
                    window.navigationBarColor = surface.toArgb()
                }

                var selectedTab by remember {mutableIntStateOf(0)}
                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    bottomBar = {
                        BottomAppBar(
                            containerColor = surface
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BottomBarButton(
                                    {selectedTab=0},
                                    "Home",
                                    Icons.Default.Home,
                                    selectedTab==0)

                                Split(background)

                                BottomBarButton(
                                    {selectedTab=1},
                                    "Add",
                                    Icons.Default.Add,
                                    selectedTab==1)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(background)
                    )
                    {
                        when (selectedTab) {
                            0 -> HomeScreen()
                            1 -> AddScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBarButton(
    onclick: () -> Unit,
    name: String,
    img: ImageVector,
    isSelected: Boolean = false){
    val col = if (isSelected) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.secondary
    Button(
        onClick = onclick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier
            .background(Color.Transparent)
    ){
        Column(
            modifier = Modifier
                .background(Color.Transparent)
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Icon(
                imageVector = img,
                contentDescription = "name",
                tint = col
            )
        }
    }
}

@Composable
fun Split(color: Color){
    Box(modifier = Modifier
        .fillMaxHeight()
        .width(1.dp)
        .padding(0.dp,13.dp)
        .background(color),
        contentAlignment = Alignment.Center
    ){}
}

@Composable
fun HomeScreen() {
    var selectedList by remember { mutableIntStateOf(0) }
    var selectedMovieId by remember { mutableStateOf<String?>(null) }

    if (selectedMovieId != null) {
        MovieDetailScreen(
            imdbId = selectedMovieId!!,
            onBack = { selectedMovieId = null }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { selectedList = 0 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        "WATCHLIST",
                        color = if (selectedList == 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                }

                Button(
                    onClick = { selectedList = 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        "WATCHED",
                        color = if (selectedList == 1) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                }
            }

            when (selectedList) {
                0 -> WatchlistBox(onMovieClick = { selectedMovieId = it })
                1 -> WatchedBox(onMovieClick = { selectedMovieId = it })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddScreen() {
    val focusReq = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val keyboardVisible = WindowInsets.isImeVisible
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var movies by remember { mutableStateOf<List<MovieResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedMovieId by remember { mutableStateOf<String?>(null) }

    if (selectedMovieId != null) {
        MovieDetailScreen(
            imdbId = selectedMovieId!!,
            onBack = { selectedMovieId = null }
        )
    } else {
        LaunchedEffect(keyboardVisible) {
            if (!keyboardVisible) {
                focusManager.clearFocus()
            }
        }

        LaunchedEffect(query) {
            if (query.isNotEmpty()) {
                isLoading = true
                try {
                    val results = RetrofitInstance.api.search(query)
                    movies = results.Search?.take(9) ?: emptyList()
                } catch (e: Exception) {
                    movies = emptyList()
                }
                isLoading = false
            } else {
                movies = emptyList()
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search movies...") },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .focusRequester(focusReq)
                    .onFocusChanged { focusState ->
                        if (!focusState.isFocused) {
                            keyboardController?.hide()
                        }
                    },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.secondary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedTextColor = MaterialTheme.colorScheme.primary,
                    unfocusedTextColor = MaterialTheme.colorScheme.primary,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { focusManager.clearFocus() },
                contentAlignment = Alignment.Center
            ) {
                when {
                    query.isEmpty() -> Text(
                        "Type to see movies",
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    isLoading -> CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.secondary
                    )

                    movies.isEmpty() -> Text(
                        "No results found",
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    else -> LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize().padding(8.dp)
                    ) {
                        items(movies) { movie ->
                            MoviePoster(movie) {id->selectedMovieId=id}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoviePoster(movie: MovieResult, onMovieClick: (String)->Unit) {
    Column(
        modifier = Modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .clickable { onMovieClick(movie.imdbID) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = movie.Title,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(4.dp)
            )
            AsyncImage(
                model = movie.Poster,
                contentDescription = movie.Title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun MovieDetailScreen(imdbId: String, onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { MovieRepository(context) }
    val scope = rememberCoroutineScope()

    var movie by remember { mutableStateOf<MovieDetail?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var checkedWatchlist by remember { mutableStateOf(false) }
    var checkedWatched by remember { mutableStateOf(false) }

    LaunchedEffect(imdbId) {
        try {
            movie = RetrofitInstance.api.getMovie(imdbId)
            val (wl, wd) = repo.getFlags(imdbId)
            checkedWatchlist = wl
            checkedWatched = wd
        } catch (e: Exception) {
            error = e.message
        }
    }

    fun save() {
        val m = movie ?: return
        scope.launch {
            repo.setFlags(m, checkedWatchlist, checkedWatched)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            error != null -> Text(
                "Error: $error",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Center)
            )

            movie != null -> {
                val m = movie!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Poster + back button
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = m.Poster,
                            contentDescription = m.Title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }

                    // Info
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(m.Director, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            m.Title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${m.Year}  •  ${m.Runtime}  •  ${m.Rated}",
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("⭐ ${m.imdbRating} / 10", color = MaterialTheme.colorScheme.secondary)

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(m.Genre, color = MaterialTheme.colorScheme.secondary)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ){
                            var bckgr = if (checkedWatchlist) MaterialTheme.colorScheme.secondary else Color.Transparent
                            Button(
                                onClick = {
                                    checkedWatchlist = !checkedWatchlist
                                    save()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = bckgr,
                                    contentColor = Color.White
                                )
                            )
                            {
                                Row(verticalAlignment = Alignment.CenterVertically){
                                    Icon(
                                        imageVector = if (checkedWatchlist) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = null
                                    )
                                    Text("WATCHLIST")
                                }
                            }

                            bckgr = if (checkedWatched) MaterialTheme.colorScheme.secondary else Color.Transparent
                            Button(
                                onClick = {
                                    checkedWatched = !checkedWatched
                                    save()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = bckgr,
                                    contentColor = Color.White
                                )
                            )
                            {
                                Row(verticalAlignment = Alignment.CenterVertically){
                                    Icon(
                                        imageVector = if (checkedWatched) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = null
                                    )
                                    Text("WATCHED")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Overview",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(m.Plot, color = MaterialTheme.colorScheme.secondary)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Cast",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(m.Actors, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            else -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun WatchlistBox(onMovieClick: (String) -> Unit = {}){
    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { MovieRepository(context) }
    val movies by repo.watchlist.collectAsState(initial = emptyList())

    if (movies.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Nothing added yet :(\n\nPress the + sign at the bottom to search for movies!",
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            items(movies) { movie ->
                SavedMoviePoster(movie, onClick = { onMovieClick(movie.imdbID) })
            }
        }
    }
}

@Composable
fun WatchedBox(onMovieClick: (String) -> Unit = {}){
    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { MovieRepository(context) }
    val movies by repo.watched.collectAsState(initial = emptyList())

    if (movies.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Nothing added yet :(\n\nPress the + sign at the bottom to search for movies!",
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            items(movies) { movie ->
                SavedMoviePoster(movie, onClick = { onMovieClick(movie.imdbID) })
            }
        }
    }
}

@Composable
fun SavedMoviePoster(movie: MovieEntity, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = movie.title,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(4.dp)
            )
            AsyncImage(
                model = movie.poster,
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}