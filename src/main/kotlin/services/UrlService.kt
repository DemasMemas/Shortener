package shortener.services

import org.apache.commons.codec.digest.DigestUtils
import redis.clients.jedis.JedisPool

class UrlService(redisHost: String = "localhost", redisPort: Int = 6379) {
    private val pool = JedisPool(redisHost, redisPort)

    fun shortenUrl(originalUrl: String): String {
        // Используем MD5 хеш и берём первые 6 символов
        val hash = DigestUtils.md5Hex(originalUrl).substring(0, 6)
        pool.resource.use { jedis ->
            jedis.setex("url:$hash", 86400, originalUrl) // TTL 24 часа
        }
        return hash
    }

    fun getOriginalUrl(code: String): String? {
        return pool.resource.use { jedis ->
            jedis.get("url:$code")
        }
    }
}