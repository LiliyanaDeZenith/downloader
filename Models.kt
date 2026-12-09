package id.netleszetsu.app

data class Info(
    val id: String, val title: String, val author: String, val avatar: String, val cover: String,
    val video: String, val hd: String, val audio: String, val musicTitle: String, val musicAuthor: String,
    val plays: Long, val likes: Long, val comments: Long, val shares: Long, val link: String,
)

data class Comment(val user: String, val text: String, val likes: Long, val time: Long)

data class Hist(
    val title: String, val author: String, val cover: String, val link: String,
    val type: String, val uri: String, val at: Long,
)
