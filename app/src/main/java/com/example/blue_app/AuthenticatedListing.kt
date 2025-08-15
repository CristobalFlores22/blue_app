package com.example.blue_app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.blue_app.EditArticleScreen
import com.example.blue_app.models.Article
import com.example.blue_app.ui.components.SwipeableCard
import com.example.blue_app.viewmodels.ArticleViewModel

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AuthenticatedListing(
    articleViewModel: ArticleViewModel,
    navToEditId: Int?,
    onEdit: (Int) -> Unit,
    onBackFromEdit: () -> Unit
) {
    val articles by articleViewModel.articles.collectAsState()
    val refreshing by articleViewModel.refreshing.collectAsState()
    val updateTrigger by articleViewModel.updateTrigger.collectAsState()
    val context = LocalContext.current

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = { articleViewModel.refresh() }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        if (navToEditId != null) {
            val article = articles.find { it.id == navToEditId }
            article?.let {
                // Verificar que el usuario puede editar este artículo
                if (articleViewModel.canUserEditArticle(it)) {
                    EditArticleScreen(
                        article = it,
                        onBack = onBackFromEdit,
                        onUpdate = { name, desc, price, newUris, remainingImages ->
                            articleViewModel.updateArticleWithImages(
                                id = it.id,
                                name = name,
                                description = desc,
                                price = price,
                                newImageUris = newUris,
                                remainingImages = remainingImages,
                                context = context
                            )
                            onBackFromEdit()
                        }
                    )
                } else {
                    // Si no tiene permisos, volver al listado
                    LaunchedEffect(Unit) {
                        onBackFromEdit()
                    }
                }
            }
        } else {
            LazyColumn(
                state = rememberLazyListState(),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = articles,
                    key = { _, article -> "${article.id}-$updateTrigger" }
                ) { _, article ->
                    SwipeableCard(
                        article = article,
                        canEdit = articleViewModel.canUserEditArticle(article), // Control de permisos
                        onEdit = { onEdit(article.id) },
                        onDelete = { articleViewModel.deleteArticle(article.id) }
                    ) {
                        ArticleCard(article = article)
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = refreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun ArticleCard(article: Article) {
    val maxCardWidth = 400.dp
    val cardHeight by animateDpAsState(targetValue = 300.dp, label = "cardHeight")
    val cardWidth by animateDpAsState(targetValue = maxCardWidth, label = "cardWidth")

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .height(cardHeight)
                .width(cardWidth),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (article.images.isNotEmpty()) {
                    val pagerState = rememberPagerState(
                        pageCount = { article.images.size }
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    ) { page ->
                        AsyncImage(
                            model = article.images[page].url,
                            contentDescription = "Imagen del artículo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (article.images.size > 1) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            repeat(article.images.size) { index ->
                                val selected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(if (selected) 10.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color.DarkGray else Color.LightGray)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = article.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = article.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Precio: $${article.price}",  // Sin escapar el $
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF00796B))
                    )
                }
            }
        }
    }
}
