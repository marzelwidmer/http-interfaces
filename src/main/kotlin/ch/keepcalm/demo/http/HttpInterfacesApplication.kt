package ch.keepcalm.demo.http

import ch.keepcalm.demo.http.post.infrastructure.repository.JsonPlaceholderRepository
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.support.beans
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.support.WebClientAdapter
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import org.springframework.web.service.invoker.createClient

@SpringBootApplication
class HttpInterfacesApplication

fun main(args: Array<String>) {
    runApplication<HttpInterfacesApplication>(*args) {
        addInitializers(
            beans {
                bean("jsonPlaceholderRegository") {
                    createJsonPlaceholderRepository()
                }
                bean("createRestRepository") {
                    createRestRepository()
                }

                bean {
                    ApplicationRunner {
                        println("ApplicationRunner ----------------->")
                        println("-----------------> Find All Posts <-----------------")
                        ref<JsonPlaceholderRepository>().findAllPosts().forEach(::println)
                        println("-----------------> Find All Comments <-----------------")
                        ref<JsonPlaceholderRepository>().findAllComments(postId = "2").forEach(::println)
                        println("-----------------> Find One Comment <-----------------")
                        println(ref<JsonPlaceholderRepository>().findOneComment("1"))

                        val postService = ref<PostService>()
                        postService.getAllPostsFromRemoteService()

                    }
              }
            }
        )
    }
}

fun createJsonPlaceholderRepository(): JsonPlaceholderRepository {
    val client = WebClient.builder()
        .baseUrl("https://jsonplaceholder.typicode.com")
        .build()
    val factory = HttpServiceProxyFactory.builder(WebClientAdapter.forClient(client)).build()
    return factory.createClient()
}




@Service
class PostService(private val postRestRepository: PostRestRepository) {
    fun  getAllPostsFromRemoteService() {
        postRestRepository.findAllPost().map {
            println(it.id)
            println(it.userId)
            println(it.title)
        }
    }
}

fun createRestRepository(baseUrl: String = "https://jsonplaceholder.typicode.com"): PostRestRepository {
    val client = WebClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build()
    return HttpServiceProxyFactory
        .builder(WebClientAdapter.forClient(client))
        .build().createClient()
}

interface PostRestRepository {
    @GetExchange("/albums")
    fun findAllPost(): List<PostResponse>
}

//{
//    "userId": 10,
//    "id": 91,
//    "title": "repellendus praesentium debitis officiis"
//},
data class PostResponse(
    val userId: Int = 0,
    val id: Int = 0,
    val title: String = ""
)
