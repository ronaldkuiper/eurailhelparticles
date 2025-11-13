package nl.newlin.eurailhelparticles.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import nl.newlin.eurailhelparticles.feature.detail.HelpArticleDetailRepository
import nl.newlin.eurailhelparticles.feature.list.HelpArticleRepository

class CacheRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val articleRepository = HelpArticleRepository()
    
    override suspend fun doWork(): Result {
        return try {
            val articlesResult = articleRepository.refreshArticles()
            
            if (articlesResult.isFailure) {
                return Result.retry()
            }
            
            val articles = articlesResult.getOrNull() ?: emptyList()

            val detailRepository = HelpArticleDetailRepository()
            articles.take(5).forEach { article ->
                detailRepository.refreshArticleDetail(article.id)
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "cache_refresh_work"
    }
}
